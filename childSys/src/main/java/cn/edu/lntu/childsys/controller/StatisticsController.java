package cn.edu.lntu.childsys.controller;

import cn.edu.lntu.childsys.common.RequireLogin;
import cn.edu.lntu.childsys.common.Result;
import cn.edu.lntu.childsys.dto.StatisticsDTO;
import cn.edu.lntu.childsys.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * 统计控制器
 */
@RestController
@RequestMapping("/api/statistics")
@Tag(name = "数据统计", description = "图表统计数据分析接口")
@RequireLogin
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/member-growth")
    @Operation(summary = "会员增长趋势", description = "获取指定日期范围内的会员增长趋势数据，用于折线图展示")
    public Result<StatisticsDTO.MemberGrowthDTO> getMemberGrowth(
            @Parameter(description = "开始日期") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "结束日期") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(statisticsService.getMemberGrowth(startDate, endDate));
    }

    @GetMapping("/member-status")
    @Operation(summary = "会员状态分布", description = "获取会员状态分布数据，用于饼图展示")
    public Result<StatisticsDTO.MemberStatusDTO> getMemberStatusDistribution() {
        return Result.success(statisticsService.getMemberStatusDistribution());
    }

    @GetMapping("/member-age")
    @Operation(summary = "会员年龄分布", description = "获取会员年龄段分布数据，用于柱状图展示")
    public Result<StatisticsDTO.MemberAgeDTO> getMemberAgeDistribution() {
        return Result.success(statisticsService.getMemberAgeDistribution());
    }

    @GetMapping("/course-booking")
    @Operation(summary = "课程预约统计", description = "获取各课程的预约和签到统计数据，用于柱状图展示")
    public Result<StatisticsDTO.CourseBookingDTO> getCourseBookingStats(
            @Parameter(description = "开始日期") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "结束日期") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(statisticsService.getCourseBookingStats(startDate, endDate));
    }

    @GetMapping("/income-trend")
    @Operation(summary = "收入趋势", description = "获取收入趋势数据，用于折线图和饼图展示")
    public Result<StatisticsDTO.IncomeTrendDTO> getIncomeTrend(
            @Parameter(description = "开始日期") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "结束日期") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(statisticsService.getIncomeTrend(startDate, endDate));
    }

    @GetMapping("/hour-consumption")
    @Operation(summary = "课时消耗统计", description = "获取各课程分类的课时消耗数据，用于柱状图展示")
    public Result<StatisticsDTO.HourConsumptionDTO> getHourConsumptionStats(
            @Parameter(description = "开始日期") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "结束日期") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(statisticsService.getHourConsumptionStats(startDate, endDate));
    }

    @GetMapping("/material-stock")
    @Operation(summary = "物资库存统计", description = "获取各分类物资库存数据，用于柱状图展示")
    public Result<StatisticsDTO.MaterialStockDTO> getMaterialStockStats() {
        return Result.success(statisticsService.getMaterialStockStats());
    }

    @GetMapping("/booking-time")
    @Operation(summary = "预约时段分布", description = "获取每日各时段预约分布数据，用于热力图或柱状图展示")
    public Result<StatisticsDTO.BookingTimeDTO> getBookingTimeDistribution(
            @Parameter(description = "开始日期") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "结束日期") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(statisticsService.getBookingTimeDistribution(startDate, endDate));
    }
}
