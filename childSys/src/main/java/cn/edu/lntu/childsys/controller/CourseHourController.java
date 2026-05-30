package cn.edu.lntu.childsys.controller;

import cn.edu.lntu.childsys.common.RequireLogin;
import cn.edu.lntu.childsys.common.RequireRole;
import cn.edu.lntu.childsys.common.Result;
import cn.edu.lntu.childsys.dto.CourseHourDTO;
import cn.edu.lntu.childsys.dto.MemberHoursDetailDTO;
import cn.edu.lntu.childsys.common.PageResult;
import cn.edu.lntu.childsys.service.CourseHourService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 课时管理控制器
 */
@RestController
@RequestMapping("/api/course-hour")
@Tag(name = "课时管理", description = "会员课时购买、消耗、查询相关接口")
@RequireLogin
public class CourseHourController {

    @Autowired
    private CourseHourService courseHourService;

    /**
     * 购买课时
     */
    @PostMapping("/purchase")
    @Operation(summary = "购买课时", description = "为会员购买课时。权限：ADMIN、STAFF")
    @RequireRole({"ADMIN", "STAFF"})
    public Result<Void> purchase(@Valid @RequestBody CourseHourDTO dto) {
        courseHourService.purchaseHours(dto);
        return Result.success("购买成功");
    }

    /**
     * 查询会员课时记录
     */
    @GetMapping("/member/{memberId}")
    @Operation(summary = "查询课时记录", description = "查询指定会员的课时变动记录")
    public Result<List<CourseHourDTO>> getMemberHours(
            @Parameter(description = "会员ID") @PathVariable Long memberId) {
        List<CourseHourDTO> list = courseHourService.getMemberHours(memberId);
        return Result.success(list);
    }

    /**
     * 获取会员剩余课时
     */
    @GetMapping("/remaining/{memberId}")
    @Operation(summary = "获取剩余课时", description = "获取会员当前剩余课时数")
    public Result<Integer> getRemainingHours(
            @Parameter(description = "会员ID") @PathVariable Long memberId) {
        Integer hours = courseHourService.getRemainingHours(memberId);
        return Result.success(hours);
    }

    @GetMapping("/detail/{memberId}")
    @Operation(summary = "获取课时明细", description = "获取会员课时变动明细（带余额）")
    public Result<List<MemberHoursDetailDTO>> getMemberHoursDetail(
            @Parameter(description = "会员ID") @PathVariable Long memberId) {
        return Result.success(courseHourService.getMemberHoursDetail(memberId));
    }
    
    /**
     * 分页查询所有课时变动记录
     */
    @GetMapping("/list")
    @Operation(summary = "查询课时变动记录", description = "分页查询所有课时变动记录，支持按会员、类型、日期筛选")
    @RequireRole({"ADMIN", "STAFF"})
    public Result<PageResult<CourseHourDTO>> pageQuery(
            @Parameter(description = "会员ID") @RequestParam(required = false) Long memberId,
            @Parameter(description = "记录类型：1-购买，2-消耗，3-返还") @RequestParam(required = false) Integer recordType,
            @Parameter(description = "开始日期") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(courseHourService.pageQuery(memberId, recordType, startDate, endDate, current, size));
    }
}
