/*
 Navicat Premium Dump SQL

 Source Server         : 毕设
 Source Server Type    : MySQL
 Source Server Version : 80042 (8.0.42)
 Source Host           : localhost:3308
 Source Schema         : employer-recruitment

 Target Server Type    : MySQL
 Target Server Version : 80042 (8.0.42)
 File Encoding         : 65001

 Date: 09/03/2026 00:14:55
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for application_record
-- ----------------------------
DROP TABLE IF EXISTS `application_record`;
CREATE TABLE `application_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `job_id` bigint NOT NULL COMMENT '职位ID',
  `resume_id` bigint NOT NULL COMMENT '简历ID',
  `applicant_id` bigint NOT NULL COMMENT '应聘者ID',
  `enterprise_id` bigint NOT NULL COMMENT '企业ID',
  `status` tinyint NULL DEFAULT 1 COMMENT '当前阶段',
  `apply_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `feedback` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '各阶段反馈/评价',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_app_user`(`applicant_id` ASC) USING BTREE,
  INDEX `idx_app_ent`(`enterprise_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '投递与流程记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of application_record
-- ----------------------------
INSERT INTO `application_record` VALUES (1, 1, 1, 2, 1, 2, '2026-02-02 14:30:00', '简历已通过筛选，等待安排面试');
INSERT INTO `application_record` VALUES (2, 6, 1, 2, 2, 1, '2026-02-16 10:15:00', '简历投递成功，等待企业查看');
INSERT INTO `application_record` VALUES (3, 11, 1, 2, 3, 3, '2026-02-21 16:45:00', '已通过初筛，进入技术面试环节');
INSERT INTO `application_record` VALUES (4, 11, 2, 3, 3, 4, '2026-02-21 09:20:00', '技术面试通过，等待 HR 面试');
INSERT INTO `application_record` VALUES (5, 1, 2, 3, 1, 1, '2026-02-03 11:10:00', '简历投递成功，等待企业查看');
INSERT INTO `application_record` VALUES (6, 6, 2, 3, 2, 2, '2026-02-17 15:30:00', '简历已通过筛选，等待安排面试');
INSERT INTO `application_record` VALUES (7, 2, 3, 4, 1, 5, '2026-02-06 13:45:00', '所有面试已完成，等待最终结果');
INSERT INTO `application_record` VALUES (8, 7, 3, 4, 2, 3, '2026-02-19 14:20:00', '已通过初筛，进入技术面试环节');
INSERT INTO `application_record` VALUES (9, 12, 3, 4, 3, 1, '2026-02-23 10:05:00', '简历投递成功，等待企业查看');
INSERT INTO `application_record` VALUES (10, 25, 1, 2, 1, 1, '2026-03-07 18:12:21', NULL);
INSERT INTO `application_record` VALUES (11, 24, 1, 2, 3, 1, '2026-03-08 12:54:42', NULL);
INSERT INTO `application_record` VALUES (12, 23, 1, 2, 2, 1, '2026-03-08 12:54:44', NULL);
INSERT INTO `application_record` VALUES (13, 22, 1, 2, 1, 1, '2026-03-08 12:54:45', NULL);
INSERT INTO `application_record` VALUES (14, 21, 1, 2, 3, 1, '2026-03-08 12:54:50', NULL);
INSERT INTO `application_record` VALUES (15, 18, 1, 2, 3, 1, '2026-03-08 12:54:52', NULL);

-- ----------------------------
-- Table structure for chat_message
-- ----------------------------
DROP TABLE IF EXISTS `chat_message`;
CREATE TABLE `chat_message`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息 ID',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'SEND_MSG' COMMENT '消息类型：SEND_MSG-发送消息，JOIN_MSG-加入聊天，LEAVE_MSG-离开聊天',
  `sender_id` bigint NOT NULL COMMENT '发送者 ID',
  `sender_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '发送者名称',
  `receiver_id` bigint NULL DEFAULT NULL COMMENT '接收者 ID',
  `job_id` bigint NOT NULL COMMENT '关联的职位 ID',
  `job_title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '职位标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '消息内容',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `send_time` datetime NULL DEFAULT NULL COMMENT '发送时间',
  `is_read` tinyint NULL DEFAULT 0 COMMENT '是否已读：0-未读，1-已读',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_sender_receiver_job`(`sender_id` ASC, `receiver_id` ASC, `job_id` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 29 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '聊天消息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_message
-- ----------------------------
INSERT INTO `chat_message` VALUES (1, 'SEND_MSG', 2, '张三', 1, 1, 'Java高级开发工程师', '哈喽', '2026-03-03 23:59:11', '2026-03-03 23:59:11', 0);
INSERT INTO `chat_message` VALUES (2, 'SEND_MSG', 2, '张三', 1, 1, 'Java高级开发工程师', '你好', '2026-03-03 23:59:14', '2026-03-03 23:59:14', 0);
INSERT INTO `chat_message` VALUES (3, 'SEND_MSG', 2, '张三', 5, 1, 'Java高级开发工程师', '你好', '2026-03-04 18:14:08', '2026-03-04 18:14:08', 1);
INSERT INTO `chat_message` VALUES (4, 'SEND_MSG', 2, '张三', 7, 6, '算法工程师', '你好', '2026-03-04 18:14:13', '2026-03-04 18:14:13', 1);
INSERT INTO `chat_message` VALUES (5, 'SEND_MSG', 5, '阿里巴巴HR', 2, 1, 'Java高级开发工程师', '你是谁', '2026-03-04 18:15:58', '2026-03-04 18:15:58', 1);
INSERT INTO `chat_message` VALUES (6, 'SEND_MSG', 5, '阿里巴巴HR', 2, 1, 'Java高级开发工程师', '你好', '2026-03-04 22:02:03', '2026-03-04 22:02:03', 1);
INSERT INTO `chat_message` VALUES (7, 'SEND_MSG', 2, '张三', 5, 1, 'Java高级开发工程师', '你好', '2026-03-04 22:02:43', '2026-03-04 22:02:43', 1);
INSERT INTO `chat_message` VALUES (8, 'SEND_MSG', 5, '阿里巴巴HR', 2, 1, 'Java高级开发工程师', '你好', '2026-03-04 22:02:54', '2026-03-04 22:02:54', 1);
INSERT INTO `chat_message` VALUES (9, 'SEND_MSG', 5, '阿里巴巴HR', 2, 1, 'Java高级开发工程师', '你是？', '2026-03-04 22:02:58', '2026-03-04 22:02:58', 1);
INSERT INTO `chat_message` VALUES (10, 'SEND_MSG', 2, '张三', 5, 1, 'Java高级开发工程师', '可', '2026-03-05 14:52:22', '2026-03-05 14:52:22', 1);
INSERT INTO `chat_message` VALUES (11, 'SEND_MSG', 2, '张三', 5, 1, 'Java高级开发工程师', '1', '2026-03-07 18:16:50', '2026-03-07 18:16:50', 1);
INSERT INTO `chat_message` VALUES (12, 'SEND_MSG', 2, '张三', 5, 1, 'Java高级开发工程师', '123', '2026-03-07 18:16:54', '2026-03-07 18:16:54', 1);
INSERT INTO `chat_message` VALUES (13, 'SEND_MSG', 2, '张三', 5, 1, 'Java高级开发工程师', '123', '2026-03-07 18:31:58', '2026-03-07 18:31:58', 1);
INSERT INTO `chat_message` VALUES (14, 'SEND_MSG', 2, '张三', 5, 1, 'Java高级开发工程师', '456789', '2026-03-07 18:32:02', '2026-03-07 18:32:02', 1);
INSERT INTO `chat_message` VALUES (15, 'SEND_MSG', 2, '张三', 5, 1, 'Java高级开发工程师', '你好啊', '2026-03-07 18:44:48', '2026-03-07 18:44:48', 1);
INSERT INTO `chat_message` VALUES (16, 'SEND_MSG', 2, '张三', 5, 1, 'Java高级开发工程师', 'halo', '2026-03-07 18:53:12', '2026-03-07 18:53:12', 1);
INSERT INTO `chat_message` VALUES (17, 'SEND_MSG', 5, '赵六', 2, 1, 'Java高级开发工程师', '你好', '2026-03-07 18:54:20', '2026-03-07 18:54:20', 1);
INSERT INTO `chat_message` VALUES (18, 'SEND_MSG', 7, '阿里巴巴 HR', 2, 6, '算法工程师', 'nihao', '2026-03-07 18:55:38', '2026-03-07 18:55:38', 1);
INSERT INTO `chat_message` VALUES (19, 'SEND_MSG', 7, '阿里巴巴 HR', 2, 1, 'Java 高级开发工程师', '你哈', '2026-03-07 18:55:42', '2026-03-07 18:55:42', 1);
INSERT INTO `chat_message` VALUES (20, 'SEND_MSG', 2, '张三', 5, 1, 'Java高级开发工程师', '你好', '2026-03-07 20:59:55', '2026-03-07 20:59:55', 0);
INSERT INTO `chat_message` VALUES (21, 'SEND_MSG', 7, '阿里巴巴 HR', 2, 6, '算法工程师', '..', '2026-03-07 21:03:46', '2026-03-07 21:03:46', 1);
INSERT INTO `chat_message` VALUES (22, 'SEND_MSG', 2, '张三', 7, 6, '算法工程师', '你好', '2026-03-07 21:13:08', '2026-03-07 21:13:08', 0);
INSERT INTO `chat_message` VALUES (23, 'SEND_MSG', 2, '张三', 7, 6, '算法工程师', '怎么样', '2026-03-07 21:28:11', '2026-03-07 21:28:11', 0);
INSERT INTO `chat_message` VALUES (24, 'SEND_MSG', 2, '张三', 7, 6, '算法工程师', '你好啊', '2026-03-07 21:49:01', '2026-03-07 21:49:01', 0);
INSERT INTO `chat_message` VALUES (25, 'SEND_MSG', 9, '百度招聘', 2, 11, '算法工程师 (搜索推荐)', '在吗', '2026-03-07 21:50:39', '2026-03-07 21:50:39', 1);
INSERT INTO `chat_message` VALUES (26, 'SEND_MSG', 9, '百度招聘', 2, 11, '算法工程师 (搜索推荐)', '啊啊', '2026-03-07 22:12:09', '2026-03-07 22:12:09', 1);
INSERT INTO `chat_message` VALUES (27, 'SEND_MSG', 2, '张三', 9, 11, '算法工程师 (搜索推荐)', '啊啊', '2026-03-07 22:12:28', '2026-03-07 22:12:28', 1);
INSERT INTO `chat_message` VALUES (28, 'SEND_MSG', 2, '张三', 7, 25, '用户体验研究员', '怎么说', '2026-03-08 23:58:46', '2026-03-08 23:58:46', 0);

-- ----------------------------
-- Table structure for chat_session
-- ----------------------------
DROP TABLE IF EXISTS `chat_session`;
CREATE TABLE `chat_session`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '会话 ID',
  `user_id1` bigint NOT NULL COMMENT '用户 ID1（应聘者）',
  `user_id2` bigint NOT NULL COMMENT '用户 ID2（企业 HR）',
  `job_id` bigint NOT NULL COMMENT '职位 ID',
  `job_title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '职位标题',
  `enterprise_id` bigint NULL DEFAULT NULL COMMENT '企业 ID',
  `enterprise_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '企业名称',
  `enterprise_logo` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '企业 Logo',
  `applicant_id` bigint NULL DEFAULT NULL COMMENT '求职者用户 ID',
  `applicant_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '求职者姓名',
  `applicant_avatar` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '求职者头像',
  `last_message` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '最后一条消息内容',
  `last_message_time` datetime NULL DEFAULT NULL COMMENT '最后一条消息时间',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user1_user2_job`(`user_id1` ASC, `user_id2` ASC, `job_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id1` ASC, `user_id2` ASC) USING BTREE,
  INDEX `idx_job_id`(`job_id` ASC) USING BTREE,
  INDEX `idx_last_message_time`(`last_message_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '聊天会话表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_session
-- ----------------------------
INSERT INTO `chat_session` VALUES (1, 2, 5, 1, 'Java高级开发工程师', 1, '阿里巴巴集团', '/uploads/2026/03/03/c8805ca0-58ec-40e8-b116-a910c93321cf.jpg', 2, '张三', '/uploads/2026/03/03/013ac98a-fde3-4bf4-b127-8ee005ba94e6.jpg', '你好', '2026-03-07 18:54:20', '2026-03-03 23:59:05', '2026-03-07 18:54:19');
INSERT INTO `chat_session` VALUES (2, 2, 6, 4, 'C++开发工程师', 2, '腾讯科技有限公司', 'C:\\Users\\ASUS\\Desktop\\图片\\4e68-8046ba87cb31f3ce706598047eab0a1e.jpg', 2, '张三', '/uploads/2026/03/03/013ac98a-fde3-4bf4-b127-8ee005ba94e6.jpg', NULL, NULL, '2026-03-04 00:01:21', '2026-03-07 21:43:11');
INSERT INTO `chat_session` VALUES (3, 2, 7, 6, '算法工程师', 3, '百度在线网络技术公司', 'C:\\Users\\ASUS\\Desktop\\图片\\9baee455391621a07624a08b52d840bd.jpg', 2, '张三', '/uploads/2026/03/03/013ac98a-fde3-4bf4-b127-8ee005ba94e6.jpg', '..', '2026-03-07 21:03:46', '2026-03-04 00:01:22', '2026-03-07 21:43:44');
INSERT INTO `chat_session` VALUES (4, 2, 7, 1, 'Java 高级开发工程师', 1, '阿里巴巴集团', '', 2, '张三', '/uploads/2026/03/07/625268b7-da9d-4a26-81e3-d2c8062b7d41.jpg', '你哈', '2026-03-07 18:55:42', '2026-03-07 18:12:07', '2026-03-07 18:55:41');
INSERT INTO `chat_session` VALUES (5, 2, 8, 6, 'C++ 高级开发工程师 (游戏)', 2, '腾讯科技有限公司', '', 2, '张三', '/uploads/2026/03/07/625268b7-da9d-4a26-81e3-d2c8062b7d41.jpg', NULL, NULL, '2026-03-07 18:12:11', '2026-03-07 18:12:11');
INSERT INTO `chat_session` VALUES (6, 2, 9, 11, '算法工程师 (搜索推荐)', 3, '百度在线网络技术公司', '', 2, '张三', '/uploads/2026/03/07/625268b7-da9d-4a26-81e3-d2c8062b7d41.jpg', '啊啊', '2026-03-07 22:12:28', '2026-03-07 18:12:11', '2026-03-07 22:12:27');
INSERT INTO `chat_session` VALUES (7, 2, 7, 25, '用户体验研究员', 1, '阿里巴巴集团', '/uploads/2026/03/07/174284a6-68c3-44c9-9b1f-120512e2d149.png', 2, '张三', '/uploads/2026/03/07/3e364dd8-3528-49b5-a620-d7c226019f48.jpg', '怎么说', '2026-03-08 23:58:46', '2026-03-08 23:58:42', '2026-03-08 23:58:46');

-- ----------------------------
-- Table structure for enterprise
-- ----------------------------
DROP TABLE IF EXISTS `enterprise`;
CREATE TABLE `enterprise`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '关联sys_user(负责人账号)',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '企业名称',
  `logo` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '企业Logo',
  `industry` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '行业类别',
  `scale` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '人员规模',
  `enterprise_rating` decimal(3, 1) NULL DEFAULT NULL COMMENT '企业评分(0-5)',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '公司介绍',
  `license_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '营业执照图',
  `audit_status` tinyint NULL DEFAULT 0 COMMENT '审核状态: 0-待审, 1-通过, 2-驳回',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '企业信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of enterprise
-- ----------------------------
INSERT INTO `enterprise` VALUES (1, 7, '阿里巴巴集团', '/uploads/2026/03/07/174284a6-68c3-44c9-9b1f-120512e2d149.png', '互联网/IT', '1000 人以上', 4.8, '阿里巴巴集团成立于 1999 年，是全球领先的互联网科技公司，致力于让天下没有难做的生意。\r\n\r\n【发展历程】\r\n• 1999 年，马云带领 18 位创始人在杭州创立阿里巴巴\r\n• 2003 年，创立淘宝网，开启 C2C 电商时代\r\n• 2004 年，推出支付宝，引领中国支付行业变革\r\n• 2009 年，创立天猫，打造 B2C 电商平台\r\n• 2014 年，在纽约证券交易所上市，创全球最大 IPO 纪录\r\n• 2019 年，提出\"新商业操作系统\"战略\r\n• 2023 年，启动\"1+6+N\"组织变革\r\n\r\n【业务版图】\r\n阿里巴巴集团现拥有六大业务集团和多个业务公司：\r\n• 淘宝天猫商业集团：全球最大的电商生态系统\r\n• 阿里云智能集团：中国第一、全球前三的云服务提供商\r\n• 本地生活集团：饿了么、高德地图等生活服务\r\n• 菜鸟集团：全球智慧物流网络\r\n• 国际数字商业集团：Lazada、AliExpress 等海外业务\r\n• 大文娱集团：优酷、阿里影业等文化娱乐业务\r\n\r\n【技术创新】\r\n• 达摩院：致力于探索前沿科技，包括 AI、量子计算、芯片等\r\n• 平头哥：自主研发 AI 芯片和量子处理器\r\n• 阿里云：提供全球领先的云计算和大数据服务\r\n\r\n【企业文化】\r\n使命：让天下没有难做的生意\r\n愿景：活 102 年，成为跨越三个世纪的企业\r\n价值观：客户第一、员工第二、股东第三', '/uploads/2026/03/07/ede41169-3148-45eb-bff8-c39392adde77.png', 1, '2026-01-07 11:00:00');
INSERT INTO `enterprise` VALUES (2, 8, '腾讯科技有限公司', '/uploads/2026/03/07/3d052a88-8511-40c1-add6-d73c7252d697.jpg', '互联网/IT', '1000 人以上', 4.7, '腾讯成立于 1998 年，是一家世界领先的互联网科技公司，用创新的产品和服务提升全球各地人们的生活品质。\r\n\r\n【公司概况】\r\n• 创立时间：1998 年 11 月\r\n• 创始人：马化腾、张志东等五位创始人\r\n• 总部地点：中国深圳\r\n• 上市情况：2004 年在香港联交所上市（股票代码：00700）\r\n• 员工规模：超过 10 万人\r\n\r\n【核心业务】\r\n【1】社交平台\r\n• 微信：月活跃用户超 13 亿，国民级社交应用\r\n• QQ：月活跃用户超 5.8 亿，年轻用户聚集地\r\n• QQ 空间：中国最大的社交网络之一\r\n\r\n【2】数字内容\r\n• 腾讯视频：中国领先的在线视频平台\r\n• 腾讯音乐：拥有 QQ 音乐、酷狗音乐、酷我音乐\r\n• 腾讯新闻：日均活跃用户超 1 亿的资讯平台\r\n• 阅文集团：中国最大的网络文学平台\r\n\r\n【3】网络游戏\r\n• 《王者荣耀》：全球最受欢迎的移动游戏\r\n• 《和平精英》：战术竞技类手游标杆\r\n• 《英雄联盟》：全球顶尖的 PC 端游\r\n• 《VALORANT》：拳头公司开发的战术射击游戏\r\n\r\n【4】金融科技\r\n• 微信支付：中国移动支付双巨头之一\r\n• 理财通：互联网财富管理平台\r\n• 微粒贷：互联网小额信贷产品\r\n\r\n【5】云服务\r\n• 腾讯云：中国第二大云服务提供商\r\n• 企业微信：超过 1000 万企业用户\r\n• 腾讯会议：日活用户超千万的视频会议工具\r\n\r\n【技术创新】\r\n• AI 实验室：专注于计算机视觉、语音识别、自然语言处理\r\n• 区块链：自主研发的区块链底层技术\r\n• 量子实验室：探索量子计算和量子通信\r\n\r\n【社会责任】\r\n• 腾讯公益：中国最大的互联网公益平台\r\n• 99 公益日：全球互联网公益日\r\n• 碳减排承诺：2030 年实现自身运营及供应链碳中和', '/uploads/2026/03/07/fc35cee4-22cc-4d11-a716-3931c0e09740.png', 1, '2026-01-08 11:00:00');
INSERT INTO `enterprise` VALUES (3, 9, '百度在线网络技术公司', '/uploads/2026/03/07/f4de808d-4219-4f9d-882f-52b420767662.jpg', '互联网/IT', '1000 人以上', 4.5, '百度是全球最大的中文搜索引擎，致力于让网民更便捷地获取信息，找到所求。\r\n\r\n【公司历程】\r\n• 2000 年：李彦宏和徐勇在北京创立百度\r\n• 2005 年：在美国纳斯达克上市\r\n• 2010 年：推出\"框计算\"概念\r\n• 2013 年：成立深度学习研究院\r\n• 2017 年：All in AI，全面布局人工智能\r\n• 2021 年：在港交所双重主要上市\r\n• 2023 年：文心一言正式发布\r\n\r\n【核心业务】\r\n【1】搜索服务\r\n• 百度搜索：中文搜索市场占有率超 70%\r\n• 百度知道：全球最大的中文问答社区\r\n• 百度百科：全球最大的中文网络百科全书\r\n• 百度文库：中国领先的文档分享平台\r\n• 百度地图：中国领先的智能地图和位置服务\r\n\r\n【2】人工智能\r\n• 文心一言：百度自主研发的大语言模型\r\n• 飞桨：中国首个自主研发的深度学习平台\r\n• 百度智能云：提供 AI 驱动的云服务\r\n• Apollo：全球领先的自动驾驶开放平台\r\n• 小度助手：中国领先的 AI 语音助手\r\n\r\n【3】智能交通\r\n• Apollo Go：自动驾驶出行服务平台\r\n• ACE 智能交通：车路协同智能交通解决方案\r\n• 智能云舱：智能座舱解决方案\r\n\r\n【技术实力】\r\n• 全球 AI 专利申请量前列\r\n• 深度学习专利数全球领先\r\n• 自动驾驶专利中国第一\r\n• 语音识别准确率超 98%\r\n• 自然语言处理技术国际领先\r\n\r\n【企业文化】\r\n使命：用科技让复杂的世界更简单\r\n愿景：成为最懂用户的公司\r\n价值观：简单可依赖', '/uploads/2026/03/07/69370ef5-dc70-45d6-bd43-90fd130cc727.png', 1, '2026-01-09 11:00:00');

-- ----------------------------
-- Table structure for interview
-- ----------------------------
DROP TABLE IF EXISTS `interview`;
CREATE TABLE `interview`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `app_record_id` bigint NOT NULL COMMENT '关联投递记录',
  `interview_time` datetime NOT NULL COMMENT '面试时间',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '面试地点(或会议链接)',
  `interviewer` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '面试官姓名',
  `type` tinyint NULL DEFAULT NULL COMMENT '面试类型: 0-线下面试, 1-远程面试',
  `status` tinyint NULL DEFAULT 0 COMMENT '0-待进行, 1-已完成, 2-已取消',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '面试安排表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of interview
-- ----------------------------
INSERT INTO `interview` VALUES (1, 1, '2026-02-10 14:00:00', '杭州市余杭区文一西路 969 号阿里巴巴西溪园区', '张经理', 0, 1);
INSERT INTO `interview` VALUES (2, 3, '2026-02-25 10:00:00', 'https://meeting.baidu.com/interview/123456', '王总监', 1, 0);
INSERT INTO `interview` VALUES (3, 4, '2026-02-28 15:30:00', '北京市海淀区上地十街 10 号百度大厦', '李 HR', 0, 0);
INSERT INTO `interview` VALUES (4, 6, '2026-02-20 09:30:00', '深圳市南山区高新科技园腾讯大厦', '赵经理', 0, 2);
INSERT INTO `interview` VALUES (5, 7, '2026-02-15 13:00:00', '北京市朝阳区望京 SOHO 阿里巴巴北京办公室', '孙总监', 0, 1);
INSERT INTO `interview` VALUES (6, 8, '2026-02-22 11:00:00', '广州市天河区科韵路腾讯广州研发中心', '周设计师', 0, 0);

-- ----------------------------
-- Table structure for job_post
-- ----------------------------
DROP TABLE IF EXISTS `job_post`;
CREATE TABLE `job_post`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `enterprise_id` bigint NOT NULL COMMENT '所属企业',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '职位标题',
  `category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '职位类别',
  `salary_min` int NULL DEFAULT NULL COMMENT '最低薪资(k)',
  `salary_max` int NULL DEFAULT NULL COMMENT '最高薪资(k)',
  `is_urgent` tinyint NULL DEFAULT 0 COMMENT '是否紧急招聘: 0-否, 1-是',
  `is_hot` tinyint NULL DEFAULT 0 COMMENT '是否热门职位: 0-否, 1-是',
  `job_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '全职' COMMENT '职位类型: 全职,兼职,实习',
  `experience` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '经验要求: 经验不限,1-3年,3-5年等',
  `education` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学历要求: 学历不限,大专,本科等',
  `skills` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '技能标签,逗号分隔',
  `view_count` int NULL DEFAULT 0 COMMENT '浏览次数',
  `city` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '城市',
  `requirement` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '任职要求',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '职位描述',
  `hot_level` int NULL DEFAULT 0 COMMENT '热度值(点击量)',
  `status` tinyint NULL DEFAULT 1 COMMENT '1-招聘中, 0-已下架',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_enterprise`(`enterprise_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 26 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '招聘职位表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of job_post
-- ----------------------------
INSERT INTO `job_post` VALUES (1, 1, 'Java 高级开发工程师', '技术研发', 30, 50, 1, 1, '全职', '3-5 年', '本科', 'Java,Spring,分布式，微服务', 256, '杭州', '【任职要求】\r\n1. 计算机相关专业本科及以上学历，3-5 年 Java 开发经验\r\n2. 扎实的 Java 基础，熟悉 JVM 原理，了解 GC 机制和性能调优\r\n3. 精通 Spring 全家桶，深入理解 Spring Boot、Spring Cloud 原理\r\n4. 熟悉分布式系统的设计，了解 CAP 理论、分布式事务解决方案\r\n5. 有高并发、大流量系统经验者优先\r\n6. 有电商系统、支付系统经验者优先\r\n7. 具备良好的编码习惯和技术文档能力\r\n8. 有强烈的技术热情和良好的团队协作能力\r\n\r\n【加分项】\r\n• 有双 11 等大促系统经验\r\n• 有开源项目贡献经验\r\n• 在技术社区有影响力', '【岗位职责】\r\n1. 负责淘宝/天猫核心交易系统的架构设计、开发与优化，支撑双 11 等大促场景\r\n2. 参与高并发、高可用分布式系统的设计与实现，保障系统稳定性\r\n3. 负责微服务架构的演进与优化，推动服务治理和性能调优\r\n4. 设计和实现通用的技术组件和中间件，提升研发效率\r\n5. 参与技术难题攻关，持续优化系统性能和用户体验\r\n\r\n【技术栈】\r\n• 核心语言：Java 8/11\r\n• 框架技术：Spring Boot、Spring Cloud、Dubbo\r\n• 数据存储：MySQL、Redis、MongoDB、Elasticsearch\r\n• 消息中间件：RocketMQ、Kafka\r\n• 容器技术：Docker、Kubernetes\r\n• 监控工具：Prometheus、Grafana、SkyWalking', 121, 1, '2026-02-01 09:00:00');
INSERT INTO `job_post` VALUES (2, 1, '前端开发工程师', '技术研发', 25, 40, 0, 1, '全职', '1-3 年', '本科', 'JavaScript,Vue,React,Node.js', 189, '北京', '【任职要求】\r\n1. 计算机相关专业本科及以上学历，1-3 年前端开发经验\r\n2. 扎实的前端基础，精通 HTML、CSS、JavaScript\r\n3. 熟悉 ES6+ 语法，了解 TypeScript\r\n4. 熟练掌握 React 或 Vue 框架，理解其核心原理\r\n5. 熟悉前端工程化，了解 Webpack、Vite 等构建工具\r\n6. 具备良好的代码风格和文档能力\r\n7. 有 B 端产品开发经验者优先\r\n8. 对用户体验有追求，对新技术有热情\r\n\r\n【加分项】\r\n• 有大型项目架构经验\r\n• 有开源项目或技术博客\r\n• 了解 Node.js 后端开发', '【岗位职责】\r\n1. 负责阿里云控制台的前端架构设计、开发与优化\r\n2. 参与复杂 B 端产品的前端实现，提升用户体验和开发效率\r\n3. 设计和实现可复用的前端组件库，推动前端工程化建设\r\n4. 持续优化页面性能，提升首屏加载速度和交互流畅度\r\n5. 探索前端新技术，推动团队技术升级\r\n\r\n【技术栈】\r\n• 核心框架：React、Vue3、TypeScript\r\n• 状态管理：Redux、Mobx、Pinia\r\n• 构建工具：Webpack、Vite、Rollup\r\n• CSS 方案：Sass、Less、Styled-components\r\n• 可视化工具：ECharts、AntV、Three.js\r\n• 测试框架：Jest、React Testing Library', 85, 1, '2026-02-05 10:00:00');
INSERT INTO `job_post` VALUES (3, 1, '产品经理 (电商方向)', '产品经理', 35, 60, 0, 0, '全职', '3-5 年', '本科', '产品设计，用户研究，数据分析', 142, '上海', '1. 3 年以上互联网产品经验\n2. 熟悉产品设计流程，有成功产品案例\n3. 优秀的沟通协调能力', '负责电商产品规划，推动产品功能迭代和用户体验优化。', 45, 1, '2026-02-10 11:00:00');
INSERT INTO `job_post` VALUES (4, 1, '数据分析师', '技术研发', 20, 35, 0, 1, '全职', '1-3 年', '本科', 'SQL,Python,Tableau，统计学', 167, '杭州', '1. 统计学、数学或计算机相关专业\n2. 熟练使用 SQL 和 Python 进行数据分析\n3. 有电商数据分析经验者优先', '负责电商业务数据分析，为决策提供数据支持。', 62, 1, '2026-02-12 14:00:00');
INSERT INTO `job_post` VALUES (5, 1, '测试开发工程师', '技术研发', 22, 38, 1, 0, '全职', '3-5 年', '本科', 'Java,Python,Selenium，自动化测试', 98, '深圳', '1. 计算机相关专业，3 年以上测试开发经验\n2. 熟悉自动化测试框架和持续集成\n3. 有性能测试经验者优先', '负责电商平台自动化测试体系建设和性能测试。', 38, 1, '2026-02-14 09:30:00');
INSERT INTO `job_post` VALUES (6, 2, 'C++ 高级开发工程师 (游戏)', '技术研发', 40, 70, 1, 1, '全职', '5-10 年', '硕士', 'C++,Linux，网络编程，游戏开发', 321, '深圳', '【任职要求】\r\n1. 计算机相关专业本科及以上学历，5 年以上 C++ 开发经验\r\n2. 扎实的 C++ 基础，熟悉 STL、Boost 等常用库\r\n3. 熟悉计算机图形学，了解渲染管线和着色器编程\r\n4. 了解游戏引擎架构，有 Unreal 或 Unity 开发经验者优先\r\n5. 具备良好的算法和数据结构基础\r\n6. 有大型游戏项目开发经验者优先\r\n7. 对游戏开发有热情，具备良好的团队协作能力\r\n\r\n【加分项】\r\n• 有 3A 游戏开发经验\r\n• 有游戏引擎底层开发经验\r\n• 在 GitHub 有游戏相关开源项目', '【岗位职责】\r\n1. 负责游戏引擎核心模块（渲染、物理、动画等）的设计与开发\r\n2. 参与游戏服务器架构设计，支撑百万级并发\r\n3. 优化游戏性能，提升帧率、降低延迟和功耗\r\n4. 开发和维护游戏开发工具和编辑器，提升研发效率\r\n5. 解决游戏开发中的技术难题，推动技术创新\r\n\r\n【技术栈】\r\n• 编程语言：C++11/14/17\r\n• 图形 API：DirectX、OpenGL、Vulkan\r\n• 游戏引擎：Unreal Engine、自研引擎\r\n• 网络框架：TCP/UDP、HTTP/HTTPS\r\n• 数据库：MySQL、Redis、MongoDB\r\n• 工具链：Git、Perforce、Jenkins', 210, 1, '2026-02-15 09:00:00');
INSERT INTO `job_post` VALUES (7, 2, 'UI/UX 设计师', '技术研发', 20, 35, 0, 0, '全职', '1-3 年', '本科', 'UI 设计，交互设计，Sketch,Figma', 98, '广州', '1. 美术、设计相关专业\n2. 熟练掌握 Sketch、Figma 等设计工具\n3. 有移动端产品设计经验', '负责腾讯会议 UI 设计，参与产品视觉风格定义。', 32, 1, '2026-02-18 10:00:00');
INSERT INTO `job_post` VALUES (8, 2, '后端开发工程师 (Go)', '技术研发', 35, 55, 0, 1, '全职', '3-5 年', '本科', 'Go,gRPC,Kubernetes，微服务', 234, '北京', '【任职要求】\r\n1. 计算机相关专业本科及以上学历，3 年以上后端开发经验\r\n2. 精通 Go 语言，了解其并发模型和内存管理\r\n3. 熟悉微服务架构，了解服务发现、负载均衡、熔断等机制\r\n4. 熟悉分布式系统的设计，了解 CAP 理论\r\n5. 有高并发、大流量系统经验者优先\r\n6. 有云服务平台开发经验者优先\r\n7. 具备良好的编码习惯和团队协作能力\r\n\r\n【加分项】\r\n• 有 Kubernetes 相关开发经验\r\n• 有 Service Mesh 实践经验\r\n• 在技术社区有影响力', '【岗位职责】\r\n1. 负责腾讯云后端服务的设计、开发与优化\r\n2. 参与微服务架构设计与实现，提升系统可扩展性\r\n3. 开发和优化高性能、高可用的分布式系统\r\n4. 设计和实现通用的技术组件和中间件\r\n5. 持续优化系统性能，保障服务稳定性\r\n\r\n【技术栈】\r\n• 核心语言：Go、Python\r\n• 框架技术：Gin、Beego、gRPC\r\n• 数据存储：MySQL、Redis、MongoDB、Etcd\r\n• 消息中间件：Kafka、RabbitMQ、Pulsar\r\n• 容器技术：Docker、Kubernetes、Consul\r\n• 监控工具：Prometheus、Grafana、ELK', 95, 1, '2026-02-20 11:00:00');
INSERT INTO `job_post` VALUES (9, 2, '运营经理 (内容方向)', '运营', 25, 45, 0, 0, '全职', '3-5 年', '本科', '内容运营，用户增长，数据分析', 156, '成都', '1. 3 年以上互联网内容运营经验\n2. 熟悉内容生态建设和用户增长策略\n3. 优秀的沟通协调和资源整合能力', '负责腾讯新闻内容生态建设，提升用户活跃度和留存率。', 48, 1, '2026-02-22 14:00:00');
INSERT INTO `job_post` VALUES (10, 2, '安全工程师', '技术研发', 30, 50, 1, 0, '全职', '3-5 年', '本科', '网络安全，渗透测试，漏洞分析', 127, '深圳', '1. 计算机或信息安全相关专业\n2. 熟悉常见 Web 漏洞原理和防御方法\n3. 有 CTF 竞赛经验者优先', '负责腾讯系产品安全攻防，保障业务安全。', 55, 1, '2026-02-24 09:00:00');
INSERT INTO `job_post` VALUES (11, 3, '算法工程师 (搜索推荐)', '技术研发', 50, 100, 1, 1, '全职', '3-5 年', '硕士', '机器学习，深度学习，Python,TensorFlow', 278, '北京', '【任职要求】\r\n1. 计算机、数学、统计等相关专业硕士及以上学历\r\n2. 扎实的机器学习基础，熟悉常见的深度学习模型\r\n3. 熟悉搜索推荐系统架构，了解召回、排序等核心算法\r\n4. 熟练使用 TensorFlow 或 PyTorch 等深度学习框架\r\n5. 具备良好的算法和数据结构基础\r\n6. 有搜索推荐、广告系统经验者优先\r\n7. 在顶会发表过论文者优先\r\n\r\n【加分项】\r\n• 有大规模推荐系统经验\r\n• 在 KDD、RecSys 等顶会有论文\r\n• 有开源项目或技术博客', '【岗位职责】\r\n1. 负责百度搜索推荐系统的算法研发，包括召回、排序、重排等核心环节\r\n2. 设计和实现大规模机器学习模型，提升搜索质量和用户体验\r\n3. 参与深度学习模型的训练和部署，优化模型性能\r\n4. 跟踪业界前沿技术，推动算法创新和落地\r\n5. 与工程团队协作，推动算法的线上应用\r\n\r\n【技术栈】\r\n• 深度学习框架：TensorFlow、PyTorch、PaddlePaddle\r\n• 编程语言：Python、C++\r\n• 大数据平台：Hadoop、Spark、Flink\r\n• 向量检索：Faiss、Annoy、Milvus\r\n• 模型部署：TensorRT、ONNX、Serving', 156, 1, '2026-02-20 09:00:00');
INSERT INTO `job_post` VALUES (12, 3, '运维开发工程师', '技术研发', 25, 45, 0, 0, '全职', '3-5 年', '本科', 'Linux,Shell,Docker,Kubernetes', 76, '上海', '1. 熟悉 Linux 系统管理和 Shell 编程\n2. 熟悉 Docker、Kubernetes 等容器技术\n3. 有大规模集群运维经验者优先', '负责百度云基础设施运维，保障系统稳定运行。', 28, 1, '2026-02-22 11:00:00');
INSERT INTO `job_post` VALUES (13, 3, 'AI 产品总监', '产品经理', 60, 100, 0, 1, '全职', '5-10 年', '硕士', 'AI 产品，战略规划，团队管理', 189, '北京', '1. 硕士及以上学历，8 年以上 AI 产品经验\n2. 熟悉 AI 技术发展趋势和商业化路径\n3. 优秀的战略思维和团队管理能力', '负责百度 AI 产品线规划和商业化落地。', 79, 1, '2026-02-25 10:00:00');
INSERT INTO `job_post` VALUES (14, 3, '前端架构师', '技术研发', 45, 80, 0, 0, '全职', '5-10 年', '本科', 'JavaScript,TypeScript，微前端，性能优化', 201, '深圳', '1. 8 年以上前端开发经验，3 年以上架构经验\n2. 精通前端技术栈，有大型项目架构经验\n3. 优秀的技术规划和团队赋能能力', '负责百度智能云前端架构设计和技术选型。', 92, 1, '2026-02-26 14:30:00');
INSERT INTO `job_post` VALUES (15, 3, '人力资源专员', '人力资源', 12, 20, 0, 0, '全职', '1-3 年', '本科', '招聘，员工关系，HR 系统', 65, '北京', '1. 人力资源或相关专业本科及以上学历\n2. 1 年以上招聘或员工关系经验\n3. 良好的沟通协调和抗压能力', '负责百度技术岗位招聘和员工关系管理。', 18, 1, '2026-02-27 09:00:00');
INSERT INTO `job_post` VALUES (16, 1, '移动端开发工程师 (iOS)', '技术研发', 28, 45, 0, 1, '全职', '3-5 年', '本科', 'Swift,Objective-C,iOS SDK', 145, '杭州', '1. 3 年以上 iOS 开发经验\n2. 精通 Swift 和 Objective-C\n3. 有上架 App Store 作品者优先', '负责淘宝 iOS 客户端核心功能开发。', 68, 1, '2026-02-28 10:00:00');
INSERT INTO `job_post` VALUES (17, 2, '区块链研发工程师', '技术研发', 40, 70, 1, 0, '全职', '3-5 年', '本科', '区块链，Solidity，智能合约，Go', 178, '深圳', '【任职要求】\r\n1. 计算机相关专业本科及以上学历，3 年以上区块链开发经验\r\n2. 熟悉区块链原理，了解常见共识算法（PoW、PoS、PBFT 等）\r\n3. 有智能合约开发经验，熟悉 Solidity 语言\r\n4. 熟悉 Go 或 Rust 语言，有系统级开发经验\r\n5. 了解密码学基础，了解常见加密算法\r\n6. 有区块链底层平台开发经验者优先\r\n7. 对区块链技术有热情，具备良好的团队协作能力\r\n\r\n【加分项】\r\n• 有公链开发经验\r\n• 熟悉 DeFi、NFT 等应用\r\n• 在 GitHub 有区块链相关项目', '【岗位职责】\r\n1. 负责腾讯区块链平台底层技术的研发和优化\r\n2. 设计和实现智能合约引擎，支持多种合约语言\r\n3. 参与共识算法、密码学等核心技术的研发\r\n4. 开发区块链应用场景，推动技术落地\r\n5. 跟踪区块链前沿技术，进行技术预研\r\n\r\n【技术栈】\r\n• 区块链平台：Fabric、FISCO BCOS、自研链\r\n• 智能合约：Solidity、Go、Java\r\n• 密码学：椭圆曲线、零知识证明、多方安全计算\r\n• 编程语言：Go、Rust、C++\r\n• 分布式系统：P2P 网络、共识算法', 73, 1, '2026-03-01 09:00:00');
INSERT INTO `job_post` VALUES (18, 3, '自然语言处理工程师', '技术研发', 45, 80, 1, 1, '全职', '3-5 年', '硕士', 'NLP,BERT,Transformer,Python', 234, '北京', '【任职要求】\r\n1. 计算机、人工智能、语言学等相关专业硕士及以上学历\r\n2. 扎实的 NLP 基础，熟悉常见的自然语言处理任务\r\n3. 熟悉 Transformer 架构，了解 BERT、GPT 等预训练模型\r\n4. 熟练使用 PaddlePaddle 或 PyTorch 等深度学习框架\r\n5. 具备良好的算法和数据结构基础\r\n6. 有大语言模型研发经验者优先\r\n7. 在 ACL、EMNLP、NAACL 等顶会发表过论文者优先\r\n\r\n【加分项】\r\n• 参与过开源 NLP 项目\r\n• 有大规模语言模型训练经验\r\n• 在技术社区有影响力', '【岗位职责】\r\n1. 负责文心一言大语言模型的研发和优化\r\n2. 参与自然语言处理核心算法研究，包括文本理解、生成、对话等\r\n3. 设计和实现 NLP 模型，提升模型效果和推理效率\r\n4. 跟踪业界前沿技术，推动技术创新和落地\r\n5. 与产品团队合作，推动 NLP 技术的应用\r\n\r\n【技术栈】\r\n• 深度学习框架：PaddlePaddle、PyTorch、TensorFlow\r\n• 预训练模型：BERT、GPT、Transformer-XL\r\n• 编程语言：Python、C++\r\n• 分布式训练：PaddlePaddle Distributed、DeepSpeed\r\n• 模型压缩：量化、剪枝、知识蒸馏', 145, 1, '2026-03-02 11:00:00');
INSERT INTO `job_post` VALUES (19, 1, '销售经理 (大客户)', '销售', 20, 50, 0, 0, '全职', '3-5 年', '本科', '大客户销售，商务谈判，行业解决方案', 112, '上海', '1. 5 年以上 ToB 销售经验\n2. 有互联网行业客户资源优先\n3. 优秀的商务谈判和方案呈现能力', '负责阿里云大客户销售和业务拓展。', 42, 1, '2026-03-03 14:00:00');
INSERT INTO `job_post` VALUES (20, 2, '游戏策划 (数值)', '运营', 25, 45, 0, 1, '全职', '3-5 年', '本科', '游戏策划，数值平衡，Excel,VBA', 167, '广州', '1. 3 年以上游戏数值策划经验\n2. 熟悉游戏数值体系搭建和平衡\n3. 有成功上线项目经验者优先', '负责腾讯游戏数值体系设计和平衡调整。', 58, 1, '2026-03-04 10:00:00');
INSERT INTO `job_post` VALUES (21, 3, '技术文档工程师', '技术研发', 15, 25, 0, 0, '全职', '1-3 年', '本科', '文档写作，技术翻译，API 文档', 56, '北京', '1. 本科及以上学历，计算机或英语相关专业\n2. 优秀的中英文写作和翻译能力\n3. 有技术文档撰写经验者优先', '负责百度 AI 开放平台技术文档编写。', 16, 1, '2026-03-05 09:00:00');
INSERT INTO `job_post` VALUES (22, 1, '云计算架构师', '技术研发', 50, 90, 1, 1, '全职', '5-10 年', '本科', '云计算，架构设计，容器，微服务', 198, '杭州', '【任职要求】\r\n1. 计算机相关专业本科及以上学历，8 年以上架构设计经验\r\n2. 精通云计算技术，熟悉 IaaS、PaaS、SaaS 架构\r\n3. 深入理解容器技术和 Kubernetes 生态\r\n4. 熟悉微服务架构，有大型分布式系统设计经验\r\n5. 了解 DevOps 和持续集成/持续部署\r\n6. 具备良好的沟通能力和技术影响力\r\n7. 有云服务平台架构经验者优先\r\n\r\n【加分项】\r\n• CKA/CKAD 等 Kubernetes 认证\r\n• 有开源项目贡献经验\r\n• 在技术社区有影响力', '【岗位职责】\r\n1. 负责阿里云企业级解决方案的架构设计和技术选型\r\n2. 参与云计算产品的规划和设计，提升产品竞争力\r\n3. 设计和实现高可用、高扩展的云平台架构\r\n4. 推动云原生技术的落地，包括容器、微服务、Serverless 等\r\n5. 为客户提供技术咨询和解决方案，解决复杂技术问题\r\n\r\n【技术栈】\r\n• 云平台：阿里云、Kubernetes、OpenStack\r\n• 容器技术：Docker、Kubernetes、Helm、Istio\r\n• 微服务：Spring Cloud、Dubbo、gRPC\r\n• 数据库：RDS、PolarDB、Redis、MongoDB\r\n• 中间件：RocketMQ、Kafka、Elasticsearch\r\n• 监控运维：Prometheus、Grafana、SkyWalking', 88, 1, '2026-03-06 11:00:00');
INSERT INTO `job_post` VALUES (23, 2, '短视频运营', '运营', 15, 30, 0, 0, '全职', '1-3 年', '本科', '短视频，内容创作，数据分析', 134, '成都', '1. 1 年以上短视频运营经验\n2. 熟悉抖音、快手等平台运营规则\n3. 有爆款内容创作经验者优先', '负责腾讯视频号内容运营和粉丝增长。', 35, 1, '2026-03-07 14:00:00');
INSERT INTO `job_post` VALUES (24, 3, '智能驾驶算法工程师', '技术研发', 55, 100, 1, 1, '全职', '3-5 年', '硕士', '自动驾驶，计算机视觉，SLAM,C++', 289, '上海', '1. 计算机、自动化相关专业硕士及以上\n2. 熟悉自动驾驶感知或定位算法\n3. 有实际项目落地经验者优先', '负责 Apollo 自动驾驶感知算法研发。', 170, 1, '2026-03-08 09:00:00');
INSERT INTO `job_post` VALUES (25, 1, '用户体验研究员', '产品经理', 25, 40, 0, 0, '全职', '3-5 年', '硕士', '用户研究，定性研究，定量研究', 87, '北京', '1. 心理学、人机交互相关专业硕士及以上\n2. 3 年以上用户研究经验\n3. 熟悉定性和定量研究方法', '负责阿里系产品用户体验研究和洞察。', 35, 1, '2026-03-09 10:00:00');

-- ----------------------------
-- Table structure for resume
-- ----------------------------
DROP TABLE IF EXISTS `resume`;
CREATE TABLE `resume`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '关联sys_user',
  `real_name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '真实姓名',
  `gender` tinyint NULL DEFAULT NULL COMMENT '性别: 0-女, 1-男, 2-保密',
  `birthday` date NULL DEFAULT NULL COMMENT '出生日期',
  `edu_level` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '最高学历(关联字典)',
  `experience_year` int NULL DEFAULT 0 COMMENT '工作年限',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系电话',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '简历邮箱',
  `tags` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '个人标签(如: Java,Vue,大厂经历)',
  `content_json` json NULL COMMENT '结构化内容(存储教育经历、工作项目经验等详情)',
  `md_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT 'Markdown 格式的简历内容',
  `attachment_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原始简历文件(PDF/Word)地址',
  `pdf_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '生成的 PDF 简历地址',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `resume_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '简历信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of resume
-- ----------------------------
INSERT INTO `resume` VALUES (1, 2, '张三', 1, '1995-05-15', '本科', 3, '13800138001', 'zhangsan@example.com', 'Java,Spring,MySQL,Redis', '{\"projects\": [{\"name\": \"天机学堂\", \"role\": \"Java后端开发\", \"description\": \"电商+网络在线教育项目\"}], \"education\": [{\"major\": \"计算机科学与技术\", \"degree\": \"本科\", \"school\": \"清华大学\", \"end_date\": \"2017-06-30\", \"start_date\": \"2013-09-01\"}]}', '<p># 张三 | Java 开发工程师\n\n---\n\n## 联系方式\n手机：13800138000 | 邮箱：zhangsan@example.com | 城市：北京\n\n---\n\n## 个人优势\n- 5 年 Java 开发经验，有大型项目架构经验\n- 熟悉微服务架构，有从 0 到 1 项目经验\n- 良好的沟通能力和团队协作精神\n\n---\n\n## 工作经历\n**某某科技有限公司** (2022 - 至今)\nJava 技术专家\n\n**某某网络公司** (2020 - 2022)\n高级开发工程师\n\n---\n\n## 项目亮点\n主导完成电商平台重构，日活用户从 10 万提升至 100 万\n\n---\n\n## 教育背景\n某某大学 | 计算机科学与技术 | 本科</p>', '', '/static/uploads/resumes/resume_2_1772985594123.pdf', '2026-03-08 23:59:54');
INSERT INTO `resume` VALUES (2, 3, '李四', 2, '1998-08-20', '硕士', 1, '13800138002', 'lisi@example.com', 'Python，机器学习，深度学习', '{\"skills\": [\"Python\", \"TensorFlow\", \"PyTorch\"], \"education\": [{\"major\": \"人工智能\", \"degree\": \"硕士\", \"school\": \"北京大学\", \"end_date\": \"2020-06-30\", \"start_date\": \"2016-09-01\"}], \"work_experience\": [{\"company\": \"商汤科技\", \"end_date\": \"2026-03-01\", \"position\": \"算法工程师\", \"start_date\": \"2020-07-01\", \"description\": \"负责计算机视觉算法研发\"}]}', NULL, '', NULL, '2026-03-07 21:02:41');
INSERT INTO `resume` VALUES (3, 4, '王五', 1, '1993-03-10', '本科', 8, '13800138003', 'wangwu@example.com', '前端，Vue,React,Node.js', '{\"skills\": [\"JavaScript\", \"Vue.js\", \"React\", \"Node.js\"], \"education\": [{\"major\": \"软件工程\", \"degree\": \"本科\", \"school\": \"浙江大学\", \"end_date\": \"2015-06-30\", \"start_date\": \"2011-09-01\"}], \"work_experience\": [{\"company\": \"网易\", \"end_date\": \"2018-06-30\", \"position\": \"前端开发工程师\", \"start_date\": \"2015-07-01\", \"description\": \"负责网易云音乐 Web 端开发\"}]}', NULL, '', NULL, '2026-03-07 21:02:56');
INSERT INTO `resume` VALUES (4, 5, '赵六', 1, '1996-11-25', '本科', 5, '13800138004', 'zhaoliu@example.com', 'Go,微服务，Kubernetes', '{\"skills\": [\"Go\", \"gRPC\", \"Kubernetes\", \"MySQL\"], \"education\": [{\"major\": \"软件工程\", \"degree\": \"本科\", \"school\": \"上海交通大学\", \"end_date\": \"2018-06-30\", \"start_date\": \"2014-09-01\"}], \"work_experience\": [{\"company\": \"美团\", \"end_date\": \"2026-03-01\", \"position\": \"后端开发工程师\", \"start_date\": \"2018-07-01\", \"description\": \"负责外卖配送系统后端开发\"}]}', NULL, '', NULL, '2026-03-07 21:03:12');
INSERT INTO `resume` VALUES (5, 6, '孙七', 2, '1999-02-14', '本科', 2, '13800138005', 'sunqi@example.com', 'UI 设计，Figma，交互设计', '{\"skills\": [\"Figma\", \"Sketch\", \"Photoshop\", \"交互设计\"], \"education\": [{\"major\": \"视觉传达设计\", \"degree\": \"本科\", \"school\": \"中国美术学院\", \"end_date\": \"2021-06-30\", \"start_date\": \"2017-09-01\"}], \"work_experience\": [{\"company\": \"字节跳动\", \"end_date\": \"2026-03-01\", \"position\": \"UI 设计师\", \"start_date\": \"2021-07-01\", \"description\": \"负责抖音 UI 设计\"}]}', NULL, '', NULL, '2026-03-02 11:00:00');

-- ----------------------------
-- Table structure for sys_dict
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict`;
CREATE TABLE `sys_dict`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '字典类型(如: edu_level)',
  `label` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '展示文字(如: 本科)',
  `value` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '实际值(如: 1)',
  `sort` int NULL DEFAULT 0 COMMENT '排序',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 37 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '字典表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_dict
-- ----------------------------
INSERT INTO `sys_dict` VALUES (1, 'edu_level', '高中及以下', '0', 1);
INSERT INTO `sys_dict` VALUES (2, 'edu_level', '大专', '1', 2);
INSERT INTO `sys_dict` VALUES (3, 'edu_level', '本科', '2', 3);
INSERT INTO `sys_dict` VALUES (4, 'edu_level', '硕士', '3', 4);
INSERT INTO `sys_dict` VALUES (5, 'edu_level', '博士', '4', 5);
INSERT INTO `sys_dict` VALUES (6, 'industry', '互联网/IT', 'internet', 1);
INSERT INTO `sys_dict` VALUES (7, 'industry', '金融/银行', 'finance', 2);
INSERT INTO `sys_dict` VALUES (8, 'industry', '教育/培训', 'education', 3);
INSERT INTO `sys_dict` VALUES (9, 'industry', '医疗/健康', 'medical', 4);
INSERT INTO `sys_dict` VALUES (10, 'industry', '制造业', 'manufacturing', 5);
INSERT INTO `sys_dict` VALUES (11, 'industry', '零售/电商', 'retail', 6);
INSERT INTO `sys_dict` VALUES (12, 'industry', '房地产', 'real_estate', 7);
INSERT INTO `sys_dict` VALUES (13, 'industry', '文化/传媒', 'media', 8);
INSERT INTO `sys_dict` VALUES (14, 'job_category', '技术研发', 'tech', 1);
INSERT INTO `sys_dict` VALUES (15, 'job_category', '产品经理', 'product', 2);
INSERT INTO `sys_dict` VALUES (16, 'job_category', '市场营销', 'marketing', 3);
INSERT INTO `sys_dict` VALUES (17, 'job_category', '人力资源', 'hr', 4);
INSERT INTO `sys_dict` VALUES (18, 'job_category', '财务/会计', 'finance', 5);
INSERT INTO `sys_dict` VALUES (19, 'job_category', '行政/文秘', 'admin', 6);
INSERT INTO `sys_dict` VALUES (20, 'job_category', '销售', 'sales', 7);
INSERT INTO `sys_dict` VALUES (21, 'job_category', '运营', 'operation', 8);
INSERT INTO `sys_dict` VALUES (22, 'experience', '经验不限', '0', 1);
INSERT INTO `sys_dict` VALUES (23, 'experience', '1年以下', '1', 2);
INSERT INTO `sys_dict` VALUES (24, 'experience', '1-3年', '1-3', 3);
INSERT INTO `sys_dict` VALUES (25, 'experience', '3-5年', '3-5', 4);
INSERT INTO `sys_dict` VALUES (26, 'experience', '5-10年', '5-10', 5);
INSERT INTO `sys_dict` VALUES (27, 'experience', '10年以上', '10+', 6);
INSERT INTO `sys_dict` VALUES (28, 'company_scale', '1-50人', 'small', 1);
INSERT INTO `sys_dict` VALUES (29, 'company_scale', '51-200人', 'medium_small', 2);
INSERT INTO `sys_dict` VALUES (30, 'company_scale', '201-500人', 'medium', 3);
INSERT INTO `sys_dict` VALUES (31, 'company_scale', '501-1000人', 'medium_large', 4);
INSERT INTO `sys_dict` VALUES (32, 'company_scale', '1000人以上', 'large', 5);
INSERT INTO `sys_dict` VALUES (33, 'message_type', '系统通知', '1', 1);
INSERT INTO `sys_dict` VALUES (34, 'message_type', '面试通知', '2', 2);
INSERT INTO `sys_dict` VALUES (35, 'message_type', '录用通知', '3', 3);
INSERT INTO `sys_dict` VALUES (36, 'message_type', '状态变更通知', '4', 4);

-- ----------------------------
-- Table structure for sys_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_log`;
CREATE TABLE `sys_log`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作用户',
  `operation` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作描述',
  `method` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '请求方法',
  `params` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '请求参数',
  `time` bigint NULL DEFAULT NULL COMMENT '执行时长(毫秒)',
  `ip` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'IP地址',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统操作日志表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_log
-- ----------------------------
INSERT INTO `sys_log` VALUES (1, 'company1', '更新企业资料', 'com.zdy.zhaocaibao.controller.EnterpriseController.updateEnterprise()', NULL, 10, '0:0:0:0:0:0:0:1', '2026-03-03 15:30:39');
INSERT INTO `sys_log` VALUES (2, 'admin', '修改用户状态', 'com.zdy.zhaocaibao.controller.AdminController.updateUserStatus()', '{\"id\":7,\"status\":0}', 36, '0:0:0:0:0:0:0:1', '2026-03-03 15:59:37');
INSERT INTO `sys_log` VALUES (3, 'admin', '修改用户状态', 'com.zdy.zhaocaibao.controller.AdminController.updateUserStatus()', '{\"id\":7,\"status\":1}', 11, '0:0:0:0:0:0:0:1', '2026-03-03 16:00:57');
INSERT INTO `sys_log` VALUES (4, 'company1', '修改投递状态', 'com.zdy.zhaocaibao.controller.EnterpriseController.updateApplicationStatus()', '{\"id\":13,\"status\":2}', 30, '0:0:0:0:0:0:0:1', '2026-03-03 16:21:23');
INSERT INTO `sys_log` VALUES (5, 'company1', '修改投递状态', 'com.zdy.zhaocaibao.controller.EnterpriseController.updateApplicationStatus()', '{\"id\":12,\"status\":2}', 13, '0:0:0:0:0:0:0:1', '2026-03-03 16:21:24');
INSERT INTO `sys_log` VALUES (6, 'company1', '发起面试邀请', 'com.zdy.zhaocaibao.controller.EnterpriseController.inviteInterview()', NULL, 45, '0:0:0:0:0:0:0:1', '2026-03-03 16:43:37');
INSERT INTO `sys_log` VALUES (7, 'company1', '修改投递状态', 'com.zdy.zhaocaibao.controller.EnterpriseController.updateApplicationStatus()', '{\"id\":13,\"status\":5}', 19, '0:0:0:0:0:0:0:1', '2026-03-03 16:43:40');
INSERT INTO `sys_log` VALUES (8, 'alibaba_hr', '更新企业资料', 'com.zdy.zhaocaibao.controller.EnterpriseController.updateEnterprise()', NULL, 10, '0:0:0:0:0:0:0:1', '2026-03-07 21:06:36');
INSERT INTO `sys_log` VALUES (9, 'tencent_hr', '更新企业资料', 'com.zdy.zhaocaibao.controller.EnterpriseController.updateEnterprise()', NULL, 9, '0:0:0:0:0:0:0:1', '2026-03-07 21:07:21');
INSERT INTO `sys_log` VALUES (10, 'baidu_hr', '更新企业资料', 'com.zdy.zhaocaibao.controller.EnterpriseController.updateEnterprise()', NULL, 7, '0:0:0:0:0:0:0:1', '2026-03-07 21:07:46');

-- ----------------------------
-- Table structure for sys_message
-- ----------------------------
DROP TABLE IF EXISTS `sys_message`;
CREATE TABLE `sys_message`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '接收用户ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '消息标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '消息内容',
  `type` tinyint NULL DEFAULT 1 COMMENT '消息类型: 1-系统通知, 2-面试通知, 3-录用通知, 4-状态变更通知',
  `related_id` bigint NULL DEFAULT NULL COMMENT '关联业务ID（如面试ID）',
  `related_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '关联业务类型',
  `is_read` tinyint NULL DEFAULT 0 COMMENT '是否已读: 0-未读, 1-已读',
  `created_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_is_read`(`is_read` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统消息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_message
-- ----------------------------
INSERT INTO `sys_message` VALUES (1, 2, '面试通知', '亲爱的张三，您申请的 Java 高级开发工程师职位已安排面试，请准时参加。', 2, 1, 'interview', 1, '2026-02-08 16:30:00');
INSERT INTO `sys_message` VALUES (2, 3, '简历投递成功', '您的简历已成功投递至百度算法工程师职位，请耐心等待企业反馈。', 4, 4, 'application', 1, '2026-02-21 09:25:00');
INSERT INTO `sys_message` VALUES (3, 4, '面试完成通知', '您的前端开发工程师职位面试已完成，结果将在 3 个工作日内通知。', 4, 7, 'application', 0, '2026-02-15 15:45:00');
INSERT INTO `sys_message` VALUES (4, 2, '系统公告', '招聘平台系统将于本周六凌晨 2:00-4:00 进行维护升级，给您带来不便敬请谅解。', 1, NULL, NULL, 1, '2026-02-20 18:00:00');
INSERT INTO `sys_message` VALUES (5, 3, '面试提醒', '您的百度算法工程师面试将于明天下午 15:30 进行，请提前 10 分钟进入会议室。', 2, 3, 'interview', 0, '2026-02-27 17:00:00');

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户名/手机号',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '加密密码',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '昵称',
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色: ADMIN, APPLICANT, ENTERPRISE',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '头像URL',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮箱',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除: 0-未删, 1-已删',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10088 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户基础表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, 'admin', '$2a$10$OiCzMU.GaKQECx4ValTVGu4JK1mCiYy1dT8OlD7EFqxth4yRwYeBS', '系统管理员', 'ADMIN', '/uploads/2026/03/03/74e818e5-442c-4bef-90d6-5d5500374de0.jpg', 'admin@example.com', 1, '2026-01-01 10:00:00', '2026-03-03 16:02:25', 0);
INSERT INTO `sys_user` VALUES (2, 'zhangsan', '$2a$10$OiCzMU.GaKQECx4ValTVGu4JK1mCiYy1dT8OlD7EFqxth4yRwYeBS', '张三', 'APPLICANT', '/uploads/2026/03/07/3e364dd8-3528-49b5-a620-d7c226019f48.jpg', 'zhangsan@example.com', 1, '2026-01-02 09:00:00', '2026-03-07 21:00:03', 0);
INSERT INTO `sys_user` VALUES (3, 'lisi', '$2a$10$OiCzMU.GaKQECx4ValTVGu4JK1mCiYy1dT8OlD7EFqxth4yRwYeBS', '李四', 'APPLICANT', '/uploads/2026/03/07/16f45b22-b347-481a-ac5f-eb88e6d2699e.jpg', 'lisi@example.com', 1, '2026-01-03 09:00:00', '2026-03-07 21:02:41', 0);
INSERT INTO `sys_user` VALUES (4, 'wangwu', '$2a$10$OiCzMU.GaKQECx4ValTVGu4JK1mCiYy1dT8OlD7EFqxth4yRwYeBS', '王五', 'APPLICANT', '/uploads/2026/03/07/a1214c04-3c2b-49f3-b54c-468c1de067db.png', 'wangwu@example.com', 1, '2026-01-04 09:00:00', '2026-03-07 21:02:55', 0);
INSERT INTO `sys_user` VALUES (5, 'zhaoliu', '$2a$10$OiCzMU.GaKQECx4ValTVGu4JK1mCiYy1dT8OlD7EFqxth4yRwYeBS', '赵六', 'APPLICANT', '/uploads/2026/03/07/f4d2dc32-aa39-4db2-bdb9-df8ce6b05b19.jpg', 'zhaoliu@example.com', 1, '2026-01-05 09:00:00', '2026-03-07 21:03:11', 0);
INSERT INTO `sys_user` VALUES (6, 'sunqi', '$2a$10$OiCzMU.GaKQECx4ValTVGu4JK1mCiYy1dT8OlD7EFqxth4yRwYeBS', '孙七', 'APPLICANT', 'https://img.touxiangkong.com/uploads/allimg/2023030411/4usiffgc1jp.jpg', 'sunqi@example.com', 1, '2026-01-06 09:00:00', '2026-03-07 20:58:50', 0);
INSERT INTO `sys_user` VALUES (7, 'alibaba_hr', '$2a$10$OiCzMU.GaKQECx4ValTVGu4JK1mCiYy1dT8OlD7EFqxth4yRwYeBS', '阿里巴巴 HR', 'ENTERPRISE', 'https://ts1.tc.mm.bing.net/th/id/R-C.1fc5ba0a2047ae4b5622f856af40a1c5?rik=Bf%2bIEZ5v7A8hew&riu=http%3a%2f%2fpic.baike.soso.com%2fp%2f20131210%2f20131210112701-1317032153.jpg&ehk=Vy3JGdadsEvwWPUypRSp4UBUVIsPAkgQR535%2bIkRGBg%3d&risl=&pid=ImgRaw&r=0', 'hr@alibaba.com', 1, '2026-01-07 10:00:00', '2026-03-07 20:57:23', 0);
INSERT INTO `sys_user` VALUES (8, 'tencent_hr', '$2a$10$OiCzMU.GaKQECx4ValTVGu4JK1mCiYy1dT8OlD7EFqxth4yRwYeBS', '腾讯招聘官', 'ENTERPRISE', 'https://n.sinaimg.cn/spider20210822/399/w1200h799/20210822/4e68-8046ba87cb31f3ce706598047eab0a1e.jpg', 'hr@tencent.com', 1, '2026-01-08 10:00:00', '2026-03-07 20:57:45', 0);
INSERT INTO `sys_user` VALUES (9, 'baidu_hr', '$2a$10$OiCzMU.GaKQECx4ValTVGu4JK1mCiYy1dT8OlD7EFqxth4yRwYeBS', '百度招聘', 'ENTERPRISE', 'https://ts3.tc.mm.bing.net/th/id/OIP-C.ThRuhUBIyjg4RPQLDYBN2AHaHa?rs=1&pid=ImgDetMain&o=7&rm=3', 'hr@baidu.com', 1, '2026-01-09 10:00:00', '2026-03-07 20:58:04', 0);

SET FOREIGN_KEY_CHECKS = 1;
