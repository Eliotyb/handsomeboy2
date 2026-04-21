package com.kindergarten.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("sys_user")
public class SysUser implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long userId;

    /** 用户名 */
    private String username;

    /** 密码 */
    private String password;

    /** 昵称 */
    private String nickname;

    /** 邮箱 */
    private String email;

    /** 手机号码 */
    private String phone;

    /** 头像URL */
    private String avatar;

    /** 性别（0未知 1男 2女） */
    private String gender;

    /** 角色（admin管理员 teacher教师 parent家长） */
    private String role;

    /** 状态（0禁用 1正常） */
    private Integer status;

    /** 最后登录IP */
    private String lastLoginIp;

    /** 最后登录时间 */
    private LocalDateTime lastLoginTime;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 删除标志（0存在 1删除） */
    private Integer delFlag;

    /** 确认密码（仅用于注册，不存入数据库） */
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String confirmPassword;
}
