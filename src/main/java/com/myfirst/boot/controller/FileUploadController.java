package com.myfirst.boot.controller;

import com.myfirst.boot.common.result.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.*;

@RestController
@RequestMapping("/system/file")
@Api(tags = "文件上传")
public class FileUploadController {

    @Value("${upload.local-path}")
    private String uploadPath;

    @Value("${upload.prefix}")
    private String prefix;

    // 允许上传的文件后缀
    private static final List<String> ALLOW_SUFFIX = Arrays.asList("jpg", "png", "jpeg", "gif", "pdf", "doc", "docx");

    /**
     * 单文件上传
     */
    @ApiOperation("单文件上传")
    @PostMapping("/upload")
    public R<String> upload(@RequestParam("file") MultipartFile file) {
        // 1. 判断文件是否为空
        if (file.isEmpty()) {
            return R.fail(500,"文件不能为空");
        }

        // 2. 获取原始文件名、后缀
        String originalFilename = file.getOriginalFilename();
        String suffix = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        if (!ALLOW_SUFFIX.contains(suffix)) {
            return R.fail(500,"不支持该文件类型：" + suffix);
        }

        try {
            // 3. 按日期分文件夹存储
            String dateDir = new SimpleDateFormat("yyyyMMdd").format(new Date());
            File dir = new File(uploadPath + dateDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 4. UUID重命名防止重名
            String newFileName = UUID.randomUUID() + "." + suffix;
            File targetFile = new File(dir, newFileName);

            // 5. 写入本地
            file.transferTo(targetFile);

            // 6. 返回可访问URL
            String url = prefix + "/" + dateDir + "/" + newFileName;
            return R.ok(url);
        } catch (Exception e) {
            e.printStackTrace();
            return R.fail(500,"文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 多文件上传
     */
    @ApiOperation("多文件上传")
    @PostMapping("/uploadBatch")
    public R<List<String>> uploadBatch(@RequestParam("files") MultipartFile[] files) {
        List<String> urlList = new ArrayList<>();
        for (MultipartFile file : files) {
            R<String> res = upload(file);
            if (res.getCode() != 200) {
                return R.fail(500,res.getMsg());
            }
            urlList.add(res.getData());
        }
        return R.ok(urlList);
    }
}
