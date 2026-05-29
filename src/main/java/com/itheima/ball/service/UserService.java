package com.itheima.ball.service;

import com.itheima.ball.entity.User;
import com.itheima.ball.exception.BusinessException;
import com.itheima.ball.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private static final String PASSWORD_PATTERN = "^(?=.*[a-zA-Z])(?=.*\\d).{6,20}$";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Transactional
    public User register(final User user) {
        if (user.getPassword() == null || !user.getPassword().matches(PASSWORD_PATTERN)) {
            throw new BusinessException("密码需6-20位且包含字母和数字");
        }
        if (user.getPhone() == null || !user.getPhone().matches("^1[3-9]\\d{9}$")) {
            throw new BusinessException("请输入正确的手机号");
        }
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new BusinessException("用户名已存在");
        }
        if (userRepository.existsByPhone(user.getPhone())) {
            throw new BusinessException("手机号已被注册");
        }
        if (user.getEmail() != null && !user.getEmail().isEmpty()
                && userRepository.existsByEmail(user.getEmail())) {
            throw new BusinessException("邮箱已被注册");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setMemberLevel(0);
        user.setMemberStatus(0);
        user.setMemberDiscount(100);
        user.setBookingCount(0);
        user.setStatus(0);

        return userRepository.save(user);
    }

    public User login(final String username, final String password) {
        if (username == null || username.isBlank()) {
            log.warn("用户登录失败：用户名为空");
            throw new BusinessException("请输入用户名或手机号");
        }
        if (password == null || password.isBlank()) {
            log.warn("用户登录失败：密码为空, username={}", username);
            throw new BusinessException("请输入密码");
        }

        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            userOpt = userRepository.findByPhone(username);
        }

        if (userOpt.isEmpty()) {
            log.warn("用户登录失败：用户不存在, username={}", username);
            throw new BusinessException("用户不存在");
        }

        User user = userOpt.get();

        if (user.getStatus() != 0) {
            log.warn("用户登录失败：账号已被禁用, username={}", username);
            throw new BusinessException("账号已被禁用");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            log.warn("用户登录失败：密码错误, username={}", username);
            throw new BusinessException("密码错误，请重新输入");
        }

        log.info("用户登录成功: username={}, userId={}", username, user.getId());
        return user;
    }

    @NonNull
    public User getUserById(@NonNull final Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("用户不存在"));
    }

    public User getUserByUsername(final String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("用户不存在"));
    }

    @Transactional
    public User updateUser(final Long id, final User updatedUser) {
        User user = getUserById(id);

        if (updatedUser.getEmail() != null) {
            Optional<User> existingUser = userRepository.findByEmail(updatedUser.getEmail());
            if (existingUser.isPresent() && !existingUser.get().getId().equals(id)) {
                throw new BusinessException("邮箱已被其他用户使用");
            }
            user.setEmail(updatedUser.getEmail());
        }
        if (updatedUser.getGender() != null) {
            user.setGender(updatedUser.getGender());
        }

        return userRepository.save(user);
    }

    @Transactional
    public void changePassword(final Long id, final String oldPassword, final String newPassword) {
        if (newPassword == null || !newPassword.matches(PASSWORD_PATTERN)) {
            throw new BusinessException("新密码需6-20位且包含字母和数字");
        }
        User user = getUserById(id);

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public boolean isUsernameAvailable(final String username) {
        return !userRepository.existsByUsername(username);
    }

    public boolean isPhoneAvailable(final String phone) {
        return !userRepository.existsByPhone(phone);
    }

    @NonNull
    public Page<User> getUserList(Integer status, LocalDateTime startDate, LocalDateTime endDate, @NonNull Pageable pageable) {
        if (status != null && startDate != null && endDate != null) {
            return userRepository.findAllByStatusAndCreatedAtBetween(status, startDate, endDate, pageable);
        } else if (startDate != null && endDate != null) {
            return userRepository.findAllByCreatedAtBetween(startDate, endDate, pageable);
        } else if (status != null) {
            return userRepository.findAllByStatus(status, pageable);
        } else {
            return userRepository.findAll(pageable);
        }
    }

    @Transactional
    @NonNull
    public User updateUserStatus(@NonNull Long id, Integer status) {
        User user = getUserById(id);
        user.setStatus(status);
        return userRepository.save(user);
    }

    @Transactional
    public void deleteUser(@NonNull Long id) {
        User user = getUserById(id);
        userRepository.delete(user);
    }

    @NonNull
    public Page<User> getUserListByMemberInfo(Integer memberLevel, Integer memberStatus, @NonNull Pageable pageable) {
        if (memberLevel != null && memberStatus != null) {
            return userRepository.findAllByMemberLevelAndMemberStatus(memberLevel, memberStatus, pageable);
        } else if (memberLevel != null) {
            return userRepository.findAllByMemberLevel(memberLevel, pageable);
        } else if (memberStatus != null) {
            return userRepository.findAllByMemberStatus(memberStatus, pageable);
        } else {
            return userRepository.findAll(pageable);
        }
    }
}