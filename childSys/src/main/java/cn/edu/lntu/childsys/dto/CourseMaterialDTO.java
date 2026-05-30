package cn.edu.lntu.childsys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 课程物资关联DTO
 */
@Data
@Schema(description = "课程物资关联DTO")
public class CourseMaterialDTO {
    
    @Schema(description = "关联ID")
    private Long id;
    
    @NotNull(message = "课程不能为空")
    @Schema(description = "课程ID", required = true)
    private Long courseId;
    
    @Schema(description = "课程名称")
    private String courseName;
    
    @NotNull(message = "物资不能为空")
    @Schema(description = "物资ID", required = true)
    private Long materialId;
    
    @Schema(description = "物资名称")
    private String materialName;
    
    @Schema(description = "物资规格")
    private String materialSpecification;
    
    @Min(value = 1, message = "数量至少为1")
    @Schema(description = "所需数量", required = true)
    private Integer quantity;
    
    @Schema(description = "备注")
    private String remark;
}
