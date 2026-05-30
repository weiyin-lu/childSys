package cn.edu.lntu.childsys.service;

import cn.edu.lntu.childsys.dto.CourseHourDTO;
import cn.edu.lntu.childsys.dto.MemberHoursDetailDTO;
import cn.edu.lntu.childsys.common.PageResult;
import cn.edu.lntu.childsys.entity.CourseHour;
import com.baomidou.mybatisplus.extension.service.IService;

import java.time.LocalDate;
import java.util.List;

/**
 * 课时记录服务接口
 */
public interface CourseHourService extends IService<CourseHour> {
    
    /**
     * 购买课时
     */
    void purchaseHours(CourseHourDTO dto);
    
    /**
     * 消耗课时（上课签到时调用）
     */
    void consumeHours(Long memberId, Integer hours, Long bookingId);
    
    /**
     * 返还课时（取消课程时调用）
     */
    void refundHours(Long memberId, Integer hours, Long bookingId, String reason);
    
    /**
     * 查询会员的课时记录
     */
    List<CourseHourDTO> getMemberHours(Long memberId);
    
    /**
     * 获取会员剩余课时
     */
    Integer getRemainingHours(Long memberId);
    
    /**
     * 查询会员课时明细（带余额计算）
     */
    List<MemberHoursDetailDTO> getMemberHoursDetail(Long memberId);
    
    /**
     * 分页查询所有课时变动记录
     * @param memberId 会员ID（可选）
     * @param recordType 记录类型（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @param current 当前页
     * @param size 每页大小
     * @return 分页结果
     */
    PageResult<CourseHourDTO> pageQuery(Long memberId, Integer recordType, 
                                        LocalDate startDate, LocalDate endDate,
                                        Integer current, Integer size);
}
