package cn.edu.lntu.childsys.controller;

import cn.edu.lntu.childsys.common.RequireLogin;
import cn.edu.lntu.childsys.common.RequireRole;
import cn.edu.lntu.childsys.common.Result;
import cn.edu.lntu.childsys.dto.CourseScheduleDTO;
import cn.edu.lntu.childsys.dto.ScheduleQueryDTO;
import cn.edu.lntu.childsys.service.CourseScheduleService;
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
 * 课程排课控制器
 */
@RestController
@RequestMapping("/api/course-schedule")
@Tag(name = "课程排课", description = "课程排课管理相关接口")
@RequireLogin
public class CourseScheduleController {

    @Autowired
    private CourseScheduleService scheduleService;

    @PostMapping
    @Operation(summary = "新增排课", description = "创建新的课程排课")
    @RequireRole({"ADMIN", "STAFF"})
    public Result<CourseScheduleDTO> add(@Valid @RequestBody CourseScheduleDTO dto) {
        CourseScheduleDTO result = scheduleService.add(dto);
        return Result.success("创建成功", result);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新排课", description = "更新课程排课信息")
    @RequireRole({"ADMIN", "STAFF"})
    public Result<CourseScheduleDTO> update(
            @Parameter(description = "排课ID") @PathVariable Long id,
            @Valid @RequestBody CourseScheduleDTO dto) {
        dto.setId(id);
        CourseScheduleDTO result = scheduleService.update(dto);
        return Result.success("更新成功", result);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除排课", description = "删除课程排课")
    @RequireRole("ADMIN")
    public Result<Void> delete(@Parameter(description = "排课ID") @PathVariable Long id) {
        scheduleService.delete(id);
        return Result.success("删除成功");
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取排课详情", description = "获取课程排课详细信息")
    public Result<CourseScheduleDTO> getById(@Parameter(description = "排课ID") @PathVariable Long id) {
        CourseScheduleDTO result = scheduleService.getDetail(id);
        if (result == null) {
            return Result.error("排课不存在");
        }
        return Result.success(result);
    }

    @GetMapping("/date-range")
    @Operation(summary = "查询日期范围排课", description = "查询指定日期范围内的所有排课（日历视图）")
    public Result<List<CourseScheduleDTO>> listByDateRange(
            @Parameter(description = "开始日期") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<CourseScheduleDTO> list = scheduleService.listByDateRange(startDate, endDate);
        return Result.success(list);
    }

    @GetMapping("/course/{courseId}")
    @Operation(summary = "查询课程排课", description = "查询指定课程的所有排课")
    public Result<List<CourseScheduleDTO>> listByCourseId(
            @Parameter(description = "课程ID") @PathVariable Long courseId) {
        List<CourseScheduleDTO> list = scheduleService.listByCourseId(courseId);
        return Result.success(list);
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "取消排课", description = "取消课程排课")
    @RequireRole({"ADMIN", "STAFF"})
    public Result<Void> cancel(@Parameter(description = "排课ID") @PathVariable Long id) {
        scheduleService.cancel(id);
        return Result.success("取消成功");
    }

    @PostMapping("/copy-last-week")
    @Operation(summary = "复制上周课表", description = "复制上周的排课到指定周")
    @RequireRole("ADMIN")
    public Result<Integer> copyLastWeek(
            @Parameter(description = "目标周开始日期（周一）") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate targetWeekStart) {
        int count = scheduleService.copyLastWeekSchedule(targetWeekStart);
        return Result.success("成功复制" + count + "条排课", count);
    }
}
