-- 儿童体适能中心管理系统数据库脚本 (SQLite)

-- 系统用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id INTEGER PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    real_name VARCHAR(50),
    phone VARCHAR(20),
    email VARCHAR(100),
    role VARCHAR(20) DEFAULT 'STAFF',
    status INTEGER DEFAULT 1,
    last_login_time DATETIME,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0
);

-- 儿童会员表
CREATE TABLE IF NOT EXISTS member (
    id INTEGER PRIMARY KEY,
    member_no VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(50) NOT NULL,
    gender INTEGER DEFAULT 1,
    birth_date DATE,
    photo_url VARCHAR(500),
    fitness_remark TEXT,
    allergy_history TEXT,
    special_notes TEXT,
    status INTEGER DEFAULT 0,
    status_reason VARCHAR(500),
    remaining_hours INTEGER DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0
);

-- 家长/监护人表
CREATE TABLE IF NOT EXISTS parent (
    id INTEGER PRIMARY KEY,
    member_id INTEGER NOT NULL,
    name VARCHAR(50) NOT NULL,
    relation VARCHAR(20) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    is_emergency INTEGER DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0,
    FOREIGN KEY (member_id) REFERENCES member(id)
);

-- 课时记录表
CREATE TABLE IF NOT EXISTS course_hour (
    id INTEGER PRIMARY KEY,
    member_id INTEGER NOT NULL,
    record_type INTEGER NOT NULL,
    hours INTEGER NOT NULL,
    course_id INTEGER,
    course_name VARCHAR(100),
    booking_id INTEGER,
    valid_until DATE,
    payment_method VARCHAR(20),
    amount DECIMAL(10,2),
    remark VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0,
    FOREIGN KEY (member_id) REFERENCES member(id),
    FOREIGN KEY (course_id) REFERENCES course(id)
);

-- 会员状态变更记录表
CREATE TABLE IF NOT EXISTS member_status_log (
    id INTEGER PRIMARY KEY,
    member_id INTEGER NOT NULL,
    old_status INTEGER,
    new_status INTEGER NOT NULL,
    reason VARCHAR(500),
    operator_id INTEGER,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0,
    FOREIGN KEY (member_id) REFERENCES member(id)
);

-- 课程分类表
CREATE TABLE IF NOT EXISTS course_category (
    id INTEGER PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    min_age INTEGER,
    max_age INTEGER,
    sort INTEGER DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0
);

-- 课程表
CREATE TABLE IF NOT EXISTS course (
    id INTEGER PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category_id INTEGER,
    description TEXT,
    cover_url VARCHAR(500),
    min_age INTEGER,
    max_age INTEGER,
    hour_cost INTEGER DEFAULT 1,
    duration INTEGER DEFAULT 60,
    price DECIMAL(10,2),
    max_capacity INTEGER DEFAULT 10,
    status INTEGER DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0,
    FOREIGN KEY (category_id) REFERENCES course_category(id)
);

-- 课程排课表
CREATE TABLE IF NOT EXISTS course_schedule (
    id INTEGER PRIMARY KEY,
    course_id INTEGER NOT NULL,
    class_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    week_day INTEGER,
    coach_name VARCHAR(50),
    classroom VARCHAR(50),
    status INTEGER DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0,
    FOREIGN KEY (course_id) REFERENCES course(id)
);

-- 课程预约表
CREATE TABLE IF NOT EXISTS course_booking (
    id INTEGER PRIMARY KEY,
    schedule_id INTEGER NOT NULL,
    member_id INTEGER NOT NULL,
    status INTEGER DEFAULT 1,
    consume_hours INTEGER DEFAULT 1,
    cancel_reason VARCHAR(500),
    is_waitlist INTEGER DEFAULT 0,
    waitlist_order INTEGER,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0,
    FOREIGN KEY (schedule_id) REFERENCES course_schedule(id),
    FOREIGN KEY (member_id) REFERENCES member(id)
);

-- 物资分类表
CREATE TABLE IF NOT EXISTS material_category (
    id INTEGER PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    code VARCHAR(20) NOT NULL UNIQUE,
    sort INTEGER DEFAULT 0,
    status INTEGER DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0
);

-- 供应商表
CREATE TABLE IF NOT EXISTS supplier (
    id INTEGER PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    contact_person VARCHAR(50),
    contact_phone VARCHAR(20),
    product_scope VARCHAR(500),
    address VARCHAR(200),
    remark TEXT,
    status INTEGER DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0
);

-- 物资档案表
CREATE TABLE IF NOT EXISTS material (
    id INTEGER PRIMARY KEY,
    material_no VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    category_id INTEGER,
    specification VARCHAR(100),
    brand VARCHAR(50),
    supplier_id INTEGER,
    stock INTEGER DEFAULT 0,
    warning_stock INTEGER DEFAULT 10,
    unit VARCHAR(20),
    price DECIMAL(10,2),
    location VARCHAR(100),
    status INTEGER DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0,
    FOREIGN KEY (category_id) REFERENCES material_category(id),
    FOREIGN KEY (supplier_id) REFERENCES supplier(id)
);

-- 物资出入库记录表
CREATE TABLE IF NOT EXISTS material_record (
    id INTEGER PRIMARY KEY,
    material_id INTEGER NOT NULL,
    record_type INTEGER NOT NULL,
    business_type VARCHAR(50) NOT NULL,
    quantity INTEGER NOT NULL,
    price DECIMAL(10,2),
    total_amount DECIMAL(10,2),
    operator VARCHAR(50),
    receiver VARCHAR(50),
    course_id INTEGER,
    remark VARCHAR(500),
    need_return INTEGER DEFAULT 0,
    return_status INTEGER DEFAULT 0,
    return_time DATETIME,
    return_remark VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0,
    FOREIGN KEY (material_id) REFERENCES material(id)
);

-- 物资维修/报废记录表
CREATE TABLE IF NOT EXISTS material_repair (
    id INTEGER PRIMARY KEY,
    material_id INTEGER NOT NULL,
    type INTEGER NOT NULL,
    apply_date DATE NOT NULL,
    reason TEXT NOT NULL,
    applicant VARCHAR(50) NOT NULL,
    repair_cost DECIMAL(10,2),
    repair_date DATE,
    status INTEGER DEFAULT 0,
    approver VARCHAR(50),
    approve_remark VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0,
    FOREIGN KEY (material_id) REFERENCES material(id)
);

-- 课程物资关联表
CREATE TABLE IF NOT EXISTS course_material (
    id INTEGER PRIMARY KEY,
    course_id INTEGER NOT NULL,
    material_id INTEGER NOT NULL,
    quantity INTEGER DEFAULT 1,
    remark VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0,
    FOREIGN KEY (course_id) REFERENCES course(id),
    FOREIGN KEY (material_id) REFERENCES material(id)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_member_status ON member(status);
CREATE INDEX IF NOT EXISTS idx_member_no ON member(member_no);
CREATE INDEX IF NOT EXISTS idx_parent_member ON parent(member_id);
CREATE INDEX IF NOT EXISTS idx_course_hour_member ON course_hour(member_id);
CREATE INDEX IF NOT EXISTS idx_schedule_date ON course_schedule(class_date);
CREATE INDEX IF NOT EXISTS idx_booking_schedule ON course_booking(schedule_id);
CREATE INDEX IF NOT EXISTS idx_booking_member ON course_booking(member_id);
CREATE INDEX IF NOT EXISTS idx_material_category ON material(category_id);
CREATE INDEX IF NOT EXISTS idx_material_record ON material_record(material_id);
CREATE INDEX IF NOT EXISTS idx_course_material_course ON course_material(course_id);
