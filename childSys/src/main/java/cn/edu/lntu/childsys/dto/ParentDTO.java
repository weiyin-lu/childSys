package cn.edu.lntu.childsys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 家长DTO
 */
@Data
@Schema(description = "家长信息DTO")
public class ParentDTO {
    
    @Schema(description = "家长ID")
    private Long id;
    
    @Schema(description = "会员ID")
    private Long memberId;
    
    @NotBlank(message = "家长姓名不能为空")
    @Schema(description = "家长姓名", required = true)
    private String name;
    
    @NotBlank(message = "关系不能为空")
    @Schema(description = "与儿童关系：FATHER-父亲，MOTHER-母亲，GRANDPA-爷爷，GRANDMA-奶奶，M_GRANDPA-外公，M_GRANDMA-外婆，OTHER-其他。参考字典：parentRelation", required = true, allowableValues = {"FATHER", "MOTHER", "GRANDPA", "GRANDMA", "M_GRANDPA", "M_GRANDMA", "OTHER"})
    private String relation;
    
    @NotBlank(message = "联系电话不能为空")
    @Schema(description = "联系电话", required = true)
    private String phone;
    
    @NotNull(message = "请设置是否为紧急联系人")
    @Schema(description = "是否紧急联系人：0-否，1-是。参考字典：yesNo", required = true, allowableValues = {"0", "1"})
    private Integer isEmergency;
}
