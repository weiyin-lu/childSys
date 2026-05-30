package cn.edu.lntu.childsys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 物资分类DTO
 */
@Data
@Schema(description = "物资分类DTO")
public class MaterialCategoryDTO {
    
    @Schema(description = "分类ID")
    private Long id;
    
    @NotBlank(message = "分类名称不能为空")
    @Schema(description = "分类名称", required = true)
    private String name;
    
    @NotBlank(message = "分类编码不能为空")
    @Schema(description = "分类编码", required = true)
    private String code;
    
    @Schema(description = "排序")
    private Integer sort;
    
    @Schema(description = "状态：0-停用，1-启用。参考字典：commonStatus")
    private Integer status;
}
