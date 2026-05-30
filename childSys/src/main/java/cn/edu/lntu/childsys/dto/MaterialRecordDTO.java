package cn.edu.lntu.childsys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 物资出入库记录DTO
 */
@Data
@Schema(description = "物资出入库记录DTO")
public class MaterialRecordDTO {
    
    @Schema(description = "记录ID")
    private Long id;
    
    @NotNull(message = "物资不能为空")
    @Schema(description = "物资ID", required = true)
    private Long materialId;
    
    @Schema(description = "物资名称")
    private String materialName;
    
    @NotNull(message = "记录类型不能为空")
    @Schema(description = "记录类型：1-入库，2-出库。参考字典：recordType(1入库,2出库)", allowableValues = {"1", "2"})
    private Integer recordType;
    
    @NotNull(message = "业务类型不能为空")
    @Schema(description = "业务类型：PURCHASE_IN-采购入库，DONATE_IN-捐赠入库，USE_OUT-领用出库，LOSS_OUT-损耗出库，CHECK_ADJUST-盘点调整。参考字典：materialBusinessType", allowableValues = {"PURCHASE_IN", "DONATE_IN", "USE_OUT", "LOSS_OUT", "CHECK_ADJUST"})
    private String businessType;
    
    @NotNull(message = "数量不能为空")
    @Schema(description = "数量", required = true)
    private Integer quantity;
    
    @Schema(description = "单价")
    private BigDecimal price;
    
    @Schema(description = "总金额")
    private BigDecimal totalAmount;
    
    @Schema(description = "操作人")
    private String operator;
    
    @Schema(description = "领用人/经手人")
    private String receiver;
    
    @Schema(description = "关联的课程ID")
    private Long courseId;
    
    @Schema(description = "备注")
    private String remark;
    
    @Schema(description = "是否需要归还：0-否，1-是。参考字典：yesNo")
    private Integer needReturn;
    
    @Schema(description = "归还状态：0-未归还，1-已归还，2-已损坏。参考字典：returnStatus")
    private Integer returnStatus;
    
    @Schema(description = "归还状态文本")
    private String returnStatusText;
    
    @Schema(description = "归还时间")
    private String returnTime;
    
    @Schema(description = "归还备注")
    private String returnRemark;
}
