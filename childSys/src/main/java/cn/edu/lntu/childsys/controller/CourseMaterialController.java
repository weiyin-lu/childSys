package cn.edu.lntu.childsys.controller;

import cn.edu.lntu.childsys.common.RequireLogin;
import cn.edu.lntu.childsys.common.RequireRole;
import cn.edu.lntu.childsys.common.Result;
import cn.edu.lntu.childsys.dto.CourseMaterialDTO;
import cn.edu.lntu.childsys.service.CourseMaterialService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/course-material")
@Tag(name = "课程物资", description = "课程物资关联管理相关接口")
@RequireLogin
public class CourseMaterialController {

    @Autowired
    private CourseMaterialService courseMaterialService;

    @PostMapping
    @Operation(summary = "添加课程物资", description = "为课程添加所需物资。权限：ADMIN、STAFF")
    @RequireRole({"ADMIN", "STAFF"})
    public Result<CourseMaterialDTO> add(@Valid @RequestBody CourseMaterialDTO dto) {
        return Result.success("添加成功", courseMaterialService.add(dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除课程物资", description = "删除课程物资关联。权限：ADMIN")
    @RequireRole("ADMIN")
    public Result<Void> delete(@Parameter(description = "关联ID") @PathVariable Long id) {
        courseMaterialService.delete(id);
        return Result.success("删除成功");
    }

    @GetMapping("/course/{courseId}")
    @Operation(summary = "查询课程物资清单", description = "获取指定课程所需的物资清单")
    public Result<List<CourseMaterialDTO>> listByCourseId(
            @Parameter(description = "课程ID") @PathVariable Long courseId) {
        return Result.success(courseMaterialService.listByCourseId(courseId));
    }

    @GetMapping("/material/{materialId}")
    @Operation(summary = "查询物资使用课程", description = "获取使用该物资的所有课程")
    public Result<List<CourseMaterialDTO>> listByMaterialId(
            @Parameter(description = "物资ID") @PathVariable Long materialId) {
        return Result.success(courseMaterialService.listByMaterialId(materialId));
    }
}
