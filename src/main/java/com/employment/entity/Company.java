package com.employment.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 企业信息实体
 */
@Data
@TableName("company")
public class Company {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String companyName;

    private String creditCode;

    private String industry;

    private String scale;

    private String nature;

    private String address;

    private String city;

    private String description;

    private String logo;

    private String website;

    private String contactPerson;

    private String contactPhone;

    private String contactEmail;

    /** 审核状态：0待审核 1已通过 2已拒绝 */
    private Integer status;

    @TableLogic
    private Integer delFlag;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
