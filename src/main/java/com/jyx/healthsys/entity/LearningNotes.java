package com.jyx.healthsys.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.NamedEntityGraph;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("learning_notes")
public class LearningNotes {
    @TableId(value = "id",type = IdType.AUTO)
    private  Integer id;
    private String title;
    private String tag;
    private String tagColor;
    private String content;
    private LocalDate createTime;
    private boolean isDeleted;
}
