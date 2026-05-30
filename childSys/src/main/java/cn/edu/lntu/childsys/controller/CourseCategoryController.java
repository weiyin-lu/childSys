package cn.edu.lntu.childsys.controller;

import cn.edu.lntu.childsys.common.RequireLogin;
import cn.edu.lntu.childsys.common.RequireRole;
import cn.edu.lntu.childsys.common.Result;
import cn.edu.lntu.childsys.dto.CourseCategoryDTO;
import cn.edu.lntu.childsys.service.CourseCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 课程分类控制器
 */
@RestController
@RequestMapping("/api/course-category")
@Tag(name = "课程分类", description = "课程分类管理相关接口")
@RequireLogin
public class CourseCategoryController {

    @Autowired
    private CourseCategoryService categoryService;

    @PostMapping
    @Operation(summary = "新增分类", description = "创建新的课程分类")
    @RequireRole("ADMIN")
    public Result<CourseCategoryDTO> add(@Valid @RequestBody CourseCategoryDTO dto) {
        CourseCategoryDTO result = categoryService.add(dto);
        return Result.success("创建成功", result);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新分类", description = "更新课程分类信息")
    @RequireRole("ADMIN")
    public Result<CourseCategoryDTO> update(
            @Parameter(description = "分类ID") @PathVariable Long id,
            @Valid @RequestBody CourseCategoryDTO dto) {
        dto.setId(id);
        CourseCategoryDTO result = categoryService.update(dto);
        return Result.success("更新成功", result);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除分类", description = "删除课程分类")
    @RequireRole("ADMIN")
    public Result<Void> delete(@Parameter(description = "分类ID") @PathVariable Long id) {
        categoryService.delete(id);
        return Result.success("删除成功");
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取分类详情", description = "获取课程分类详情")
    public Result<CourseCategoryDTO> getById(@Parameter(description = "分类ID") @PathVariable Long id) {
        CourseCategoryDTO result = categoryService.getDetail(id);
        if (result == null) {
            return Result.error("分类不存在");
        }
        return Result.success(result);
    }

    @GetMapping("/list")
    @Operation(summary = "查询所有分类", description = "获取所有课程分类列表")
    public Result<List<CourseCategoryDTO>> listAll() {
        List<CourseCategoryDTO> list = categoryService.listAll();
        return Result.success(list);
    }
}
