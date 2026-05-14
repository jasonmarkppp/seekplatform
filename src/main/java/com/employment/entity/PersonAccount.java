package com.employment.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 求职者账号实体
 */
@Data
@TableName("person_account")
public class PersonAccount {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long personId;

    private String username;

    private String password;

    private String phone;

    private String email;

    private String avatar;

    private Integer status;

    @TableLogic
    private Integer delFlag;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
