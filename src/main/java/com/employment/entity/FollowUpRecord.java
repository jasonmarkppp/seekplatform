package com.employment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;

/**
 * 跟踪记录实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("follow_up_record")
public class FollowUpRecord extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 人员ID */
    private Long personId;

    /** 跟踪类型：1就业指导 2回访 3帮扶措施 */
    private Integer followType;

    /** 跟踪内容 */
    private String content;

    /** 跟踪日期 */
    private LocalDate followDate;

    /** 下次跟踪日期 */
    private LocalDate nextFollowDate;

    /** 跟踪结果 */
    private String result;
}
