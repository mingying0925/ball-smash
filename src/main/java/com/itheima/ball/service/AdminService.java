package com.itheima.ball.service;

import com.itheima.ball.entity.Admin;
import com.itheima.ball.exception.BusinessException;
import com.itheima.ball.repository.AdminRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminService {

    private static final String PASSWORD_PATTERN = "^(?=.*[a-zA-Z])(?=.*\\d).{6,20}$";

    private final AdminRepository adminRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public Admin login(String username, String password) {
        if (username == null || username.isBlank()) {
            log.warn("管理员登录失败：用户名为空");
            throw new BusinessException("请输入用户名");
        }
        if (password == null || password.isBlank()) {
            log.warn("管理员登录失败：密码为空, username={}", username);
            throw new BusinessException("请输入密码");
        }

        Optional<Admin> adminOpt = adminRepository.findByUsername(username);
        if (adminOpt.isEmpty()) {
            log.warn("管理员登录失败：用户不存在, username={}", username);
            throw new BusinessException("管理员账号不存在");
        }

        Admin admin = adminOpt.get();
        if (!passwordEncoder.matches(password, admin.getPassword())) {
            log.warn("管理员登录失败：密码错误, username={}", username);
            throw new BusinessException("密码错误，请重新输入");
        }

        log.info("管理员登录成功: {}", username);
        return admin;
    }

    public void saveAdmin(Admin admin) {
        admin.setPassword(passwordEncoder.encode(admin.getPassword()));
        adminRepository.save(admin);
    }

    public boolean existsByUsername(String username) {
        return adminRepository.findByUsername(username).isPresent();
    }

    /**
     * 管理员修改自己的密码.
     * @param username 管理员用户名
     * @param newPassword 新密码
     */
    @Transactional
    public void changePassword(String username, String newPassword) {
        if (newPassword == null || !newPassword.matches(PASSWORD_PATTERN)) {
            throw new BusinessException("新密码需6-20位且包含字母和数字");
        }
        Admin admin = adminRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("管理员不存在"));
        admin.setPassword(passwordEncoder.encode(newPassword));
        adminRepository.save(admin);
        log.info("管理员 {} 已修改密码", username);
    }
}
