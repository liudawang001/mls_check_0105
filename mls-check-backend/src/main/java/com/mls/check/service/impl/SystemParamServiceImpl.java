package com.mls.check.service.impl;

import com.mls.check.dto.SystemParamVO;
import com.mls.check.entity.SystemParam;
import com.mls.check.mapper.SystemParamMapper;
import com.mls.check.service.SystemParamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

