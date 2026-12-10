-- ===========================================================
-- 校园社团管理系统 —— 演示数据
-- 所有账号密码统一为：123456（BCrypt 密文）
-- 执行：mysql -uroot -p < data.sql
--
-- 规模：19 个用户（12 学生 + 7 社团管理员）、7 个社团、
--       17 条成员关系、20 条申请（待审批/已通过/已拒绝/已撤回）
-- ===========================================================

USE campus_club;

DELETE FROM notification;
DELETE FROM club_post;
DELETE FROM club_member;
DELETE FROM club_apply;
DELETE FROM club;
DELETE FROM sys_user;

-- 重置自增：必须在 INSERT 之前执行，这样每次导入后 id 都是 1 开始
ALTER TABLE sys_user AUTO_INCREMENT = 1;
ALTER TABLE club AUTO_INCREMENT = 1;
ALTER TABLE club_apply AUTO_INCREMENT = 1;
ALTER TABLE club_member AUTO_INCREMENT = 1;
ALTER TABLE club_post AUTO_INCREMENT = 1;
ALTER TABLE notification AUTO_INCREMENT = 1;

-- ---------- 用户 ----------
-- 学生：stu001 ~ stu012；管理员：admin01 ~ admin07，每人管一个社团
INSERT INTO sys_user (id, username, password, real_name, role, phone) VALUES
(1,  'stu001', '$2a$10$VboInmCtKPyJU1tntEnQr.6MQrFb8sXnq9iMh9uIrOoOhmdJh.Axi', '张三', 'STUDENT',    '13800000001'),
(2,  'stu002', '$2a$10$VboInmCtKPyJU1tntEnQr.6MQrFb8sXnq9iMh9uIrOoOhmdJh.Axi', '李四', 'STUDENT',    '13800000002'),
(3,  'stu003', '$2a$10$VboInmCtKPyJU1tntEnQr.6MQrFb8sXnq9iMh9uIrOoOhmdJh.Axi', '王五', 'STUDENT',    '13800000003'),
(4,  'admin01', '$2a$10$VboInmCtKPyJU1tntEnQr.6MQrFb8sXnq9iMh9uIrOoOhmdJh.Axi', '赵敏', 'CLUB_ADMIN', '13900000001'),
(5,  'admin02', '$2a$10$VboInmCtKPyJU1tntEnQr.6MQrFb8sXnq9iMh9uIrOoOhmdJh.Axi', '孙强', 'CLUB_ADMIN', '13900000002'),
(6,  'admin03', '$2a$10$VboInmCtKPyJU1tntEnQr.6MQrFb8sXnq9iMh9uIrOoOhmdJh.Axi', '周洁', 'CLUB_ADMIN', '13900000003'),
(7,  'stu004', '$2a$10$VboInmCtKPyJU1tntEnQr.6MQrFb8sXnq9iMh9uIrOoOhmdJh.Axi', '陈晨', 'STUDENT',    '13800000004'),
(8,  'stu005', '$2a$10$VboInmCtKPyJU1tntEnQr.6MQrFb8sXnq9iMh9uIrOoOhmdJh.Axi', '刘洋', 'STUDENT',    '13800000005'),
(9,  'stu006', '$2a$10$VboInmCtKPyJU1tntEnQr.6MQrFb8sXnq9iMh9uIrOoOhmdJh.Axi', '周晓', 'STUDENT',    '13800000006'),
(10, 'stu007', '$2a$10$VboInmCtKPyJU1tntEnQr.6MQrFb8sXnq9iMh9uIrOoOhmdJh.Axi', '吴昊', 'STUDENT',    '13800000007'),
(11, 'stu008', '$2a$10$VboInmCtKPyJU1tntEnQr.6MQrFb8sXnq9iMh9uIrOoOhmdJh.Axi', '郑雅', 'STUDENT',    '13800000008'),
(12, 'stu009', '$2a$10$VboInmCtKPyJU1tntEnQr.6MQrFb8sXnq9iMh9uIrOoOhmdJh.Axi', '孙悦', 'STUDENT',    '13800000009'),
(13, 'stu010', '$2a$10$VboInmCtKPyJU1tntEnQr.6MQrFb8sXnq9iMh9uIrOoOhmdJh.Axi', '黄磊', 'STUDENT',    '13800000010'),
(14, 'stu011', '$2a$10$VboInmCtKPyJU1tntEnQr.6MQrFb8sXnq9iMh9uIrOoOhmdJh.Axi', '林静', 'STUDENT',    '13800000011'),
(15, 'stu012', '$2a$10$VboInmCtKPyJU1tntEnQr.6MQrFb8sXnq9iMh9uIrOoOhmdJh.Axi', '徐涛', 'STUDENT',    '13800000012'),
(16, 'admin04', '$2a$10$VboInmCtKPyJU1tntEnQr.6MQrFb8sXnq9iMh9uIrOoOhmdJh.Axi', '吴迪', 'CLUB_ADMIN', '13900000004'),
(17, 'admin05', '$2a$10$VboInmCtKPyJU1tntEnQr.6MQrFb8sXnq9iMh9uIrOoOhmdJh.Axi', '郑爽', 'CLUB_ADMIN', '13900000005'),
(18, 'admin06', '$2a$10$VboInmCtKPyJU1tntEnQr.6MQrFb8sXnq9iMh9uIrOoOhmdJh.Axi', '马超', 'CLUB_ADMIN', '13900000006'),
(19, 'admin07', '$2a$10$VboInmCtKPyJU1tntEnQr.6MQrFb8sXnq9iMh9uIrOoOhmdJh.Axi', '高婷', 'CLUB_ADMIN', '13900000007');

-- 超级管理员：负责创建社团、指定管理员、启用/停用社团（演示账号 super / 123456）
INSERT INTO sys_user (id, username, password, real_name, role, phone) VALUES
(20, 'super', '$2a$10$VboInmCtKPyJU1tntEnQr.6MQrFb8sXnq9iMh9uIrOoOhmdJh.Axi', '系统管理员', 'SUPER_ADMIN', '13900000000');

-- ---------- 社团 ----------
INSERT INTO club (id, name, category, description, admin_id, status) VALUES
(1, '篮球社',         '体育', '每周三、五晚在体育馆训练，欢迎零基础同学加入；每学期会打一轮院系联赛。', 4,  1),
(2, '摄影社',         '文艺', '校园采风、后期分享、校外拍摄活动，社内有相机和镜头可以借用。', 5,  1),
(3, '青年志愿者协会', '公益', '支教、社区服务、环保宣传，活动累计志愿时长可开具证明。', 6,  1),
(4, '羽毛球社',       '体育', '每周二、四晚在风雨球场约球，提供入门教学和陪练，球拍自备。', 16, 1),
(5, '话剧社',         '文艺', '每学期排一部大戏，负责剧本改编、表演与舞台灯光，零基础也能上。', 17, 1),
(6, '编程爱好者协会', '学术', '算法刷题、开源项目、技术分享会，欢迎跨专业同学一起做小项目。', 18, 1),
(7, '吉他社',         '文艺', '从零开始学吉他，社内有公用琴，每月办一次草坪音乐会。', 19, 1);

-- ---------- 成员 ----------
-- 每个社团的管理员本身也是成员（role = ADMIN），其余为普通成员
INSERT INTO club_member (club_id, user_id, role, join_time) VALUES
-- 篮球社：赵敏(管理员) + 李四 + 孙悦
(1, 4,  'ADMIN',  '2026-09-01 10:00:00'),
(1, 2,  'MEMBER', '2026-09-10 14:30:00'),
(1, 12, 'MEMBER', '2026-10-02 09:20:00'),
-- 摄影社：孙强(管理员) + 陈晨 + 刘洋
(2, 5,  'ADMIN',  '2026-09-01 10:05:00'),
(2, 7,  'MEMBER', '2026-09-16 16:00:00'),
(2, 8,  'MEMBER', '2026-09-21 15:10:00'),
-- 青年志愿者协会：周洁(管理员) + 林静
(3, 6,  'ADMIN',  '2026-09-01 10:10:00'),
(3, 14, 'MEMBER', '2026-10-06 08:50:00'),
-- 羽毛球社：吴迪(管理员) + 周晓
(4, 16, 'ADMIN',  '2026-09-01 10:15:00'),
(4, 9,  'MEMBER', '2026-09-13 18:40:00'),
-- 话剧社：郑爽(管理员) + 郑雅
(5, 17, 'ADMIN',  '2026-09-01 10:20:00'),
(5, 11, 'MEMBER', '2026-09-19 19:30:00'),
-- 编程爱好者协会：马超(管理员) + 吴昊 + 徐涛
(6, 18, 'ADMIN',  '2026-09-01 10:25:00'),
(6, 10, 'MEMBER', '2026-09-23 20:00:00'),
(6, 15, 'MEMBER', '2026-10-11 21:15:00'),
-- 吉他社：高婷(管理员) + 黄磊
(7, 19, 'ADMIN',  '2026-09-01 10:30:00'),
(7, 13, 'MEMBER', '2026-10-16 17:45:00');

-- ---------- 申请 ----------
-- PENDING 待审批 / APPROVED 已通过 / REJECTED 已拒绝 / CANCELLED 学生已撤回
INSERT INTO club_apply (id, club_id, user_id, reason, status, apply_time, handle_time, handler_id, handle_remark) VALUES
-- ===== 已通过（与上面的成员记录一一对应）=====
(1,  1,  2,  '我想打篮球，高中打过校队。',                'APPROVED', '2026-09-09 09:00:00', '2026-09-10 14:30:00', 4,  '欢迎加入，周三晚七点体育馆见'),
(5,  1,  12, '想找人一起打球，顺便锻炼一下。',            'APPROVED', '2026-10-01 20:10:00', '2026-10-02 09:20:00', 4,  '通过，记得自备球鞋'),
(6,  2,  7,  '平时喜欢拍照，想学一下后期修图。',          'APPROVED', '2026-09-15 12:00:00', '2026-09-16 16:00:00', 5,  '欢迎，周末有校园采风'),
(7,  2,  8,  '想借社团的相机练手，可以帮忙拍活动照片。',  'APPROVED', '2026-09-20 10:30:00', '2026-09-21 15:10:00', 5,  '通过，借器材找社长登记'),
(8,  3,  14, '想参加周末的社区支教，之前做过家教。',      'APPROVED', '2026-10-05 18:00:00', '2026-10-06 08:50:00', 6,  '正好需要你这样有经验的同学'),
(9,  4,  9,  '想每周固定运动，基础一般但能坚持。',        'APPROVED', '2026-09-12 21:00:00', '2026-09-13 18:40:00', 16, '通过，周二周四风雨球场'),
(10, 5,  11, '高中学过一点表演，想试试舞台剧。',          'APPROVED', '2026-09-18 09:40:00', '2026-09-19 19:30:00', 17, '欢迎，周六下午剧本围读'),
(11, 6,  10, '会一点 Java，想找人一起做小项目。',         'APPROVED', '2026-09-22 19:20:00', '2026-09-23 20:00:00', 18, '通过，先来周日分享会'),
(12, 6,  15, '想刷算法题准备实习面试，找人一起打卡。',    'APPROVED', '2026-10-10 22:00:00', '2026-10-11 21:15:00', 18, '欢迎，我们有每日一题群'),
(13, 7,  13, '零基础，一直想学吉他，能坚持练。',          'APPROVED', '2026-10-15 16:20:00', '2026-10-16 17:45:00', 19, '零基础正好，社里有公用琴'),
-- ===== 待审批（7 个管理员每人都有活儿干）=====
(2,  1,  1,  '想锻炼身体，和朋友一起打球。',              'PENDING', '2026-11-28 20:15:00', NULL, NULL, NULL),
(3,  2,  1,  '对摄影很感兴趣，想学习后期。',              'PENDING', '2026-11-29 19:00:00', NULL, NULL, NULL),
(4,  3,  3,  '想参加支教活动，积累志愿时长。',            'PENDING', '2026-11-30 08:40:00', NULL, NULL, NULL),
(16, 6,  7,  '想跟着做开源项目，顺便补一下算法。',        'PENDING', '2026-12-01 09:30:00', NULL, NULL, NULL),
(17, 7,  9,  '想学吉他很久了，草坪音乐会看着很有意思。',  'PENDING', '2026-12-02 10:10:00', NULL, NULL, NULL),
(18, 4,  10, '想找固定的球友，每周打两次。',              'PENDING', '2026-12-03 15:20:00', NULL, NULL, NULL),
(19, 3,  13, '想参加环保宣传的志愿活动。',                'PENDING', '2026-12-05 11:05:00', NULL, NULL, NULL),
(20, 5,  12, '想尝试舞台表演，篮球之外也想多参加活动。',  'PENDING', '2026-12-06 20:30:00', NULL, NULL, NULL),
-- ===== 已拒绝（被拒后学生可以重新申请）=====
(14, 5,  1,  '想上台表演一次，锻炼一下胆量。',            'REJECTED', '2026-11-20 21:00:00', '2026-11-21 10:15:00', 17, '本次招新名额已满，下学期欢迎再来'),
-- ===== 学生自己撤回的 =====
(15, 4,  3,  '先随便报一个试试。',                        'CANCELLED', '2026-11-25 12:30:00', NULL, NULL, NULL);

-- ---------- 社团公告 ----------
-- 每个社团的公告由该社团管理员发布；广场详情页所有登录用户都能看到
INSERT INTO club_post (club_id, author_id, title, content, created_at) VALUES
(1, 4,  '本周训练时间调整',
 '因体育馆有考试占用，本周三的训练改到 19:30 开始，地点仍是体育馆二楼。请提前十分钟到场热身。',
 '2026-11-26 18:00:00'),
(1, 4,  '院系联赛开始报名',
 '12 月院系联赛报名截止到 12 月 15 日，想参加的同学在群里接龙，周末会安排一次合练。',
 '2026-11-20 10:30:00'),
(2, 5,  '周末校园采风活动',
 '本周六上午 9 点在图书馆门口集合，去老校区拍银杏叶。社里有两台备用相机，需要的同学提前说。',
 '2026-11-28 20:00:00'),
(2, 5,  '后期修图分享会',
 '周五晚 19:00 在社团活动室，讲 Lightroom 基础调色和批量导出，非社员也可以来听。',
 '2026-11-15 09:00:00'),
(3, 6,  '社区支教志愿者招募',
 '本周日去阳光社区辅导小学生作业，需要 6 名志愿者，服务时长可认证。加群后接龙报名。',
 '2026-11-29 16:40:00'),
(6, 18, '周日技术分享会：从零写一个简易 RPC',
 '本周日晚 19:00，教学楼 A302。会讲到序列化、动态代理和网络传输，建议提前看一下示例代码。',
 '2026-12-01 12:00:00');

-- ---------- 站内通知 ----------
-- 类型：APPLY_APPROVED 审批通过 / APPLY_REJECTED 审批拒绝 / NEW_APPLY 收到新申请 / CLUB_NOTICE 社团公告
-- is_read：0 未读 1 已读
INSERT INTO notification (user_id, type, title, content, ref_id, is_read, created_at) VALUES
-- 张三：被话剧社拒绝 + 收到篮球社的公告通知（都是未读，方便演示红点）
(1, 'APPLY_REJECTED', '你的入社申请被拒绝',
 '话剧社：本次招新名额已满，下学期欢迎再来', 14, 0, '2026-11-21 10:15:00'),
(1, 'CLUB_NOTICE', '篮球社发布了新公告：本周训练时间调整',
 '因体育馆有考试占用，本周三的训练改到 19:30 开始。', 1, 0, '2026-11-26 18:00:00'),
-- 赵敏：收到张三的入社申请（未读）
(4, 'NEW_APPLY', '收到新的入社申请',
 '张三 申请加入 篮球社', 2, 0, '2026-11-28 20:15:00'),
-- 孙强：收到张三的入社申请（未读）
(5, 'NEW_APPLY', '收到新的入社申请',
 '张三 申请加入 摄影社', 3, 0, '2026-11-29 19:00:00'),
-- 李四：入社申请通过（已读）
(2, 'APPLY_APPROVED', '你已加入篮球社',
 '审批通过，欢迎加入，周三晚七点体育馆见', 1, 1, '2026-09-10 14:30:00');
