# 图书管理系统

基于 Java Swing 和 MySQL 的图书管理系统，支持管理员和普通读者两种角色。

## 技术栈

- Java 8+
- Java Swing (图形界面)
- MySQL (数据库)
- JDBC (数据交互)

## 项目结构

```
src/
└── com/
    └── library/
        ├── util/          # 工具类
        │   └── DBUtil.java        # 数据库连接工具
        ├── model/         # 实体类
        │   ├── User.java          # 用户实体
        │   ├── Book.java          # 图书实体
        │   ├── BookCategory.java  # 图书分类实体
        │   └── BorrowRecord.java  # 借阅记录实体
        ├── dao/           # 数据访问层
        │   ├── UserDAO.java       # 用户数据访问
        │   ├── BookDAO.java       # 图书数据访问
        │   ├── BookCategoryDAO.java # 分类数据访问
        │   └── BorrowRecordDAO.java # 借阅记录数据访问
        └── ui/            # 界面层
            ├── LoginFrame.java       # 登录界面
            ├── ReaderMainFrame.java  # 普通读者主界面
            └── AdminMainFrame.java   # 管理员主界面
```

## 数据库配置

### 1. 创建数据库

执行 `database.sql` 文件创建数据库和表结构：

```sql
-- 使用MySQL客户端执行
source database.sql;
```

### 2. 修改数据库连接配置

编辑 `src/com/library/util/DBUtil.java` 文件，修改数据库连接信息：

```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/library_management?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "123456";
```

## 运行说明

### 环境要求

- JDK 8 或更高版本
- MySQL 5.7+ 或 MySQL 8.0+
- MySQL JDBC 驱动 (mysql-connector-java-8.0.x.jar)

### 编译项目

```bash
# 进入项目目录
cd books

# 创建目录
mkdir bin
mkdir lib

# 复制MySQL驱动到lib目录
copy path/to/mysql-connector-java-8.0.33.jar lib/

# 编译
javac -d bin -cp lib src/com/library/util/DBUtil.java src/com/library/model/*.java src/com/library/dao/*.java src/com/library/ui/*.java
```

### 运行项目

```bash
java -cp bin;lib com.library.ui.LoginFrame
```

## 初始账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 普通读者 | reader | user123 |

## 功能说明

### 普通读者功能

1. **图书检索**：支持按书名、作者、分类进行模糊搜索
2. **个人借阅中心**：查看当前借阅的图书列表、借阅时间、应还时间
3. **借阅与归还**：对未借出的图书发起借阅请求，对已借出的图书进行归还操作
4. **逾期提醒**：高亮显示已逾期的图书

### 管理员功能

1. **图书库管理**：支持图书信息的增、删、改、查，包括图书分类管理
2. **全局借阅监控**：查看所有用户的借阅记录、归还状态及逾期罚款情况
3. **用户管理**：支持新增、修改、禁用/启用普通读者账号

### 公共功能

- 安全退出登录（返回登录界面）

## 权限说明

- **普通读者**：只能查看和借阅图书，管理自己的借阅记录
- **管理员**：拥有完整的系统管理权限，包括图书管理、用户管理和借阅监控

## 数据库表结构

### user 表（用户表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | INT | 用户ID（主键） |
| username | VARCHAR(50) | 用户名（唯一） |
| password | VARCHAR(100) | 密码（MD5加密） |
| name | VARCHAR(50) | 真实姓名 |
| email | VARCHAR(100) | 邮箱 |
| phone | VARCHAR(20) | 手机号 |
| role | TINYINT | 角色：1-管理员，2-普通用户 |
| status | TINYINT | 状态：0-禁用，1-启用 |

### book_category 表（图书分类表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | INT | 分类ID（主键） |
| name | VARCHAR(50) | 分类名称（唯一） |
| description | VARCHAR(200) | 分类描述 |

### book 表（图书表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | INT | 图书ID（主键） |
| isbn | VARCHAR(20) | ISBN编号（唯一） |
| title | VARCHAR(100) | 书名 |
| author | VARCHAR(50) | 作者 |
| publisher | VARCHAR(100) | 出版社 |
| category_id | INT | 分类ID（外键） |
| total_count | INT | 总库存 |
| available_count | INT | 可借数量 |

### borrow_record 表（借阅记录表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | INT | 记录ID（主键） |
| user_id | INT | 用户ID（外键） |
| book_id | INT | 图书ID（外键） |
| borrow_time | DATETIME | 借阅时间 |
| due_time | DATETIME | 应还时间 |
| return_time | DATETIME | 实际归还时间 |
| status | TINYINT | 状态：1-借阅中，2-已归还，3-逾期 |
| fine_amount | DECIMAL | 逾期罚款金额 |

## 注意事项

1. 确保MySQL服务已启动，并且数据库连接信息正确
2. 需要将MySQL JDBC驱动添加到classpath中
3. 密码采用MD5加密存储，确保安全性
4. 借阅期限默认为30天，逾期每天罚款0.5元
