package com.employment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 岗位推荐实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("job_recommendation")
public class JobRecommendation extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 人员ID */
    private Long personId;

    /** 岗位ID */
    private Long jobId;

    /** 推荐理由 */
    private String recommendReason;

    /** 状态：0待处理 1已接受 2已拒绝 3已面试 4已录用 */
    private Integer status;

    /** 反馈信息 */
    private String feedback;
}
