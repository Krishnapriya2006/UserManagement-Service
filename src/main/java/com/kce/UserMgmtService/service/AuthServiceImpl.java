package com.kce.UserMgmtService.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.kce.UserMgmtService.dto.ForgotPasswordRequest;
import com.kce.UserMgmtService.dto.LoginRequest;
import com.kce.UserMgmtService.dto.LoginResponse;
import com.kce.UserMgmtService.dto.ResetPasswordOtpRequest;
import com.kce.UserMgmtService.dto.UserResponse;
import com.kce.UserMgmtService.dto.VerifyOtpRequest;
import com.kce.UserMgmtService.dto.RegistrationProfileInitRequest;
import com.kce.UserMgmtService.exception.ApiException;
import com.kce.UserMgmtService.model.PasswordResetOtp;
import com.kce.UserMgmtService.model.TokenBlacklist;
import com.kce.UserMgmtService.model.User;
import com.kce.UserMgmtService.repository.PasswordResetOtpRepository;
import com.kce.UserMgmtService.repository.TokenBlacklistRepository;
import com.kce.UserMgmtService.repository.UserRepository;
import com.kce.UserMgmtService.security.jwtUtil;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final jwtUtil jwtUtil;
    private final TokenBlacklistRepository blacklistRepository;
    private final PasswordResetOtpRepository otpRepository;
    private final EmailService emailService;

    // ✅ NEW: client to call profile service
    private final ProfileClient profileClient;

    @Value("${app.otp.expiry.minutes:10}")
    private int otpExpiryMinutes;

    private final SecureRandom random = new SecureRandom();

    // ✅ UPDATED CONSTRUCTOR (added ProfileClient)
    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           jwtUtil jwtUtil,
                           TokenBlacklistRepository blacklistRepository,
                           PasswordResetOtpRepository otpRepository,
                           EmailService emailService,
                           ProfileClient profileClient) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.blacklistRepository = blacklistRepository;
        this.otpRepository = otpRepository;
        this.emailService = emailService;
        this.profileClient = profileClient;
    }

    // ================= LOGIN =================
    @Override
    public LoginResponse login(LoginRequest req) {

        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new ApiException("Invalid email or password"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
            throw new ApiException("Invalid email or password");
        }

        // ✅ JWT token (email + role)
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

        // ✅ CALL PROFILE SERVICE (create profile if not exists / init)
        try {
            RegistrationProfileInitRequest preq = new RegistrationProfileInitRequest();
            preq.setFullName(user.getFullName());
            preq.setPhoneNumber(user.getPhone()); // might be null if not collected yet
            preq.setRole(user.getRole());
            preq.setDesignation(user.getRole().name());

            profileClient.initProfile(token, preq);
        } catch (Exception e) {
            // Do not break login if profile service is down (optional)
            System.out.println("Profile init failed: " + e.getMessage());
        }

        UserResponse userResp = new UserResponse(
                user.getId(), user.getFullName(), user.getEmail(), user.getRole(), user.isVerified()
        );

        return new LoginResponse(token, user.getRole(), userResp);
    }

    // ================= LOGOUT =================
    @Override
    public String logout(String token) {
        blacklistRepository.save(new TokenBlacklist(token));
        return "Logged out successfully";
    }

    // ================= OTP =================
    private String generateOtp6() {
        int num = 100000 + random.nextInt(900000);
        return String.valueOf(num);
    }

    @Override
    public String forgotPassword(ForgotPasswordRequest req) {

        userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new ApiException("Email not found"));

        otpRepository.deleteByEmail(req.getEmail());

        String otp = generateOtp6();
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(otpExpiryMinutes);

        PasswordResetOtp entity = new PasswordResetOtp(req.getEmail(), otp, expiresAt);
        otpRepository.save(entity);

        emailService.sendOtpEmail(req.getEmail(), otp);

        return "OTP sent to email";
    }

    @Override
    public String verifyOtp(VerifyOtpRequest req) {

        PasswordResetOtp latest =
                otpRepository.findTopByEmailOrderByIdDesc(req.getEmail())
                        .orElseThrow(() -> new ApiException("OTP not generated"));

        if (latest.isUsed())
            throw new ApiException("OTP already used");

        if (latest.getExpiresAt().isBefore(LocalDateTime.now()))
            throw new ApiException("OTP expired");

        if (!latest.getOtp().equals(req.getOtp()))
            throw new ApiException("Invalid OTP");

        return "OTP verified";
    }

    @Override
    public String resetPasswordWithOtp(ResetPasswordOtpRequest req) {

        if (!req.getNewPassword().equals(req.getConfirmPassword())) {
            throw new ApiException("New password and confirm password do not match");
        }

        PasswordResetOtp latest =
                otpRepository.findTopByEmailOrderByIdDesc(req.getEmail())
                        .orElseThrow(() -> new ApiException("OTP not generated"));

        if (latest.isUsed())
            throw new ApiException("OTP already used");

        if (latest.getExpiresAt().isBefore(LocalDateTime.now()))
            throw new ApiException("OTP expired");

        if (!latest.getOtp().equals(req.getOtp()))
            throw new ApiException("Invalid OTP");

        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new ApiException("User not found"));

        user.setPasswordHash(passwordEncoder.encode(req.getNewPassword()));
        userRepository.save(user);

        latest.setUsed(true);
        otpRepository.save(latest);

        return "Password updated successfully";
    }
}
