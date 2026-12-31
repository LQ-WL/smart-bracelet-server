package org.example.service.impl;

import org.example.dto.SystemUserDTO;
import org.example.entity.SystemUser;
import org.example.repository.SystemUserRepository;
import org.example.service.SystemUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SystemUserServiceImpl implements SystemUserService {

    private static final Logger log = LoggerFactory.getLogger(SystemUserServiceImpl.class);

    @Autowired
    private SystemUserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public List<SystemUser> getAllUsers() {
        log.debug("获取所有用户");
        return userRepository.findAll();
    }

    @Override
    public Optional<SystemUser> getUserById(Long id) {
        log.debug("获取用户, ID: {}", id);
        return userRepository.findById(id);
    }

    @Override
    public SystemUser getByUsername(String username) {
        log.debug("获取用户, 用户名: {}", username);
        return userRepository.findByUsername(username).orElse(null);
    }

    @Override
    public SystemUser createUserFromDTO(SystemUserDTO dto) {
        log.debug("创建用户, 用户名: {}, 角色: {}", dto.getUsername(), dto.getRole());
        if (userRepository.findByUsername(dto.getUsername()).isPresent()) {
            throw new RuntimeException("用户名已存在");
        }
        if (dto.getPassword() == null || dto.getPassword().isBlank()) {
            throw new RuntimeException("密码不能为空");
        }
        SystemUser user = new SystemUser();
        user.setUsername(dto.getUsername());
        user.setName(dto.getName());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(dto.getRole());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setSchoolId(dto.getSchoolId());
        user.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : true);
        return userRepository.save(user);
    }

    @Override
    public SystemUser updateUserFromDTO(Long id, SystemUserDTO dto) {
        log.debug("更新用户, ID: {}", id);
        SystemUser user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        user.setName(dto.getName());
        user.setRole(dto.getRole());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        if (dto.getSchoolId() != null) {
            user.setSchoolId(dto.getSchoolId());
        }
        if (dto.getEnabled() != null) {
            user.setEnabled(dto.getEnabled());
        }
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        if ("admin".equals(user.getUsername())) {
            user.setRole("admin");
            user.setEnabled(true);
        }
        return userRepository.save(user);
    }

    @Override
    public void deleteUser(Long id) {
        log.debug("删除用户, ID: {}", id);
        SystemUser user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        if ("admin".equals(user.getUsername())) {
            throw new RuntimeException("不能删除超级管理员账号");
        }
        userRepository.delete(user);
    }

    @Override
    public void changePassword(Long id, String oldPassword, String newPassword) {
        log.debug("修改密码, ID: {}", id);
        if (newPassword == null || newPassword.isBlank()) {
            throw new RuntimeException("新密码不能为空");
        }
        SystemUser user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        if (oldPassword != null && !oldPassword.isBlank()
            && !passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Override
    public void toggleUserStatus(Long id) {
        log.debug("切换用户状态, ID: {}", id);
        SystemUser user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        if ("admin".equals(user.getUsername())) {
            throw new RuntimeException("不能禁用超级管理员账号");
        }
        user.setEnabled(!Boolean.TRUE.equals(user.getEnabled()));
        userRepository.save(user);
    }
}