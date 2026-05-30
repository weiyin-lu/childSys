package cn.edu.lntu.childsys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 课程DTO
 */
@Data
@Schema(description = "课程信息DTO")
public class CourseDTO {
    
    @Schema(description = "课程ID")
    private Long id;
    
    @NotBlank(message = "课程名称不能为空")
    @Schema(description = "课程名称", required = true)
    private String name;
    
    @NotNull(message = "课程分类不能为空")
    @Schema(description = "课程分类ID", required = true)
    private Long categoryId;
    
    @Schema(description = "分类名称")
    private String categoryName;
    
    @Schema(description = "课程描述")
    private String description;
    
    @Schema(description = "封面图片URL")
    private String coverUrl;
    
    @Schema(description = "适用最小年龄")
    private Integer minAge;
    
    @Schema(description = "适用最大年龄")
    private Integer maxAge;
    
    @NotNull(message = "课时消耗不能为空")
    @Min(value = 1, message = "课时消耗至少为1")
    @Schema(description = "单次课时消耗数量", required = true)
    private Integer hourCost;
    
    @Schema(description = "课程时长（分钟）", required = true)
    private Integer duration;
    
    @Schema(description = "课程单价（参考价）")
    private BigDecimal price;
    
    @Schema(description = "最大容量（每节课最多容纳学员数）")
    private Integer maxCapacity;
    
    @Schema(description = "状态：0-停用，1-启用。参考字典：commonStatus", allowableValues = {"0", "1"})
    private Integer status;
}
