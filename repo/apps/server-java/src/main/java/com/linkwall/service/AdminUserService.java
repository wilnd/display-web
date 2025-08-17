package com.linkwall.service;

import com.linkwall.entity.AdminUser;
import com.linkwall.repository.AdminUserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AdminUserService implements UserDetailsService {

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUserService(AdminUserRepository adminUserRepository, PasswordEncoder passwordEncoder) {
        this.adminUserRepository = adminUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<AdminUser> adminUserOptional = adminUserRepository.findByUsername(username);
        if (adminUserOptional.isEmpty()) {
            throw new UsernameNotFoundException("User not found: " + username);
        }
        
        AdminUser adminUser = adminUserOptional.get();
        return User.builder()
                .username(adminUser.getUsername())
                .password(adminUser.getPasswordHash())
                .authorities(new ArrayList<>()) // 简化实现，不使用具体权限
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(!adminUser.getEnabled())
                .build();
    }

    public void createDefaultAdminUser() {
        // 检查是否已存在用户
        if (adminUserRepository.count() > 0) {
            return;
        }

        // 从环境变量获取默认管理员信息
        String defaultUsername = System.getenv("ADMIN_USER");
        String defaultPassword = System.getenv("ADMIN_PASS");

        if (defaultUsername == null || defaultPassword == null) {
            return;
        }

        // 创建默认管理员用户
        AdminUser adminUser = new AdminUser();
        adminUser.setUsername(defaultUsername);
        adminUser.setPasswordHash(passwordEncoder.encode(defaultPassword));
        adminUser.setEnabled(true);
        adminUser.setCreatedAt(LocalDateTime.now());
        adminUser.setUpdatedAt();

        adminUserRepository.save(adminUser);
    }
}