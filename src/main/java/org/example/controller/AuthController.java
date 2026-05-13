package org.example.controller;

import org.example.dto.LoginDTO;
import org.example.dto.ApiResponse;
import org.example.entity.SystemUser;
import org.example.service.SystemUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private SystemUserService systemUserService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, Object>>> login(@RequestBody LoginDTO loginDTO) {
        log.info("用户登录尝试: {}", loginDTO.getUsername());
        
        SystemUser user = systemUserService.getByUsername(loginDTO.getUsername());
        
        if (user == null || !user.getEnabled()) {
            log.warn("登录失败 - 用户不存在或已禁用: {}", loginDTO.getUsername());
            return ResponseEntity.badRequest()
                .body(new ApiResponse<>(401, "用户名不存在或已禁用", null));
        }

        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            log.warn("登录失败 - 密码错误: {}", loginDTO.getUsername());
            return ResponseEntity.badRequest()
                .body(new ApiResponse<>(401, "密码错误", null));
        }

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("name", user.getName());
        userInfo.put("role", user.getRole());
        userInfo.put("schoolId", user.getSchoolId());

        log.info("登录成功: {}", loginDTO.getUsername());
        return ResponseEntity.ok(new ApiResponse<>(200, "登录成功", userInfo));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout() {
        log.info("用户退出登录");
        return ResponseEntity.ok(new ApiResponse<>(200, "退出成功", null));
    }
}