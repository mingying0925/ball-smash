# Bug修复记录

**项目名称:** 羽林·Smash 球类场地预约管理系统
**文档版本:** v1.0
**更新日期:** 2026-04-23

---

## 一、修复状态总览

| Bug ID | 严重程度 | 状态 | 修复版本 | 修复日期 |
|--------|---------|------|----------|---------|
| Bug #1 | 🔴 P0 | ⏳ 待修复 | - | - |
| Bug #2 | 🔴 P0 | ⏳ 待修复 | - | - |
| Bug #3 | 🟠 P1 | ⏳ 待修复 | - | - |
| Bug #4 | 🟠 P1 | ⏳ 待修复 | - | - |
| Bug #5 | 🟠 P1 | ⏳ 待修复 | - | - |
| Bug #6 | 🟡 P2 | ⏳ 待修复 | - | - |
| Bug #7 | 🟡 P2 | ⏳ 待修复 | - | - |
| Bug #8 | 🔵 P3 | ⏳ 待修复 | - | - |
| Bug #9 | 🔵 P3 | ⏳ 待修复 | - | - |

---

## 二、详细修复方案

### Bug #1: 预约时间格式解析缺陷

**当前代码位置:** [BookingService.java#L128-161](file:///d:/development/ball/src/main/java/com/itheima/ball/service/BookingService.java#L128-L161)

**问题代码:**
```java
private int calculateDurationMinutes(final String timeSlot) {
    String[] parts = timeSlot.split("-");
    if (parts.length != 2) {
        throw new BusinessException("时间段格式不正确");
    }
    
    String startTimeStr = parts[0].trim();
    String endTimeStr = parts[1].trim();
    
    String[] startParts = startTimeStr.split(":");
    String[] endParts = endTimeStr.split(":");
    
    if (startParts.length != 2 || endParts.length != 2) {
        throw new BusinessException("时间段格式不正确");
    }
    
    try {
        int startHour = Integer.parseInt(startParts[0]);
        int startMinute = Integer.parseInt(startParts[1]);
        int endHour = Integer.parseInt(endParts[0]);
        int endMinute = Integer.parseInt(endParts[1]);
        
        int startTotalMinutes = startHour * 60 + startMinute;
        int endTotalMinutes = endHour * 60 + endMinute;
        
        int duration = endTotalMinutes - startTotalMinutes;
        if (duration <= 0) {
            throw new BusinessException("时间段无效");
        }
        return duration;
    } catch (NumberFormatException e) {
        throw new BusinessException("时间段格式不正确");
    }
}
```

**修复方案:**
```java
private int calculateDurationMinutes(final String timeSlot) {
    String[] parts = timeSlot.split("-");
    if (parts.length != 2) {
        throw new BusinessException("时间段格式不正确");
    }
    
    String startTimeStr = parts[0].trim();
    String endTimeStr = parts[1].trim();
    
    String[] startParts = startTimeStr.split(":");
    String[] endParts = endTimeStr.split(":");
    
    if (startParts.length != 2 || endParts.length != 2) {
        throw new BusinessException("时间段格式不正确");
    }
    
    try {
        // 移除前导零并解析
        int startHour = Integer.parseInt(startParts[0].replaceFirst("^0+(?!$)", ""));
        int startMinute = Integer.parseInt(startParts[1].replaceFirst("^0+(?!$)", ""));
        int endHour = Integer.parseInt(endParts[0].replaceFirst("^0+(?!$)", ""));
        int endMinute = Integer.parseInt(endParts[1].replaceFirst("^0+(?!$)", ""));
        
        // 范围验证
        if (startHour < 0 || startHour > 23 || endHour < 0 || endHour > 23) {
            throw new BusinessException("小时值超出有效范围 (0-23)");
        }
        if (startMinute < 0 || startMinute > 59 || endMinute < 0 || endMinute > 59) {
            throw new BusinessException("分钟值超出有效范围 (0-59)");
        }
        
        int startTotalMinutes = startHour * 60 + startMinute;
        int endTotalMinutes = endHour * 60 + endMinute;
        
        int duration = endTotalMinutes - startTotalMinutes;
        if (duration <= 0) {
            throw new BusinessException("结束时间必须晚于开始时间");
        }
        return duration;
    } catch (NumberFormatException e) {
        throw new BusinessException("时间段格式不正确");
    }
}
```

**修复要点:**
1. 使用正则表达式移除前导零
2. 添加小时和分钟范围验证
3. 改进错误提示信息

---

### Bug #2: 并发预约冲突检测存在竞态条件

**当前代码位置:** [BookingService.java#L57-79](file:///d:/development/ball/src/main/java/com/itheima/ball/service/BookingService.java#L57-L79)

**修复方案:**
将 `@Transactional(isolation = Isolation.SERIALIZABLE)` 改为使用乐观锁 + 有限重试机制：

```java
@Transactional
public Booking addBooking(final Booking booking) {
    log.info("创建预约: 场地ID={}, 日期={}, 时段={}", 
            booking.getCourtId(), booking.getDate(), booking.getTimeSlot());
    
    // 检查预约是否冲突（乐观锁检查）
    int maxRetries = 3;
    int retryCount = 0;
    
    while (retryCount < maxRetries) {
        try {
            if (isBookingConflicted(booking.getCourtId(), booking.getDate(), booking.getTimeSlot())) {
                log.warn("预约冲突: 场地ID={}, 日期={}, 时段={}", 
                        booking.getCourtId(), booking.getDate(), booking.getTimeSlot());
                throw new BusinessException(Constants.HTTP_CONFLICT, "该时间段已被预约");
            }
            
            // 计算价格
            calculateBookingPrice(booking);
            
            booking.setStatus(Constants.BOOKING_STATUS_NORMAL);
            booking.setPaymentStatus(Constants.PAYMENT_STATUS_UNPAID);
            
            Booking savedBooking = bookingRepository.save(booking);
            log.info("预约创建成功: ID={}", savedBooking.getId());
            
            return savedBooking;
        } catch (org.springframework.dao.OptimisticLockingFailureException e) {
            retryCount++;
            log.warn("预约创建冲突，重试第{}次", retryCount);
            if (retryCount >= maxRetries) {
                throw new BusinessException(Constants.HTTP_CONFLICT, "预约失败，请稍后重试");
            }
        }
    }
    
    throw new BusinessException(Constants.HTTP_CONFLICT, "预约失败，请稍后重试");
}
```

**同时需要修改实体类添加版本号:**
```java
@Entity
public class Booking {
    // ... 其他字段
    
    @Version
    private Long version;
}
```

---

### Bug #3: 前端请求错误处理不完整

**当前代码位置:** [request.js#L93-94](file:///d:/development/ball/user-frontend/src/utils/request.js#L93-L94)

**修复方案:**
```javascript
function handleBusinessError(res) {
  // 防御性检查
  if (!res || typeof res !== 'object') {
    console.error('无效的响应格式:', res)
    ElMessage.error('请求处理失败，请稍后重试')
    return
  }
  
  const { code, message } = res
  
  switch (code) {
    case 401:
      ElMessageBox.confirm(
        '登录状态已过期，请重新登录',
        '提示',
        {
          confirmButtonText: '重新登录',
          cancelButtonText: '取消',
          type: 'warning'
        }
      ).then(() => {
        localStorage.removeItem('user')
        router.push('/login')
      }).catch(() => {})
      break
      
    case 403:
      ElMessage.error('无权访问此资源')
      break
      
    case 404:
      ElMessage.error(message || '请求的资源不存在')
      break
      
    case 409:
      ElMessage.warning(message || '请求冲突，请稍后重试')
      break
      
    case 500:
      ElMessage.error('服务器错误，请稍后重试')
      break
      
    default:
      ElMessage.error(message || '请求失败')
  }
}
```

---

### Bug #4: 会员状态过期检测逻辑缺陷

**当前代码位置:** [UserService.java#L398-410](file:///d:/development/ball/src/main/java/com/itheima/ball/service/UserService.java#L398-L410)

**修复方案:**
```java
@Transactional
public User checkAndUpdateMemberStatus(User user) {
    if (user.getMemberLevel() == 1 && user.getMemberStatus() == 1) {
        LocalDateTime now = LocalDateTime.now();
        if (user.getMemberEndTime() != null && user.getMemberEndTime().isBefore(now)) {
            user.setMemberStatus(Constants.MEMBER_STATUS_EXPIRED);
            user.setMemberLevel(Constants.USER_LEVEL_NORMAL);  // 同时降级为普通用户
            user.setMemberDiscount(100);  // 恢复默认折扣
            User savedUser = userRepository.save(user);
            log.info("用户{}会员已过期，自动降级", user.getId());
            return savedUser;
        }
    }
    return user;
}
```

**同时需要确保价格计算逻辑一致:**
```java
private void calculateBookingPrice(final Booking booking) {
    // ... 前置代码 ...
    
    int discountRate = 100;
    if (booking.getUserId() != null) {
        try {
            User user = userService.getUserById(booking.getUserId());
            user = userService.checkAndUpdateMemberStatus(user);  // 确保先检查并更新状态
            
            // 使用更新后的状态进行判断
            if (user.getMemberLevel() == Constants.USER_LEVEL_MEMBER 
                    && user.getMemberStatus() == Constants.MEMBER_STATUS_ACTIVE) {
                discountRate = user.getMemberDiscount();
                log.debug("用户{}享受会员折扣: {}", user.getId(), discountRate);
            }
        } catch (BusinessException e) {
            log.warn("查询用户信息失败，使用默认价格: {}", e.getMessage());
        }
    }
    // ... 后续代码 ...
}
```

---

### Bug #5: 穿线订单号生成在高并发下可能重复

**当前代码位置:** [StringingOrderService.java#L32-41](file:///d:/development/ball/src/main/java/com/itheima/ball/service/StringingOrderService.java#L32-L41)

**修复方案:**
```java
public String generateOrderNo() {
    // 使用 UUID 确保唯一性
    String uuid = UUID.randomUUID().toString().replace("-", "");
    String uniquePart = uuid.substring(0, 16).toUpperCase();
    return "XS" + uniquePart;
}
```

**或者使用时间戳 + 随机数 + 机器标识:**
```java
public String generateOrderNo() {
    String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    int random = ThreadLocalRandom.current().nextInt(100000);
    String machineId = ManagementFactory.getRuntimeMXBean().getName().hashCode() + "";
    return String.format("XS%s%s%05d", timestamp, machineId, random);
}
```

---

### Bug #6: 战局大厅 WebSocket 断线重连逻辑缺陷

**当前代码位置:** [MatchmakingLobby.vue#L278-321](file:///d:/development/ball/user-frontend/src/views/MatchmakingLobby.vue#L278-L321)

**修复方案:**
```javascript
const MAX_RECONNECT_ATTEMPTS = 5
let reconnectAttempts = 0

function connectWebSocket() {
  const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
  const host = window.location.host
  const wsUrl = `${protocol}//${host}/ws/matchmaking`

  ws = new WebSocket(wsUrl)

  ws.onopen = () => {
    console.log('[WebSocket] 战局大厅连接已建立')
    reconnectAttempts = 0  // 连接成功重置计数
  }

  ws.onmessage = (event) => {
    try {
      const data = JSON.parse(event.data)
      if (data.type === 'squad_update') {
        const target = squads.value.find(s => s.id === data.squadId)
        if (target) {
          target.joinedSlots = data.joinedSlots
          target.totalSlots = data.totalSlots
          target.status = data.status
          nextTick(() => {
            triggerSlotGlowAnimation(data.squadId)
          })
        }
      }
    } catch (e) {
      console.error('[WebSocket] 消息解析失败:', e)
    }
  }

  ws.onclose = () => {
    console.log('[WebSocket] 连接断开')
    
    // 组件已卸载，不重连
    if (!ws) return
    
    if (reconnectAttempts < MAX_RECONNECT_ATTEMPTS) {
      reconnectAttempts++
      // 指数退避策略
      const delay = Math.min(3000 * Math.pow(2, reconnectAttempts - 1), 30000)
      console.log(`[WebSocket] ${delay/1000}秒后尝试第${reconnectAttempts}次重连...`)
      
      setTimeout(() => {
        // 检查组件是否仍挂载且连接仍处于断开状态
        if (ws && ws.readyState === WebSocket.CLOSED) {
          connectWebSocket()
        }
      }, delay)
    } else {
      ElMessage.error('连接已断开，请刷新页面重试')
    }
  }

  ws.onerror = (err) => {
    console.error('[WebSocket] 连接错误:', err)
  }
}

onBeforeUnmount(() => {
  reconnectAttempts = MAX_RECONNECT_ATTEMPTS  // 阻止重连
  if (ws) {
    ws.onclose = null  // 移除回调防止重连
    ws.close()
    ws = null
  }
})
```

---

### Bug #7: 预约表单手机号验证

**位置:** 后端 UserService.register()

**修复方案 - 在 UserService.register() 开头添加手机号格式验证:**
```java
@Transactional
public User register(final User user) {
    // 手机号格式验证
    if (user.getPhone() == null || !user.getPhone().matches("^1[3-9]\\d{9}$")) {
        throw new BusinessException("请输入正确的手机号");
    }
    
    // ... 后续验证代码保持不变 ...
}
```

---

### Bug #8: 管理员默认密码强度不足

**位置:** [DataInitializer.java#L47-48](file:///d:/development/ball/src/main/java/com/itheima/ball/config/DataInitializer.java#L47-L48)

**修复方案 - 添加首次登录强制修改密码机制:**

在 AdminService 中添加方法：
```java
public boolean isDefaultPassword(Long adminId) {
    Admin admin = adminRepository.findById(adminId)
        .orElseThrow(() -> new BusinessException("管理员不存在"));
    return passwordEncoder.matches("123456", admin.getPassword());
}

public void forceChangeDefaultPassword(Long adminId, String newPassword) {
    if (newPassword == null || !newPassword.matches(PASSWORD_PATTERN)) {
        throw new BusinessException("密码需6-20位且包含字母和数字");
    }
    Admin admin = adminRepository.findById(adminId)
        .orElseThrow(() -> new BusinessException("管理员不存在"));
    admin.setPassword(passwordEncoder.encode(newPassword));
    adminRepository.save(admin);
}
```

---

### Bug #9: 错误日志可能泄露敏感信息

**位置:** [GlobalExceptionHandler.java#L258](file:///d:/development/ball/src/main/java/com/itheima/ball/exception/GlobalExceptionHandler.java#L258)

**修复方案:**
```java
@ExceptionHandler(RuntimeException.class)
public ResponseEntity<ApiResponse<Object>> handleRuntimeException(
        final RuntimeException ex,
        final HttpServletRequest request) {
    
    log.error("运行时异常 [{}]: {}", request.getRequestURI(), ex.getMessage(), ex);
    
    String message;
    Map<String, Object> data = null;
    
    if (isDevelopment()) {
        message = ex.getMessage();
        Map<String, Object> debugInfo = new HashMap<>();
        debugInfo.put("errorType", ex.getClass().getSimpleName());
        debugInfo.put("errorMessage", ex.getMessage());
        data = debugInfo;
    } else {
        message = Constants.SERVER_ERROR_MESSAGE;
        // 生产环境不泄露具体错误信息
        log.warn("生产环境异常: {} - [{}]", ex.getClass().getSimpleName(), request.getRequestURI());
    }
    
    ApiResponse<Object> response = ApiResponse.serverError(message)
            .withPath(request.getRequestURI());
    response.setData(data);
    
    return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
}
```

---

## 三、修复验证测试用例

每个bug修复后，必须执行以下验证：

### Bug #1 验证
```
输入: "09:00-10:00"
预期: 解析成功，返回 60 分钟

输入: "9:00-10:00"
预期: 解析成功，返回 60 分钟

输入: "10:00-09:00"
预期: 抛出异常 "结束时间必须晚于开始时间"
```

### Bug #2 验证
```
工具: JMeter
场景: 100并发用户同时预约同一场地同一时段
预期: 仅1个成功，其余返回409冲突
```

### Bug #3 验证
```
场景: 后端返回 HTML 错误页面
预期: 前端显示友好错误，不崩溃
```

### Bug #4 验证
```
步骤:
1. 创建会员，到期时间设为当前时间 - 1天
2. 调用 checkAndUpdateMemberStatus
预期:
- memberStatus = 2 (已过期)
- memberLevel = 0 (普通用户)
- memberDiscount = 100
```

### Bug #5 验证
```
工具: 循环执行10000次 generateOrderNo
预期: 无重复订单号
```

### Bug #6 验证
```
步骤:
1. 打开战局大厅
2. 手动断开 WebSocket
3. 等待自动重连
预期: 最多重连5次，间隔递增
```

---

## 四、修复里程碑

| 里程碑 | 目标日期 | 包含Bug |
|--------|---------|--------|
| M1 - 紧急修复 | 1天内 | Bug #1, Bug #3 |
| M2 - 高优先级 | 3天内 | Bug #4, Bug #5 |
| M3 - 功能完善 | 1周内 | Bug #2, Bug #6, Bug #7 |
| M4 - 安全加固 | 2周内 | Bug #8, Bug #9 |

---

**文档更新:** 2026-04-23
**负责人:** AI代码审查助手
