package cn.edu.lntu.childsys.controller;

import cn.edu.lntu.childsys.common.RequireLogin;
import cn.edu.lntu.childsys.common.RequireRole;
import cn.edu.lntu.childsys.common.Result;
import cn.edu.lntu.childsys.dto.SignInSheetDTO;
import cn.edu.lntu.childsys.service.SignInSheetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sign-in-sheet")
@Tag(name = "签到表", description = "签到表打印相关接口")
@RequireLogin
public class SignInSheetController {

    @Autowired
    private SignInSheetService signInSheetService;

    @GetMapping("/data/{scheduleId}")
    @Operation(summary = "获取签到表数据", description = "获取指定排课的签到表数据，供前端展示")
    public Result<SignInSheetDTO> getData(
            @Parameter(description = "排课ID") @PathVariable Long scheduleId) {
        SignInSheetDTO data = signInSheetService.getSignInSheetData(scheduleId);
        return Result.success(data);
    }

    @GetMapping("/pdf/{scheduleId}")
    @Operation(summary = "下载签到表PDF", description = "生成并下载签到表PDF文件，支持PDF虚拟打印。权限：ADMIN、COACH")
    @RequireRole({"ADMIN", "COACH"})
    public ResponseEntity<byte[]> downloadPdf(
            @Parameter(description = "排课ID") @PathVariable Long scheduleId) {
        byte[] pdf = signInSheetService.generateSignInSheetPdf(scheduleId);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, 
                    "attachment; filename=sign-in-sheet-" + scheduleId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
