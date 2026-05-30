package cn.edu.lntu.childsys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 登录结果DTO
 */
@Data
@Schema(description = "登录结果")
public class LoginResultDTO {
    
    @Schema(description = "访问令牌")
    private String token;
    
    @Schema(description = "令牌类型")
    private String tokenType = "Bearer";
    
    @Schema(description = "用户ID")
    private Long userId;
    
    @Schema(description = "用户名")
    private String username;
    
    @Schema(description = "真实姓名")
    private String realName;
    
    @Schema(description = "角色：ADMIN-管理员，COACH-教练，STAFF-工作人员。参考字典：userRole")
    private String role;
}
