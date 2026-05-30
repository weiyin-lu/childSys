package cn.edu.lntu.childsys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * 签到表DTO
 */
@Data
@Schema(description = "签到表DTO")
public class SignInSheetDTO {
    
    @Schema(description = "排课ID")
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
    
    @Schema(description = "教练")
    private String coachName;
    
    @Schema(description = "预约学员列表")
    private List<SignInMemberDTO> members;
    
    @Data
    @Schema(description = "签到学员信息")
    public static class SignInMemberDTO {
        
        @Schema(description = "预约ID")
        private Long bookingId;
        
        @Schema(description = "会员ID")
        private Long memberId;
        
        @Schema(description = "会员姓名")
        private String memberName;
        
        @Schema(description = "会员编号")
        private String memberNo;
        
        @Schema(description = "签到状态：0-未签到，1-已签到，2-请假，3-缺席")
        private Integer status;
        
        @Schema(description = "家长电话")
        private String parentPhone;
    }
}
