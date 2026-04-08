package com.jyx.healthsys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jyx.healthsys.entity.LearningNotes;
import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;

@Mapper
public interface LearningNotesMapper extends BaseMapper<LearningNotes> {
}
