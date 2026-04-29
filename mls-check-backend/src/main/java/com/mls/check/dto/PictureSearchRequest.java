package com.mls.check.dto;

import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;
import java.util.Map;

/**
 * 图片搜索请求内部 DTO
 */
public class PictureSearchRequest implements Serializable {

    private String searchType;
    private String productId;
    private String field01;
    private String field02;
    private MultipartFile referenceImage;
    private int page = 1;
    private int size = 20;
    private Map<String, String> parameters;

    // getters and setters
    public String getSearchType() { return searchType; }
    public void setSearchType(String searchType) { this.searchType = searchType; }
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public String getField01() { return field01; }
    public void setField01(String field01) { this.field01 = field01; }
    public String getField02() { return field02; }
    public void setField02(String field02) { this.field02 = field02; }
    public MultipartFile getReferenceImage() { return referenceImage; }
    public void setReferenceImage(MultipartFile referenceImage) { this.referenceImage = referenceImage; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }
    public Map<String, String> getParameters() { return parameters; }
    public void setParameters(Map<String, String> parameters) { this.parameters = parameters; }
}




