package com.mls.check.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 图片特征向量实体类
 * 对应数据库表：data_vector
 * 存储图片的5种特征向量（Color、GLCM、LBP、VGG、VIT）
 *
 * @author MLS
 * @since 2025-11-26
 */
@Data
@TableName("data_vector")
public class DataVector implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 图片文件名
     */
    @TableField("filename")
    private String filename;

    /**
     * Color特征向量（BLOB格式）
     */
    @TableField("color")
    private byte[] color;

    /**
     * GLCM特征向量（BLOB格式）
     */
    @TableField("glcm")
    private byte[] glcm;

    /**
     * LBP特征向量（BLOB格式）
     */
    @TableField("lbp")
    private byte[] lbp;

    /**
     * VGG特征向量（BLOB格式）
     */
    @TableField("vgg")
    private byte[] vgg;

    /**
     * VIT特征向量（BLOB格式）
     */
    @TableField("vit")
    private byte[] vit;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;
}

