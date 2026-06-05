package com.itheima.ball.exception;

import com.itheima.ball.common.ApiResponse;
import com.itheima.ball.common.Constants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 全局异常处理器.
 * 统一处理系统中所有的异常，返回统一的ApiResponse格式.
 */
@Slf4j
@RestControllerAdvice
public final class GlobalExceptionHandler {
    
    /** 是否为开发环境. */
    @Value("${spring.profiles.active:dev}")
    private String activeProfile;
    
    // ==================== 业务异常处理 ====================
    
    /**
     * 处理业务异常.
     * @param ex BusinessException
     * @param request HttpServletRequest
     * @return ResponseEntity<ApiResponse<Object>>
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Object>> handleBusinessException(
            final BusinessException ex,
            final HttpServletRequest request) {

        log.warn("业务异常 [{}]: {}", request.getRequestURI(), ex.getMessage());

        ApiResponse<Object> response = ApiResponse.fail(ex.getCode(), ex.getMessage())
                .withPath(request.getRequestURI());

        return new ResponseEntity<>(response, HttpStatus.valueOf(ex.getCode()));
    }

    /**
     * 处理Spring Security无权访问异常.
     * <p>由 {@link com.itheima.ball.service.DevOpsGuardService} 等守护型服务抛出，
     * 统一转为 403 + 业务消息，防止泄漏具体原因（profile、token 等）.</p>
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Object>> handleAccessDeniedException(
            final AccessDeniedException ex,
            final HttpServletRequest request) {

        log.warn("访问被拒绝 [{}]: {}", request.getRequestURI(), ex.getMessage());

        ApiResponse<Object> response = ApiResponse.forbidden("权限不足，无法访问该资源")
                .withPath(request.getRequestURI());

        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }

    /**
     * 处理乐观锁冲突异常（{@code @Version} 触发）.
     * <p>业务层 {@code BookingService} 已做重试，理论上不该逃逸到此处；
     * 此处作为安全网：最终仍冲突时给出友好提示.</p>
     */
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ApiResponse<Object>> handleOptimisticLockingFailureException(
            final OptimisticLockingFailureException ex,
            final HttpServletRequest request) {

        log.warn("乐观锁冲突 [{}]: {}", request.getRequestURI(), ex.getMessage());

        ApiResponse<Object> response = ApiResponse.conflict("当前操作太火爆了，被别人抢先一步啦，请重新尝试")
                .withPath(request.getRequestURI());

        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }

    /**
     * 处理数据完整性异常（如唯一索引冲突、外键约束等）.
     * <p>常见场景：并发预约同一时段触发数据库唯一索引，由业务层 409 提示.
     * 业务层 catch 失败时由此处兜底.</p>
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleDataIntegrityViolationException(
            final DataIntegrityViolationException ex,
            final HttpServletRequest request) {

        log.warn("数据完整性冲突 [{}]: {}", request.getRequestURI(), ex.getMostSpecificCause().getMessage());

        ApiResponse<Object> response = ApiResponse.conflict("当前场地太火爆了，被别人抢先一步啦，请重新选择时段")
                .withPath(request.getRequestURI());

        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }
    
    // ==================== 参数验证异常处理 ====================
    
    /**
     * 处理参数验证异常 (@Valid).
     * @param ex MethodArgumentNotValidException
     * @param request HttpServletRequest
     * @return ResponseEntity<ApiResponse<Object>>
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidationException(
            final MethodArgumentNotValidException ex,
            final HttpServletRequest request) {
        
        Map<String, String> errors = ex.getBindingResult().getAllErrors().stream()
                .filter(error -> error instanceof FieldError)
                .collect(Collectors.toMap(
                        error -> ((FieldError) error).getField(),
                        error -> error.getDefaultMessage() != null ? error.getDefaultMessage() : "参数错误",
                        (existing, replacement) -> existing
                ));
        
        String message = "参数验证失败: " + String.join(", ", errors.values());
        log.warn("参数验证失败 [{}]: {}", request.getRequestURI(), errors);
        
        Map<String, Object> data = new HashMap<>();
        data.put("errors", errors);
        
        ApiResponse<Object> response = ApiResponse.badRequest(message)
                .withPath(request.getRequestURI());
        response.setData(data);
        
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * 处理约束验证异常.
     * @param ex ConstraintViolationException
     * @param request HttpServletRequest
     * @return ResponseEntity<ApiResponse<Object>>
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleConstraintViolationException(
            final ConstraintViolationException ex,
            final HttpServletRequest request) {
        
        Map<String, String> errors = ex.getConstraintViolations().stream()
                .collect(Collectors.toMap(
                        violation -> violation.getPropertyPath().toString(),
                        violation -> violation.getMessage(),
                        (existing, replacement) -> existing
                ));
        
        String message = "参数验证失败: " + String.join(", ", errors.values());
        log.warn("约束验证失败 [{}]: {}", request.getRequestURI(), errors);
        
        Map<String, Object> data = new HashMap<>();
        data.put("errors", errors);
        
        ApiResponse<Object> response = ApiResponse.badRequest(message)
                .withPath(request.getRequestURI());
        response.setData(data);
        
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * 处理缺少请求参数异常.
     * @param ex MissingServletRequestParameterException
     * @param request HttpServletRequest
     * @return ResponseEntity<ApiResponse<Object>>
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<Object>> handleMissingServletRequestParameterException(
            final MissingServletRequestParameterException ex,
            final HttpServletRequest request) {
        
        String message = String.format("缺少必要参数: %s", ex.getParameterName());
        log.warn("缺少请求参数 [{}]: {}", request.getRequestURI(), message);
        
        ApiResponse<Object> response = ApiResponse.badRequest(message)
                .withPath(request.getRequestURI());
        
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * 处理参数类型不匹配异常.
     * @param ex MethodArgumentTypeMismatchException
     * @param request HttpServletRequest
     * @return ResponseEntity<ApiResponse<Object>>
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Object>> handleMethodArgumentTypeMismatchException(
            final MethodArgumentTypeMismatchException ex,
            final HttpServletRequest request) {
        
        String message = String.format("参数类型错误: %s", ex.getName());
        log.warn("参数类型不匹配 [{}]: {}", request.getRequestURI(), ex.getMessage());
        
        ApiResponse<Object> response = ApiResponse.badRequest(message)
                .withPath(request.getRequestURI());
        
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * 处理请求体不可读异常.
     * @param ex HttpMessageNotReadableException
     * @param request HttpServletRequest
     * @return ResponseEntity<ApiResponse<Object>>
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Object>> handleHttpMessageNotReadableException(
            final HttpMessageNotReadableException ex,
            final HttpServletRequest request) {
        
        log.warn("请求体解析失败 [{}]: {}", request.getRequestURI(), ex.getMessage());
        
        ApiResponse<Object> response = ApiResponse.badRequest("请求体格式错误")
                .withPath(request.getRequestURI());
        
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }
    
    // ==================== HTTP异常处理 ====================
    
    /**
     * 处理HTTP方法不支持异常.
     * @param ex HttpRequestMethodNotSupportedException
     * @param request HttpServletRequest
     * @return ResponseEntity<ApiResponse<Object>>
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Object>> handleHttpRequestMethodNotSupportedException(
            final HttpRequestMethodNotSupportedException ex,
            final HttpServletRequest request) {
        
        String message = String.format("不支持的HTTP方法: %s", ex.getMethod());
        log.warn("不支持的HTTP方法 [{}]: {}", request.getRequestURI(), ex.getMethod());
        
        ApiResponse<Object> response = ApiResponse.fail(HttpStatus.METHOD_NOT_ALLOWED.value(), message)
                .withPath(request.getRequestURI());
        
        return new ResponseEntity<>(response, HttpStatus.METHOD_NOT_ALLOWED);
    }
    
    /**
     * 处理不支持的媒体类型异常.
     * @param ex HttpMediaTypeNotSupportedException
     * @param request HttpServletRequest
     * @return ResponseEntity<ApiResponse<Object>>
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiResponse<Object>> handleHttpMediaTypeNotSupportedException(
            final HttpMediaTypeNotSupportedException ex,
            final HttpServletRequest request) {
        
        log.warn("不支持的媒体类型 [{}]: {}", request.getRequestURI(), ex.getContentType());
        
        ApiResponse<Object> response = ApiResponse.fail(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE.value(), 
                "不支持的媒体类型"
        ).withPath(request.getRequestURI());
        
        return new ResponseEntity<>(response, HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }
    
    /**
     * 处理404资源不存在异常.
     * @param ex NoHandlerFoundException
     * @param request HttpServletRequest
     * @return ResponseEntity<ApiResponse<Object>>
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleNoHandlerFoundException(
            final NoHandlerFoundException ex,
            final HttpServletRequest request) {
        
        log.warn("资源不存在 [{}]", request.getRequestURI());
        
        ApiResponse<Object> response = ApiResponse.notFound("请求的资源不存在")
                .withPath(request.getRequestURI());
        
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }
    
    // ==================== 通用异常处理 ====================
    
    /**
     * 处理运行时异常.
     * @param ex RuntimeException
     * @param request HttpServletRequest
     * @return ResponseEntity<ApiResponse<Object>>
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponse<Object>> handleRuntimeException(
            final RuntimeException ex,
            final HttpServletRequest request) {

        if (isDevelopment()) {
            log.error("运行时异常 [{}]: {}", request.getRequestURI(), ex.getMessage(), ex);
        } else {
            log.error("运行时异常 [{}] - {}", request.getRequestURI(), ex.getClass().getSimpleName());
        }

        String message = isDevelopment() ? ex.getMessage() : Constants.SERVER_ERROR_MESSAGE;

        ApiResponse<Object> response = ApiResponse.serverError(message)
                .withPath(request.getRequestURI());

        if (isDevelopment()) {
            Map<String, Object> debugInfo = new HashMap<>();
            debugInfo.put("errorType", ex.getClass().getSimpleName());
            debugInfo.put("errorMessage", ex.getMessage());
            response.setData(debugInfo);
        }

        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
    
    /**
     * 处理通用异常.
     * @param ex Exception
     * @param request HttpServletRequest
     * @return ResponseEntity<ApiResponse<Object>>
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGenericException(
            final Exception ex,
            final HttpServletRequest request) {
        
        log.error("系统异常 [{}]: {}", request.getRequestURI(), ex.getMessage(), ex);
        
        ApiResponse<Object> response = ApiResponse.serverError(Constants.SERVER_ERROR_MESSAGE)
                .withPath(request.getRequestURI());
        
        // 开发环境返回更多信息
        if (isDevelopment()) {
            Map<String, Object> debugInfo = new HashMap<>();
            debugInfo.put("errorType", ex.getClass().getSimpleName());
            debugInfo.put("errorMessage", ex.getMessage());
            response.setData(debugInfo);
        }
        
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
    
    /**
     * 判断是否为开发环境.
     * @return 是否为开发环境
     */
    private boolean isDevelopment() {
        return "dev".equals(activeProfile) || "development".equals(activeProfile);
    }
}