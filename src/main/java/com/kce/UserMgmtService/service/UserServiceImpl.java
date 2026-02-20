package com.kce.UserMgmtService.service;

import com.kce.UserMgmtService.dto.RegisterStep1Request;
import com.kce.UserMgmtService.dto.RegisterStep2Request;
import com.kce.UserMgmtService.dto.RegisterStep3MetaRequest;
import com.kce.UserMgmtService.exception.ApiException;
import com.kce.UserMgmtService.model.Role;
import com.kce.UserMgmtService.model.User;
import com.kce.UserMgmtService.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // ✅ NEW
    private final DocumentClient documentClient;

    public UserServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           DocumentClient documentClient) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.documentClient = documentClient;
    }

    private Role detectRole(String email) {
        String e = email.toLowerCase().trim();
        String local = e.contains("@") ? e.substring(0, e.indexOf("@")) : e;

        if (e.endsWith("@justice.gov.in")) {
            if (local.startsWith("judge")) return Role.JUDGE;
            if (local.startsWith("lawyer")) return Role.LAWYER;
            if (local.startsWith("clerk")) return Role.CLERK;
        }
        return Role.USER;
    }

    @Override
    public User registerStep1(RegisterStep1Request req) {
        if (!req.getPassword().equals(req.getConfirmPassword())) {
            throw new ApiException("Password and Confirm Password do not match");
        }
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new ApiException("Email already registered");
        }

        User user = new User();
        user.setFullName(req.getFullName());
        user.setEmail(req.getEmail());
        user.setRole(detectRole(req.getEmail()));
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        user.setVerified(false);

        return userRepository.save(user);
    }

    @Override
    public User registerStep2(RegisterStep2Request req) {
        User user = getByEmail(req.getEmail());
        user.setPhone(req.getPhone());
        user.setCity(req.getCity());
        user.setState(req.getState());
        user.setPincode(req.getPincode());
        user.setFullAddress(req.getFullAddress());
        return userRepository.save(user);
    }

    // ✅ Step3 uploads file to DocumentService and saves documentId in MySQL
    @Override
    public User registerStep3(RegisterStep3MetaRequest meta, MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new ApiException("ID Proof file is required");
        }

        User user = getByEmail(meta.getEmail());

        user.setIdProofType(meta.getIdProofType());
        user.setIdNumber(meta.getIdNumber());

        // ✅ upload to document service
        var docResp = documentClient.uploadIdProof(
                file,
                meta.getIdProofType().name(),
                meta.getIdNumber(),
                user.getEmail(),
                user.getRole().name()
        );

        if (docResp == null || docResp.getDocumentId() == null || docResp.getDocumentId().isBlank()) {
            throw new ApiException("Document service upload failed (no documentId returned)");
        }

        user.setIdProofDocumentId(docResp.getDocumentId());
        user.setIdProofUrl(null); // your doc service doesn't return url now

        // role-specific validation
        switch (user.getRole()) {
            case LAWYER -> {
                if (meta.getBarCouncilRegNo() == null || meta.getBarCouncilRegNo().isBlank())
                    throw new ApiException("Bar Council Registration Number is required for Lawyer");
                user.setBarCouncilRegNo(meta.getBarCouncilRegNo());
            }
            case JUDGE -> {
                if (meta.getJudicialServiceId() == null || meta.getJudicialServiceId().isBlank())
                    throw new ApiException("Judicial Service ID is required for Judge");
                user.setJudicialServiceId(meta.getJudicialServiceId());
            }
            case CLERK -> {
                if (meta.getOfficeId() == null || meta.getOfficeId().isBlank())
                    throw new ApiException("Office ID is required for Clerk");
                user.setOfficeId(meta.getOfficeId());
            }
            default -> { }
        }

        user.setVerified(true);
        return userRepository.save(user);
    }

    @Override
    public User getByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException("User not found: " + email));
    }

    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ApiException("User not found with id: " + id));
    }
}
