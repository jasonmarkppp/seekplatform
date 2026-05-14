package com.employment.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 求职申请实体
 */
@Data
@TableName("job_application")
public class JobApplication {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long personId;

    private Long jobId;

    private Long companyId;

    private String coverLetter;

    /** 状态：0待查看 1已查看 2邀请面试 3不合适 4已录用 */
    private Integer status;

    private String companyRemark;

    private LocalDateTime applyTime;

    private LocalDateTime viewTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
