package cn.edu.lntu.childsys.dto;

import cn.edu.lntu.childsys.common.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统用户查询条件DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "系统用户查询条件")
public class UserQueryDTO extends PageQuery {

    @Schema(description = "用户名（模糊匹配）")
    private String username;

    @Schema(description = "真实姓名（模糊匹配）")
    private String realName;

    @Schema(description = "角色：ADMIN-管理员，COACH-教练，STAFF-工作人员。参考字典：userRole")
    private String role;

    @Schema(description = "状态：0-禁用，1-启用。参考字典：commonStatus")
    private Integer status;
}
