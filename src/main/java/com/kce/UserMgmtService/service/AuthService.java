package com.kce.UserMgmtService.service;

import com.kce.UserMgmtService.dto.*;

public interface AuthService {
    LoginResponse login(LoginRequest req);

    String forgotPassword(ForgotPasswordRequest req);
    String verifyOtp(VerifyOtpRequest req);
    String resetPasswordWithOtp(ResetPasswordOtpRequest req);
    String logout(String token);

}
