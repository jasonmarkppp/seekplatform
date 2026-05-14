package com.employment.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 面试邀约实体
 */
@Data
@TableName("interview_invite")
public class InterviewInvite {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long applicationId;

    private Long personId;

    private Long companyId;

    private Long jobId;

    private LocalDateTime interviewTime;

    private String interviewAddress;

    /** 面试方式：1线下 2线上 */
    private Integer interviewType;

    private String contactPerson;

    private String contactPhone;

    private String remark;

    /** 求职者状态：0待确认 1已接受 2已拒绝 */
    private Integer personStatus;

    /** 面试结果：0待定 1通过 2未通过 */
    private Integer result;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
