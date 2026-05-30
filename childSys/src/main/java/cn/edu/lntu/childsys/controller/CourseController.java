package cn.edu.lntu.childsys.controller;

import cn.edu.lntu.childsys.common.PageResult;
import cn.edu.lntu.childsys.common.RequireRole;
import cn.edu.lntu.childsys.common.Result;
import cn.edu.lntu.childsys.dto.CourseDTO;
import cn.edu.lntu.childsys.dto.CourseQueryDTO;
import cn.edu.lntu.childsys.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 课程管理控制器
 */
@RestController
@RequestMapping("/api/course")
@Tag(name = "课程管理", description = "课程信息管理相关接口")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @PostMapping
    @Operation(summary = "新增课程", description = "创建新的课程")
    public Result<CourseDTO> add(@Valid @RequestBody CourseDTO dto) {
        CourseDTO result = courseService.add(dto);
        return Result.success("创建成功", result);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新课程", description = "更新课程信息")
    public Result<CourseDTO> update(
            @Parameter(description = "课程ID") @PathVariable Long id,
            @Valid @RequestBody CourseDTO dto) {
        dto.setId(id);
        CourseDTO result = courseService.update(dto);
        return Result.success("更新成功", result);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除课程", description = "删除课程。权限：ADMIN")
    @RequireRole("ADMIN")
    public Result<Void> delete(@Parameter(description = "课程ID") @PathVariable Long id) {
        courseService.delete(id);
        return Result.success("删除成功");
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取课程详情", description = "获取课程详细信息")
    public Result<CourseDTO> getById(@Parameter(description = "课程ID") @PathVariable Long id) {
        CourseDTO result = courseService.getDetail(id);
        if (result == null) {
            return Result.error("课程不存在");
        }
        return Result.success(result);
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询课程", description = "支持按名称、分类、状态等条件查询")
    public Result<PageResult<CourseDTO>> page(CourseQueryDTO queryDTO) {
        PageResult<CourseDTO> result = courseService.pageQuery(queryDTO);
        return Result.success(result);
    }

    @GetMapping("/list")
    @Operation(summary = "查询启用课程", description = "获取所有启用的课程列表")
    public Result<List<CourseDTO>> listEnabled() {
        List<CourseDTO> list = courseService.listEnabled();
        return Result.success(list);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "变更课程状态", description = "启用或停用课程")
    public Result<Void> changeStatus(
            @Parameter(description = "课程ID") @PathVariable Long id,
            @Parameter(description = "状态：0-停用，1-启用。参考字典：commonStatus") @RequestParam Integer status) {
        courseService.changeStatus(id, status);
        return Result.success("状态变更成功");
    }
}
