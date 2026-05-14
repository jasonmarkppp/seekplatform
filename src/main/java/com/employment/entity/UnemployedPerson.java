package com.employment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;

/**
 * 待就业人员基本信息实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("unemployed_person")
public class UnemployedPerson extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 姓名 */
    private String name;

    /** 性别：1男 2女 */
    private Integer sex;

    /** 身份证号 */
    private String idCard;

    /** 出生日期 */
    private LocalDate birthDate;

    /** 联系电话 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 家庭住址 */
    private String address;

    /** 最高学历 */
    private String highestEducation;

    /** 毕业院校 */
    private String graduateSchool;

    /** 专业 */
    private String major;

    /** 毕业时间 */
    private LocalDate graduateTime;

    /** 学历证书编号 */
    private String diplomaNo;

    /** 专业技能 */
    private String skills;

    /** 语言能力 */
    private String languageAbility;

    /** 证书资质 */
    private String certificates;

    /** 期望岗位 */
    private String expectedPosition;

    /** 期望薪资 */
    private String expectedSalary;

    /** 期望工作地点 */
    private String expectedCity;

    /** 到岗时间 */
    private LocalDate availableDate;

    /** 就业状态：0待就业 1已就业 2升学 3参军 4创业 5其他 */
    private Integer employmentStatus;

    /** 照片URL */
    private String photo;

    /** 简历附件URL */
    private String resumeUrl;

    /** 备注 */
    private String remark;
}
