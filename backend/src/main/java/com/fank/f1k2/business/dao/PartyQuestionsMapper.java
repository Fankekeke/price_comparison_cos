package com.fank.f1k2.business.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fank.f1k2.business.entity.PartyQuestions;
import org.apache.ibatis.annotations.Param;

import java.util.LinkedHashMap;
import java.util.List;

/**
 * @author FanK fan1ke2ke@gmail.com（悲伤的橘子树）
 */
public interface PartyQuestionsMapper extends BaseMapper<PartyQuestions> {

    /**
     * 分页获取社区问题表
     *
     * @param page      分页对象
     * @param queryFrom 社区问题表
     * @return 结果
     */
    IPage<LinkedHashMap<String, Object>> queryPage(Page<PartyQuestions> page, @Param("queryFrom") PartyQuestions queryFrom);

    /**
     * 查询所有问题
     *
     * @return 列表
     */
    List<LinkedHashMap<String, Object>> queryAllQuestions();
}
