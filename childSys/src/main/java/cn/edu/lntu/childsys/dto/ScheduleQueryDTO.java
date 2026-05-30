package cn.edu.lntu.childsys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * 排课查询条件DTO
 */
@Data
@Schema(description = "排课查询条件")
public class ScheduleQueryDTO {
    
    @Schema(description = "课程ID")
    private Long courseId;
    
    @Schema(description = "开始日期")
    private LocalDate startDate;
    
    @Schema(description = "结束日期")
    private LocalDate endDate;
    
    @Schema(description = "教练姓名")
    private String coachName;
    
    @Schema(description = "状态：0-取消，1-正常。参考字典：commonStatus", allowableValues = {"0", "1"})
    private Integer status;
}
