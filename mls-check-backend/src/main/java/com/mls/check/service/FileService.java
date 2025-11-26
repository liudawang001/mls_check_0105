package com.mls.check.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件服务接口
 * 提供文件上传、路径生成等功能
 * 图片直接保存在配置的根目录下，使用原文件名，不创建任何子文件夹
 *
 * @author MLS
 * @since 2025-11-26
 */
public interface FileService {

    /**
     * 上传图片文件
     * 1. 验证文件格式和大小
     * 2. 使用原文件名直接保存到配置的根目录下
     *
     * @param file 上传的文件
     * @return 图片文件名（原文件名）
     */
    String uploadImage(MultipartFile file);

    /**
     * 获取原始文件名
     * 
     * @param file 上传的文件
     * @return 原始文件名
     */
    String getOriginalFilename(MultipartFile file);

    /**
     * 删除图片文件
     * 
     * @param imagePath 图片相对路径
     * @return 是否删除成功
     */
    boolean deleteImage(String imagePath);
}

