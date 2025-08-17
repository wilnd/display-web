package com.linkwall.service;

import com.linkwall.entity.AdminUser;
import com.linkwall.repository.AdminUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@SpringBootTest
class AdminUserServiceTest {

    @Autowired
    private AdminUserService adminUserService;

    @MockBean
    private AdminUserRepository adminUserRepository;

    @MockBean
    private PasswordEncoder passwordEncoder;

    @Test
    void loadUserByUsername_UserExists() {
        // 准备测试数据
        AdminUser adminUser = new AdminUser("admin", "encoded-password");
        adminUser.setEnabled(true);
        
        when(adminUserRepository.findByUsername("admin"))
                .thenReturn(Optional.of(adminUser));

        // 执行测试
        var userDetails = adminUserService.loadUserByUsername("admin");

        // 验证结果
        assertThat(userDetails).isNotNull();
        assertThat(userDetails.getUsername()).isEqualTo("admin");
        assertThat(userDetails.getPassword()).isEqualTo("encoded-password");
        assertThat(userDetails.isEnabled()).isTrue();

        // 验证方法调用
        verify(adminUserRepository, times(1)).findByUsername("admin");
    }

    @Test
    void loadUserByUsername_UserNotFound() {
        // 配置 mock 行为
        when(adminUserRepository.findByUsername("nonexistent"))
                .thenReturn(Optional.empty());

        // 执行测试并验证异常
        try {
            adminUserService.loadUserByUsername("nonexistent");
        } catch (Exception e) {
            assertThat(e).isInstanceOf(org.springframework.security.core.userdetails.UsernameNotFoundException.class);
        }

        // 验证方法调用
        verify(adminUserRepository, times(1)).findByUsername("nonexistent");
    }
}