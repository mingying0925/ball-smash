package com.itheima.ball.service;

import com.itheima.ball.entity.Admin;
import com.itheima.ball.exception.BusinessException;
import com.itheima.ball.repository.AdminRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class AdminServiceTest {

    @Autowired
    private AdminService adminService;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Test
    public void testLoginSuccess() {
        Admin admin = new Admin();
        admin.setUsername("testadmin");
        admin.setPassword(passwordEncoder.encode("password123"));
        adminRepository.save(admin);

        assertDoesNotThrow(() -> adminService.login("testadmin", "password123"));
    }

    @Test
    public void testLoginWrongPassword() {
        Admin admin = new Admin();
        admin.setUsername("testadmin2");
        admin.setPassword(passwordEncoder.encode("password123"));
        adminRepository.save(admin);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> adminService.login("testadmin2", "wrongpassword"));
        assertEquals("密码错误，请重新输入", ex.getMessage());
    }

    @Test
    public void testLoginAdminNotFound() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> adminService.login("nonexistent", "password123"));
        assertEquals("管理员账号不存在", ex.getMessage());
    }

    @Test
    public void testLoginEmptyUsername() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> adminService.login("", "password123"));
        assertEquals("请输入用户名", ex.getMessage());
    }

    @Test
    public void testLoginEmptyPassword() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> adminService.login("admin", ""));
        assertEquals("请输入密码", ex.getMessage());
    }

    @Test
    public void testLoginNullUsername() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> adminService.login(null, "password123"));
        assertEquals("请输入用户名", ex.getMessage());
    }

    @Test
    public void testLoginNullPassword() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> adminService.login("admin", null));
        assertEquals("请输入密码", ex.getMessage());
    }

    @Test
    public void testExistsByUsername() {
        Admin admin = new Admin();
        admin.setUsername("existingAdmin");
        admin.setPassword("password");
        adminRepository.save(admin);

        assertTrue(adminService.existsByUsername("existingAdmin"));
        assertFalse(adminService.existsByUsername("nonExistingAdmin"));
    }
}
