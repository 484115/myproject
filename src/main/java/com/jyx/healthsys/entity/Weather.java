package com.jyx.healthsys.entity;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

@Data
public class Weather {
    private Integer temp;
    @Alias("wind_class") // 告诉 Hutool：JSON 里的 wind_class 填到这里
    private String windClass;
    @Alias("wind_dir")
    private String windDir;
    private Integer clouds;
    //天气晴或雨字段
    private String text;

}
