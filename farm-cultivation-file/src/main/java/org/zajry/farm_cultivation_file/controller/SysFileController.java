package org.zajry.farm_cultivation_file.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_file.domain.FileBindRequest;
import org.zajry.farm_cultivation_file.domain.SysFileRecord;
import org.zajry.farm_cultivation_file.service.ISysFileService;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 文件存储Controller
 */
@RestController
@RequestMapping("/file")
public class SysFileController {

    private final String uploadDir = "D:/develop/java/FarmCultivation/uploads/";

    @Autowired
    private ISysFileService fileService;

    @PostMapping("/upload")
    public Result<SysFileRecord> upload(@RequestParam("file") MultipartFile file,
                                        @RequestParam(value = "bizType", required = false) String bizType,
                                        @RequestParam(value = "bizId", required = false) Long bizId,
                                        @RequestParam(value = "bizSubType", required = false) String bizSubType,
                                        @RequestParam(value = "uploadUserId", required = false) Long uploadUserId,
                                        @RequestParam(value = "uploadUserName", required = false) String uploadUserName) {
        try {
            return Result.success(fileService.upload(file, bizType, bizId, bizSubType, uploadUserId, uploadUserName));
        } catch (IOException e) {
            return Result.error("上传失败: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/archive")
    public Result<SysFileRecord> archive(@RequestBody SysFileRecord fileRecord,
                                         @RequestParam(value = "bizId", required = false) Long bizId,
                                         @RequestParam(value = "bizSubType", required = false) String bizSubType) {
        try {
            return Result.success(fileService.archive(fileRecord, bizId, bizSubType));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/list")
    public Result<List<SysFileRecord>> list(SysFileRecord query) {
        return Result.success(fileService.selectFileList(query));
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        List<SysFileRecord> list = fileService.selectFileList(new SysFileRecord());
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", list.size());
        stats.put("totalSize", list.stream()
                .filter(item -> item.getFileSize() != null)
                .mapToLong(SysFileRecord::getFileSize)
                .sum());
        stats.put("byBizType", list.stream().collect(Collectors.groupingBy(
                item -> item.getBizType() == null || item.getBizType().isEmpty() ? "unbound" : item.getBizType(),
                Collectors.counting()
        )));
        return Result.success(stats);
    }

    @GetMapping("/{fileId}")
    public Result<SysFileRecord> getInfo(@PathVariable("fileId") Long fileId) {
        return Result.success(fileService.selectFileById(fileId));
    }

    @DeleteMapping("/{fileIds}")
    public Result<Integer> remove(@PathVariable Long[] fileIds) {
        int rows = 0;
        for (Long fileId : fileIds) {
            rows += fileService.deleteFileById(fileId);
        }
        return Result.success(rows);
    }

    @GetMapping("/biz/list")
    public Result<List<SysFileRecord>> bizList(@RequestParam("bizType") String bizType, @RequestParam("bizId") Long bizId) {
        return Result.success(fileService.selectFilesByBiz(bizType, bizId));
    }

    @PostMapping("/biz/bind")
    public Result<Integer> bind(@RequestBody FileBindRequest request) {
        return Result.success(fileService.bindFiles(request));
    }

    @GetMapping("/download/{fileName}")
    public void download(@PathVariable String fileName, HttpServletResponse response) {
        File file = new File(uploadDir + fileName);
        if (!file.exists()) {
            try {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "文件不存在: " + fileName);
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        try (FileInputStream fis = new FileInputStream(file);
             OutputStream os = response.getOutputStream()) {
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, "UTF-8"));

            byte[] b = new byte[1024];
            int len;
            while ((len = fis.read(b)) != -1) {
                os.write(b, 0, len);
            }
            os.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
