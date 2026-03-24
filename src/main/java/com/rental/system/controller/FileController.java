package com.rental.system.controller;

import com.rental.system.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/files")
@CrossOrigin(origins = "*")
public class FileController {

    @Value("${my-config.image-url}")
    private String imagePath;

    /**
     * 上传车辆图片，返回保存后的文件名
     */
    @PostMapping("/upload-image")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("上传文件为空");
        }

        // 确保目录存在
        File dir = new File(imagePath);
        if (!dir.exists() && !dir.mkdirs()) {
            return Result.error("创建图片目录失败");
        }

        // 生成唯一文件名，保留原始扩展名
        String originalFilename = file.getOriginalFilename();
        String ext = "";
        if (StringUtils.hasText(originalFilename) && originalFilename.contains(".")) {
            ext = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String newFileName = UUID.randomUUID().toString().replace("-", "") + ext;

        File dest = new File(dir, newFileName);
        try {
            file.transferTo(dest);
        } catch (IOException e) {
            return Result.error("保存文件失败: " + e.getMessage());
        }

        // 这里只返回文件名，前端拼接为 http://host:port/image/{fileName}
        return Result.success("上传成功", newFileName);
    }

    /**
     * 删除车辆图片：根据文件名删除物理文件
     */
    @DeleteMapping("/image")
    public Result<Boolean> deleteImage(@RequestParam("name") String name) {
        if (!StringUtils.hasText(name)) {
            return Result.error("文件名不能为空");
        }

        File dir = new File(imagePath);
        File target = new File(dir, name);
        if (!target.exists()) {
            // 文件本身不存在也视为成功，避免前端反复报错
            return Result.success("文件不存在，视为已删除", true);
        }

        if (target.delete()) {
          return Result.success("删除成功", true);
        } else {
          return Result.error("删除文件失败");
        }
    }
}

