USE library_seat;

-- 演示数据：账号 admin/admin123，学生 20230001-20230004 / 123456
-- 预约日期使用 CURDATE() 相对生成，任何一天导入都能直接演示

INSERT INTO `user` (id, student_no, name, password, role, credit_score, ban_until, create_time) VALUES
(1, 'admin', '系统管理员', '$2b$10$xX4pA3AVDBvyF9xSzcnq4OZAdRFsVIr/CgjdBq/9lgyTfhQJnsTxu', 'ADMIN', 100, NULL, DATE_SUB(NOW(), INTERVAL 60 DAY)),
(2, '20230001', '张三', '$2b$10$ymXxlsO4ejG91tL6Lb3vzukxhEGwgyASJXUYPqYgBAYOyhd2HdXBm', 'STUDENT', 100, NULL, DATE_SUB(NOW(), INTERVAL 30 DAY)),
(3, '20230002', '李四', '$2b$10$ymXxlsO4ejG91tL6Lb3vzukxhEGwgyASJXUYPqYgBAYOyhd2HdXBm', 'STUDENT', 100, NULL, DATE_SUB(NOW(), INTERVAL 28 DAY)),
(4, '20230003', '王五', '$2b$10$ymXxlsO4ejG91tL6Lb3vzukxhEGwgyASJXUYPqYgBAYOyhd2HdXBm', 'STUDENT', 70, DATE_ADD(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 25 DAY)),
(5, '20230004', '赵六', '$2b$10$ymXxlsO4ejG91tL6Lb3vzukxhEGwgyASJXUYPqYgBAYOyhd2HdXBm', 'STUDENT', 100, NULL, DATE_SUB(NOW(), INTERVAL 10 DAY));

INSERT INTO area (id, name, floor, open_start, open_end, create_time) VALUES
(1, '三楼静默自习区', '3F', 8, 21, DATE_SUB(NOW(), INTERVAL 60 DAY)),
(2, '四楼研讨自习区', '4F', 8, 22, DATE_SUB(NOW(), INTERVAL 60 DAY));

INSERT INTO seat (id, area_id, seat_no, status, create_time) VALUES
(1, 1, 'A01', 1, NOW()), (2, 1, 'A02', 1, NOW()), (3, 1, 'A03', 1, NOW()), (4, 1, 'A04', 1, NOW()), (5, 1, 'A05', 1, NOW()),
(6, 1, 'A06', 1, NOW()), (7, 1, 'A07', 1, NOW()), (8, 1, 'A08', 1, NOW()), (9, 1, 'A09', 1, NOW()), (10, 1, 'A10', 1, NOW()),
(11, 1, 'A11', 1, NOW()), (12, 1, 'A12', 1, NOW()), (13, 1, 'A13', 1, NOW()), (14, 1, 'A14', 1, NOW()), (15, 1, 'A15', 1, NOW()),
(16, 1, 'A16', 1, NOW()), (17, 1, 'A17', 1, NOW()), (18, 1, 'A18', 1, NOW()), (19, 1, 'A19', 1, NOW()), (20, 1, 'A20', 1, NOW()),
(21, 2, 'B01', 1, NOW()), (22, 2, 'B02', 1, NOW()), (23, 2, 'B03', 1, NOW()), (24, 2, 'B04', 1, NOW()), (25, 2, 'B05', 1, NOW()),
(26, 2, 'B06', 1, NOW()), (27, 2, 'B07', 1, NOW()), (28, 2, 'B08', 1, NOW()), (29, 2, 'B09', 1, NOW()), (30, 2, 'B10', 1, NOW()),
(31, 2, 'B11', 1, NOW()), (32, 2, 'B12', 1, NOW()), (33, 2, 'B13', 1, NOW()), (34, 2, 'B14', 1, NOW()), (35, 2, 'B15', 1, NOW()),
(36, 2, 'B16', 1, NOW()), (37, 2, 'B17', 1, NOW()), (38, 2, 'B18', 1, NOW()), (39, 2, 'B19', 0, NOW()), (40, 2, 'B20', 1, NOW());

-- 动态演示预约：确保打开系统时大部分时间都有“当前时段”的记录可核销（2 小时窗口）
SET @dyn_date := IF(HOUR(NOW()) >= 21, DATE_ADD(CURDATE(), INTERVAL 1 DAY), CURDATE());
SET @dyn_start := IF(HOUR(NOW()) >= 21, 9, LEAST(GREATEST(HOUR(NOW()), 8), 20));

INSERT INTO reservation (id, user_id, seat_id, area_id, reserve_date, start_slot, end_slot, status, checkin_code, create_time, update_time, sign_time, cancel_time) VALUES
(1, 2, 1, 1, CURDATE(), 9, 11, 'SIGNED', '482915', DATE_SUB(NOW(), INTERVAL 1 DAY), NOW(), TIMESTAMP(CURDATE(), '09:05:00'), NULL),
(2, 2, 3, 1, CURDATE(), 14, 16, 'RESERVED', '713046', DATE_SUB(NOW(), INTERVAL 1 HOUR), NOW(), NULL, NULL),
(3, 2, 2, 1, DATE_ADD(CURDATE(), INTERVAL 1 DAY), 10, 12, 'RESERVED', '265803', DATE_SUB(NOW(), INTERVAL 30 MINUTE), NOW(), NULL, NULL),
(4, 3, 2, 1, CURDATE(), 9, 11, 'SIGNED', '904127', DATE_SUB(NOW(), INTERVAL 2 DAY), NOW(), TIMESTAMP(CURDATE(), '09:02:00'), NULL),
(5, 5, 23, 2, @dyn_date, @dyn_start, @dyn_start + 2, 'RESERVED', '358492', NOW(), NOW(), NULL, NULL),
(6, 3, 5, 1, DATE_ADD(CURDATE(), INTERVAL 1 DAY), 14, 15, 'RESERVED', '620731', DATE_SUB(NOW(), INTERVAL 3 HOUR), NOW(), NULL, NULL),
(7, 4, 4, 1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 9, 11, 'VIOLATED', '117264', DATE_SUB(NOW(), INTERVAL 2 DAY), NOW(), NULL, NULL),
(8, 2, 22, 2, DATE_ADD(CURDATE(), INTERVAL 1 DAY), 15, 16, 'CANCELLED', '550318', DATE_SUB(NOW(), INTERVAL 1 DAY), NOW(), NULL, DATE_SUB(NOW(), INTERVAL 20 HOUR));

INSERT INTO reservation_slot (reservation_id, user_id, seat_id, reserve_date, slot_index) VALUES
(1, 2, 1, CURDATE(), 9), (1, 2, 1, CURDATE(), 10),
(2, 2, 3, CURDATE(), 14), (2, 2, 3, CURDATE(), 15),
(3, 2, 2, DATE_ADD(CURDATE(), INTERVAL 1 DAY), 10), (3, 2, 2, DATE_ADD(CURDATE(), INTERVAL 1 DAY), 11),
(4, 3, 2, CURDATE(), 9), (4, 3, 2, CURDATE(), 10),
(5, 5, 23, @dyn_date, @dyn_start), (5, 5, 23, @dyn_date, @dyn_start + 1),
(6, 3, 5, DATE_ADD(CURDATE(), INTERVAL 1 DAY), 14);

INSERT INTO credit_log (user_id, change_value, reason, create_time) VALUES
(4, -10, '预约违约：未在预约时段内签到', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '11:00:00')),
(4, -10, '预约违约：未在预约时段内签到', DATE_SUB(NOW(), INTERVAL 4 DAY)),
(4, -10, '预约违约：未在预约时段内签到', DATE_SUB(NOW(), INTERVAL 7 DAY));
