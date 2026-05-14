package com.employment.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 企业用户实体
 */
@Data
@TableName("company_user")
public class CompanyUser {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long companyId;

    private String username;

    private String password;

    private String realName;

    private String phone;

    private String email;

    private String position;

    private Integer status;

    @TableLogic
    private Integer delFlag;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
