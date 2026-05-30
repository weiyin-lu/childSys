package cn.edu.lntu.childsys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统用户DTO
 * 系统用户是登录用户，包括管理员、教练、工作人员
 * 与会员（业务对象）不同，系统用户有登录凭证（用户名/密码）
 */
@Data
@Schema(description = "系统用户DTO（管理员/教练/工作人员，用于登录系统）")
public class UserDTO {
    
    @Schema(description = "用户ID")
    private Long id;
    
    @NotBlank(message = "用户名不能为空")
    @Schema(description = "登录用户名（系统唯一）", required = true)
    private String username;
    
    @Schema(description = "密码（新增时必填）")
    private String password;
    
    @NotBlank(message = "真实姓名不能为空")
    @Schema(description = "真实姓名", required = true)
    private String realName;
    
    @Schema(description = "手机号")
    private String phone;
    
    @NotBlank(message = "角色不能为空")
    @Schema(description = "角色：ADMIN-管理员，COACH-教练，STAFF-工作人员。参考字典：userRole", required = true, allowableValues = {"ADMIN", "COACH", "STAFF"})
    private String role;
    
    @Schema(description = "状态：0-禁用，1-启用。参考字典：commonStatus")
    private Integer status;
    
    @Schema(description = "最后登录时间")
    private LocalDateTime lastLoginTime;
    
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
