package com.kindergarten.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_student")
public class Student {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String studentId;

    private String avatar;

    private String gender;

    @TableField("class_name")
    private String className;

    @TableField("parent_name")
    private String parentName;

    @TableField("parent_phone")
    private String parentPhone;

    private String status;

    private String tags;

    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer delFlag;
}
