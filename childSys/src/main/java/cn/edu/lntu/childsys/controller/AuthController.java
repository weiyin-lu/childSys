package cn.edu.lntu.childsys.controller;

import cn.edu.lntu.childsys.common.RequireLogin;
import cn.edu.lntu.childsys.common.Result;
import cn.edu.lntu.childsys.dto.LoginDTO;
import cn.edu.lntu.childsys.dto.LoginResultDTO;
import cn.edu.lntu.childsys.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "认证管理", description = "系统用户登录认证（管理员/教练/工作人员），会员无需登录")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "系统用户登录", description = "管理员/教练/工作人员登录，返回JWT令牌。会员无需登录系统")
    public Result<LoginResultDTO> login(@Valid @RequestBody LoginDTO loginDTO) {
        LoginResultDTO result = authService.login(loginDTO);
        return Result.success("登录成功", result);
    }

    @PutMapping("/change-password")
    @Operation(summary = "修改密码", description = "修改当前用户密码。需要登录")
    @RequireLogin
    public Result<Void> changePassword(
            @Parameter(description = "用户ID") @RequestParam Long userId,
            @Parameter(description = "原密码") @RequestParam String oldPassword,
            @Parameter(description = "新密码") @RequestParam String newPassword) {
        authService.changePassword(userId, oldPassword, newPassword);
        return Result.success("密码修改成功");
    }
}
