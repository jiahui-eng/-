-- 图书管理系统数据库设计
-- 数据库名称：library_management

-- 创建数据库
CREATE DATABASE IF NOT EXISTS library_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE library_management;

-- 用户表
-- 角色说明：1-管理员(ADMIN), 2-普通用户(READER)
CREATE TABLE IF NOT EXISTS user (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码(MD5加密)',
    name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    role TINYINT NOT NULL DEFAULT 2 COMMENT '角色：1-管理员，2-普通用户',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 图书分类表
CREATE TABLE IF NOT EXISTS book_category (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '分类ID',
    name VARCHAR(50) NOT NULL UNIQUE COMMENT '分类名称',
    description VARCHAR(200) COMMENT '分类描述',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书分类表';

-- 图书表
CREATE TABLE IF NOT EXISTS book (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '图书ID',
    isbn VARCHAR(20) NOT NULL UNIQUE COMMENT 'ISBN编号',
    title VARCHAR(100) NOT NULL COMMENT '书名',
    author VARCHAR(50) NOT NULL COMMENT '作者',
    publisher VARCHAR(100) COMMENT '出版社',
    publish_date DATE COMMENT '出版日期',
    category_id INT COMMENT '分类ID',
    price DECIMAL(10,2) COMMENT '定价',
    total_count INT NOT NULL DEFAULT 1 COMMENT '总库存',
    available_count INT NOT NULL DEFAULT 1 COMMENT '可借数量',
    location VARCHAR(100) COMMENT '馆藏位置',
    description TEXT COMMENT '图书简介',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (category_id) REFERENCES book_category(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书表';

-- 借阅记录表
CREATE TABLE IF NOT EXISTS borrow_record (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    user_id INT NOT NULL COMMENT '借阅用户ID',
    book_id INT NOT NULL COMMENT '借阅图书ID',
    borrow_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '借阅时间',
    due_time DATETIME NOT NULL COMMENT '应还时间',
    return_time DATETIME COMMENT '实际归还时间',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-借阅中，2-已归还，3-逾期',
    fine_amount DECIMAL(10,2) DEFAULT 0 COMMENT '逾期罚款金额',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (book_id) REFERENCES book(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='借阅记录表';

-- 插入初始数据

-- 初始分类数据
INSERT INTO book_category (name, description) VALUES 
('计算机', '计算机科学与技术相关书籍'),
('文学', '文学作品、小说、散文等'),
('历史', '历史类书籍'),
('艺术', '艺术理论、绘画、音乐等'),
('教育', '教育理论、教学方法等');

-- 初始管理员账号 (密码: admin123, MD5加密)
INSERT INTO user (username, password, name, email, phone, role, status) VALUES 
('admin', 'e10adc3949ba59abbe56e057f20f883e', '管理员', 'admin@library.com', '13800138000', 1, 1);

-- 初始普通用户账号 (密码: user123, MD5加密)
INSERT INTO user (username, password, name, email, phone, role, status) VALUES 
('reader', 'e10adc3949ba59abbe56e057f20f883e', '普通读者', 'reader@library.com', '13800138001', 2, 1);

-- 初始图书数据
INSERT INTO book (isbn, title, author, publisher, publish_date, category_id, price, total_count, available_count, location, description) VALUES 
('9787111544937', 'Java核心技术 卷I', 'Cay S. Horstmann', '机械工业出版社', '2017-09-01', 1, 129.00, 5, 5, 'A区-1排-001', 'Java编程入门经典，涵盖Java语言基础及核心特性'),
('9787111407010', '深入理解计算机系统', 'Randal E. Bryant', '机械工业出版社', '2016-01-01', 1, 128.00, 3, 2, 'A区-1排-002', '从程序员视角详细阐述计算机系统的本质概念'),
('9787532766923', '活着', '余华', '上海文艺出版社', '2012-08-01', 2, 39.00, 10, 8, 'B区-2排-001', '讲述了一个人一生的故事，这是一个历尽世间沧桑和磨难老人的人生感言'),
('9787010181645', '明朝那些事儿', '当年明月', '人民文学出版社', '2017-05-01', 3, 188.00, 6, 4, 'B区-3排-001', '以史料为基础，以年代和具体人物为主线全景式展现明朝两百多年历史');
