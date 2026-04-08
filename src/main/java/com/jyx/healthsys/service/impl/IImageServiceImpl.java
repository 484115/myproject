package com.jyx.healthsys.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jyx.healthsys.entity.ResourceImage;
import com.jyx.healthsys.mapper.ImageMapper;
import com.jyx.healthsys.service.IImageService;
import org.springframework.stereotype.Service;

@Service
public class IImageServiceImpl extends ServiceImpl<ImageMapper, ResourceImage> implements IImageService {
}
