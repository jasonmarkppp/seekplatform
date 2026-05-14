package com.employment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;

/**
 * 就业记录实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("employment_record")
public class EmploymentRecord extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 人员ID */
    private Long personId;

    /** 就业单位 */
    private String companyName;

    /** 岗位名称 */
    private String position;

    /** 薪资水平 */
    private String salary;

    /** 入职时间 */
    private LocalDate entryDate;

    /** 合同期限 */
    private String contractPeriod;

    /** 就业类型 */
    private Integer employmentType;

    /** 状态：1在职 2离职 */
    private Integer status;

    /** 备注 */
    private String remark;
}
