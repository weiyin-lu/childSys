package cn.edu.lntu.childsys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * 会员DTO
 * 注意：会员是业务管理对象，不是系统登录用户，无需用户名密码
 */
@Data
@Schema(description = "儿童会员档案信息（业务对象，非系统登录用户）")
public class MemberDTO {
    
    @Schema(description = "会员ID")
    private Long id;
    
    @Schema(description = "会员编号（业务编号，非登录账号）")
    private String memberNo;
    
    @NotBlank(message = "姓名不能为空")
    @Schema(description = "姓名", required = true)
    private String name;
    
    @NotNull(message = "性别不能为空")
    @Schema(description = "性别：0-女，1-男。参考字典：gender", required = true, allowableValues = {"0", "1"})
    private Integer gender;
    
    @Schema(description = "出生日期")
    private LocalDate birthDate;
    
    @Schema(description = "照片URL")
    private String photoUrl;
    
    @Schema(description = "体能基础备注")
    private String fitnessRemark;
    
    @Schema(description = "过敏史")
    private String allergyHistory;
    
    @Schema(description = "特殊注意事项")
    private String specialNotes;
    
    @Schema(description = "会员状态：0-意向客户，1-体验会员，2-正式会员，3-暂停会员，4-已退会。参考字典：memberStatus", allowableValues = {"0", "1", "2", "3", "4"})
    private Integer status;
    
    @Schema(description = "剩余课时")
    private Integer remainingHours;
    
    @Schema(description = "家长信息列表")
    private List<ParentDTO> parents;
}
