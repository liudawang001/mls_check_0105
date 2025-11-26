package com.mls.check.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mls.check.entity.SystemParam;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 系统参数 Mapper 接口
 * 继承 MyBatis Plus 的 BaseMapper，自动获得基础 CRUD 方法
 * 
 * @author MLS
 * @since 2025-11-26
 */
@Mapper
public interface SystemParamMapper extends BaseMapper<SystemParam> {

    /**
     * 根据参数类型查询启用的参数列表
     * 
     * @param paramType 参数类型
     * @return 参数列表
     */
    @Select("SELECT * FROM system_params WHERE param_type = #{paramType} AND is_active = 1 ORDER BY sort_order ASC")
    List<SystemParam> selectByType(@Param("paramType") String paramType);

    /**
     * 查询所有启用的参数
     * 
     * @return 所有启用的参数列表
     */
    @Select("SELECT * FROM system_params WHERE is_active = 1 ORDER BY param_type, sort_order ASC")
    List<SystemParam> selectAllActive();
}

