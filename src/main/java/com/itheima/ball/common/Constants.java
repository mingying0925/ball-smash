package com.itheima.ball.common;

/**
 * 应用常量类.
 * 集中管理系统中使用的所有常量值.
 */
public final class Constants {
    
    // 私有构造函数，防止类被实例化
    private Constants() {
    }
    
    // ==================== HTTP状态码常量 ====================
    
    /** 成功. */
    public static final int HTTP_OK = 200;
    /** 已创建. */
    public static final int HTTP_CREATED = 201;
    /** 无内容. */
    public static final int HTTP_NO_CONTENT = 204;
    /** 请求错误. */
    public static final int HTTP_BAD_REQUEST = 400;
    /** 未授权. */
    public static final int HTTP_UNAUTHORIZED = 401;
    /** 禁止访问. */
    public static final int HTTP_FORBIDDEN = 403;
    /** 资源不存在. */
    public static final int HTTP_NOT_FOUND = 404;
    /** 请求冲突. */
    public static final int HTTP_CONFLICT = 409;
    /** 服务器内部错误. */
    public static final int HTTP_INTERNAL_SERVER_ERROR = 500;
    /** 服务不可用. */
    public static final int HTTP_SERVICE_UNAVAILABLE = 503;
    
    // ==================== 响应消息常量 ====================
    
    /** 操作成功. */
    public static final String SUCCESS_MESSAGE = "操作成功";
    /** 操作失败. */
    public static final String FAIL_MESSAGE = "操作失败";
    /** 请先登录. */
    public static final String UNAUTHORIZED_MESSAGE = "请先登录";
    /** 无权访问. */
    public static final String FORBIDDEN_MESSAGE = "无权访问此资源";
    /** 资源不存在. */
    public static final String NOT_FOUND_MESSAGE = "请求的资源不存在";
    /** 服务器错误. */
    public static final String SERVER_ERROR_MESSAGE = "服务器内部错误，请稍后重试";
    
    // ==================== 用户相关常量 ====================
    
    /** 普通用户等级. */
    public static final int USER_LEVEL_NORMAL = 0;
    /** 会员用户等级. */
    public static final int USER_LEVEL_MEMBER = 1;
    
    /** 用户状态：正常. */
    public static final int USER_STATUS_NORMAL = 0;
    /** 用户状态：禁用. */
    public static final int USER_STATUS_DISABLED = 1;
    
    /** 会员状态：非会员. */
    public static final int MEMBER_STATUS_NONE = 0;
    /** 会员状态：正常. */
    public static final int MEMBER_STATUS_ACTIVE = 1;
    /** 会员状态：已过期. */
    public static final int MEMBER_STATUS_EXPIRED = 2;
    
    /** 升级为会员所需的预约次数. */
    public static final int MEMBER_UPGRADE_COUNT = 10;
    
    // ==================== 预约相关常量 ====================
    
    /** 预约状态：正常. */
    public static final int BOOKING_STATUS_NORMAL = 0;
    /** 预约状态：已取消. */
    public static final int BOOKING_STATUS_CANCELLED = 1;
    /** 预约状态：已完成. */
    public static final int BOOKING_STATUS_COMPLETED = 2;
    
    /** 支付状态：未支付. */
    public static final int PAYMENT_STATUS_UNPAID = 0;
    /** 支付状态：已支付. */
    public static final int PAYMENT_STATUS_PAID = 1;
    
    /** 允许预约的最大天数. */
    public static final int MAX_BOOKING_DAYS = 7;
    /** 取消预约需提前的小时数. */
    public static final int CANCEL_HOURS_BEFORE = 2;
    /** 预约需提前的小时数. */
    public static final int BOOKING_HOURS_BEFORE = 1;
    
    /** 基础价格：每分钟的价格（分）. */
    public static final int BASE_PRICE_PER_MINUTE = 100;
    
    // ==================== 场地相关常量 ====================
    
    /** 场地状态：可用. */
    public static final int COURT_STATUS_AVAILABLE = 0;
    /** 场地状态：维护中. */
    public static final int COURT_STATUS_MAINTENANCE = 1;
    /** 场地状态：停用. */
    public static final int COURT_STATUS_DISABLED = 2;
    
    // ==================== 穿线订单相关常量 ====================
    
    /** 穿线订单状态：待处理. */
    public static final int STRINGING_STATUS_PENDING = 0;
    /** 穿线订单状态：进行中. */
    public static final int STRINGING_STATUS_PROCESSING = 1;
    /** 穿线订单状态：已完成. */
    public static final int STRINGING_STATUS_COMPLETED = 2;
    /** 穿线订单状态：已取消. */
    public static final int STRINGING_STATUS_CANCELLED = 3;
    
    // ==================== Session相关常量 ====================
    
    /** Session中用户ID的key. */
    public static final String SESSION_USER_ID = "userId";
    /** Session中用户名的key. */
    public static final String SESSION_USERNAME = "user";
    /** Session中管理员的key. */
    public static final String SESSION_ADMIN = "admin";
    
    /** Session超时时间（秒）：7天. */
    public static final int SESSION_TIMEOUT_SECONDS = 7 * 24 * 60 * 60;
    
    // ==================== 分页相关常量 ====================
    
    /** 默认页码. */
    public static final int DEFAULT_PAGE = 0;
    /** 默认每页大小. */
    public static final int DEFAULT_PAGE_SIZE = 10;
    /** 最大每页大小. */
    public static final int MAX_PAGE_SIZE = 100;
    
    // ==================== 缓存相关常量 ====================
    
    /** 场地缓存名称. */
    public static final String CACHE_COURTS = "courts";
    /** 用户缓存名称. */
    public static final String CACHE_USERS = "users";
    /** 缓存过期时间（分钟）. */
    public static final int CACHE_EXPIRE_MINUTES = 30;
}