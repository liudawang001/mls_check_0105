package com.mls.check.service.impl;

import com.mls.check.config.FileUploadProperties;
import com.mls.check.dto.CategoryCount;
import com.mls.check.dto.PictureInfoVO;
import com.mls.check.dto.PictureSearchRequest;
import com.mls.check.dto.PictureSearchResponse;
import com.mls.check.entity.DataVector;
import com.mls.check.mapper.DataVectorMapper;
import com.mls.check.service.PictureSearchService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 图片搜索服务实现（简化版：重点实现以图搜图）
 */
@Slf4j
@Service
public class PictureSearchServiceImpl implements PictureSearchService {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private DataVectorMapper dataVectorMapper;

    @Autowired
    private FileUploadProperties uploadProperties;

    @Value("${docker.image-search.url}")
    private String dockerServiceUrl;

    @Override
    public PictureSearchResponse search(PictureSearchRequest request) {
        // 目前实现以图搜图（image / combined）；其他查询类型返回空结果以确保不影响系统
        PictureSearchResponse response = new PictureSearchResponse();
        List<PictureInfoVO> results = new ArrayList<>();

        try {
            if ((request.getReferenceImage() != null && !request.getReferenceImage().isEmpty())
                    || "image".equalsIgnoreCase(request.getSearchType())
                    || "combined".equalsIgnoreCase(request.getSearchType())) {

                byte[] refBytes = null;
                if (request.getReferenceImage() != null && !request.getReferenceImage().isEmpty()) {
                    MultipartFile mf = request.getReferenceImage();
                    refBytes = mf.getBytes();
                } else {
                    // no image provided
                    refBytes = null;
                }

                if (refBytes != null) {
                    float[] refVit = extractVitFromDocker(refBytes, request.getReferenceImage().getOriginalFilename());
                    if (refVit != null) {
                        List<DataVector> allVectors = dataVectorMapper.selectList(null);

                        // 计算相似度
                        List<Map.Entry<DataVector, Double>> sims = allVectors.parallelStream()
                                .map(v -> {
                                    float[] vit = bytesToFloatArray(v.getVit());
                                    double sim = cosineSimilarity(refVit, vit);
                                    return new AbstractMap.SimpleEntry<>(v, sim);
                                })
                                .filter(e -> e.getValue() >= 0) // 保证有效
                                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                                .limit(request.getSize() > 0 ? request.getSize() : 100)
                                .collect(Collectors.toList());

                        // 构建结果
                        for (Map.Entry<DataVector, Double> entry : sims) {
                            DataVector dv = entry.getKey();
                            PictureInfoVO vo = new PictureInfoVO();
                            vo.setFilename(dv.getFilename());
                            // 构建访问URL：/api/files/image/{encoded}
                            String encoded = URLEncoder.encode(dv.getFilename(), "UTF-8");
                            vo.setFilepath("/api/files/image/" + encoded);
                            results.add(vo);
                        }
                    }
                }
            }

        } catch (Exception e) {
            log.error("图片搜索执行异常: {}", e.getMessage(), e);
        }

        // 分页包裹
        PictureSearchResponse.PageInfo pageInfo = new PictureSearchResponse.PageInfo();
        pageInfo.setCurrent(request.getPage());
        pageInfo.setSize(request.getSize());
        pageInfo.setTotal(results.size());
        pageInfo.setPages((int) Math.max(1, Math.ceil((double) results.size() / Math.max(1, request.getSize()))));
        response.setPictures(results.stream()
                .skip((long) (request.getPage() - 1) * request.getSize())
                .limit(request.getSize())
                .collect(Collectors.toList()));
        response.setPageInfo(pageInfo);

        PictureSearchResponse.SearchMetadata metadata = new PictureSearchResponse.SearchMetadata();
        metadata.setSearchType(request.getSearchType());
        metadata.setDescription("以图搜图（简化实现）");
        metadata.setUsedImageSearch(true);
        metadata.setUsedParameterSearch(false);
        response.setMetadata(metadata);

        return response;
    }

    @Override
    public List<CategoryCount> getCategoriesWithCount() {
        // 当前系统没有专门的分类表，返回空列表保证兼容性
        return Collections.emptyList();
    }

    /**
     * 调用 Docker 算法服务提取 VIT 向量（index 4）
     */
    private float[] extractVitFromDocker(byte[] imageBytes, String filename) {
        try {
            String url = dockerServiceUrl + "/api/add_pic";
            String base64 = Base64.getEncoder().encodeToString(imageBytes);
            String mime = getMimeType(filename);
            String dataUri = String.format("data:%s;base64,%s", mime, base64);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("Pic", dataUri);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<Map<String, Object>> resp = restTemplate.exchange(url, HttpMethod.POST, entity,
                    new ParameterizedTypeReference<Map<String, Object>>() {
                    });

            if (resp.getStatusCode() != HttpStatus.OK || resp.getBody() == null) {
                log.error("Docker服务响应异常: {}", resp.getStatusCode());
                return null;
            }

            Map<String, Object> data = (Map<String, Object>) resp.getBody().get("data");
            if (data == null || !data.containsKey("vectors")) return null;
            List<?> vectors = (List<?>) data.get("vectors");
            if (vectors.size() < 5) return null;
            Object vitObj = vectors.get(4);
            if (vitObj instanceof List) {
                List<?> vitList = (List<?>) vitObj;
                float[] vit = new float[vitList.size()];
                for (int i = 0; i < vitList.size(); i++) {
                    Object el = vitList.get(i);
                    if (el instanceof Number) vit[i] = ((Number) el).floatValue();
                }
                return vit;
            }
            return null;
        } catch (Exception e) {
            log.error("调用Docker提取特征失败: {}", e.getMessage(), e);
            return null;
        }
    }

    private String getMimeType(String filename) {
        if (filename == null) return "image/jpeg";
        String lower = filename.toLowerCase();
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".gif")) return "image/gif";
        if (lower.endsWith(".bmp")) return "image/bmp";
        if (lower.endsWith(".webp")) return "image/webp";
        return "image/jpeg";
    }

    private float[] bytesToFloatArray(byte[] bytes) {
        if (bytes == null) return null;
        try {
            ByteBuffer bb = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
            int len = bytes.length / 4;
            float[] arr = new float[len];
            for (int i = 0; i < len; i++) {
                arr[i] = bb.getFloat(i * 4);
            }
            return arr;
        } catch (Exception e) {
            log.warn("bytesToFloatArray 失败: {}", e.getMessage());
            return null;
        }
    }

    private double cosineSimilarity(float[] a, float[] b) {
        if (a == null || b == null) return -1;
        int len = Math.min(a.length, b.length);
        double dot = 0, na = 0, nb = 0;
        for (int i = 0; i < len; i++) {
            double va = a[i];
            double vb = b[i];
            dot += va * vb;
            na += va * va;
            nb += vb * vb;
        }
        if (na == 0 || nb == 0) return -1;
        return dot / (Math.sqrt(na) * Math.sqrt(nb));
    }
}




