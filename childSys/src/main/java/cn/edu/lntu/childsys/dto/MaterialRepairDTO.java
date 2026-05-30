package cn.edu.lntu.childsys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 物资维修/报废记录DTO
 */
@Data
@Schema(description = "物资维修/报废记录DTO")
public class MaterialRepairDTO {
    
    @Schema(description = "记录ID")
    private Long id;
    
    @NotNull(message = "物资不能为空")
    @Schema(description = "物资ID", required = true)
    private Long materialId;
    
    @Schema(description = "物资名称")
    private String materialName;
    
    @NotNull(message = "类型不能为空")
    @Schema(description = "类型：1-维修，2-报废。参考字典：repairType", allowableValues = {"1", "2"})
    private Integer type;
    
    @NotNull(message = "申请日期不能为空")
    @Schema(description = "申请日期", required = true)
    private LocalDate applyDate;
    
    @NotBlank(message = "申请原因不能为空")
    @Schema(description = "申请原因/故障描述", required = true)
    private String reason;
    
    @NotBlank(message = "申请人不能为空")
    @Schema(description = "申请人", required = true)
    private String applicant;
    
    @Schema(description = "维修费用（仅维修类型）")
    private BigDecimal repairCost;
    
    @Schema(description = "维修完成日期（仅维修类型）")
    private LocalDate repairDate;
    
    @Schema(description = "状态：0-待审批，1-已通过，2-已拒绝，3-已完成。参考字典：approveStatus", allowableValues = {"0", "1", "2", "3"})
    private Integer status;
    
    @Schema(description = "审批人")
    private String approver;
    
    @Schema(description = "审批备注")
    private String approveRemark;
}
