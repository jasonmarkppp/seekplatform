package com.employment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 岗位信息实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("job_post")
public class JobPost extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联企业ID */
    private Long companyId;

    /** 企业名称 */
    private String companyName;

    /** 岗位名称 */
    private String jobName;

    /** 招聘人数 */
    private Integer recruitNum;

    /** 薪资下限 */
    private BigDecimal salaryMin;

    /** 薪资上限 */
    private BigDecimal salaryMax;

    /** 学历要求 */
    private String educationReq;

    /** 经验要求 */
    private String experienceReq;

    /** 岗位描述 */
    private String jobDescription;

    /** 任职要求 */
    private String requirements;

    /** 工作城市 */
    private String workCity;

    /** 所属行业 */
    private String industry;

    /** 联系人 */
    private String contactPerson;

    /** 联系电话 */
    private String contactPhone;

    /** 联系邮箱 */
    private String contactEmail;

    /** 状态：1招聘中 2已截止 3已招满 */
    private Integer status;

    /** 发布日期 */
    private LocalDate publishDate;

    /** 截止日期 */
    private LocalDate deadline;
}
