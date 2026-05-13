package org.example.service;

import org.example.dto.SystemUserDTO;
import org.example.entity.SystemUser;
import java.util.List;
import java.util.Optional;

public interface SystemUserService {
    List<SystemUser> getAllUsers();
    Optional<SystemUser> getUserById(Long id);
    SystemUser getByUsername(String username);
    SystemUser createUserFromDTO(SystemUserDTO dto);
    SystemUser updateUserFromDTO(Long id, SystemUserDTO dto);
    void deleteUser(Long id);
    void changePassword(Long id, String oldPassword, String newPassword);
    void toggleUserStatus(Long id);
}