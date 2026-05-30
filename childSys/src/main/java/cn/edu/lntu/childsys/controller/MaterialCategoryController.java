package cn.edu.lntu.childsys.controller;

import cn.edu.lntu.childsys.common.RequireLogin;
import cn.edu.lntu.childsys.common.RequireRole;
import cn.edu.lntu.childsys.common.Result;
import cn.edu.lntu.childsys.dto.MaterialCategoryDTO;
import cn.edu.lntu.childsys.service.MaterialCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/material-category")
@Tag(name = "物资分类", description = "物资分类管理相关接口")
@RequireLogin
public class MaterialCategoryController {

    @Autowired
    private MaterialCategoryService categoryService;

    @PostMapping
    @Operation(summary = "新增分类", description = "创建新的物资分类")
    @RequireRole("ADMIN")
    public Result<MaterialCategoryDTO> add(@Valid @RequestBody MaterialCategoryDTO dto) {
        return Result.success("创建成功", categoryService.add(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新分类", description = "更新物资分类信息")
    @RequireRole("ADMIN")
    public Result<MaterialCategoryDTO> update(
            @Parameter(description = "分类ID") @PathVariable Long id,
            @Valid @RequestBody MaterialCategoryDTO dto) {
        dto.setId(id);
        return Result.success("更新成功", categoryService.update(dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除分类", description = "删除物资分类")
    @RequireRole("ADMIN")
    public Result<Void> delete(@Parameter(description = "分类ID") @PathVariable Long id) {
        categoryService.delete(id);
        return Result.success("删除成功");
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取分类详情", description = "获取物资分类详情")
    public Result<MaterialCategoryDTO> getById(@Parameter(description = "分类ID") @PathVariable Long id) {
        MaterialCategoryDTO result = categoryService.getDetail(id);
        return result != null ? Result.success(result) : Result.error("分类不存在");
    }

    @GetMapping("/list")
    @Operation(summary = "查询所有分类", description = "获取所有物资分类列表")
    public Result<List<MaterialCategoryDTO>> listAll() {
        return Result.success(categoryService.listAll());
    }

    @GetMapping("/enabled")
    @Operation(summary = "查询启用分类", description = "获取所有启用的物资分类列表（供前端下拉框使用）")
    public Result<List<MaterialCategoryDTO>> listEnabled() {
        return Result.success(categoryService.listEnabled());
    }
}
