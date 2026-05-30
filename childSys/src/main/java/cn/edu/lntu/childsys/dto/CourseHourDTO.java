package cn.edu.lntu.childsys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 课时记录DTO
 */
@Data
@Schema(description = "课时记录DTO")
public class CourseHourDTO {
    
    @Schema(description = "记录ID")
    private Long id;
    
    @NotNull(message = "会员ID不能为空")
    @Schema(description = "会员ID", required = true)
    private Long memberId;
    
    @Schema(description = "会员姓名")
    private String memberName;
    
    @NotNull(message = "记录类型不能为空")
    @Schema(description = "记录类型：1-购买，2-消耗，3-返还。参考字典：courseHourType", required = true, allowableValues = {"1", "2", "3"})
    private Integer recordType;
    
    @NotNull(message = "课时数量不能为空")
    @Min(value = 1, message = "课时数量至少为1")
    @Schema(description = "课时数量", required = true)
    private Integer hours;
    
    @Schema(description = "关联课程ID（购买时选择，用于按单价计算）")
    private Long courseId;
    
    @Schema(description = "课程名称")
    private String courseName;
    
    @Schema(description = "关联的课程预约ID（消耗时填写）")
    private Long bookingId;
    
    @Schema(description = "购买有效期（仅购买时有效）")
    private LocalDate validUntil;
    
    @Schema(description = "支付方式：CASH-现金，WECHAT-微信，ALIPAY-支付宝，BANK_CARD-银行卡，OTHER-其他。参考字典：paymentMethod", allowableValues = {"CASH", "WECHAT", "ALIPAY", "BANK_CARD", "OTHER"})
    private String paymentMethod;
    
    @Schema(description = "支付金额（仅购买时有效）")
    private BigDecimal amount;
    
    @Schema(description = "备注")
    private String remark;
}
