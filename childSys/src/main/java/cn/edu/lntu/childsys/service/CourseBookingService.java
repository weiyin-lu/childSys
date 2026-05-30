package cn.edu.lntu.childsys.service;

import cn.edu.lntu.childsys.dto.CourseBookingDTO;
import cn.edu.lntu.childsys.entity.CourseBooking;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 课程预约服务接口
 */
public interface CourseBookingService extends IService<CourseBooking> {
    
    /**
     * 预约课程
     */
    CourseBookingDTO book(CourseBookingDTO dto);
    
    /**
     * 取消预约
     */
    void cancel(Long id, String reason);
    
    /**
     * 签到
     */
    void checkIn(Long id);
    
    /**
     * 标记缺席
     */
    void markAbsent(Long id);
    
    /**
     * 请假
     */
    void leave(Long id, String reason);
    
    /**
     * 获取预约详情
     */
    CourseBookingDTO getDetail(Long id);
    
    /**
     * 查询排课的所有预约
     */
    List<CourseBookingDTO> listByScheduleId(Long scheduleId);
    
    /**
     * 查询会员的所有预约
     */
    List<CourseBookingDTO> listByMemberId(Long memberId);
}
