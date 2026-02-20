package com.kce.UserMgmtService.controller;

import com.kce.UserMgmtService.dto.*;
import com.kce.UserMgmtService.model.IdProofType;
import com.kce.UserMgmtService.model.User;
import com.kce.UserMgmtService.service.AuthService;
import com.kce.UserMgmtService.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }

    @PostMapping("/register/step1")
    public ResponseEntity<UserResponse> registerStep1(@Valid @RequestBody RegisterStep1Request req) {
        User user = userService.registerStep1(req);
        return ResponseEntity.ok(new UserResponse(
                user.getId(), user.getFullName(), user.getEmail(), user.getRole(), user.isVerified()
        ));
    }

    @PostMapping("/register/step2")
    public ResponseEntity<UserResponse> registerStep2(@Valid @RequestBody RegisterStep2Request req) {
        User user = userService.registerStep2(req);
        return ResponseEntity.ok(new UserResponse(
                user.getId(), user.getFullName(), user.getEmail(), user.getRole(), user.isVerified()
        ));
    }

    // ✅ FIXED Step3 (NO meta part now)
    @PostMapping(value = "/register/step3", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserResponse> registerStep3(
            @RequestParam("email") String email,
            @RequestParam("idProofType") String idProofType,
            @RequestParam("idNumber") String idNumber,
            @RequestParam(value = "barCouncilRegNo", required = false) String barCouncilRegNo,
            @RequestParam(value = "judicialServiceId", required = false) String judicialServiceId,
            @RequestParam(value = "officeId", required = false) String officeId,
            @RequestPart("file") MultipartFile file
    ) {

        RegisterStep3MetaRequest meta = new RegisterStep3MetaRequest();
        meta.setEmail(email);
        meta.setIdProofType(IdProofType.valueOf(idProofType.toUpperCase()));
        meta.setIdNumber(idNumber);
        meta.setBarCouncilRegNo(barCouncilRegNo);
        meta.setJudicialServiceId(judicialServiceId);
        meta.setOfficeId(officeId);

        User user = userService.registerStep3(meta, file);

        return ResponseEntity.ok(new UserResponse(
                user.getId(), user.getFullName(), user.getEmail(), user.getRole(), user.isVerified()
        ));
    }

    // ===== OTP FORGOT PASSWORD FLOW =====

    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgot(@Valid @RequestBody ForgotPasswordRequest req) {
        return ResponseEntity.ok(authService.forgotPassword(req));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<String> verifyOtp(@Valid @RequestBody VerifyOtpRequest req) {
        return ResponseEntity.ok(authService.verifyOtp(req));
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(@RequestHeader("Authorization") String authHeader) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.badRequest().body("Invalid Authorization header");
        }

        String token = authHeader.substring(7);
        return ResponseEntity.ok(authService.logout(token));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetWithOtp(@Valid @RequestBody ResetPasswordOtpRequest req) {
        return ResponseEntity.ok(authService.resetPasswordWithOtp(req));
    }
}
