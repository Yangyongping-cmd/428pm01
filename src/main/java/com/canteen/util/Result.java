package com.canteen.util;

import java.io.Serializable;

/**
 * 统一API响应结果封装类
 * @param <T> 数据类型
 */
public class Result<T> implements Serializable {
    private static final long serialVersionUID = 1L;
    
    // 状态码
    private int code;
    // 消息
    private String message;
    // 数据
    private T data;
    // 时间戳
    private long timestamp;
    
    // 成功状态码
    public static final int SUCCESS_CODE = 200;
    // 失败状态码
    public static final int FAIL_CODE = 500;
    // 未授权状态码
    public static final int UNAUTHORIZED_CODE = 401;
    // 禁止访问状态码
    public static final int FORBIDDEN_CODE = 403;
    // 参数错误状态码
    public static final int BAD_REQUEST_CODE = 400;
    
    public Result() {
        this.timestamp = System.currentTimeMillis();
    }
    
    public Result(int code, String message) {
        this.code = code;
        this.message = message;
        this.timestamp = System.currentTimeMillis();
    }
    
    public Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }
    
    /**
     * 成功响应（无数据）
     */
    public static <T> Result<T> success() {
        return new Result<>(SUCCESS_CODE, "操作成功");
    }
    
    /**
     * 成功响应（带消息）
     */
    public static <T> Result<T> success(String message) {
        return new Result<>(SUCCESS_CODE, message);
    }
    
    /**
     * 成功响应（带数据）
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>(SUCCESS_CODE, "操作成功", data);
        return result;
    }
    
    /**
     * 成功响应（带消息和数据）
     */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(SUCCESS_CODE, message, data);
    }
    
    /**
     * 失败响应（默认消息）
     */
    public static <T> Result<T> fail() {
        return new Result<>(FAIL_CODE, "操作失败");
    }
    
    /**
     * 失败响应（自定义消息）
     */
    public static <T> Result<T> fail(String message) {
        return new Result<>(FAIL_CODE, message);
    }
    
    /**
     * 失败响应（自定义状态码和消息）
     */
    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(code, message);
    }
    
    /**
     * 未授权响应
     */
    public static <T> Result<T> unauthorized() {
        return new Result<>(UNAUTHORIZED_CODE, "未授权，请先登录");
    }
    
    /**
     * 未授权响应（自定义消息）
     */
    public static <T> Result<T> unauthorized(String message) {
        return new Result<>(UNAUTHORIZED_CODE, message);
    }
    
    /**
     * 禁止访问响应
     */
    public static <T> Result<T> forbidden() {
        return new Result<>(FORBIDDEN_CODE, "无权限访问");
    }
    
    /**
     * 禁止访问响应（自定义消息）
     */
    public static <T> Result<T> forbidden(String message) {
        return new Result<>(FORBIDDEN_CODE, message);
    }
    
    /**
     * 参数错误响应
     */
    public static <T> Result<T> badRequest() {
        return new Result<>(BAD_REQUEST_CODE, "参数错误");
    }
    
    /**
     * 参数错误响应（自定义消息）
     */
    public static <T> Result<T> badRequest(String message) {
        return new Result<>(BAD_REQUEST_CODE, message);
    }
    
    /**
     * 判断是否成功
     */
    public boolean isSuccess() {
        return this.code == SUCCESS_CODE;
    }
    
    // Getters and Setters
    public int getCode() {
        return code;
    }
    
    public void setCode(int code) {
        this.code = code;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public T getData() {
        return data;
    }
    
    public void setData(T data) {
        this.data = data;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    
    @Override
    public String toString() {
        return "Result{" +
                "code=" + code +
                ", message='" + message + '\'' +
                ", data=" + data +
                ", timestamp=" + timestamp +
                '}';
    }
}
