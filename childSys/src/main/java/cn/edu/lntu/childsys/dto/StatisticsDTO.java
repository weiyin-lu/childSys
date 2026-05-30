package cn.edu.lntu.childsys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 统计数据DTO
 */
@Data
@Schema(description = "统计数据")
public class StatisticsDTO {

    /**
     * 会员增长趋势
     */
    @Data
    @Schema(description = "会员增长趋势数据")
    public static class MemberGrowthDTO {
        @Schema(description = "日期列表")
        private List<String> dates;
        
        @Schema(description = "新增会员数列表")
        private List<Integer> newMembers;
        
        @Schema(description = "累计会员数列表")
        private List<Integer> totalMembers;
    }

    /**
     * 会员状态分布
     */
    @Data
    @Schema(description = "会员状态分布")
    public static class MemberStatusDTO {
        @Schema(description = "状态名称列表")
        private List<String> statusNames;
        
        @Schema(description = "状态数量列表")
        private List<Integer> counts;
        
        @Schema(description = "状态占比列表(%)")
        private List<BigDecimal> percentages;
    }

    /**
     * 课程预约统计
     */
    @Data
    @Schema(description = "课程预约统计")
    public static class CourseBookingDTO {
        @Schema(description = "课程名称列表")
        private List<String> courseNames;
        
        @Schema(description = "预约次数列表")
        private List<Integer> bookingCounts;
        
        @Schema(description = "签到率列表(%)")
        private List<BigDecimal> checkInRates;
    }

    /**
     * 收入趋势
     */
    @Data
    @Schema(description = "收入趋势数据")
    public static class IncomeTrendDTO {
        @Schema(description = "日期列表")
        private List<String> dates;
        
        @Schema(description = "收入金额列表")
        private List<BigDecimal> amounts;
        
        @Schema(description = "收入来源分布")
        private Map<String, BigDecimal> sourceDistribution;
    }

    /**
     * 课时消耗统计
     */
    @Data
    @Schema(description = "课时消耗统计")
    public static class HourConsumptionDTO {
        @Schema(description = "课程分类名称列表")
        private List<String> categoryNames;
        
        @Schema(description = "消耗课时数列表")
        private List<Integer> consumedHours;
        
        @Schema(description = "平均每次消耗课时")
        private List<BigDecimal> avgHoursPerTime;
    }

    /**
     * 物资库存统计
     */
    @Data
    @Schema(description = "物资库存统计")
    public static class MaterialStockDTO {
        @Schema(description = "分类名称列表")
        private List<String> categoryNames;
        
        @Schema(description = "物资总数列表")
        private List<Integer> totalCounts;
        
        @Schema(description = "预警物资数列表")
        private List<Integer> warningCounts;
    }

    /**
     * 会员年龄分布
     */
    @Data
    @Schema(description = "会员年龄分布")
    public static class MemberAgeDTO {
        @Schema(description = "年龄段列表")
        private List<String> ageRanges;
        
        @Schema(description = "各年龄段人数")
        private List<Integer> counts;
    }

    /**
     * 每日预约时段分布
     */
    @Data
    @Schema(description = "每日预约时段分布")
    public static class BookingTimeDTO {
        @Schema(description = "时段列表")
        private List<String> timeSlots;
        
        @Schema(description = "各时段预约数")
        private List<Integer> bookingCounts;
    }
}
