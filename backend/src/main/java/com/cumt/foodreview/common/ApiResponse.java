package com.cumt.foodreview.common; // 声明所在包：通用基础设施包（统一响应、全局异常、用户上下文等）

/**
 * 统一 API 响应包装器：所有接口（含异常）最终都返回 {code, message, data} 结构。
 * 基于 record 实现，天然不可变，自动生成构造器、访问器、equals/hashCode/toString。
 *
 * @param code    业务状态码：0 表示成功，非 0 表示失败（与 HTTP 状态码一致，如 400/401/404/500）
 * @param message 提示信息：成功时为 "ok"，失败时为可直接展示给用户的错误文案
 * @param data    泛型业务数据负载：失败或无数据时可为 null（序列化时会被 Jackson 的 non_null 策略省略）
 * @param <T>     业务数据的类型，由调用处传入的实参自动推断
 */
public record ApiResponse<T>(int code, String message, T data) { // 定义泛型 record：三个组件即响应 JSON 的固定字段

    /**
     * 带数据的成功响应工厂方法，如 ApiResponse.ok(postService.feed(...))。
     *
     * @param data 返回给前端的业务数据
     * @return code=0、message="ok"、data 为传入数据的成功响应
     */
    public static <T> ApiResponse<T> ok(T data) { // 静态泛型方法：返回类型 T 由实参自动推断，保证编译期类型安全
        return new ApiResponse<>(0, "ok", data); // 业务码固定为 0（成功），并携带业务数据
    }

    /**
     * 无数据的成功响应工厂方法，用于删除、更新、登出等只需告知成功的接口。
     *
     * @return code=0、message="ok"、data 为 null 的成功响应
     */
    public static ApiResponse<Void> ok() { // 无参重载：返回 ApiResponse<Void>，表示没有业务数据
        return new ApiResponse<>(0, "ok", null); // 业务码固定为 0（成功），data 置为 null
    }

    /**
     * 失败响应工厂方法，通常由 GlobalExceptionHandler 统一调用。
     *
     * @param code    业务错误码（与 HTTP 状态码一致，如 400/401/403/404/500）
     * @param message 错误提示信息
     * @return code 为传入错误码、message 为错误文案、data 为 null 的失败响应
     */
    public static ApiResponse<Void> fail(int code, String message) { // 静态工厂：构造失败响应，data 恒为 null
        return new ApiResponse<>(code, message, null); // 使用调用方传入的错误码与错误信息，不携带数据
    }
}
