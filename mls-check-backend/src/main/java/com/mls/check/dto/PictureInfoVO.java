package com.mls.check.dto;

import java.time.LocalDateTime;

/**
 * 图片信息视图对象（用于搜索响应）
 */
public class PictureInfoVO {
    private Long id;
    private String filename;
    private String filepath;
    private String field01;
    private String field02;
    private LocalDateTime createTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }
    public String getFilepath() { return filepath; }
    public void setFilepath(String filepath) { this.filepath = filepath; }
    public String getField01() { return field01; }
    public void setField01(String field01) { this.field01 = field01; }
    public String getField02() { return field02; }
    public void setField02(String field02) { this.field02 = field02; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}




