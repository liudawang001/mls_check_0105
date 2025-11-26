package com.mls.check.service.impl;

import com.mls.check.common.BusinessException;
import com.mls.check.common.ResultCode;
import com.mls.check.config.FileUploadProperties;
import com.mls.check.service.FileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

/**
 * 文件服务实现类
 * 图片直接保存在配置的根目录下，使用原文件名，不创建任何子文件夹
 *
 * @author MLS
 * @since 2025-11-26
 */
@Slf4j
@Service
public class FileServiceImpl implements FileService {

    @Autowired
    private FileUploadProperties uploadProperties;

    /**
     * 上传图片文件
     * 图片直接保存在 base-path 根目录下，使用原文件名
     *
     * @param file 上传的文件
     * @return 图片文件名（原文件名）
     */
    @Override
    public String uploadImage(MultipartFile file) {
        // 1. 验证文件
        validateFile(file);

        // 2. 直接使用原文件名
        String originalFilename = file.getOriginalFilename();

        // 3. 完整存储路径（直接保存在根目录下）
        String absolutePath = uploadProperties.getBasePath() + "/" + originalFilename;

        // 4. 确保根目录存在
        File baseDir = new File(uploadProperties.getBasePath());
        if (!baseDir.exists()) {
            boolean created = baseDir.mkdirs();
            if (!created) {
                log.error("创建根目录失败: {}", baseDir.getAbsolutePath());
                throw new BusinessException(ResultCode.FILE_UPLOAD_ERROR, "创建存储目录失败");
            }
        }

        // 5. 保存文件（如果同名文件已存在则覆盖）
        try {
            File targetFile = new File(absolutePath);
            file.transferTo(targetFile);
            log.info("文件上传成功: {}", originalFilename);
        } catch (IOException e) {
            log.error("文件保存失败: {}", e.getMessage(), e);
            throw new BusinessException(ResultCode.FILE_UPLOAD_ERROR, "文件保存失败");
        }

        // 返回原文件名
        return originalFilename;
    }

    /**
     * 获取原始文件名
     * 
     * @param file 上传的文件
     * @return 原始文件名
     */
    @Override
    public String getOriginalFilename(MultipartFile file) {
        return file.getOriginalFilename();
    }

    /**
     * 删除图片文件
     * 
     * @param imagePath 图片相对路径
     * @return 是否删除成功
     */
    @Override
    public boolean deleteImage(String imagePath) {
        if (imagePath == null || imagePath.isEmpty()) {
            return false;
        }

        String absolutePath = uploadProperties.getBasePath() + "/" + imagePath;
        File file = new File(absolutePath);

        if (file.exists()) {
            boolean deleted = file.delete();
            log.info("删除文件: {} - {}", imagePath, deleted ? "成功" : "失败");
            return deleted;
        }

        return false;
    }

    /**
     * 验证上传的文件
     * 
     * @param file 上传的文件
     */
    private void validateFile(MultipartFile file) {
        // 检查文件是否为空
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.FILE_UPLOAD_ERROR, "请选择要上传的文件");
        }

        // 检查文件大小
        if (file.getSize() > uploadProperties.getMaxSizeInBytes()) {
            throw new BusinessException(ResultCode.FILE_SIZE_ERROR, 
                    "文件大小不能超过" + uploadProperties.getMaxSize() + "MB");
        }

        // 检查文件类型
        String extension = getFileExtension(file.getOriginalFilename());
        if (!uploadProperties.isAllowedType(extension)) {
            throw new BusinessException(ResultCode.FILE_TYPE_ERROR, 
                    "只支持以下格式: " + uploadProperties.getAllowedTypes());
        }
    }

    /**
     * 获取文件扩展名
     * 
     * @param filename 文件名
     * @return 扩展名（不含点号，小写）
     */
    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
    }
}

