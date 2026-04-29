USE mine_safety;

-- 清空现有数据
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE violation_event_handle;
TRUNCATE TABLE violation_event;
TRUNCATE TABLE camera;
TRUNCATE TABLE device;
TRUNCATE TABLE employee;
TRUNCATE TABLE area;
TRUNCATE TABLE department;
SET FOREIGN_KEY_CHECKS = 1;

-- 重置自增ID
ALTER TABLE violation_event_handle AUTO_INCREMENT = 1;
ALTER TABLE violation_event AUTO_INCREMENT = 1;
ALTER TABLE camera AUTO_INCREMENT = 1;
ALTER TABLE device AUTO_INCREMENT = 1;
ALTER TABLE employee AUTO_INCREMENT = 1;
ALTER TABLE area AUTO_INCREMENT = 1;
ALTER TABLE department AUTO_INCREMENT = 1;

-- 插入部门数据
INSERT INTO department (name, code, parent_id, status, created_at, updated_at) VALUES
('安全监察部', 'DEPT_SAFETY', NULL, 1, NOW(), NOW()),
('生产技术部', 'DEPT_PRODUCTION', NULL, 1, NOW(), NOW()),
('通风管理部', 'DEPT_VENTILATION', NULL, 1, NOW(), NOW()),
('调度指挥中心', 'DEPT_DISPATCH', NULL, 1, NOW(), NOW()),
('机电管理部', 'DEPT_MECHANICAL', NULL, 1, NOW(), NOW()),
('安全监察部-一科', 'DEPT_SAFETY_1', 1, 1, NOW(), NOW()),
('安全监察部-二科', 'DEPT_SAFETY_2', 1, 1, NOW(), NOW()),
('生产技术部-采煤科', 'DEPT_PRODUCTION_1', 2, 1, NOW(), NOW()),
('生产技术部-掘进科', 'DEPT_PRODUCTION_2', 2, 1, NOW(), NOW()),
('通风管理部-通风科', 'DEPT_VENTILATION_1', 3, 1, NOW(), NOW());

-- 插入区域数据
INSERT INTO area (name, code, parent_id, area_type, risk_level, status, created_at, updated_at) VALUES
('主井口', 'AREA_MAIN_WELL', NULL, '生产区', 3, 1, NOW(), NOW()),
('副井口', 'AREA_AUX_WELL', NULL, '生产区', 3, 1, NOW(), NOW()),
('采煤工作面A', 'AREA_COAL_A', NULL, '生产区', 2, 1, NOW(), NOW()),
('采煤工作面B', 'AREA_COAL_B', NULL, '生产区', 2, 1, NOW(), NOW()),
('掘进工作面A', 'AREA_TUNNEL_A', NULL, '生产区', 2, 1, NOW(), NOW()),
('掘进工作面B', 'AREA_TUNNEL_B', NULL, '生产区', 2, 1, NOW(), NOW()),
('运输大巷', 'AREA_TRANSPORT', NULL, '运输区', 2, 1, NOW(), NOW()),
('机电硐室', 'AREA_MECHANICAL', NULL, '机电区', 1, 1, NOW(), NOW()),
('变电所', 'AREA_POWER', NULL, '机电区', 2, 1, NOW(), NOW()),
('通风机房', 'AREA_VENTILATION', NULL, '通风区', 1, 1, NOW(), NOW()),
('主井绞车房', 'AREA_MAIN_WINCH', NULL, '提升区', 2, 1, NOW(), NOW()),
('副井绞车房', 'AREA_AUX_WINCH', NULL, '提升区', 2, 1, NOW(), NOW()),
('井下炸药库', 'AREA_EXPLOSIVE', NULL, '危险区', 3, 1, NOW(), NOW()),
('水泵房', 'AREA_PUMP', NULL, '机电区', 1, 1, NOW(), NOW()),
('压风机房', 'AREA_COMPRESSOR', NULL, '机电区', 1, 1, NOW(), NOW());

-- 插入设备数据
INSERT INTO device (sn, name, device_type, area_id, install_location, online_status, created_at, updated_at) VALUES
('SN001', '主井口监控主机', '摄像头', 1, '主井口东侧', 1, NOW(), NOW()),
('SN002', '副井口监控主机', '摄像头', 2, '副井口西侧', 1, NOW(), NOW()),
('SN003', '采煤工作面A传感器', '传感器', 3, '采煤工作面A', 1, NOW(), NOW()),
('SN004', '采煤工作面B传感器', '传感器', 4, '采煤工作面B', 1, NOW(), NOW()),
('SN005', '掘进工作面A传感器', '传感器', 5, '掘进工作面A', 1, NOW(), NOW()),
('SN006', '掘进工作面B传感器', '传感器', 6, '掘进工作面B', 1, NOW(), NOW()),
('SN007', '运输大巷监控主机', '摄像头', 7, '运输大巷中段', 1, NOW(), NOW()),
('SN008', '机电硐室监控主机', '摄像头', 8, '机电硐室', 1, NOW(), NOW()),
('SN009', '变电所监控主机', '摄像头', 9, '变电所', 1, NOW(), NOW()),
('SN010', '通风机房监控主机', '摄像头', 10, '通风机房', 1, NOW(), NOW()),
('SN011', '主井绞车房监控主机', '摄像头', 11, '主井绞车房', 1, NOW(), NOW()),
('SN012', '副井绞车房监控主机', '摄像头', 12, '副井绞车房', 1, NOW(), NOW()),
('SN013', '井下炸药库监控主机', '摄像头', 13, '井下炸药库入口', 1, NOW(), NOW()),
('SN014', '水泵房监控主机', '摄像头', 14, '水泵房', 1, NOW(), NOW()),
('SN015', '压风机房监控主机', '摄像头', 15, '压风机房', 1, NOW(), NOW()),
('SN016', '主井提升机', '提升设备', 11, '主井绞车房', 1, NOW(), NOW()),
('SN017', '副井提升机', '提升设备', 12, '副井绞车房', 1, NOW(), NOW()),
('SN018', '主通风机', '通风设备', 10, '通风机房', 1, NOW(), NOW()),
('SN019', '局部通风机A', '通风设备', 5, '掘进工作面A', 1, NOW(), NOW()),
('SN020', '局部通风机B', '通风设备', 6, '掘进工作面B', 1, NOW(), NOW());

-- 插入摄像头数据（注意：device_id + channel_no 组合必须唯一）
INSERT INTO camera (rtsp_url, channel_no, codec, rtsp_username, rtsp_password, device_id) VALUES
('rtsp://192.168.1.101:554/stream', 1, 'H264', 'admin', 'admin123', 1),
('rtsp://192.168.1.102:554/stream', 1, 'H264', 'admin', 'admin123', 2),
('rtsp://192.168.1.103:554/stream', 1, 'H264', 'admin', 'admin123', 7),
('rtsp://192.168.1.104:554/stream', 1, 'H264', 'admin', 'admin123', 8),
('rtsp://192.168.1.105:554/stream', 1, 'H264', 'admin', 'admin123', 9),
('rtsp://192.168.1.106:554/stream', 1, 'H264', 'admin', 'admin123', 10),
('rtsp://192.168.1.107:554/stream', 1, 'H264', 'admin', 'admin123', 11),
('rtsp://192.168.1.108:554/stream', 1, 'H264', 'admin', 'admin123', 12),
('rtsp://192.168.1.109:554/stream', 1, 'H264', 'admin', 'admin123', 13),
('rtsp://192.168.1.110:554/stream', 1, 'H264', 'admin', 'admin123', 14),
('rtsp://192.168.1.111:554/stream', 1, 'H264', 'admin', 'admin123', 15);

-- 插入员工数据（注意：employee_code、username、phone 必须唯一）
INSERT INTO employee (employee_code, name, username, password, department_id, phone, employment_status, created_at, updated_at) VALUES
('EMP001', '张伟', 'zhangwei', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 1, '13800138001', 1, NOW(), NOW()),
('EMP002', '李强', 'liqiang', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 2, '13800138002', 1, NOW(), NOW()),
('EMP003', '王芳', 'wangfang', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 3, '13800138003', 1, NOW(), NOW()),
('EMP004', '刘洋', 'liuyang', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 4, '13800138004', 1, NOW(), NOW()),
('EMP005', '陈明', 'chenming', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 5, '13800138005', 1, NOW(), NOW()),
('EMP006', '赵丽', 'zhaoli', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 6, '13800138006', 1, NOW(), NOW()),
('EMP007', '孙勇', 'sunyong', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 7, '13800138007', 1, NOW(), NOW()),
('EMP008', '周敏', 'zhoumin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 8, '13800138008', 1, NOW(), NOW()),
('EMP009', '吴刚', 'wugang', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 9, '13800138009', 1, NOW(), NOW()),
('EMP010', '郑华', 'zhenghua', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 10, '13800138010', 1, NOW(), NOW());

-- 插入违规事件数据（注意：area_id、device_id、camera_id、employee_id 必须引用存在的ID）
INSERT INTO violation_event (area_id, device_id, camera_id, employee_id, event_type, event_level, confidence, occur_time, snapshot_url, video_clip_url, status, created_at, updated_at) VALUES
(1, 1, 1, 1, '未戴安全帽', 2, 0.95, '2024-04-27 08:30:00', 'http://example.com/snap1.jpg', 'http://example.com/video1.mp4', 1, NOW(), NOW()),
(2, 2, 2, 2, '未戴安全帽', 2, 0.92, '2024-04-27 09:15:00', 'http://example.com/snap2.jpg', 'http://example.com/video2.mp4', 1, NOW(), NOW()),
(3, 3, NULL, 3, '未穿反光背心', 1, 0.88, '2024-04-27 10:00:00', 'http://example.com/snap3.jpg', 'http://example.com/video3.mp4', 0, NOW(), NOW()),
(4, 4, NULL, 4, '违规操作设备', 3, 0.97, '2024-04-27 10:30:00', 'http://example.com/snap4.jpg', 'http://example.com/video4.mp4', 0, NOW(), NOW()),
(5, 5, NULL, 5, '未戴安全帽', 2, 0.91, '2024-04-27 11:00:00', 'http://example.com/snap5.jpg', 'http://example.com/video5.mp4', 0, NOW(), NOW()),
(6, 6, NULL, 6, '未戴防尘口罩', 1, 0.89, '2024-04-27 11:30:00', 'http://example.com/snap6.jpg', 'http://example.com/video6.mp4', 0, NOW(), NOW()),
(7, 7, 3, 7, '违规进入危险区域', 3, 0.96, '2024-04-27 12:00:00', 'http://example.com/snap7.jpg', 'http://example.com/video7.mp4', 0, NOW(), NOW()),
(8, 8, 4, 8, '未戴安全帽', 2, 0.93, '2024-04-27 12:30:00', 'http://example.com/snap8.jpg', 'http://example.com/video8.mp4', 0, NOW(), NOW()),
(9, 9, 5, 9, '未穿绝缘鞋', 2, 0.90, '2024-04-27 13:00:00', 'http://example.com/snap9.jpg', 'http://example.com/video9.mp4', 0, NOW(), NOW()),
(10, 10, 6, 10, '未戴安全帽', 2, 0.94, '2024-04-27 13:30:00', 'http://example.com/snap10.jpg', 'http://example.com/video10.mp4', 0, NOW(), NOW()),
(11, 11, 7, NULL, '违章操作绞车', 3, 0.98, '2024-04-27 14:00:00', 'http://example.com/snap11.jpg', 'http://example.com/video11.mp4', 0, NOW(), NOW()),
(12, 12, 8, NULL, '未戴安全帽', 2, 0.91, '2024-04-27 14:30:00', 'http://example.com/snap12.jpg', 'http://example.com/video12.mp4', 0, NOW(), NOW()),
(13, 13, 9, NULL, '未戴安全帽', 2, 0.92, '2024-04-27 15:00:00', 'http://example.com/snap13.jpg', 'http://example.com/video13.mp4', 0, NOW(), NOW()),
(14, 14, 10, NULL, '未戴安全帽', 2, 0.89, '2024-04-27 15:30:00', 'http://example.com/snap14.jpg', 'http://example.com/video14.mp4', 0, NOW(), NOW()),
(15, 15, 11, NULL, '未戴防尘口罩', 1, 0.87, '2024-04-27 16:00:00', 'http://example.com/snap15.jpg', 'http://example.com/video15.mp4', 0, NOW(), NOW());

-- 插入违规事件处理数据（注意：event_id 必须引用存在的ID）
INSERT INTO violation_event_handle (event_id, handler_employee_id, action, remark, created_at) VALUES
(1, 1, 'CONFIRM', '已确认违规，通知当事人整改', NOW()),
(2, 2, 'CONFIRM', '已确认违规，现场教育', NOW()),
(3, 3, 'MARK_FALSE', '经核实为误报，标记为无效', NOW()),
(4, 4, 'CONFIRM', '严重违规，已上报安全监察部', NOW()),
(5, 5, 'CONFIRM', '已通知整改', NOW()),
(6, 6, 'CONFIRM', '已通知佩戴防尘口罩', NOW()),
(7, 7, 'CONFIRM', '严重违规，已禁止进入危险区域', NOW()),
(8, 8, 'CONFIRM', '已通知整改', NOW()),
(9, 9, 'CONFIRM', '已通知更换绝缘鞋', NOW()),
(10, 10, 'CONFIRM', '已通知整改', NOW()),
(11, 1, 'CONFIRM', '严重违规，已停职处理', NOW()),
(12, 2, 'CONFIRM', '已通知整改', NOW()),
(13, 3, 'CONFIRM', '已通知整改', NOW()),
(14, 4, 'CONFIRM', '已通知整改', NOW()),
(15, 5, 'CONFIRM', '已通知佩戴防尘口罩', NOW());

SELECT '数据初始化完成' AS status;
