package cn.edu.lntu.childsys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 会员课时明细DTO
 */
@Data
@Schema(description = "会员课时明细DTO")
public class MemberHoursDetailDTO {
    
    @Schema(description = "记录ID")
    private Long id;
    
    @Schema(description = "记录类型：1-购买，2-消耗，3-返还。参考字典：courseHourType")
    private Integer recordType;
    
    @Schema(description = "记录类型描述")
    private String recordTypeText;
    
    @Schema(description = "课时数量")
    private Integer hours;
    
    @Schema(description = "变动后余额")
    private Integer balanceAfter;
    
    @Schema(description = "关联课程ID")
    private Long courseId;
    
    @Schema(description = "关联课程名称（消耗时）")
    private String courseName;
    
    @Schema(description = "关联上课时间（消耗时）")
    private LocalDate classDate;
    
    @Schema(description = "支付方式（购买时）")
    private String paymentMethod;
    
    @Schema(description = "支付金额（购买时）")
    private BigDecimal amount;
    
    @Schema(description = "备注")
    private String remark;
    
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
