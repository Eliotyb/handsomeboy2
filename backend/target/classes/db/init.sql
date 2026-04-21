-- =============================================
-- 若依幼儿园管理系统 - 数据库初始化脚本
-- 数据库: MySQL 8.0+
-- 字符集: utf8mb4
-- =============================================

CREATE DATABASE IF NOT EXISTS `kindergarten_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE `kindergarten_db`;

-- ----------------------------
-- 用户信息表
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `user_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(30) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT '密码（BCrypt加密）',
  `nickname` varchar(50) DEFAULT NULL COMMENT '昵称',
  `email` varchar(50) DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号码',
  `avatar` varchar(255) DEFAULT '' COMMENT '头像URL',
  `gender` char(1) DEFAULT '0' COMMENT '性别（0未知 1男 2女）',
  `role` varchar(20) DEFAULT 'parent' COMMENT '角色（admin管理员 teacher教师 parent家长）',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态（0禁用 1正常）',
  `last_login_ip` varchar(50) DEFAULT NULL COMMENT '最后登录IP',
  `last_login_time` datetime DEFAULT NULL COMMENT '最后登录时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` tinyint(1) DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_phone` (`phone`),
  UNIQUE KEY `uk_email` (`email`),
  KEY `idx_role` (`role`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';

-- ----------------------------
-- 插入默认管理员账号
-- 密码: admin123 (BCrypt加密)
-- ----------------------------
INSERT INTO `sys_user` VALUES 
(1, 'admin', '$2a$10$N.ZOn9G6/YLFixHQfJ0KdOqKBQpLX2m8l9hQQTKkEHNcLpVxLLjQu', '超级管理员', 'admin@kindicare.com', '13800138000', '/static/images/admin-avatar.png', '1', 'admin', 1, '127.0.0.1', NOW(), '系统默认管理员账号', NOW(), NOW(), 0),
(2, 'teacher01', '$2a$10$N.ZOn9G6/YLFixHQfJ0KdOqKBQpLX2m8l9hQQTKkEHNcLpVxLLjQu', '王老师', 'wang@kindicare.com', '13800138001', '/static/images/avatar-teacher.png', '2', 'teacher', 1, NULL, NULL, '向阳一班班主任', NOW(), NOW(), 0),
(3, 'parent01', '$2a$10$N.ZOn9G6/YLFixHQfJ0KdOqKBQpLX2m8l9hQQTKkEHNcLpVxLLjQu', '林小明妈妈', 'linxm@163.com', '13800138002', '', '2', 'parent', 1, NULL, NULL, '林小明的家长', NOW(), NOW(), 0);

-- ----------------------------
-- 学生信息表
-- ----------------------------
DROP TABLE IF EXISTS `sys_student`;
CREATE TABLE `sys_student` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '学生ID',
  `name` varchar(50) NOT NULL COMMENT '姓名',
  `student_id` varchar(20) DEFAULT NULL COMMENT '学号',
  `avatar` varchar(255) DEFAULT '' COMMENT '头像URL',
  `gender` char(1) DEFAULT NULL COMMENT '性别（0男 1女）',
  `class_name` varchar(50) DEFAULT NULL COMMENT '班级名称',
  `parent_name` varchar(50) DEFAULT NULL COMMENT '家长姓名',
  `parent_phone` varchar(20) DEFAULT NULL COMMENT '家长电话',
  `status` char(10) DEFAULT 'present' COMMENT '状态（present已入园 absent缺勤 late迟到）',
  `tags` varchar(200) DEFAULT NULL COMMENT '标签（JSON数组格式）',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` tinyint(1) DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
  PRIMARY KEY (`id`),
  KEY `idx_class_name` (`class_name`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='学生信息表';

-- ----------------------------
-- 消息表
-- ----------------------------
DROP TABLE IF EXISTS `sys_message`;
CREATE TABLE `sys_message` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `type` varchar(20) NOT NULL COMMENT '消息类型（system系统 private私信 notice公告 health健康）',
  `sender_name` varchar(50) DEFAULT NULL COMMENT '发送者姓名',
  `sender_avatar` varchar(255) DEFAULT '' COMMENT '发送者头像',
  `title` varchar(200) DEFAULT NULL COMMENT '标题',
  `content` text COMMENT '内容',
  `receiver_id` bigint(20) DEFAULT 1 COMMENT '接收者ID',
  `is_read` tinyint(1) DEFAULT 0 COMMENT '是否已读（0未读 1已读）',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `del_flag` tinyint(1) DEFAULT 0 COMMENT '删除标志',
  PRIMARY KEY (`id`),
  KEY `idx_type` (`type`),
  KEY `idx_receiver_read` (`receiver_id`, `is_read`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='消息表';

-- ----------------------------
-- 班级圈动态表
-- ----------------------------
DROP TABLE IF EXISTS `sys_moment`;
CREATE TABLE `sys_moment` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '动态ID',
  `author_id` bigint(20) DEFAULT NULL COMMENT '作者ID',
  `author_name` varchar(50) NOT NULL COMMENT '作者姓名',
  `author_avatar` varchar(255) DEFAULT '' COMMENT '作者头像',
  `class_name` varchar(50) DEFAULT NULL COMMENT '班级名称',
  `content` text NOT NULL COMMENT '动态内容',
  `images` text COMMENT '图片列表（JSON数组）',
  `like_count` int(11) DEFAULT 0 COMMENT '点赞数',
  `comment_count` int(11) DEFAULT 0 COMMENT '评论数',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` tinyint(1) DEFAULT 0 COMMENT '删除标志',
  PRIMARY KEY (`id`),
  KEY `idx_author` (`author_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='班级圈动态表';

-- ----------------------------
-- 插入测试数据 - 学生
-- ----------------------------
INSERT INTO `sys_student` VALUES 
(1, '林小明', '202401', '', '1', '向阳一班', '林爸爸', '13800138001', 'present', '["班长"]', '', NOW(), NOW(), 0),
(2, '赵美美', '2024023', '/static/images/avatar-girl.png', '1', '向阳二班', '赵妈妈', '13800138002', 'absent', '["女"]', '请假中', NOW(), NOW(), 0),
(3, '张明明', '2024045', '/static/images/avatar-boy.png', '0', '向阳一班', '张爸爸', '13800138003', 'present', '["男","副班长"]', '', NOW(), NOW(), 0),
(4, '李悦', '2024012', '/static/images/avatar-girl2.png', '0', '小花二班', '李妈妈', '13800138004', 'late', '["男","优秀学员"]', '', NOW(), NOW(), 0),
(5, '王小华', '2024008', '', '0', '向阳一班', '王爸爸', '13800138005', 'present', '["男"]', '', NOW(), NOW(), 0),
(6, '陈思琪', '2024035', '/static/images/avatar-girl3.png', '1', '小花二班', '陈妈妈', '13800138006', 'present', '["女","文艺委员"]', '', NOW(), NOW(), 0),
(7, '刘浩然', '2024067', '', '0', '向阳二班', '刘爸爸', '13800138007', 'present', '["男"]', '', NOW(), NOW(), 0),
(8, '周雨萱', '2024089', '/static/images/avatar-girl4.png', '1', '向阳一班', '周妈妈', '13800138008', 'absent', '["女"]', '病假', NOW(), NOW(), 0);

-- ----------------------------
-- 插入测试数据 - 消息
-- ----------------------------
INSERT INTO `sys_message` VALUES 
(1, 'private', '王小明家长', '', '张老师您好，小明今天早上有点咳嗽...', '请多关注小明的身体状况，如有不适请及时通知我们。', 1, 0, NULL, DATE_SUB(NOW(), INTERVAL 15 MINUTE), 0),
(2, 'system', '系统自动提醒', '/static/icons/system-avatar.png', '考勤异常：向阳班 李子轩 今日尚...', '该学生今日尚未签到，请联系家长确认情况。', 1, 0, NULL, DATE_SUB(NOW(), INTERVAL 48 MINUTE), 0),
(3, 'notice', '园务管理处', '/static/icons/admin-avatar.png', '关于"春季运动会"志愿者家长招募工...', '定于本周五下午3:00在操场举行运动会闭幕式及颁奖仪式，请全体师生参加。', 1, 1, DATE_SUB(NOW(), INTERVAL 10 HOUR), DATE_SUB(NOW(), INTERVAL 32 HOUR), 0),
(4, 'health', '校医室', '/static/icons/doctor-avatar.png', '近期流感频发，请各班加强通风换气...', '建议每天开窗通风3次以上，每次30分钟，并提醒家长给孩子增减衣物。', 1, 0, NULL, DATE_SUB(NOW(), INTERVAL 9 HOUR), 0),
(5, 'private', '陈思佳妈妈', '', '好的，谢谢张老师，明天准时带佳佳来园', '收到家长的确认回复。', 1, 1, DATE_SUB(NOW(), INTERVAL 12 HOUR), DATE_SUB(NOW(), INTERVAL 24 HOUR), 0);

-- ----------------------------
-- 插入测试数据 - 班级圈动态
-- ----------------------------
INSERT INTO `sys_moment` VALUES 
(1, 101, '王老师', '/static/images/avatar-teacher-wang.png', '向阳班', '今天的小厨师体验活动非常成功！孩子们亲手制作了水果沙拉，不仅锻炼了动手能力，还认识了各种丰富的水果，大家都吃得很开心～🍓🍍🥝', '["/static/images/moment-food1.jpg","/static/images/moment-food2.jpg","/static/images/moment-food3.jpg"]', 24, 8, DATE_SUB(NOW(), INTERVAL 2 HOUR), NOW(), 0),
(2, 102, '李老师', '/static/images/avatar-teacher-li.png', '彩虹班', '科学小实验：会跳舞的葡萄。通过简单的实验，让孩子们感受到科学的魅力。观察葡萄在苏打水里的起伏，每一个孩子的眼神里都充满了好奇✨🔬', '["/static/images/moment-science1.jpg"]', 18, 3, DATE_SUB(NOW(), INTERVAL 5 HOUR), NOW(), 0),
(3, 103, '陈老师', '/static/images/avatar-teacher-chen.png', '阳光班', '户外活动时间，小朋友们在操场上快乐奔跑，享受阳光和运动的乐趣☀️⚽', '["/static/images/moment-outdoor1.jpg","/static/images/moment-outdoor2.jpg","/static/images/moment-outdoor3.jpg","/static/images/moment-outdoor4.jpg"]', 32, 12, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW(), 0);

-- 完成提示
SELECT '✅ 数据库初始化完成！' AS message;
SELECT COUNT(*) AS '用户总数' FROM sys_user WHERE del_flag = 0;
SELECT COUNT(*) AS '学生总数' FROM sys_student WHERE del_flag = 0;
SELECT COUNT(*) AS '消息总数' FROM sys_message WHERE del_flag = 0;
SELECT COUNT(*) AS '动态总数' FROM sys_moment WHERE del_flag = 0;
