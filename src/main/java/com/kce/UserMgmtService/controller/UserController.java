package com.kce.UserMgmtService.controller;

import com.kce.UserMgmtService.dto.UserResponse;
import com.kce.UserMgmtService.model.User;
import com.kce.UserMgmtService.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
public ResponseEntity<UserResponse> me(Authentication auth) {
    if (auth == null || !auth.isAuthenticated()) {
        return ResponseEntity.status(401).build();
    }

    String email = (String) auth.getPrincipal();
    User user = userService.getByEmail(email);

    return ResponseEntity.ok(new UserResponse(
            user.getId(),
            user.getFullName(),
            user.getEmail(),
            user.getRole(),
            user.isVerified()
    ));
}

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getById(@PathVariable Long id) {
        User user = userService.getUserById(id);

        return ResponseEntity.ok(new UserResponse(
                user.getId(), user.getFullName(), user.getEmail(), user.getRole(), user.isVerified()
        ));
    }
}
