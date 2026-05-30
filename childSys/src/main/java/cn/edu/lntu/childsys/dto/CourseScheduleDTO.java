package cn.edu.lntu.childsys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 课程排课DTO
 */
@Data
@Schema(description = "课程排课DTO")
public class CourseScheduleDTO {
    
    @Schema(description = "排课ID")
    private Long id;
    
    @NotNull(message = "课程不能为空")
    @Schema(description = "课程ID", required = true)
    private Long courseId;
    
    @Schema(description = "课程名称")
    private String courseName;
    
    @NotNull(message = "上课日期不能为空")
    @Schema(description = "上课日期", required = true)
    private LocalDate classDate;
    
    @NotNull(message = "开始时间不能为空")
    @Schema(description = "开始时间", required = true)
    private LocalTime startTime;
    
    @Schema(description = "结束时间（根据课程时长自动计算，不传则由后端计算）")
    private LocalTime endTime;
    
    @Schema(description = "星期几（1-7）")
    private Integer weekDay;
    
    @Schema(description = "教练/老师姓名")
    private String coachName;
    
    @Schema(description = "教室/场地")
    private String classroom;
    
    @Schema(description = "状态：0-取消，1-正常。参考字典：commonStatus", allowableValues = {"0", "1"})
    private Integer status;
    
    @Schema(description = "已预约人数")
    private Integer bookedCount;
    
    @Schema(description = "最大容量")
    private Integer maxCapacity;
}
