package com.cumt.foodreview.controller; // 声明所在包：控制器层，负责接收 HTTP 请求并返回响应

import com.cumt.foodreview.common.ApiResponse; // 统一响应包装器：{code, message, data}
import com.cumt.foodreview.common.PageResult; // 通用分页结果封装（列表数据 + 分页信息）
import com.cumt.foodreview.config.AdminRequired; // 自定义注解：标记接口需要管理员权限
import com.cumt.foodreview.dto.UserDetailVO; // 用户详情视图对象（含该用户的帖子与评论）
import com.cumt.foodreview.dto.UserVO; // 用户列表项视图对象
import com.cumt.foodreview.service.AdminUserService; // 管理端用户业务服务
import io.swagger.v3.oas.annotations.Operation; // OpenAPI 注解：描述单个接口
import io.swagger.v3.oas.annotations.tags.Tag; // OpenAPI 注解：描述接口分组（Tag）
import lombok.RequiredArgsConstructor; // Lombok 注解：为 final 字段生成构造器，实现构造器注入
import org.springframework.web.bind.annotation.*; // Spring MVC 注解：@RestController、@GetMapping 等

@Tag(name = "管理端 · 用户管理") // Swagger UI 中的接口分组标签
@RestController // 标记为 REST 控制器：方法返回值直接序列化为 JSON
@RequestMapping("/api/admin/users") // 统一路由前缀：管理端用户管理接口
@AdminRequired // 类级权限校验：本控制器所有接口都要求管理员身份（由 AuthInterceptor 拦截校验）
@RequiredArgsConstructor // 为 final 依赖字段生成构造器
public class AdminUserController { // 管理端用户管理控制器

    private final AdminUserService adminUserService; // 用户管理业务服务（构造器注入，引用不可变）

    /**
     * 分页查询用户列表。
     *
     * @param page    页码，默认第 1 页
     * @param size    每页条数，默认 10 条（服务层会限制最大 50 条）
     * @param keyword 搜索关键字，可选
     * @param sort    排序字段，默认按 uid 排序（服务层仅允许 uid/name）
     * @return 分页后的用户列表
     */
    @Operation(summary = "用户列表") // 接口文档中显示的摘要说明
    @GetMapping // 映射 GET /api/admin/users 请求
    public ApiResponse<PageResult<UserVO>> list( // 返回统一响应包装的分页用户列表
            @RequestParam(defaultValue = "1") int page, // 查询参数 page：页码，缺省为 1
            @RequestParam(defaultValue = "10") int size, // 查询参数 size：每页条数，缺省为 10
            @RequestParam(required = false) String keyword, // 查询参数 keyword：关键字，可不传
            @RequestParam(defaultValue = "uid") String sort) { // 查询参数 sort：排序字段，缺省为 uid
        return ApiResponse.ok(adminUserService.list(page, size, keyword, sort)); // 调用服务层查询列表并包装为成功响应
    }

    /**
     * 查询用户详情：包含该用户的全部帖子与评论。
     *
     * @param uid 用户 ID（路径参数）
     * @return 用户详情视图对象
     */
    @Operation(summary = "用户详情：全部帖子与评论") // 接口文档中显示的摘要说明
    @GetMapping("/{uid}") // 映射 GET /api/admin/users/{uid} 请求
    public ApiResponse<UserDetailVO> detail(@PathVariable Long uid) { // 从路径中提取用户 ID 作为参数
        return ApiResponse.ok(adminUserService.detail(uid)); // 调用服务层查询详情并包装为成功响应
    }

    /**
     * 删除用户，支持两种处理方式：
     * cascade=连带删除该用户的全部内容；anonymize=内容保留并将用户匿名化。
     *
     * @param uid  用户 ID（路径参数）
     * @param mode 删除方式，默认 cascade
     * @return 无数据的成功响应
     */
    @Operation(summary = "删除用户：cascade=连带删除，anonymize=内容保留并匿名") // 接口文档中显示的摘要说明
    @DeleteMapping("/{uid}") // 映射 DELETE /api/admin/users/{uid} 请求
    public ApiResponse<Void> delete(@PathVariable Long uid, // 从路径中提取用户 ID
                                    @RequestParam(defaultValue = "cascade") String mode) { // 查询参数 mode：删除方式，缺省为 cascade
        adminUserService.delete(uid, mode); // 调用服务层执行删除或匿名化逻辑（无返回值）
        return ApiResponse.ok(); // 返回不带数据的成功响应（code=0）
    }
}
