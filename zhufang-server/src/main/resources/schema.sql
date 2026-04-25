-- 公寓租赁管理平台数据库DDL

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(50),
    phone VARCHAR(20) UNIQUE,
    email VARCHAR(100),
    avatar VARCHAR(255),
    user_type TINYINT DEFAULT 1 COMMENT '用户类型：1-用户端 2-管理端',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    role_name VARCHAR(50) NOT NULL,
    role_code VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    status TINYINT DEFAULT 1,
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS sys_user_role (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    role_id INTEGER NOT NULL,
    UNIQUE(user_id, role_id)
);

-- 菜单表
CREATE TABLE IF NOT EXISTS sys_menu (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    menu_name VARCHAR(50) NOT NULL,
    parent_id INTEGER DEFAULT 0,
    path VARCHAR(255),
    component VARCHAR(255),
    icon VARCHAR(50),
    type TINYINT COMMENT '类型：1-目录 2-菜单 3-按钮',
    sort INTEGER DEFAULT 0,
    perms VARCHAR(255),
    status TINYINT DEFAULT 1,
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 角色菜单关联表
CREATE TABLE IF NOT EXISTS sys_role_menu (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    role_id INTEGER NOT NULL,
    menu_id INTEGER NOT NULL,
    UNIQUE(role_id, menu_id)
);

-- 公寓表
CREATE TABLE IF NOT EXISTS apartment (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    apartment_name VARCHAR(100) NOT NULL,
    address VARCHAR(255) NOT NULL,
    province VARCHAR(50),
    city VARCHAR(50),
    district VARCHAR(50),
    longitude DECIMAL(10,7),
    latitude DECIMAL(10,7),
    total_rooms INTEGER DEFAULT 0,
    available_rooms INTEGER DEFAULT 0,
    min_price DECIMAL(10,2),
    max_price DECIMAL(10,2),
    description TEXT,
    cover_image VARCHAR(255),
    images TEXT COMMENT '图片列表，JSON格式',
    facilities TEXT COMMENT '配套设施，JSON格式',
    traffic TEXT COMMENT '交通信息',
    status TINYINT DEFAULT 1 COMMENT '状态：0-停用 1-启用',
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    create_by INTEGER
);

-- 房间表
CREATE TABLE IF NOT EXISTS room (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    apartment_id INTEGER NOT NULL,
    room_number VARCHAR(20) NOT NULL,
    floor INTEGER,
    area DECIMAL(10,2) COMMENT '面积(㎡)',
    price DECIMAL(10,2) COMMENT '租金(元/月)',
    deposit DECIMAL(10,2) COMMENT '押金',
    room_type VARCHAR(50) COMMENT '房型：一居室、两居室等',
    orientation VARCHAR(20) COMMENT '朝向',
    decoration VARCHAR(50) COMMENT '装修情况',
    facilities TEXT COMMENT '房间配套设施',
    description TEXT,
    cover_image VARCHAR(255),
    images TEXT,
    status TINYINT DEFAULT 1 COMMENT '状态：0-不可租 1-可租 2-已租',
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 房间属性配置表
CREATE TABLE IF NOT EXISTS room_attribute (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    attr_name VARCHAR(50) NOT NULL,
    attr_code VARCHAR(50) NOT NULL UNIQUE,
    attr_type VARCHAR(50) COMMENT '属性类型：room_type-房型 orientation-朝向 decoration-装修 facility-设施',
    sort INTEGER DEFAULT 0,
    status TINYINT DEFAULT 1,
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 看房预约表
CREATE TABLE IF NOT EXISTS viewing_appointment (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    room_id INTEGER NOT NULL,
    apartment_id INTEGER NOT NULL,
    appointment_date DATE NOT NULL,
    appointment_time VARCHAR(20) NOT NULL,
    contact_name VARCHAR(50) NOT NULL,
    contact_phone VARCHAR(20) NOT NULL,
    remark TEXT,
    status TINYINT DEFAULT 0 COMMENT '状态：0-待确认 1-已确认 2-已完成 3-已取消',
    cancel_reason TEXT,
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 租约表
CREATE TABLE IF NOT EXISTS lease_contract (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    contract_no VARCHAR(50) NOT NULL UNIQUE,
    user_id INTEGER NOT NULL,
    room_id INTEGER NOT NULL,
    apartment_id INTEGER NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    monthly_rent DECIMAL(10,2) NOT NULL,
    deposit DECIMAL(10,2) NOT NULL,
    payment_cycle TINYINT COMMENT '付款周期：1-月付 3-季付 6-半年付 12-年付',
    contract_content TEXT,
    status TINYINT DEFAULT 0 COMMENT '状态：0-待审批 1-已审批 2-履约中 3-续约中 4-退租申请 5-退租中 6-已退租 7-已拒绝 8-已取消',
    audit_by INTEGER,
    audit_time DATETIME,
    audit_remark TEXT,
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 租约历史表
CREATE TABLE IF NOT EXISTS lease_history (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    contract_id INTEGER NOT NULL,
    operation_type VARCHAR(50) COMMENT '操作类型：签约、续约、退租',
    operation_time DATETIME,
    operator INTEGER,
    remark TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 租金支付记录表
CREATE TABLE IF NOT EXISTS rent_payment (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    contract_id INTEGER NOT NULL,
    user_id INTEGER NOT NULL,
    payment_no VARCHAR(50) NOT NULL UNIQUE,
    period_start DATE NOT NULL,
    period_end DATE NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    paid_amount DECIMAL(10,2) DEFAULT 0,
    due_date DATE,
    paid_time DATETIME,
    payment_method VARCHAR(50),
    status TINYINT DEFAULT 0 COMMENT '状态：0-待支付 1-已支付 2-已逾期 3-已减免',
    remark TEXT,
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 浏览历史表
CREATE TABLE IF NOT EXISTS browse_history (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    room_id INTEGER NOT NULL,
    apartment_id INTEGER NOT NULL,
    browse_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    UNIQUE(user_id, room_id)
);

-- 收藏表
CREATE TABLE IF NOT EXISTS user_favorite (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    room_id INTEGER NOT NULL,
    apartment_id INTEGER NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    UNIQUE(user_id, room_id)
);

-- 消息通知表
CREATE TABLE IF NOT EXISTS sys_message (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER,
    user_type TINYINT COMMENT '接收用户类型：1-用户端 2-管理端',
    title VARCHAR(100),
    content TEXT,
    message_type VARCHAR(50) COMMENT '消息类型：system-系统通知 appointment-预约通知 lease-租约通知',
    is_read TINYINT DEFAULT 0,
    read_time DATETIME,
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 操作日志表
CREATE TABLE IF NOT EXISTS sys_operation_log (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER,
    username VARCHAR(50),
    operation VARCHAR(100),
    method VARCHAR(255),
    params TEXT,
    ip VARCHAR(50),
    status TINYINT,
    error_msg TEXT,
    operation_time DATETIME DEFAULT CURRENT_TIMESTAMP
);