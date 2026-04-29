
CREATE DATABASE IF NOT EXISTS mine_safety DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE mine_safety;

-- 区域表
CREATE TABLE IF NOT EXISTS area (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(64) NOT NULL,
  code VARCHAR(64) NOT NULL,
  parent_id INT NULL,
  area_type VARCHAR(32) NOT NULL,
  risk_level TINYINT NULL,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_area_code (code),
  KEY idx_area_parent (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 部门表
CREATE TABLE IF NOT EXISTS department (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(64) NOT NULL,
  code VARCHAR(64) NULL,
  parent_id INT NULL,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_dept_code (code),
  KEY idx_dept_parent (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 员工表
CREATE TABLE IF NOT EXISTS employee (
  id INT PRIMARY KEY AUTO_INCREMENT,
  employee_code VARCHAR(64) NOT NULL,
  name VARCHAR(64) NOT NULL,
  username VARCHAR(64) NOT NULL,
  password VARCHAR(255) NOT NULL,
  department_id INT NULL,
  phone VARCHAR(32) NULL,
  employment_status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_employee_code (employee_code),
  UNIQUE KEY uk_employee_username (username),
  UNIQUE KEY uk_employee_phone (phone),
  KEY idx_employee_dept (department_id),
  CONSTRAINT fk_employee_dept FOREIGN KEY (department_id) REFERENCES department(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 设备父表
CREATE TABLE IF NOT EXISTS device (
  id INT PRIMARY KEY AUTO_INCREMENT,
  sn VARCHAR(64) NOT NULL,
  name VARCHAR(64) NOT NULL,
  device_type VARCHAR(32) NOT NULL,
  area_id INT NOT NULL,
  install_location VARCHAR(255) NULL,
  online_status TINYINT NOT NULL DEFAULT 0,
  last_heartbeat DATETIME NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_device_code (sn),
  KEY idx_device_area (area_id),
  CONSTRAINT fk_device_area FOREIGN KEY (area_id) REFERENCES area(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 摄像头表
CREATE TABLE IF NOT EXISTS camera (
  id INT PRIMARY KEY AUTO_INCREMENT,
  rtsp_url VARCHAR(512) NOT NULL,
  channel_no INT NULL,
  codec VARCHAR(16) NULL,
  rtsp_username VARCHAR(64) NULL,
  rtsp_password VARCHAR(512) NULL,
  device_id INT NOT NULL,
  UNIQUE KEY uk_camera_device (device_id),
  CONSTRAINT fk_camera_device FOREIGN KEY (device_id) REFERENCES device(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 违规事件表
CREATE TABLE IF NOT EXISTS violation_event (
  id INT PRIMARY KEY AUTO_INCREMENT,

  area_id INT NOT NULL,
  device_id INT NOT NULL,
  camera_id INT NULL,
  employee_id INT NULL,

  event_type VARCHAR(32) NOT NULL,
  event_level TINYINT NOT NULL DEFAULT 1,
  confidence DECIMAL(5,4) NULL,
  occur_time DATETIME NOT NULL,

  snapshot_url VARCHAR(512) NULL,
  video_clip_url VARCHAR(512) NULL,

  status TINYINT NOT NULL DEFAULT 0,

  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  KEY idx_event_time (occur_time),
  KEY idx_event_area_time (area_id, occur_time),
  KEY idx_event_device_time (device_id, occur_time),
  KEY idx_event_type_time (event_type, occur_time),

  CONSTRAINT fk_event_area FOREIGN KEY (area_id) REFERENCES area(id),
  CONSTRAINT fk_event_device FOREIGN KEY (device_id) REFERENCES device(id),
  CONSTRAINT fk_event_camera FOREIGN KEY (camera_id) REFERENCES camera(id),
  CONSTRAINT fk_event_employee FOREIGN KEY (employee_id) REFERENCES employee(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 事件处置记录
CREATE TABLE IF NOT EXISTS violation_event_handle (
  id INT PRIMARY KEY AUTO_INCREMENT,
  event_id INT NOT NULL,
  handler_employee_id INT NULL,        -- 处置人ID
  action VARCHAR(32) NOT NULL,      -- CONFIRM / MARK_FALSE / CLOSE / COMMENT ...
  remark VARCHAR(512) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

  KEY idx_handle_event (event_id),
  CONSTRAINT fk_handle_event FOREIGN KEY (event_id) REFERENCES violation_event(id),
  CONSTRAINT fk_handle_user FOREIGN KEY (handler_employee_id) REFERENCES employee(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 摄像头录制记录表
CREATE TABLE IF NOT EXISTS video_record (
  id INT PRIMARY KEY AUTO_INCREMENT,
  camera_id INT NOT NULL,
  device_id INT NOT NULL,
  area_id INT NOT NULL,
  
  segment_index INT NOT NULL,           -- 分段序号，从1开始
  start_time DATETIME NOT NULL,        -- 录制开始时间
  end_time DATETIME NOT NULL,          -- 录制结束时间
  duration_seconds INT NOT NULL,       -- 录制时长（秒）
  
  file_path VARCHAR(512) NOT NULL,     -- 视频文件路径
  file_size BIGINT NOT NULL,           -- 文件大小（字节）
  file_format VARCHAR(16) NOT NULL,    -- 文件格式（mp4, flv等）
  
  recording_enabled TINYINT NOT NULL DEFAULT 0,  -- 是否启用录制: 0:否, 1:是
  status TINYINT NOT NULL DEFAULT 0,   -- 0:录制中, 1:已完成, 2:已删除
  
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  
  KEY idx_record_camera_time (camera_id, start_time),
  KEY idx_record_device_time (device_id, start_time),
  KEY idx_record_area_time (area_id, start_time),
  KEY idx_record_status (status),
  KEY idx_record_recording (camera_id, recording_enabled),
  
  CONSTRAINT fk_record_camera FOREIGN KEY (camera_id) REFERENCES camera(id),
  CONSTRAINT fk_record_device FOREIGN KEY (device_id) REFERENCES device(id),
  CONSTRAINT fk_record_area FOREIGN KEY (area_id) REFERENCES area(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 录制配置表
CREATE TABLE IF NOT EXISTS recording_config (
  id INT PRIMARY KEY AUTO_INCREMENT,
  segment_duration INT NOT NULL DEFAULT 10,  -- 分段时长（分钟）
  save_directory VARCHAR(512) NOT NULL DEFAULT '/var/recordings',  -- 保存目录
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入默认录制配置
INSERT INTO recording_config (segment_duration, save_directory) 
VALUES (10, '/var/recordings')
ON DUPLICATE KEY UPDATE id=id;