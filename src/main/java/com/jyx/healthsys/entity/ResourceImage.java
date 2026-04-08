package com.jyx.healthsys.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;

@Data
@TableName("resource_image")
public class ResourceImage {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String title;
    private String category;
    private String resolution;
    private String url;
    private LocalDate dateAdded;
}