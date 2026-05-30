package cn.edu.lntu.childsys.controller;

import cn.edu.lntu.childsys.common.RequireLogin;
import cn.edu.lntu.childsys.common.RequireRole;
import cn.edu.lntu.childsys.common.Result;
import cn.edu.lntu.childsys.dto.CourseBookingDTO;
import cn.edu.lntu.childsys.service.CourseBookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 课程预约控制器
 */
@RestController
@RequestMapping("/api/course-booking")
@Tag(name = "课程预约", description = "课程预约、签到、取消相关接口")
@RequireLogin
public class CourseBookingController {

    @Autowired
    private CourseBookingService bookingService;

    @PostMapping
    @Operation(summary = "预约课程", description = "会员预约课程")
    public Result<CourseBookingDTO> book(@Valid @RequestBody CourseBookingDTO dto) {
        CourseBookingDTO result = bookingService.book(dto);
        return Result.success("预约成功", result);
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "取消预约", description = "取消课程预约，自动返还课时")
    public Result<Void> cancel(
            @Parameter(description = "预约ID") @PathVariable Long id,
            @Parameter(description = "取消原因") @RequestParam(required = false) String reason) {
        bookingService.cancel(id, reason);
        return Result.success("取消成功");
    }

    @PutMapping("/{id}/check-in")
    @Operation(summary = "上课签到", description = "会员上课签到。权限：ADMIN、COACH")
    @RequireRole({"ADMIN", "COACH"})
    public Result<Void> checkIn(@Parameter(description = "预约ID") @PathVariable Long id) {
        bookingService.checkIn(id);
        return Result.success("签到成功");
    }

    @PutMapping("/{id}/absent")
    @Operation(summary = "标记缺席", description = "标记会员缺席。权限：ADMIN、COACH")
    @RequireRole({"ADMIN", "COACH"})
    public Result<Void> markAbsent(@Parameter(description = "预约ID") @PathVariable Long id) {
        bookingService.markAbsent(id);
        return Result.success("标记缺席成功");
    }

    @PutMapping("/{id}/leave")
    @Operation(summary = "请假", description = "会员请假，自动返还课时")
    public Result<Void> leave(
            @Parameter(description = "预约ID") @PathVariable Long id,
            @Parameter(description = "请假原因") @RequestParam String reason) {
        bookingService.leave(id, reason);
        return Result.success("请假成功");
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取预约详情", description = "获取课程预约详情")
    public Result<CourseBookingDTO> getById(@Parameter(description = "预约ID") @PathVariable Long id) {
        CourseBookingDTO result = bookingService.getDetail(id);
        if (result == null) {
            return Result.error("预约不存在");
        }
        return Result.success(result);
    }

    @GetMapping("/schedule/{scheduleId}")
    @Operation(summary = "查询排课预约", description = "查询指定排课的所有预约")
    public Result<List<CourseBookingDTO>> listByScheduleId(
            @Parameter(description = "排课ID") @PathVariable Long scheduleId) {
        List<CourseBookingDTO> list = bookingService.listByScheduleId(scheduleId);
        return Result.success(list);
    }

    @GetMapping("/member/{memberId}")
    @Operation(summary = "查询会员预约", description = "查询指定会员的所有预约")
    public Result<List<CourseBookingDTO>> listByMemberId(
            @Parameter(description = "会员ID") @PathVariable Long memberId) {
        List<CourseBookingDTO> list = bookingService.listByMemberId(memberId);
        return Result.success(list);
    }
}
