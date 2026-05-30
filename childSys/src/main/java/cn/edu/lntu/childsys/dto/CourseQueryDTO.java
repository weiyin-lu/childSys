package cn.edu.lntu.childsys.dto;

import cn.edu.lntu.childsys.common.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 课程查询条件DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "课程查询条件")
public class CourseQueryDTO extends PageQuery {
    
    @Schema(description = "课程名称关键字")
    private String name;
    
    @Schema(description = "课程分类ID")
    private Long categoryId;
    
    @Schema(description = "状态：0-停用，1-启用。参考字典：commonStatus", allowableValues = {"0", "1"})
    private Integer status;
    
    @Schema(description = "适用最小年龄")
    private Integer minAge;
    
    @Schema(description = "适用最大年龄")
    private Integer maxAge;
}
