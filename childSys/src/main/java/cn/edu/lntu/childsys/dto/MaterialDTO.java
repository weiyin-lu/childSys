package cn.edu.lntu.childsys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 物资档案DTO
 */
@Data
@Schema(description = "物资档案DTO")
public class MaterialDTO {
    
    @Schema(description = "物资ID")
    private Long id;
    
    @Schema(description = "物资编号")
    private String materialNo;
    
    @NotBlank(message = "物资名称不能为空")
    @Schema(description = "物资名称", required = true)
    private String name;
    
    @NotNull(message = "分类不能为空")
    @Schema(description = "分类ID", required = true)
    private Long categoryId;
    
    @Schema(description = "分类名称")
    private String categoryName;
    
    @Schema(description = "规格型号")
    private String specification;
    
    @Schema(description = "品牌")
    private String brand;
    
    @Schema(description = "供应商ID")
    private Long supplierId;
    
    @Schema(description = "供应商名称")
    private String supplierName;
    
    @Schema(description = "当前库存数量")
    private Integer stock;
    
    @Schema(description = "库存预警值")
    private Integer warningStock;
    
    @Schema(description = "单位")
    private String unit;
    
    @Schema(description = "单价（参考价）")
    private BigDecimal price;
    
    @Schema(description = "存放位置")
    private String location;
    
    @Schema(description = "状态：0-停用，1-启用。参考字典：commonStatus", allowableValues = {"0", "1"})
    private Integer status;
}
