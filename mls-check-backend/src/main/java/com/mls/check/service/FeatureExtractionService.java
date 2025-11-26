package com.mls.check.service;

/**
 * 图片特征提取服务接口
 * 调用 Docker 服务提取图片特征并存储到数据库
 *
 * @author MLS
 * @since 2025-11-26
 */
public interface FeatureExtractionService {

    /**
     * 从图片文件提取特征并保存到数据库
     *
     * @param imagePath 图片文件路径（相对路径或绝对路径）
     * @param filename  图片文件名（用作唯一标识）
     */
    void extractAndSaveFeatures(String imagePath, String filename);

    /**
     * 异步从图片文件提取特征并保存到数据库
     * 不阻塞主流程，特征提取失败不影响任务创建
     *
     * @param imagePath 图片文件路径
     * @param filename  图片文件名
     */
    void extractAndSaveFeaturesAsync(String imagePath, String filename);

    /**
     * 从图片字节数据提取特征并保存到数据库
     *
     * @param imageBytes 图片字节数据
     * @param filename   图片文件名
     */
    void extractAndSaveFeaturesFromBytes(byte[] imageBytes, String filename);

    /**
     * 删除图片的特征数据
     *
     * @param filename 图片文件名
     */
    void deleteFeatures(String filename);
}

