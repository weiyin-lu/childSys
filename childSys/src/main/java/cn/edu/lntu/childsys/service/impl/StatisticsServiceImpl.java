package cn.edu.lntu.childsys.service.impl;

import cn.edu.lntu.childsys.dto.StatisticsDTO;
import cn.edu.lntu.childsys.mapper.*;
import cn.edu.lntu.childsys.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 统计服务实现
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private MemberMapper memberMapper;
    
    @Autowired
    private MemberStatusLogMapper statusLogMapper;
    
    @Autowired
    private CourseBookingMapper bookingMapper;
    
    @Autowired
    private CourseHourMapper courseHourMapper;
    
    @Autowired
    private MaterialMapper materialMapper;
    
    @Autowired
    private MaterialCategoryMapper materialCategoryMapper;
    
    @Autowired
    private CourseMapper courseMapper;

    @Override
    public StatisticsDTO.MemberGrowthDTO getMemberGrowth(LocalDate startDate, LocalDate endDate) {
        StatisticsDTO.MemberGrowthDTO dto = new StatisticsDTO.MemberGrowthDTO();
        List<String> dates = new ArrayList<>();
        List<Integer> newMembers = new ArrayList<>();
        List<Integer> totalMembers = new ArrayList<>();
        
        long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        int cumulativeCount = 0;
        
        for (int i = 0; i < days; i++) {
            LocalDate date = startDate.plusDays(i);
            dates.add(date.toString());
            
            // 查询当日新增会员数
            Integer count = memberMapper.countNewMembersByDate(date);
            newMembers.add(count);
            
            cumulativeCount += count;
            totalMembers.add(cumulativeCount);
        }
        
        dto.setDates(dates);
        dto.setNewMembers(newMembers);
        dto.setTotalMembers(totalMembers);
        return dto;
    }

    @Override
    public StatisticsDTO.MemberStatusDTO getMemberStatusDistribution() {
        StatisticsDTO.MemberStatusDTO dto = new StatisticsDTO.MemberStatusDTO();
        
        String[] statusNames = {"意向客户", "体验会员", "正式会员", "暂停会员", "已退会"};
        Integer[] statusCodes = {0, 1, 2, 3, 4};
        
        List<String> names = new ArrayList<>();
        List<Integer> counts = new ArrayList<>();
        List<BigDecimal> percentages = new ArrayList<>();
        
        long total = memberMapper.selectCount(null);
        
        for (int i = 0; i < statusCodes.length; i++) {
            Long countLong = memberMapper.countByStatus(statusCodes[i]);
            Integer count = countLong != null ? countLong.intValue() : 0;
            if (count > 0 || total > 0) {
                names.add(statusNames[i]);
                counts.add(count);
                BigDecimal percentage = total > 0 
                    ? BigDecimal.valueOf(count * 100.0 / total).setScale(2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
                percentages.add(percentage);
            }
        }
        
        dto.setStatusNames(names);
        dto.setCounts(counts);
        dto.setPercentages(percentages);
        return dto;
    }

    @Override
    public StatisticsDTO.MemberAgeDTO getMemberAgeDistribution() {
        StatisticsDTO.MemberAgeDTO dto = new StatisticsDTO.MemberAgeDTO();
        
        String[] ageRanges = {"3-5岁", "6-8岁", "9-11岁", "12-14岁", "15岁以上"};
        Integer[] minAges = {3, 6, 9, 12, 15};
        Integer[] maxAges = {5, 8, 11, 14, 99};
        
        List<String> ranges = new ArrayList<>();
        List<Integer> counts = new ArrayList<>();
        
        for (int i = 0; i < ageRanges.length; i++) {
            Integer count = memberMapper.countByAgeRange(minAges[i], maxAges[i]);
            if (count > 0) {
                ranges.add(ageRanges[i]);
                counts.add(count);
            }
        }
        
        dto.setAgeRanges(ranges);
        dto.setCounts(counts);
        return dto;
    }

    @Override
    public StatisticsDTO.CourseBookingDTO getCourseBookingStats(LocalDate startDate, LocalDate endDate) {
        StatisticsDTO.CourseBookingDTO dto = new StatisticsDTO.CourseBookingDTO();
        
        List<String> courseNames = new ArrayList<>();
        List<Integer> bookingCounts = new ArrayList<>();
        List<BigDecimal> checkInRates = new ArrayList<>();
        
        // 获取课程预约统计
        List<Map<String, Object>> bookingStats = courseMapper.selectCourseBookingStats();
        
        // 获取课程签到统计
        Map<Long, Integer> checkInMap = new HashMap<>();
        List<Map<String, Object>> checkInStats = courseMapper.selectCourseCheckInStats();
        for (Map<String, Object> stat : checkInStats) {
            Long courseId = ((Number) stat.get("courseId")).longValue();
            Integer checkInCount = ((Number) stat.get("checkInCount")).intValue();
            checkInMap.put(courseId, checkInCount);
        }
        
        for (Map<String, Object> stat : bookingStats) {
            String courseName = (String) stat.get("courseName");
            Integer bookingCount = ((Number) stat.get("bookingCount")).intValue();
            Long courseId = ((Number) stat.get("courseId")).longValue();
            
            if (bookingCount > 0) {
                courseNames.add(courseName);
                bookingCounts.add(bookingCount);
                
                // 计算签到率
                Integer checkInCount = checkInMap.getOrDefault(courseId, 0);
                BigDecimal rate = bookingCount > 0 
                    ? BigDecimal.valueOf(checkInCount * 100.0 / bookingCount).setScale(1, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
                checkInRates.add(rate);
            }
        }
        
        dto.setCourseNames(courseNames);
        dto.setBookingCounts(bookingCounts);
        dto.setCheckInRates(checkInRates);
        return dto;
    }

    @Override
    public StatisticsDTO.IncomeTrendDTO getIncomeTrend(LocalDate startDate, LocalDate endDate) {
        StatisticsDTO.IncomeTrendDTO dto = new StatisticsDTO.IncomeTrendDTO();
        List<String> dates = new ArrayList<>();
        List<BigDecimal> amounts = new ArrayList<>();
        
        long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        
        for (int i = 0; i < days; i++) {
            LocalDate date = startDate.plusDays(i);
            dates.add(date.toString());
            
            BigDecimal amount = courseHourMapper.sumIncomeByDate(date);
            amounts.add(amount != null ? amount : BigDecimal.ZERO);
        }
        
        dto.setDates(dates);
        dto.setAmounts(amounts);
        
        // 收入来源分布（简化）
        Map<String, BigDecimal> sourceDist = new HashMap<>();
        sourceDist.put("课时购买", courseHourMapper.sumIncomeByType(1)); // 购买
        dto.setSourceDistribution(sourceDist);
        
        return dto;
    }

    @Override
    public StatisticsDTO.HourConsumptionDTO getHourConsumptionStats(LocalDate startDate, LocalDate endDate) {
        StatisticsDTO.HourConsumptionDTO dto = new StatisticsDTO.HourConsumptionDTO();
        
        List<String> categoryNames = new ArrayList<>();
        List<Integer> consumedHours = new ArrayList<>();
        List<BigDecimal> avgHoursPerTime = new ArrayList<>();
        
        // 获取各课程分类的课时消耗
        List<Map<String, Object>> consumptionStats = courseHourMapper.selectHourConsumptionByCategory();
        
        for (Map<String, Object> stat : consumptionStats) {
            String categoryName = (String) stat.get("categoryName");
            Integer hours = ((Number) stat.get("consumedHours")).intValue();
            
            if (hours > 0) {
                categoryNames.add(categoryName);
                consumedHours.add(hours);
                // 平均每次消耗默认为1课时
                avgHoursPerTime.add(BigDecimal.ONE);
            }
        }
        
        dto.setCategoryNames(categoryNames);
        dto.setConsumedHours(consumedHours);
        dto.setAvgHoursPerTime(avgHoursPerTime);
        return dto;
    }

    @Override
    public StatisticsDTO.MaterialStockDTO getMaterialStockStats() {
        StatisticsDTO.MaterialStockDTO dto = new StatisticsDTO.MaterialStockDTO();
        
        List<String> categoryNames = new ArrayList<>();
        List<Integer> totalCounts = new ArrayList<>();
        List<Integer> warningCounts = new ArrayList<>();
        
        // 获取所有分类
        List<Map<String, Object>> categories = materialCategoryMapper.selectAllForStats();
        
        for (Map<String, Object> category : categories) {
            Long categoryId = ((Number) category.get("id")).longValue();
            String name = (String) category.get("name");
            
            Integer total = materialMapper.countByCategory(categoryId);
            Integer warning = materialMapper.countWarningByCategory(categoryId);
            
            if (total > 0) {
                categoryNames.add(name);
                totalCounts.add(total);
                warningCounts.add(warning);
            }
        }
        
        dto.setCategoryNames(categoryNames);
        dto.setTotalCounts(totalCounts);
        dto.setWarningCounts(warningCounts);
        return dto;
    }

    @Override
    public StatisticsDTO.BookingTimeDTO getBookingTimeDistribution(LocalDate startDate, LocalDate endDate) {
        StatisticsDTO.BookingTimeDTO dto = new StatisticsDTO.BookingTimeDTO();
        
        // 定义时段顺序
        String[] defaultSlots = {"08:00-10:00", "10:00-12:00", "14:00-16:00", "16:00-18:00", "18:00-20:00", "其他时段"};
        Map<String, Integer> slotCountMap = new LinkedHashMap<>();
        for (String slot : defaultSlots) {
            slotCountMap.put(slot, 0);
        }
        
        // 获取时段分布数据
        List<Map<String, Object>> timeStats = bookingMapper.selectBookingTimeDistribution();
        for (Map<String, Object> stat : timeStats) {
            String timeSlot = (String) stat.get("timeSlot");
            Integer count = ((Number) stat.get("bookingCount")).intValue();
            slotCountMap.put(timeSlot, count);
        }
        
        // 移除"其他时段"如果没有数据
        if (slotCountMap.get("其他时段") == 0) {
            slotCountMap.remove("其他时段");
        }
        
        dto.setTimeSlots(new ArrayList<>(slotCountMap.keySet()));
        dto.setBookingCounts(new ArrayList<>(slotCountMap.values()));
        return dto;
    }
}
