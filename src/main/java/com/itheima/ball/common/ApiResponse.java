package com.itheima.ball.common;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * API统一响应包装类.
 * 提供统一的API响应格式，包含成功标志、状态码、消息和数据.
 * @param <T> 响应数据类型
 */
public final class ApiResponse<T> implements Serializable {
    
    @Serial
    private static final long serialVersionUID = 1L;
    
    /** 操作是否成功. */
    private boolean success;
    
    /** HTTP状态码. */
    private Integer code;
    
    /** 响应消息. */
    private String message;
    
    /** 响应数据. */
    private T data;
    
    /** 响应时间戳. */
    private LocalDateTime timestamp;
    
    /** 请求路径（可选）. */
    private String path;

    // 私有构造方法，通过静态工厂方法创建实例
    private ApiResponse() {
        this.timestamp = LocalDateTime.now();
    }

    // ==================== 成功响应方法 ====================

    /**
     * 成功响应（无数据）.
     * @param <T> 数据类型
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> success() {
        return success(null, Constants.SUCCESS_MESSAGE);
    }

    /**
     * 成功响应.
     * @param data 响应数据
     * @param <T> 数据类型
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> success(final T data) {
        return success(data, Constants.SUCCESS_MESSAGE);
    }

    /**
     * 成功响应（自定义消息）.
     * @param data 响应数据
     * @param message 自定义消息
     * @param <T> 数据类型
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> success(final T data, final String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(true);
        response.setCode(Constants.HTTP_OK);
        response.setMessage(message);
        response.setData(data);
        return response;
    }

    /**
     * 创建成功响应（201 Created）.
     * @param data 响应数据
     * @param message 自定义消息
     * @param <T> 数据类型
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> created(final T data, final String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(true);
        response.setCode(Constants.HTTP_CREATED);
        response.setMessage(message);
        response.setData(data);
        return response;
    }

    /**
     * 创建成功响应（201 Created）.
     * @param data 响应数据
     * @param <T> 数据类型
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> created(final T data) {
        return created(data, "创建成功");
    }

    // ==================== 失败响应方法 ====================

    /**
     * 失败响应.
     * @param code HTTP状态码
     * @param message 错误消息
     * @param <T> 数据类型
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> fail(final Integer code, final String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(false);
        response.setCode(code);
        response.setMessage(message);
        return response;
    }

    /**
     * 失败响应（默认500错误）.
     * @param message 错误消息
     * @param <T> 数据类型
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> fail(final String message) {
        return fail(Constants.HTTP_INTERNAL_SERVER_ERROR, message);
    }

    /**
     * 请求错误响应（400）.
     * @param message 错误消息
     * @param <T> 数据类型
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> badRequest(final String message) {
        return fail(Constants.HTTP_BAD_REQUEST, message);
    }

    /**
     * 未授权响应（401）.
     * @param <T> 数据类型
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> unauthorized() {
        return fail(Constants.HTTP_UNAUTHORIZED, Constants.UNAUTHORIZED_MESSAGE);
    }

    /**
     * 未授权响应（401）.
     * @param message 自定义消息
     * @param <T> 数据类型
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> unauthorized(final String message) {
        return fail(Constants.HTTP_UNAUTHORIZED, message);
    }

    /**
     * 禁止访问响应（403）.
     * @param <T> 数据类型
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> forbidden() {
        return fail(Constants.HTTP_FORBIDDEN, Constants.FORBIDDEN_MESSAGE);
    }

    /**
     * 禁止访问响应（403）.
     * @param message 自定义消息
     * @param <T> 数据类型
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> forbidden(final String message) {
        return fail(Constants.HTTP_FORBIDDEN, message);
    }

    /**
     * 资源不存在响应（404）.
     * @param <T> 数据类型
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> notFound() {
        return fail(Constants.HTTP_NOT_FOUND, Constants.NOT_FOUND_MESSAGE);
    }

    /**
     * 资源不存在响应（404）.
     * @param message 自定义消息
     * @param <T> 数据类型
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> notFound(final String message) {
        return fail(Constants.HTTP_NOT_FOUND, message);
    }

    /**
     * 请求冲突响应（409）.
     * @param message 冲突消息
     * @param <T> 数据类型
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> conflict(final String message) {
        return fail(Constants.HTTP_CONFLICT, message);
    }

    /**
     * 服务器错误响应（500）.
     * @param <T> 数据类型
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> serverError() {
        return fail(Constants.HTTP_INTERNAL_SERVER_ERROR, Constants.SERVER_ERROR_MESSAGE);
    }

    /**
     * 服务器错误响应（500）.
     * @param message 自定义消息
     * @param <T> 数据类型
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> serverError(final String message) {
        return fail(Constants.HTTP_INTERNAL_SERVER_ERROR, message);
    }

    // ==================== 辅助方法 ====================

    /**
     * 设置请求路径.
     * @param path 请求路径
     * @return this
     */
    public ApiResponse<T> withPath(final String path) {
        this.path = path;
        return this;
    }

    // ==================== Getter和Setter方法 ====================

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(final boolean success) {
        this.success = success;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(final Integer code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(final String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(final T data) {
        this.data = data;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(final LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getPath() {
        return path;
    }

    public void setPath(final String path) {
        this.path = path;
    }
}