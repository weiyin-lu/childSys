package cn.edu.lntu.childsys.controller;

import cn.edu.lntu.childsys.common.PageResult;
import cn.edu.lntu.childsys.common.RequireLogin;
import cn.edu.lntu.childsys.common.RequireRole;
import cn.edu.lntu.childsys.common.Result;
import cn.edu.lntu.childsys.dto.MaterialDTO;
import cn.edu.lntu.childsys.service.MaterialService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/material")
@Tag(name = "物资档案", description = "物资档案管理相关接口")
@RequireLogin
public class MaterialController {

    @Autowired
    private MaterialService materialService;

    @PostMapping
    @Operation(summary = "新增物资", description = "创建新的物资档案。权限：ADMIN、STAFF")
    @RequireRole({"ADMIN", "STAFF"})
    public Result<MaterialDTO> add(@Valid @RequestBody MaterialDTO dto) {
        return Result.success("创建成功", materialService.add(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新物资", description = "更新物资档案信息。权限：ADMIN、STAFF")
    @RequireRole({"ADMIN", "STAFF"})
    public Result<MaterialDTO> update(
            @Parameter(description = "物资ID") @PathVariable Long id,
            @Valid @RequestBody MaterialDTO dto) {
        dto.setId(id);
        return Result.success("更新成功", materialService.update(dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除物资", description = "删除物资档案。权限：ADMIN")
    @RequireRole("ADMIN")
    public Result<Void> delete(@Parameter(description = "物资ID") @PathVariable Long id) {
        materialService.delete(id);
        return Result.success("删除成功");
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取物资详情", description = "获取物资档案详情")
    public Result<MaterialDTO> getById(@Parameter(description = "物资ID") @PathVariable Long id) {
        MaterialDTO result = materialService.getDetail(id);
        return result != null ? Result.success(result) : Result.error("物资不存在");
    }

    @GetMapping("/list")
    @Operation(summary = "查询所有物资", description = "查询所有启用的物资列表，用于下拉选择")
    public Result<List<MaterialDTO>> list() {
        return Result.success(materialService.listAll());
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询物资", description = "分页查询物资档案列表")
    public Result<PageResult<MaterialDTO>> page(
            @Parameter(description = "物资名称") @RequestParam(required = false) String name,
            @Parameter(description = "分类ID") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "状态：0-停用，1-启用。参考字典：commonStatus") @RequestParam(required = false) Integer status,
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size) {
        return Result.success(materialService.pageQuery(name, categoryId, status, current, size));
    }

    @GetMapping("/warning-stock")
    @Operation(summary = "库存预警", description = "获取库存低于预警值的物资列表")
    public Result<List<MaterialDTO>> listWarningStock() {
        return Result.success(materialService.listWarningStock());
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "变更物资状态", description = "启用或停用物资")
    public Result<Void> changeStatus(
            @Parameter(description = "物资ID") @PathVariable Long id,
            @Parameter(description = "状态：0-停用，1-启用。参考字典：commonStatus") @RequestParam Integer status) {
        materialService.changeStatus(id, status);
        return Result.success("状态变更成功");
    }
}
