package cn.edu.lntu.childsys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 课程分类DTO
 */
@Data
@Schema(description = "课程分类DTO")
public class CourseCategoryDTO {
    
    @Schema(description = "分类ID")
    private Long id;
    
    @NotBlank(message = "分类名称不能为空")
    @Schema(description = "分类名称", required = true)
    private String name;
    
    @Schema(description = "最小年龄")
    private Integer minAge;
    
    @Schema(description = "最大年龄")
    private Integer maxAge;
    
    @Schema(description = "排序")
    private Integer sort;
}
