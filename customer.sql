-- ============================
-- 客户信息表
-- ============================
CREATE TABLE customer (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_name VARCHAR(100) NOT NULL COMMENT '客户名称',
    industry VARCHAR(50) COMMENT '行业',
    source VARCHAR(50) COMMENT '来源：官网咨询/电话/推荐/校企合作等',
    level TINYINT DEFAULT 1 COMMENT '等级1-5',
    region VARCHAR(100) COMMENT '地区',
    status TINYINT DEFAULT 1 COMMENT '0=无效, 1=有效, 2=公海',
    score INT DEFAULT 0 COMMENT '客户评分',
    owner_id BIGINT COMMENT '负责人ID，关联sys_user',
    into_pool_time DATETIME COMMENT '进入公海池时间',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_owner_id (owner_id),
    INDEX idx_status (status),
    INDEX idx_industry (industry)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================
-- 联系人表（一个客户可有多个联系人）
-- ============================
CREATE TABLE customer_contact (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    contact_name VARCHAR(50) NOT NULL COMMENT '联系人姓名',
    phone VARCHAR(20) COMMENT '电话',
    email VARCHAR(100) COMMENT '邮箱',
    position VARCHAR(50) COMMENT '职位',
    is_primary TINYINT DEFAULT 0 COMMENT '是否主联系人 0=否 1=是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_customer_id (customer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================
-- 跟进记录表
-- ============================
CREATE TABLE follow_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    follow_way VARCHAR(20) COMMENT '跟进方式：电话/微信/拜访/邮件',
    content TEXT COMMENT '跟进内容',
    next_plan VARCHAR(500) COMMENT '下次跟进计划',
    follow_time DATETIME COMMENT '跟进时间',
    next_follow_time DATETIME COMMENT '下次计划跟进时间',
    follower_id BIGINT COMMENT '跟进人ID，关联sys_user',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_customer_id (customer_id),
    INDEX idx_follower_id (follower_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================
-- 客户标签表（多对多中间表）
-- ============================
CREATE TABLE customer_tag (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    tag_name VARCHAR(50) NOT NULL COMMENT '标签名',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_customer_id (customer_id),
    UNIQUE KEY uk_customer_tag (customer_id, tag_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================
-- 客户画像表（用JSON字段存灵活数据）
-- ============================
CREATE TABLE customer_profile (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_id BIGINT NOT NULL UNIQUE COMMENT '客户ID',
    consumption_preference JSON COMMENT '消费偏好',
    activity_score INT DEFAULT 0 COMMENT '活跃度评分',
    value_score INT DEFAULT 0 COMMENT '价值评分',
    behavior_data JSON COMMENT '行为数据（浏览、互动等）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_customer_id (customer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================
-- 公海池回收规则表
-- ============================
CREATE TABLE pool_rule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    rule_name VARCHAR(50) NOT NULL COMMENT '规则名称',
    no_follow_days INT NOT NULL COMMENT '未跟进天数',
    level TINYINT COMMENT '适用客户等级，NULL表示全部',
    enabled TINYINT DEFAULT 1 COMMENT '是否启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;