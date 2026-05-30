package cn.edu.lntu.childsys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 课程预约DTO
 */
@Data
@Schema(description = "课程预约DTO")
public class CourseBookingDTO {
    
    @Schema(description = "预约ID")
    private Long id;
    
    @NotNull(message = "排课不能为空")
    @Schema(description = "排课ID", required = true)
    private Long scheduleId;
    
    @Schema(description = "课程名称")
    private String courseName;
    
    @Schema(description = "上课日期")
    private LocalDate classDate;
    
    @Schema(description = "开始时间")
    private LocalTime startTime;
    
    @Schema(description = "结束时间")
    private LocalTime endTime;
    
    @Schema(description = "教室")
    private String classroom;
    
    @NotNull(message = "会员不能为空")
    @Schema(description = "会员ID", required = true)
    private Long memberId;
    
    @Schema(description = "会员姓名")
    private String memberName;
    
    @Schema(description = "预约状态：0-已取消，1-已预约，2-已签到，3-缺席，4-请假。参考字典：bookingStatus", allowableValues = {"0", "1", "2", "3", "4"})
    private Integer status;
    
    @Schema(description = "消耗课时数")
    private Integer consumeHours;
    
    @Schema(description = "取消/请假原因")
    private String cancelReason;
    
    @Schema(description = "是否候补：0-正常预约，1-候补。参考字典：yesNo", allowableValues = {"0", "1"})
    private Integer isWaitlist;
    
    @Schema(description = "候补顺序号")
    private Integer waitlistOrder;
}
