package com.jyx.healthsys.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jyx.healthsys.entity.LearningNotes;
import com.jyx.healthsys.mapper.LearningNotesMapper;
import com.jyx.healthsys.service.LearningNotesService;
import org.springframework.stereotype.Service;

@Service
public class LearningNotesServiceImpl  extends ServiceImpl<LearningNotesMapper, LearningNotes> implements LearningNotesService {

}
