package com.itheima.ball.service;

import com.itheima.ball.entity.User;
import com.itheima.ball.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private MemberService memberService;

    private User createValidUser(String username, String phone) {
        User user = new User();
        user.setUsername(username);
        user.setPassword("password123");
        user.setPhone(phone);
        user.setEmail(username + "@example.com");
        return user;
    }

    @Test
    void testRegisterSuccess() {
        User user = createValidUser("newuser", "13800138001");
        User saved = userService.register(user);

        assertNotNull(saved.getId());
        assertEquals(0, saved.getMemberLevel());
        assertEquals(0, saved.getMemberStatus());
        assertEquals(100, saved.getMemberDiscount());
        assertEquals(0, saved.getBookingCount());
        assertEquals(0, saved.getStatus());
    }

    @Test
    void testRegisterInvalidPassword() {
        User user = createValidUser("badpass", "13800138002");
        user.setPassword("123");

        assertThrows(RuntimeException.class, () -> userService.register(user));
    }

    @Test
    void testRegisterPasswordWithoutLetter() {
        User user = createValidUser("noletter", "13800138003");
        user.setPassword("12345678");

        assertThrows(RuntimeException.class, () -> userService.register(user));
    }

    @Test
    void testRegisterInvalidPhone() {
        User user = createValidUser("badphone", "123456");

        assertThrows(RuntimeException.class, () -> userService.register(user));
    }

    @Test
    void testRegisterDuplicateUsername() {
        userService.register(createValidUser("dupuser", "13800138004"));
        User dup = createValidUser("dupuser", "13900139000");

        assertThrows(RuntimeException.class, () -> userService.register(dup));
    }

    @Test
    void testRegisterDuplicatePhone() {
        userService.register(createValidUser("phone1", "13800138005"));
        User dup = createValidUser("phone2", "13800138005");

        assertThrows(RuntimeException.class, () -> userService.register(dup));
    }

    @Test
    void testRegisterDuplicateEmail() {
        userService.register(createValidUser("email1", "13800138006"));
        User dup = createValidUser("email2", "13800138007");
        dup.setEmail("email1@example.com");

        assertThrows(RuntimeException.class, () -> userService.register(dup));
    }

    @Test
    void testLoginByUsername() {
        User user = createValidUser("loginuser", "13800138008");
        userService.register(user);

        User loggedIn = userService.login("loginuser", "password123");
        assertNotNull(loggedIn);
        assertEquals("loginuser", loggedIn.getUsername());
    }

    @Test
    void testLoginByPhone() {
        User user = createValidUser("phoneuser", "13800138009");
        userService.register(user);

        User loggedIn = userService.login("13800138009", "password123");
        assertNotNull(loggedIn);
        assertEquals("phoneuser", loggedIn.getUsername());
    }

    @Test
    void testLoginWrongPassword() {
        User user = createValidUser("wrongpass", "13800138010");
        userService.register(user);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.login("wrongpass", "wrongpassword"));
        assertEquals("密码错误，请重新输入", ex.getMessage());
    }

    @Test
    void testLoginUserNotFound() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.login("nonexistent", "password123"));
        assertEquals("用户不存在", ex.getMessage());
    }

    @Test
    void testLoginDisabledUser() {
        User user = createValidUser("disabled", "13800138011");
        User saved = userService.register(user);
        userService.updateUserStatus(saved.getId(), 1);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.login("disabled", "password123"));
        assertEquals("账号已被禁用", ex.getMessage());
    }

    @Test
    void testLoginEmptyUsername() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.login("", "password123"));
        assertEquals("请输入用户名或手机号", ex.getMessage());
    }

    @Test
    void testLoginEmptyPassword() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.login("someuser", ""));
        assertEquals("请输入密码", ex.getMessage());
    }

    @Test
    void testLoginNullUsername() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.login(null, "password123"));
        assertEquals("请输入用户名或手机号", ex.getMessage());
    }

    @Test
    void testLoginNullPassword() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.login("someuser", null));
        assertEquals("请输入密码", ex.getMessage());
    }

    @Test
    void testGetUserById() {
        User user = createValidUser("getbyid", "13800138012");
        User saved = userService.register(user);

        User found = userService.getUserById(saved.getId());
        assertNotNull(found);
        assertEquals("getbyid", found.getUsername());
    }

    @Test
    void testGetUserByIdNotFound() {
        assertThrows(RuntimeException.class, () -> userService.getUserById(-1L));
    }

    @Test
    void testGetUserByUsername() {
        User user = createValidUser("byname", "13800138013");
        userService.register(user);

        User found = userService.getUserByUsername("byname");
        assertNotNull(found);
        assertEquals("byname", found.getUsername());
    }

    @Test
    void testGetUserByUsernameNotFound() {
        assertThrows(RuntimeException.class, () -> userService.getUserByUsername("nonexistent123"));
    }

    @Test
    void testUpdateUser() {
        User user = createValidUser("updateu", "13800138014");
        User saved = userService.register(user);

        User updateData = new User();
        updateData.setEmail("newemail@example.com");
        updateData.setGender(1);

        User updated = userService.updateUser(saved.getId(), updateData);
        assertEquals("newemail@example.com", updated.getEmail());
        assertEquals(Integer.valueOf(1), updated.getGender());
    }

    @Test
    void testUpdateUserDuplicateEmail() {
        userService.register(createValidUser("emailA", "13800138015"));
        User userB = createValidUser("emailB", "13800138016");
        User savedB = userService.register(userB);

        User updateData = new User();
        updateData.setEmail("emailA@example.com");

        assertThrows(RuntimeException.class, () -> userService.updateUser(savedB.getId(), updateData));
    }

    @Test
    void testChangePassword() {
        User user = createValidUser("changepass", "13800138017");
        User saved = userService.register(user);

        userService.changePassword(saved.getId(), "password123", "newpass456");

        assertDoesNotThrow(() -> userService.login("changepass", "newpass456"));
        assertThrows(RuntimeException.class, () -> userService.login("changepass", "password123"));
    }

    @Test
    void testChangePasswordWrongOldPassword() {
        User user = createValidUser("oldpass", "13800138018");
        User saved = userService.register(user);

        assertThrows(RuntimeException.class, () ->
                userService.changePassword(saved.getId(), "wrongpass", "newpass456"));
    }

    @Test
    void testChangePasswordInvalidNewPassword() {
        User user = createValidUser("invalidnew", "13800138019");
        User saved = userService.register(user);

        assertThrows(RuntimeException.class, () ->
                userService.changePassword(saved.getId(), "password123", "abc"));
    }

    @Test
    void testIncrementBookingCount() {
        User user = createValidUser("bookcount", "13800138020");
        User saved = userService.register(user);
        assertEquals(0, saved.getBookingCount());

        for (int i = 1; i < 5; i++) {
            memberService.incrementBookingCount(saved.getId());
            User updated = userService.getUserById(saved.getId());
            assertEquals(i, updated.getBookingCount());
        }
    }

    @Test
    void testIncrementBookingCountUpgradeToMember() {
        User user = createValidBooker("upgrade", "13800138021");
        User saved = userService.register(user);
        assertEquals(0, saved.getMemberLevel());

        for (int i = 1; i <= 10; i++) {
            memberService.incrementBookingCount(saved.getId());
        }

        User upgraded = userService.getUserById(saved.getId());
        assertEquals(10, upgraded.getBookingCount());
        assertEquals(1, upgraded.getMemberLevel());
    }

    private User createValidBooker(String username, String phone) {
        User user = new User();
        user.setUsername(username);
        user.setPassword("password123");
        user.setPhone(phone);
        return user;
    }

    @Test
    void testIsUsernameAvailable() {
        assertTrue(userService.isUsernameAvailable("uniqueuser123"));

        userService.register(createValidUser("takenuser", "13800138022"));
        assertFalse(userService.isUsernameAvailable("takenuser"));
    }

    @Test
    void testIsPhoneAvailable() {
        assertTrue(userService.isPhoneAvailable("13999999999"));

        userService.register(createValidUser("phonetaken", "13800138023"));
        assertFalse(userService.isPhoneAvailable("13800138023"));
    }

    @Test
    void testGetUserList() {
        userService.register(createValidUser("listuser1", "13800138024"));
        userService.register(createValidUser("listuser2", "13800138025"));

        Pageable pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<User> allUsers = userService.getUserList(null, null, null, pageable);
        assertTrue(allUsers.getTotalElements() >= 2);

        Page<User> activeUsers = userService.getUserList(0, null, null, pageable);
        assertTrue(activeUsers.getTotalElements() >= 2);

        LocalDateTime startDate = LocalDateTime.now().minusDays(1);
        LocalDateTime endDate = LocalDateTime.now().plusDays(1);
        Page<User> timeRangeUsers = userService.getUserList(null, startDate, endDate, pageable);
        assertTrue(timeRangeUsers.getTotalElements() >= 2);
    }

    @Test
    void testUpdateUserStatus() {
        User user = createValidUser("statusu", "13800138026");
        User savedUser = userService.register(user);

        User disabledUser = userService.updateUserStatus(savedUser.getId(), 1);
        assertEquals(1, disabledUser.getStatus());

        User enabledUser = userService.updateUserStatus(savedUser.getId(), 0);
        assertEquals(0, enabledUser.getStatus());
    }

    @Test
    void testDeleteUser() {
        User user = createValidUser("deleteu", "13800138027");
        User savedUser = userService.register(user);

        userService.deleteUser(savedUser.getId());

        assertThrows(Exception.class, () -> userService.getUserById(savedUser.getId()));
    }

    @Test
    void testUpgradeToMember() {
        User user = createValidUser("memberu", "13800138028");
        User saved = userService.register(user);
        assertEquals(0, saved.getMemberLevel());

        User member = memberService.upgradeToMember(
                saved.getId(), 1L, "admin", 30, 80, "测试升级");

        assertEquals(1, member.getMemberLevel());
        assertEquals(1, member.getMemberStatus());
        assertEquals(80, member.getMemberDiscount());
        assertNotNull(member.getMemberStartTime());
        assertNotNull(member.getMemberEndTime());
    }

    @Test
    void testUpdateMemberStatus() {
        User user = createValidUser("memstatus", "13800138029");
        User saved = userService.register(user);

        User expired = memberService.updateMemberStatus(
                saved.getId(), 2, 1L, "admin", "过期处理");

        assertEquals(2, expired.getMemberStatus());
    }

    @Test
    void testUpdateMemberDiscount() {
        User user = createValidUser("memdiscount", "13800138030");
        User saved = userService.register(user);

        User discounted = memberService.updateMemberDiscount(
                saved.getId(), 70, 1L, "admin", "调整折扣");

        assertEquals(70, discounted.getMemberDiscount());
    }

    @Test
    void testCheckAndUpdateMemberStatusActive() {
        User user = createValidUser("activemem", "13800138031");
        User saved = userService.register(user);
        memberService.upgradeToMember(saved.getId(), 1L, "admin", 30, 90, "激活会员");

        User checked = memberService.checkAndUpdateMemberStatus(
                userService.getUserById(saved.getId()));
        assertEquals(1, checked.getMemberStatus());
    }

    @Test
    void testGetUserListByMemberInfo() {
        userService.register(createValidUser("normal1", "13800138032"));
        User memUser = createValidBooker("memuser1", "13800138033");
        User savedMem = userService.register(memUser);
        memberService.upgradeToMember(savedMem.getId(), 1L, "admin", 30, 90, "会员");

        Pageable pageable = PageRequest.of(0, 10);

        Page<User> normalOnly = userService.getUserListByMemberInfo(0, null, pageable);
        assertNotNull(normalOnly);

        Page<User> memberOnly = userService.getUserListByMemberInfo(1, 1, pageable);
        assertNotNull(memberOnly);
        for (User u : memberOnly.getContent()) {
            assertEquals(1, u.getMemberLevel());
            assertEquals(1, u.getMemberStatus());
        }
    }
}