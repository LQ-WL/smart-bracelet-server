package org.example.controller;

import jakarta.validation.Valid;
import org.example.dto.ApiResponse;
import org.example.dto.SystemUserDTO;
import org.example.dto.LoginDTO;
import org.example.entity.SystemUser;
import org.example.service.SystemUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class SystemUserController {

    private static final Logger log = LoggerFactory.getLogger(SystemUserController.class);

    @Autowired
    private SystemUserService systemUserService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @PostMapping
    public ApiResponse<SystemUser> createUser(@Valid @RequestBody SystemUserDTO userDTO) {
        log.info("创建用户: {}, 角色: {}", userDTO.getUsername(), userDTO.getRole());
        SystemUser user = systemUserService.createUserFromDTO(userDTO);
        log.info("用户创建成功, ID: {}", user.getId());
        return ApiResponse.success("用户创建成功", user);
    }

    @PutMapping("/{id}")
    public ApiResponse<SystemUser> updateUser(@PathVariable Long id, @Valid @RequestBody SystemUserDTO userDTO) {
        log.info("更新用户, ID: {}", id);
        SystemUser user = systemUserService.updateUserFromDTO(id, userDTO);
        log.info("用户更新成功, ID: {}", id);
        return ApiResponse.success("用户更新成功", user);
    }

    @PutMapping("/{id}/password")
    public ApiResponse<Void> changePassword(@PathVariable Long id, @RequestBody Map<String, String> passwords) {
        String oldPassword = passwords.get("oldPassword");
        String newPassword = passwords.get("newPassword");
        log.info("修改用户密码, ID: {}", id);
        systemUserService.changePassword(id, oldPassword, newPassword);
        log.info("用户密码修改成功, ID: {}", id);
        return ApiResponse.success("密码修改成功", null);
    }

    @PutMapping("/{id}/toggle")
    public ApiResponse<Void> toggleUserStatus(@PathVariable Long id) {
        log.info("切换用户状态, ID: {}", id);
        systemUserService.toggleUserStatus(id);
        log.info("用户状态切换成功, ID: {}", id);
        return ApiResponse.success("状态切换成功", null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteUser(@PathVariable Long id) {
        log.info("删除用户, ID: {}", id);
        systemUserService.deleteUser(id);
        log.info("用户删除成功, ID: {}", id);
        return ApiResponse.success("用户删除成功", null);
    }

    @GetMapping("/{id}")
    public ApiResponse<SystemUser> getUserById(@PathVariable Long id) {
        log.debug("获取用户, ID: {}", id);
        return systemUserService.getUserById(id)
            .map(user -> ApiResponse.success(user))
            .orElse(ApiResponse.error(404, "用户不存在"));
    }

    @GetMapping
    public ApiResponse<List<SystemUser>> getAllUsers() {
        log.debug("获取所有用户列表");
        return ApiResponse.success(systemUserService.getAllUsers());
    }
}