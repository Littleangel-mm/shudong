/*
 Navicat Premium Data Transfer

 Source Server         : test
 Source Server Type    : MySQL
 Source Server Version : 80034
 Source Host           : localhost:3306
 Source Schema         : treehole

 Target Server Type    : MySQL
 Target Server Version : 80034
 File Encoding         : 65001

 Date: 27/07/2025
*/

-- 设置字符集和外键检查
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `treehole` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `treehole`;

-- ----------------------------
-- Table structure for t_user
-- ----------------------------
DROP TABLE IF EXISTS `t_user`;
CREATE TABLE `t_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户名',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '真实姓名',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '邮箱',
  `avatar` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '头像',
  `introduction` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '个人简介',
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户角色：ADMIN-管理员，STUDENT-学生，TEACHER-心理老师',
  `enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `last_login_time` datetime(6) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- 插入用户数据
INSERT INTO `t_user` VALUES 
(1, 'admin', '$2a$10$pTp1xGV6sMmsW4zjZWqUEuWCVrSkug1wh17rogrKapVRmm9g135.G', '系统管理员', '18045458470', '1353983536@qq.com', 'http://xtstuc.dyfl.top/xtsimage/%E6%98%9F%E5%A5%88%E9%85%B1.png', '刚满18岁~~~', 'ADMIN', 1, '2025-07-23 15:37:38', '2025-07-27 15:31:30', NULL),
(8, '小恶魔', '$2a$10$X4ZsLQUYYq8ewxjYW1B6RuuU6xhm1wIMvImCBzZtCbC9V1Qi0qVxC', '', '', '', 'http://xtstuc.dyfl.top/xtsimage/%E6%98%9F%E5%A5%88%E9%85%B1.png', '', 'STUDENT', 1, '2025-07-24 14:07:58', '2025-07-27 14:50:02', NULL),
(9, '小下个', '$2a$10$vO1ZcnBtsbIgJej3Q.4GjeOUqQ1qARazXmBNv39S4uABpZKcett6y', NULL, '120000', '123456', NULL, NULL, 'student', 1, '2025-07-25 14:51:37', '2025-07-25 14:51:37', NULL),
(10, '小天使', '$2a$10$DPISJolRoXoTVUO5xZ4Eyuyw9vaRpzTBXBlo9B.ekJlwzNkJcLjBW', '小天使', '19882617362', '1353983536@qq.com', 'http://xtstuc.dyfl.top/xtsimage/up7.png', '刚满18岁~~~', 'STUDENT', 1, '2025-07-26 18:11:36', '2025-07-27 15:33:42', NULL);

-- ----------------------------
-- Table structure for t_category
-- ----------------------------
DROP TABLE IF EXISTS `t_category`;
CREATE TABLE `t_category` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '分类名称',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '分类描述',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `name`(`name`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '文章分类表' ROW_FORMAT = Dynamic;

-- 插入分类数据
INSERT INTO `t_category` VALUES 
(1, '情感生活', '小天使的测试', 1, 1, '2025-07-24 12:24:50', '2025-07-24 12:24:50'),
(2, '破碎的生活', '支离破碎', 2, 1, '2025-07-26 12:00:45', '2025-07-26 12:00:45');

-- ----------------------------
-- Table structure for t_zone
-- ----------------------------
DROP TABLE IF EXISTS `t_zone`;
CREATE TABLE `t_zone` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分区ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '分区名称',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '分区描述',
  `icon` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '分区图标',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `name`(`name`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '分区表' ROW_FORMAT = Dynamic;

-- 插入分区数据
INSERT INTO `t_zone` VALUES 
(2, '爱情', '测试', 'Document', 1, 1, '2025-07-24 12:30:05', '2025-07-26 11:34:24'),
(3, '伤心网易云', '测试', 'Message', 1, 1, '2025-07-24 15:44:35', '2025-07-26 11:34:40');

-- ----------------------------
-- Table structure for t_about
-- ----------------------------
DROP TABLE IF EXISTS `t_about`;
CREATE TABLE `t_about` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '内容',
  `logo` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'Logo 图片',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '电话',
  `address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '地址',
  `copyright` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '版权信息',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '关于我们表' ROW_FORMAT = Dynamic;

-- 插入关于我们数据
INSERT INTO `t_about` VALUES 
(1, '树洞心理咨询中心', '树洞心理咨询中心成立于2023年，是一家专注于提供专业心理健康服务的机构。我们拥有一支经验丰富、专业素养高的心理咨询师团队，致力于为广大学生和社会人士提供优质的心理健康服务。我们的使命是：让每个人都能获得专业的心理支持，拥有健康的心理状态。我们提供的服务包括：个人心理咨询、团体心理辅导、心理健康讲座、心理测评等', 'http://xtstuc.dyfl.top/xtsimage/%E6%98%9F%E5%A5%88%E9%85%B1.png', 'contact@treehole.com', '400-123-4567', '北京市海淀区中关村大街1号', '© 2023 树洞心理咨询中心 版权所有', '2025-07-22 19:40:30', '2025-07-22 19:40:30');

-- ----------------------------
-- Table structure for t_article
-- ----------------------------
DROP TABLE IF EXISTS `t_article`;
CREATE TABLE `t_article` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '文章ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文章标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文章内容',
  `cover_image` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '封面图片',
  `view_count` int NOT NULL DEFAULT 0 COMMENT '浏览量',
  `like_count` int NOT NULL DEFAULT 0 COMMENT '点赞量',
  `comment_count` int NOT NULL DEFAULT 0 COMMENT '评论数',
  `is_top` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否置顶',
  `is_recommend` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否推荐',
  `status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '状态：发布/草稿',
  `category_id` bigint NOT NULL COMMENT '所属分类ID',
  `author_id` bigint NOT NULL COMMENT '作者ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `publish_time` datetime NULL DEFAULT NULL COMMENT '发布时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `category_id`(`category_id`) USING BTREE,
  INDEX `author_id`(`author_id`) USING BTREE,
  CONSTRAINT `t_article_ibfk_1` FOREIGN KEY (`category_id`) REFERENCES `t_category` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `t_article_ibfk_2` FOREIGN KEY (`author_id`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '文章表' ROW_FORMAT = Dynamic;

-- 插入文章数据
INSERT INTO `t_article` VALUES 
(3, '这是什么', '姐姐，你接不接那种小型演出？就是你和我上台走一圈，然后完事儿我给你个戒指还给你一个国家级证书', 'http://xtstuc.dyfl.top/xtsimage/up73.png', 29, 0, 0, 0, 0, 1, 2, 1, '2025-07-24 12:55:34', '2025-07-27 15:42:47', '2025-07-24 12:55:34'),
(4, '与你的回忆', '苏谨言缓缓走出了补习班，此时小腹坠胀难忍，里面隐藏着一个大水球。她每一步走的都小心翼翼，每一步都宛如走在刀尖上，膀胱一抽一抽的，特别痛苦……她尽量保持着正常的走路姿态，缓缓走到大街上……她缓缓走到公交站台，乘坐公交车回家。公交车上特别颠簸，她坐在上面如坐针毡。只能死死夹紧双腿，不断变换着姿势，通过听歌来分散注意力，放松一直紧绷着的神经……终于回到了家，她长松一口气，换好鞋后，直接冲进了卫生间……缓缓解下短裙，露出了因为憋尿而鼓胀的小腹。此时的小腹，鼓胀的特别大，跟怀孕了一样,硬邦邦的。特别温热。上面呈现淡粉色，甚至还能看到一些血管，轻轻一触碰，还能感受到里面的液体晃动……她深吸一口气，缓缓蹲下，打开阀门开始泄洪……瞬间感受到，前所未有的快感……完结。\n\n作者：大秦始皇帝陛下\n链接：https://zhuanlan.zhihu.com/p/1930672254682928418\n来源：知乎\n著作权归作者所有。商业转载请联系作者获得授权，非商业转载请注明出处。', 'http://xtstuc.dyfl.top/xtsimage/%E6%98%9F%E5%A5%88%E9%85%B1.png', 36, 0, 0, 0, 0, 1, 1, 1, '2025-07-25 17:52:47', '2025-07-27 15:35:58', '2025-07-25 17:52:47'),
(5, '小妹妹', '存档多年时间考虑呢，地址v\n 给你快乐的少女\n指端看v莫斯科吗', 'http://xtstuc.dyfl.top/xtsimage/up7.png', 0, 0, 0, 0, 0, 1, 2, 1, '2025-07-27 15:38:03', '2025-07-27 15:43:03', '2025-07-27 15:38:03');

-- ----------------------------
-- Table structure for t_appointment
-- ----------------------------
DROP TABLE IF EXISTS `t_appointment`;
CREATE TABLE `t_appointment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '预约ID',
  `student_id` bigint NOT NULL COMMENT '预约学生ID',
  `student_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '学生姓名',
  `teacher_id` bigint NOT NULL COMMENT '心理老师ID',
  `appointment_time` datetime NOT NULL COMMENT '预约时间',
  `duration` int NOT NULL DEFAULT 60 COMMENT '时长（分钟）',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '预约描述',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PENDING' COMMENT '状态',
  `cancel_reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '取消原因',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `teacher_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `student_id`(`student_id`) USING BTREE,
  INDEX `teacher_id`(`teacher_id`) USING BTREE,
  CONSTRAINT `t_appointment_ibfk_1` FOREIGN KEY (`student_id`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `t_appointment_ibfk_2` FOREIGN KEY (`teacher_id`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '心理预约表' ROW_FORMAT = Dynamic;

-- 插入预约数据
INSERT INTO `t_appointment` VALUES 
(5, 10, '小天使', 9, '2025-07-30 00:00:00', 60, '天生奴才', 'PENDING', NULL, '2025-07-27 12:33:37', '2025-07-27 12:33:37', '牛逼人');

-- ----------------------------
-- Table structure for t_banner
-- ----------------------------
DROP TABLE IF EXISTS `t_banner`;
CREATE TABLE `t_banner` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '轮播图ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '标题',
  `image_url` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '图片地址',
  `link_url` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '链接地址',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '描述',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '轮播图表' ROW_FORMAT = Dynamic;

-- 插入轮播图数据
INSERT INTO `t_banner` VALUES 
(1, '心理健康月活动', 'http://xtstuc.dyfl.top/xtsimage/up84.png', 'https://example.com/activities/mental-health-month', '5月心理健康月特别活动，参与即可获得免费心理测评一次', 1, 1, '2025-07-22 19:40:30', '2025-07-22 19:40:30'),
(2, '新人专享优惠', 'http://xtstuc.dyfl.top/xtsimage/up84.png', 'https://example.com/promotion/new-user', '新用户注册即送30分钟免费咨询，专业心理咨询师在线等你', 2, 1, '2025-07-22 19:40:30', '2025-07-22 19:40:30'),
(3, '心理讲座预告', 'http://xtstuc.dyfl.top/xtsimage/up84.png', 'https://example.com/lectures', '每周日晚8点，知名心理学教授带你探索内心世界', 3, 1, '2025-07-22 19:40:30', '2025-07-22 19:40:30'),
(4, '天才的烦恼', 'http://xtstuc.dyfl.top/xtsimage/up73.png', '', '测试', 4, 1, '2025-07-24 18:48:56', '2025-07-25 15:23:38');

-- ----------------------------
-- Table structure for t_comment
-- ----------------------------
DROP TABLE IF EXISTS `t_comment`;
CREATE TABLE `t_comment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '评论内容',
  `article_id` bigint NULL DEFAULT NULL COMMENT '所属文章ID',
  `post_id` bigint NULL DEFAULT NULL COMMENT '所属帖子ID',
  `user_id` bigint NOT NULL COMMENT '评论用户ID',
  `parent_id` bigint NULL DEFAULT NULL COMMENT '父评论ID',
  `like_count` int NOT NULL DEFAULT 0 COMMENT '点赞数',
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `article_id`(`article_id`) USING BTREE,
  INDEX `post_id`(`post_id`) USING BTREE,
  INDEX `user_id`(`user_id`) USING BTREE,
  INDEX `parent_id`(`parent_id`) USING BTREE,
  CONSTRAINT `t_comment_ibfk_1` FOREIGN KEY (`article_id`) REFERENCES `t_article` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `t_comment_ibfk_2` FOREIGN KEY (`post_id`) REFERENCES `t_post` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `t_comment_ibfk_3` FOREIGN KEY (`user_id`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `t_comment_ibfk_4` FOREIGN KEY (`parent_id`) REFERENCES `t_comment` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '评论表' ROW_FORMAT = Dynamic;

-- 插入评论数据
INSERT INTO `t_comment` VALUES 
(2, '111', NULL, 2, 1, NULL, 0, 0, '2025-07-26 13:32:19', '2025-07-26 17:03:37'),
(6, 'fuck you', NULL, 2, 1, 2, 0, 0, '2025-07-26 14:07:01', '2025-07-26 14:07:01'),
(7, '平路测试', 4, NULL, 8, NULL, 0, 0, '2025-07-26 17:07:01', '2025-07-26 17:07:01'),
(8, 'fack you fack you', 3, NULL, 8, NULL, 0, 0, '2025-07-26 17:21:10', '2025-07-26 17:21:10');

-- ----------------------------
-- Table structure for t_consultation
-- ----------------------------
DROP TABLE IF EXISTS `t_consultation`;
CREATE TABLE `t_consultation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '咨询ID',
  `student_id` bigint NOT NULL COMMENT '学生ID',
  `teacher_id` bigint NOT NULL COMMENT '心理老师ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '咨询标题',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ONGOING' COMMENT '状态',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `close_time` datetime NULL DEFAULT NULL COMMENT '关闭时间',
  `student_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `teacher_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `student_id`(`student_id`) USING BTREE,
  INDEX `teacher_id`(`teacher_id`) USING BTREE,
  CONSTRAINT `t_consultation_ibfk_1` FOREIGN KEY (`student_id`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `t_consultation_ibfk_2` FOREIGN KEY (`teacher_id`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '在线咨询表' ROW_FORMAT = Dynamic;

-- 插入咨询数据
INSERT INTO `t_consultation` VALUES 
(6, 8, 8, '天才的烦恼', 'ONGOING', '2025-07-24 16:21:30', '2025-07-25 15:59:33', '2025-07-24 16:32:52', '小恶魔', '李大双');

-- ----------------------------
-- Table structure for t_consultation_message
-- ----------------------------
DROP TABLE IF EXISTS `t_consultation_message`;
CREATE TABLE `t_consultation_message` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `consultation_id` bigint NOT NULL COMMENT '咨询ID',
  `sender_id` bigint NOT NULL COMMENT '发送者ID',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '消息内容',
  `attachment` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '附件',
  `is_read` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否已读',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  `receiver_id` bigint NULL DEFAULT NULL COMMENT '接收者ID',
  `sender_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '发送者名字',
  `receiver_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '接收者名字',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `consultation_id`(`consultation_id`) USING BTREE,
  INDEX `sender_id`(`sender_id`) USING BTREE,
  INDEX `receiver_id`(`receiver_id`) USING BTREE,
  CONSTRAINT `t_consultation_message_ibfk_1` FOREIGN KEY (`consultation_id`) REFERENCES `t_consultation` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `t_consultation_message_ibfk_2` FOREIGN KEY (`sender_id`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `t_consultation_message_ibfk_3` FOREIGN KEY (`receiver_id`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '咨询消息表' ROW_FORMAT = Dynamic;

-- 插入咨询消息数据
INSERT INTO `t_consultation_message` VALUES 
(2, 6, 1, '你们好', NULL, 1, '2025-07-24 18:26:47', NULL, 'admin', '小天使'),
(6, 6, 1, '1233', NULL, 0, '2025-07-26 17:48:38', NULL, 'admin', '小天使');

-- ----------------------------
-- Table structure for t_message
-- ----------------------------
DROP TABLE IF EXISTS `t_message`;
CREATE TABLE `t_message` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '留言ID',
  `user_id` bigint NOT NULL COMMENT '留言用户ID',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '留言内容',
  `is_public` tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否公开',
  `is_replied` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否已回复',
  `reply` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '回复内容',
  `reply_user_id` bigint NULL DEFAULT NULL COMMENT '回复用户ID',
  `reply_time` datetime NULL DEFAULT NULL COMMENT '回复时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id`(`user_id`) USING BTREE,
  INDEX `reply_user_id`(`reply_user_id`) USING BTREE,
  CONSTRAINT `t_message_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `t_message_ibfk_2` FOREIGN KEY (`reply_user_id`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '留言表' ROW_FORMAT = Dynamic;

-- 无留言数据

-- ----------------------------
-- Table structure for t_post
-- ----------------------------
DROP TABLE IF EXISTS `t_post`;
CREATE TABLE `t_post` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '帖子ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '帖子标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '帖子内容',
  `user_id` bigint NOT NULL COMMENT '发帖用户ID',
  `zone_id` bigint NOT NULL COMMENT '所属分区ID',
  `view_count` int NOT NULL DEFAULT 0 COMMENT '浏览量',
  `like_count` int NOT NULL DEFAULT 0 COMMENT '点赞量',
  `comment_count` int NOT NULL DEFAULT 0 COMMENT '评论数',
  `is_top` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否置顶',
  `is_essence` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否精华',
  `is_anonymous` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否匿名',
  `status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '状态：正常/禁用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id`(`user_id`) USING BTREE,
  INDEX `zone_id`(`zone_id`) USING BTREE,
  CONSTRAINT `t_post_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `t_post_ibfk_2` FOREIGN KEY (`zone_id`) REFERENCES `t_zone` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '帖子表' ROW_FORMAT = Dynamic;

-- 插入帖子数据
INSERT INTO `t_post` VALUES 
(1, '离婚了，很伤心', '无，测试测试测试', 1, 2, 14, 0, 0, 0, 0, 0, 1, '2025-07-24 12:31:10', '2025-07-24 12:31:10'),
(2, '测试2', '这是新的测试', 1, 3, 52, 0, 0, 0, 0, 0, 1, '2025-07-24 19:32:44', '2025-07-24 19:32:44');

-- ----------------------------
-- Table structure for t_psych_info
-- ----------------------------
DROP TABLE IF EXISTS `t_psych_info`;
CREATE TABLE `t_psych_info` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '心理资讯ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '标题',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '心理医生姓名',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '内容',
  `cover_image` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '封面图片',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `view_count` int NOT NULL DEFAULT 0 COMMENT '浏览量',
  `is_top` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否置顶',
  `status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '状态：发布/草稿',
  `approved` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否审核通过',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `publish_time` datetime NULL DEFAULT NULL COMMENT '发布时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id`(`user_id`) USING BTREE,
  CONSTRAINT `t_psych_info_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '心理资讯表' ROW_FORMAT = Dynamic;

-- 插入心理资讯数据
INSERT INTO `t_psych_info` VALUES 
(1, '主任', '李大双', '心理学高手', 'http://xtstuc.dyfl.top/xtsimage/up84.png', 8, 0, 0, 1, 1, '2025-07-24 11:17:09', '2025-07-27 12:42:52', NULL),
(2, '副主任', '牛逼人', '刚满18岁~', 'http://xtstuc.dyfl.top/xtsimage/%E6%98%9F%E5%A5%88%E9%85%B1.png', 9, 0, 0, 1, 1, '2025-07-26 11:43:05', '2025-07-27 12:42:48', NULL);

-- ----------------------------
-- Table structure for t_system_config
-- ----------------------------
DROP TABLE IF EXISTS `t_system_config`;
CREATE TABLE `t_system_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '配置ID',
  `config_key` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '配置键',
  `config_value` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '配置值',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '描述',
  `enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `config_key`(`config_key`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统配置表' ROW_FORMAT = Dynamic;

-- 无系统配置数据

-- ----------------------------
-- Table structure for t_user_favorite
-- ----------------------------
DROP TABLE IF EXISTS `t_user_favorite`;
CREATE TABLE `t_user_favorite` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `article_id` bigint NULL DEFAULT NULL COMMENT '收藏的文章ID',
  `post_id` bigint NULL DEFAULT NULL COMMENT '收藏的帖子ID',
  `psych_info_id` bigint NULL DEFAULT NULL COMMENT '收藏的心理资讯ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id`(`user_id`) USING BTREE,
  INDEX `article_id`(`article_id`) USING BTREE,
  INDEX `post_id`(`post_id`) USING BTREE,
  INDEX `psych_info_id`(`psych_info_id`) USING BTREE,
  CONSTRAINT `t_user_favorite_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `t_user_favorite_ibfk_2` FOREIGN KEY (`article_id`) REFERENCES `t_article` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `t_user_favorite_ibfk_3` FOREIGN KEY (`post_id`) REFERENCES `t_post` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `t_user_favorite_ibfk_4` FOREIGN KEY (`psych_info_id`) REFERENCES `t_psych_info` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户收藏表' ROW_FORMAT = Dynamic;

-- 插入用户收藏数据
INSERT INTO `t_user_favorite` VALUES 
(2, 1, 4, NULL, NULL, '2025-07-26 12:38:13'),
(4, 1, NULL, 2, NULL, '2025-07-26 13:34:36'),
(5, 1, NULL, 1, NULL, '2025-07-26 13:34:44'),
(6, 1, 3, NULL, NULL, '2025-07-27 10:27:23');

-- 恢复外键检查
SET FOREIGN_KEY_CHECKS = 1;