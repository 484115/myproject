package com.jyx.healthsys.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * <p>
 * 
 * </p>
 *

 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("j_user")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    private String username;
    private String password;
    private String email;
    private String phone;
    private Integer status;
    private String avatar;
    private Integer deleted;
    private String name;
    private String gender;
    private String address;
    private Integer doctorId;

    @TableField(exist = false)
    private List<Integer> roleIdList;

    @TableField(exist = false)
    private String newPassword;
    @TableField("disease_id")
    private Integer diseaseId;
    private transient String  diseaseName;
}
