package cn.edu.lntu.childsys.dto;

import cn.edu.lntu.childsys.common.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 会员查询条件DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "会员查询条件")
public class MemberQueryDTO extends PageQuery {
    
    @Schema(description = "姓名关键字")
    private String name;
    
    @Schema(description = "会员编号")
    private String memberNo;
    
    @Schema(description = "会员状态：0-意向客户，1-体验会员，2-正式会员，3-暂停会员，4-已退会。参考字典：memberStatus", allowableValues = {"0", "1", "2", "3", "4"})
    private Integer status;
    
    @Schema(description = "家长联系电话")
    private String parentPhone;
    
    @Schema(description = "剩余课时不足预警值")
    private Integer minRemainingHours;
}
