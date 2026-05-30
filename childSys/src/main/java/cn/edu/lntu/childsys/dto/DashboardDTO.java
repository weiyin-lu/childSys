package cn.edu.lntu.childsys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 首页统计DTO
 */
@Data
@Schema(description = "首页统计数据")
public class DashboardDTO {
    
    @Schema(description = "会员总数")
    private Long totalMembers;
    
    @Schema(description = "今日课程数")
    private Long todayCourses;
    
    @Schema(description = "库存预警数")
    private Long stockWarning;
    
    @Schema(description = "课时预警数")
    private Long hourWarning;
    
    @Schema(description = "本月收入")
    private java.math.BigDecimal monthIncome;
    
    @Schema(description = "正式会员数")
    private Long formalMembers;
    
    @Schema(description = "体验会员数")
    private Long trialMembers;
    
    @Schema(description = "今日预约数")
    private Long todayBookings;
    
    @Schema(description = "待处理维修申请")
    private Long pendingRepairs;
}
