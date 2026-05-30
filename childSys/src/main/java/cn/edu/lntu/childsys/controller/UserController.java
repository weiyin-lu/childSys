package cn.edu.lntu.childsys.controller;

import cn.edu.lntu.childsys.common.PageResult;
import cn.edu.lntu.childsys.common.RequireLogin;
import cn.edu.lntu.childsys.common.RequireRole;
import cn.edu.lntu.childsys.common.Result;
import cn.edu.lntu.childsys.dto.DashboardDTO;
import cn.edu.lntu.childsys.dto.UserDTO;
import cn.edu.lntu.childsys.dto.UserQueryDTO;
import cn.edu.lntu.childsys.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/api/user")
@Tag(name = "系统用户管理", description = "系统登录账号管理（管理员/教练/工作人员），与会员档案不同")
@RequireLogin
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/current")
    @Operation(summary = "获取当前用户", description = "获取当前登录用户信息")
    public Result<UserDTO> getCurrentUser() {
        UserDTO user = userService.getCurrentUser();
        return user != null ? Result.success(user) : Result.error("未登录");
    }

    @GetMapping("/dashboard")
    @Operation(summary = "首页统计", description = "获取首页统计数据")
    public Result<DashboardDTO> getDashboard() {
        return Result.success(userService.getDashboard());
    }

    @PostMapping
    @Operation(summary = "新增系统用户", description = "创建新的系统登录账号（管理员/教练/工作人员）")
    @RequireRole("ADMIN")
    public Result<UserDTO> add(@Valid @RequestBody UserDTO dto) {
        return Result.success("创建成功", userService.add(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新系统用户", description = "更新系统用户信息")
    @RequireRole("ADMIN")
    public Result<UserDTO> update(
            @Parameter(description = "用户ID") @PathVariable Long id,
            @Valid @RequestBody UserDTO dto) {
        dto.setId(id);
        return Result.success("更新成功", userService.update(dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除系统用户", description = "删除系统用户账号")
    @RequireRole("ADMIN")
    public Result<Void> delete(@Parameter(description = "用户ID") @PathVariable Long id) {
        userService.delete(id);
        return Result.success("删除成功");
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取系统用户详情", description = "获取系统用户详细信息")
    public Result<UserDTO> getById(@Parameter(description = "用户ID") @PathVariable Long id) {
        UserDTO user = userService.getById(id);
        return user != null ? Result.success(user) : Result.error("用户不存在");
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询系统用户", description = "支持按用户名、姓名、角色、状态条件查询")
    public Result<PageResult<UserDTO>> page(UserQueryDTO query) {
        return Result.success(userService.pageQuery(query));
    }

    @GetMapping("/list")
    @Operation(summary = "查询所有系统用户", description = "获取所有系统用户列表")
    @RequireRole("ADMIN")
    public Result<List<UserDTO>> listAll() {
        return Result.success(userService.listAll());
    }
    
    @GetMapping("/coaches")
    @Operation(summary = "查询教练列表", description = "获取所有启用状态的教练（用于排课选择）")
    public Result<List<UserDTO>> listCoaches() {
        return Result.success(userService.listCoaches());
    }

    @PutMapping("/{id}/reset-password")
    @Operation(summary = "重置系统用户密码", description = "重置系统用户登录密码")
    @RequireRole("ADMIN")
    public Result<Void> resetPassword(
            @Parameter(description = "用户ID") @PathVariable Long id,
            @Parameter(description = "新密码") @RequestParam String newPassword) {
        userService.resetPassword(id, newPassword);
        return Result.success("密码重置成功");
    }
}
