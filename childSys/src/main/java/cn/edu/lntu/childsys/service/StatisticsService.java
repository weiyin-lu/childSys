package cn.edu.lntu.childsys.service;

import cn.edu.lntu.childsys.dto.StatisticsDTO;

import java.time.LocalDate;

/**
 * 统计服务接口
 */
public interface StatisticsService {

    /**
     * 获取会员增长趋势
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 会员增长趋势数据
     */
    StatisticsDTO.MemberGrowthDTO getMemberGrowth(LocalDate startDate, LocalDate endDate);

    /**
     * 获取会员状态分布
     * @return 会员状态分布数据
     */
    StatisticsDTO.MemberStatusDTO getMemberStatusDistribution();

    /**
     * 获取会员年龄分布
     * @return 会员年龄分布数据
     */
    StatisticsDTO.MemberAgeDTO getMemberAgeDistribution();

    /**
     * 获取课程预约统计
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 课程预约统计数据
     */
    StatisticsDTO.CourseBookingDTO getCourseBookingStats(LocalDate startDate, LocalDate endDate);

    /**
     * 获取收入趋势
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 收入趋势数据
     */
    StatisticsDTO.IncomeTrendDTO getIncomeTrend(LocalDate startDate, LocalDate endDate);

    /**
     * 获取课时消耗统计
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 课时消耗统计数据
     */
    StatisticsDTO.HourConsumptionDTO getHourConsumptionStats(LocalDate startDate, LocalDate endDate);

    /**
     * 获取物资库存统计
     * @return 物资库存统计数据
     */
    StatisticsDTO.MaterialStockDTO getMaterialStockStats();

    /**
     * 获取每日预约时段分布
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 预约时段分布数据
     */
    StatisticsDTO.BookingTimeDTO getBookingTimeDistribution(LocalDate startDate, LocalDate endDate);
}
