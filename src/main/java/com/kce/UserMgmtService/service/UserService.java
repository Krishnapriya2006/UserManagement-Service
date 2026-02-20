package com.kce.UserMgmtService.service;

import com.kce.UserMgmtService.dto.RegisterStep1Request;
import com.kce.UserMgmtService.dto.RegisterStep2Request;
import com.kce.UserMgmtService.dto.RegisterStep3MetaRequest;
import com.kce.UserMgmtService.model.User;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {

    User registerStep1(RegisterStep1Request req);

    User registerStep2(RegisterStep2Request req);

    // ✅ Step3 needs meta + file (multipart)
    User registerStep3(RegisterStep3MetaRequest meta, MultipartFile file);

    User getByEmail(String email);

    User getUserById(Long id);
}
