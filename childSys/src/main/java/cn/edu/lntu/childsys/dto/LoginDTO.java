package cn.edu.lntu.childsys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录请求DTO
 * 注意：这是系统用户（管理员/教练/工作人员）的登录，不是会员登录
 */
@Data
@Schema(description = "系统用户登录请求（管理员/教练/工作人员），会员无需登录")
public class LoginDTO {
    
    @NotBlank(message = "用户名不能为空")
    @Schema(description = "系统用户名（非会员编号）", required = true)
    private String username;
    
    @NotBlank(message = "密码不能为空")
    @Schema(description = "密码", required = true)
    private String password;
}
