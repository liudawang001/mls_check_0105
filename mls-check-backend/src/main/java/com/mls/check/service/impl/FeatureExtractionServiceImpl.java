package com.mls.check.service.impl;

import com.mls.check.config.FileUploadProperties;
import com.mls.check.entity.DataVector;
import com.mls.check.mapper.DataVectorMapper;
import com.mls.check.service.FeatureExtractionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Map;

/**
 * 图片特征提取服务实现类
 * 调用 Docker 服务提取图片的5种特征向量并存储到数据库
 *
 * @author MLS
 * @since 2025-11-26
 */
@Slf4j
@Service
public class FeatureExtractionServiceImpl implements FeatureExtractionService {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private DataVectorMapper dataVectorMapper;

    @Autowired
    private FileUploadProperties uploadProperties;

    @Value("${docker.image-search.url}")
    private String dockerServiceUrl;

    @Value("${app.feature.enabled:true}")
    private boolean featureEnabled;

    @Override
    public void extractAndSaveFeatures(String imagePath, String filename) {
        if (!featureEnabled) {
            log.info("特征提取功能已禁用，跳过: {}", filename);
            return;
        }

        try {
            // 构建完整的文件路径
            String fullPath = uploadProperties.getBasePath() + "/" + imagePath;
            File imageFile = new File(fullPath);

            if (!imageFile.exists()) {
                log.error("图片文件不存在: {}", fullPath);
                return;
            }

            // 读取图片字节数据
            byte[] imageBytes = Files.readAllBytes(imageFile.toPath());
            log.info("读取图片文件成功: {}, 大小: {} bytes", filename, imageBytes.length);

            // 调用特征提取
            extractAndSaveFeaturesFromBytes(imageBytes, filename);

        } catch (Exception e) {
            log.error("特征提取失败: {}, 错误: {}", filename, e.getMessage(), e);
        }
    }

    @Override
    @Async
    public void extractAndSaveFeaturesAsync(String imagePath, String filename) {
        log.info("异步特征提取开始: {}", filename);
        extractAndSaveFeatures(imagePath, filename);
    }

    @Override
    public void extractAndSaveFeaturesFromBytes(byte[] imageBytes, String filename) {
        if (!featureEnabled) {
            log.info("特征提取功能已禁用，跳过: {}", filename);
            return;
        }

        if (imageBytes == null || imageBytes.length == 0) {
            log.error("图片字节数据为空: {}", filename);
            return;
        }

        try {
            log.info("开始调用Docker服务提取特征: {}", filename);

            // 1. 调用Docker服务提取特征
            float[][] features = callDockerExtractFeatures(imageBytes, filename);

            if (features == null) {
                log.error("Docker服务返回的特征数据为空: {}", filename);
                return;
            }

            // 2. 创建或更新数据库记录
            saveFeaturesToDatabase(filename, features);

            log.info("特征提取和保存成功: {}", filename);

        } catch (Exception e) {
            log.error("特征提取失败: {}, 错误: {}", filename, e.getMessage(), e);
        }
    }

    @Override
    public void deleteFeatures(String filename) {
        try {
            int deleted = dataVectorMapper.deleteByFilename(filename);
            if (deleted > 0) {
                log.info("删除特征数据成功: {}", filename);
            }
        } catch (Exception e) {
            log.error("删除特征数据失败: {}, 错误: {}", filename, e.getMessage());
        }
    }

    /**
     * 调用Docker服务提取特征
     */
    private float[][] callDockerExtractFeatures(byte[] imageBytes, String filename) {
        String url = dockerServiceUrl + "/api/add_pic";

        try {
            // 1. 转换为Base64
            String base64Image = Base64.getEncoder().encodeToString(imageBytes);

            // 2. 获取MIME类型并构建Data URI
            String mimeType = getMimeType(filename);
            String dataUri = String.format("data:%s;base64,%s", mimeType, base64Image);

            // 3. 准备multipart请求
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("Pic", dataUri);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            // 4. 发送请求
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url, HttpMethod.POST, requestEntity,
                    new ParameterizedTypeReference<Map<String, Object>>() {});

            // 5. 解析响应
            return parseDockerResponse(response);

        } catch (Exception e) {
            log.error("调用Docker服务失败: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 解析Docker API响应
     * 响应格式：{"data": {"vectors": [[color], [glcm], [lbp], [vgg], [vit]]}}
     */
    @SuppressWarnings("unchecked")
    private float[][] parseDockerResponse(ResponseEntity<Map<String, Object>> response) {
        if (response.getStatusCode() != HttpStatus.OK || response.getBody() == null) {
            log.error("Docker API响应异常，状态码: {}", response.getStatusCode());
            return null;
        }

        Map<String, Object> responseBody = response.getBody();
        Map<String, Object> dataMap = (Map<String, Object>) responseBody.get("data");

        if (dataMap != null && dataMap.containsKey("vectors")) {
            List<Object> vectorsList = (List<Object>) dataMap.get("vectors");

            if (vectorsList != null && vectorsList.size() >= 5) {
                float[][] features = new float[5][];
                features[0] = parseVectorSafely(vectorsList.get(0), "Color");
                features[1] = parseVectorSafely(vectorsList.get(1), "GLCM");
                features[2] = parseVectorSafely(vectorsList.get(2), "LBP");
                features[3] = parseVectorSafely(vectorsList.get(3), "VGG");
                features[4] = parseVectorSafely(vectorsList.get(4), "VIT");

                log.info("成功提取特征向量: Color={}, GLCM={}, LBP={}, VGG={}, VIT={}",
                        features[0] != null ? features[0].length : 0,
                        features[1] != null ? features[1].length : 0,
                        features[2] != null ? features[2].length : 0,
                        features[3] != null ? features[3].length : 0,
                        features[4] != null ? features[4].length : 0);

                return features;
            }
        }

        log.error("Docker响应格式不正确");
        return null;
    }

    /**
     * 安全地解析单个特征向量
     */
    private float[] parseVectorSafely(Object vectorData, String featureName) {
        try {
            if (vectorData == null) {
                log.warn("{} 特征数据为null", featureName);
                return null;
            }

            if (vectorData instanceof List) {
                List<?> listData = (List<?>) vectorData;
                float[] result = new float[listData.size()];
                for (int i = 0; i < listData.size(); i++) {
                    Object element = listData.get(i);
                    if (element instanceof Number) {
                        result[i] = ((Number) element).floatValue();
                    }
                }
                return result;
            }

            log.warn("{} 特征数据类型不支持: {}", featureName, vectorData.getClass().getName());
            return null;

        } catch (Exception e) {
            log.error("{} 特征解析失败: {}", featureName, e.getMessage());
            return null;
        }
    }

    /**
     * 保存特征到数据库
     */
    private void saveFeaturesToDatabase(String filename, float[][] features) {
        // 检查是否已存在
        DataVector existing = dataVectorMapper.findByFilename(filename);

        DataVector dataVector;
        if (existing != null) {
            dataVector = existing;
            log.info("更新已有向量数据: {}", filename);
        } else {
            dataVector = new DataVector();
            dataVector.setFilename(filename);
            dataVector.setCreateTime(LocalDateTime.now());
            log.info("创建新向量数据: {}", filename);
        }

        // 转换并设置特征向量
        if (features[0] != null) dataVector.setColor(floatArrayToBlob(features[0]));
        if (features[1] != null) dataVector.setGlcm(floatArrayToBlob(features[1]));
        if (features[2] != null) dataVector.setLbp(floatArrayToBlob(features[2]));
        if (features[3] != null) dataVector.setVgg(floatArrayToBlob(features[3]));
        if (features[4] != null) dataVector.setVit(floatArrayToBlob(features[4]));

        // 保存或更新
        if (existing != null) {
            dataVectorMapper.updateById(dataVector);
        } else {
            dataVectorMapper.insert(dataVector);
        }
    }

    /**
     * float数组转BLOB字节数组（使用小端字节序）
     */
    private byte[] floatArrayToBlob(float[] array) {
        if (array == null || array.length == 0) return null;

        try {
            ByteBuffer buffer = ByteBuffer.allocate(array.length * 4);
            // 使用小端字节序（与Python一致）
            buffer.order(ByteOrder.LITTLE_ENDIAN);

            for (float v : array) {
                buffer.putFloat(v);
            }

            return buffer.array();

        } catch (Exception e) {
            log.error("float数组转BLOB失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 根据文件名获取MIME类型
     */
    private String getMimeType(String filename) {
        if (filename == null) return "image/jpeg";

        String lowerName = filename.toLowerCase();
        if (lowerName.endsWith(".png")) return "image/png";
        if (lowerName.endsWith(".gif")) return "image/gif";
        if (lowerName.endsWith(".bmp")) return "image/bmp";
        if (lowerName.endsWith(".webp")) return "image/webp";

        return "image/jpeg"; // 默认
    }
}

