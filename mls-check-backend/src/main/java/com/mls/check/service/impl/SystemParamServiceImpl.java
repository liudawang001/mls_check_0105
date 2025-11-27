package com.mls.check.service.impl;

import com.mls.check.dto.SystemParamDTO;
import com.mls.check.dto.SystemParamVO;
import com.mls.check.entity.SystemParam;
import com.mls.check.mapper.SystemParamMapper;
import com.mls.check.service.SystemParamService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统参数服务实现类
 *
 * @author MLS
 * @since 2025-11-26
 */
@Slf4j
@Service
public class SystemParamServiceImpl implements SystemParamService {

    @Autowired
    private SystemParamMapper systemParamMapper;

    /**
     * 根据参数类型获取参数列表
     * 
     * @param paramType 参数类型
     * @return 参数列表
     */
    @Override
    public List<SystemParamVO> getByType(String paramType) {
        List<SystemParam> params = systemParamMapper.selectByType(paramType);
        return convertToVOList(params);
    }

    /**
     * 获取所有类型的参数（按类型分组）
     * 
     * @return Map结构，key为参数类型，value为该类型的参数列表
     */
    @Override
    public Map<String, List<SystemParamVO>> getAllGroupByType() {
        List<SystemParam> allParams = systemParamMapper.selectAllActive();
        
        Map<String, List<SystemParamVO>> result = new HashMap<>();
        
        for (SystemParam param : allParams) {
            String type = param.getParamType();
            
            // 如果该类型还没有列表，则创建一个新列表
            if (!result.containsKey(type)) {
                result.put(type, new ArrayList<>());
            }
            
            // 将参数转换为VO并添加到对应类型的列表中
            SystemParamVO vo = new SystemParamVO();
            vo.setParamValue(param.getParamValue());
            vo.setParamLabel(param.getParamLabel());
            result.get(type).add(vo);
        }
        
        return result;
    }

    /**
     * 根据参数类型获取完整参数列表（包含所有字段，用于管理界面）
     *
     * @param paramType 参数类型
     * @return 完整参数列表
     */
    @Override
    public List<SystemParam> getFullListByType(String paramType) {
        return systemParamMapper.selectByType(paramType);
    }

    /**
     * 新增系统参数
     *
     * @param dto 参数数据
     * @return 参数ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer createParam(SystemParamDTO dto) {
        log.info("新增系统参数, 类型: {}, 名称: {}", dto.getParamType(), dto.getParamLabel());

        // 如果没有指定排序号，则使用该类型的最大排序号+1
        Integer sortOrder = dto.getSortOrder();
        if (sortOrder == null) {
            Integer maxSortOrder = systemParamMapper.selectMaxSortOrder(dto.getParamType());
            sortOrder = (maxSortOrder != null) ? maxSortOrder + 1 : 1;
            log.debug("自动设置排序号: {}", sortOrder);
        }

        // 创建实体
        SystemParam param = new SystemParam();
        param.setParamType(dto.getParamType());
        param.setParamValue(dto.getParamValue());
        param.setParamLabel(dto.getParamLabel());
        param.setSortOrder(sortOrder);
        param.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : 1);

        // 插入数据库
        systemParamMapper.insert(param);

        log.info("新增系统参数成功, ID: {}, 排序号: {}", param.getParamId(), sortOrder);
        return param.getParamId();
    }

    /**
     * 修改系统参数
     *
     * @param dto 参数数据
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateParam(SystemParamDTO dto) {
        log.info("修改系统参数, ID: {}, 名称: {}", dto.getParamId(), dto.getParamLabel());

        // 检查参数是否存在
        SystemParam param = systemParamMapper.selectById(dto.getParamId());
        if (param == null) {
            throw new RuntimeException("参数不存在");
        }

        // 更新参数信息
        param.setParamType(dto.getParamType());
        param.setParamValue(dto.getParamValue());
        param.setParamLabel(dto.getParamLabel());
        param.setSortOrder(dto.getSortOrder());
        param.setIsActive(dto.getIsActive());

        // 更新数据库
        int rows = systemParamMapper.updateById(param);

        log.info("修改系统参数成功, 影响行数: {}", rows);
        return rows > 0;
    }

    /**
     * 删除系统参数
     *
     * @param paramId 参数ID
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteParam(Integer paramId) {
        log.info("删除系统参数, ID: {}", paramId);

        // 检查参数是否存在
        SystemParam param = systemParamMapper.selectById(paramId);
        if (param == null) {
            throw new RuntimeException("参数不存在");
        }

        // 物理删除
        int rows = systemParamMapper.deleteById(paramId);

        log.info("删除系统参数成功, 影响行数: {}", rows);
        return rows > 0;
    }

    /**
     * 将实体列表转换为VO列表
     *
     * @param params 实体列表
     * @return VO列表
     */
    private List<SystemParamVO> convertToVOList(List<SystemParam> params) {
        List<SystemParamVO> voList = new ArrayList<>();

        for (SystemParam param : params) {
            SystemParamVO vo = new SystemParamVO();
            vo.setParamValue(param.getParamValue());
            vo.setParamLabel(param.getParamLabel());
            voList.add(vo);
        }

        return voList;
    }
}

