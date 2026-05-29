package com.itheima.ball.service;

import com.itheima.ball.entity.Admin;
import com.itheima.ball.exception.BusinessException;
import com.itheima.ball.repository.AdminRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
public class AdminService {
    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    public void login(String username, String password) {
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
    }

    public void saveAdmin(Admin admin) {
        admin.setPassword(passwordEncoder.encode(admin.getPassword()));
        adminRepository.save(admin);
    }

    public boolean existsByUsername(String username) {
        return adminRepository.findByUsername(username).isPresent();
    }
}
