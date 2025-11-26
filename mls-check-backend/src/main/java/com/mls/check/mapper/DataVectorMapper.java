package com.mls.check.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mls.check.entity.DataVector;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 图片特征向量数据访问接口
 *
 * @author MLS
 * @since 2025-11-26
 */
@Mapper
public interface DataVectorMapper extends BaseMapper<DataVector> {

    /**
     * 根据文件名查询向量数据
     *
     * @param filename 文件名
     * @return 向量数据
     */
    DataVector findByFilename(@Param("filename") String filename);

    /**
     * 根据文件名删除向量数据
     *
     * @param filename 文件名
     * @return 删除的行数
     */
    int deleteByFilename(@Param("filename") String filename);
}

