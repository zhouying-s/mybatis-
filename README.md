# EasyJava - 代码生成器

## 项目简介

EasyJava 是一个基于 Java 的代码生成器，能够根据数据库表结构自动生成完整的后端代码，包括实体类、查询类、Mapper、Service 和 Controller 等，大幅提高开发效率。

## 技术栈

- **Java**: JDK 1.8+
- **构建工具**: Maven
- **数据库**: MySQL
- **Spring Framework**: 6.1.13
- **日志**: Logback + SLF4J
- **JSON处理**: FastJSON 1.2.83
- **工具库**: Apache Commons Lang3

## 功能特性

### 核心功能
- 数据库表结构自动解析
- 实体类（PO）自动生成
- 查询类（Query）自动生成
- Mapper 接口自动生成
- Mapper XML 映射文件自动生成
- Service 接口自动生成
- Service 实现类自动生成
- Controller 自动生成

### 高级特性
- 智能类型映射（SQL 类型 → Java 类型）
- 自动生成字段注释（基于数据库注释）
- 支持模糊查询字段生成
- 支持时间范围查询字段生成
- 自动识别主键和索引
- 支持表前缀处理
- 生成统一的异常处理类
- 生成分页查询支持

## 项目结构

```
easyJava/
├── src/main/java/com/easyjava/
│   ├── RunApplication.java        # 项目入口
│   ├── bean/                      # 数据模型
│   │   ├── Constants.java         # 常量定义
│   │   ├── FieldInfo.java         # 字段信息
│   │   └── TableInfo.java         # 表信息
│   ├── builder/                   # 代码生成器
│   │   ├── BuildBase.java         # 基础代码生成
│   │   ├── BuildController.java   # 控制器生成
│   │   ├── BuildMapper.java       # Mapper生成
│   │   ├── BuildMapperXml.java    # XML映射文件生成
│   │   ├── BuildPo.java           # 实体类生成
│   │   ├── BuildQuery.java        # 查询类生成
│   │   ├── BuildService.java      # Service接口生成
│   │   ├── BuildServiceImpl.java  # Service实现生成
│   │   └── BuliderTable.java      # 表结构解析
│   ├── utils/                     # 工具类
│   │   ├── DateUtils.java         # 日期工具
│   │   ├── JsonUtils.java         # JSON工具
│   │   ├── PropertiesUtils.java   # 配置工具
│   │   └── StringUtils.java       # 字符串工具
│   └── test/                      # 模板类
└── src/main/resources/
    ├── application.properties     # 配置文件
    └── template/                  # 代码模板
```

## 快速开始

### 1. 配置数据库连接

修改 `src/main/resources/application.properties` 文件：

```properties
# 数据库驱动
db.driver.name=com.mysql.jdbc.Driver

# 数据库连接URL
db.url=jdbc:mysql://localhost:3306/your_database?useUnicode=true&characterEncoding=utf-8&useSSL=false

# 数据库用户名
db.username=root

# 数据库密码
db.password=your_password
```

### 2. 运行代码生成器

```bash
# 编译项目
mvn clean compile

# 运行主类
mvn exec:java -Dexec.mainClass="com.easyjava.RunApplication"
```

或者在 IDE 中直接运行 `RunApplication.java` 的 `main` 方法。

### 3. 查看生成的代码

生成的代码会输出到控制台或指定的输出目录。

## 配置说明

### Constants.java 配置

在 `Constants.java` 中可以配置以下参数：

- `IGNORE_TABLE_PERFIX`: 是否忽略表前缀（默认为 true）
- `SUFFIX_BEAN_QUERY`: 查询类后缀（默认为 "Query"）
- `SUFFIX_BEAN_QUERY_FUZZY`: 模糊查询字段后缀（默认为 "Fuzzy"）
- `SUFFIX_BEAN_QUERY_TIME_START`: 时间开始字段后缀（默认为 "TimeStart"）
- `SUFFIX_BEAN_QUERY_TIME_END`: 时间结束字段后缀（默认为 "TimeEnd"）

## 支持的数据类型

| SQL 类型 | Java 类型 |
|---------|----------|
| INT, TINYINT, SMALLINT | Integer |
| BIGINT | Long |
| VARCHAR, CHAR, TEXT | String |
| DECIMAL, NUMERIC | BigDecimal |
| DATETIME, TIMESTAMP | Date |
| DATE | Date |

## 生成的代码特点

### 实体类（PO）
- 包含所有字段
- 自动生成 getter/setter 方法
- 保留数据库字段注释

### 查询类（Query）
- 继承基础查询类
- 支持模糊查询
- 支持时间范围查询
- 支持分页查询

### Mapper 接口
- 继承基础 Mapper
- 包含常用 CRUD 方法
- 支持自定义查询

### Service 层
- 接口与实现分离
- 包含业务逻辑方法
- 支持事务管理

### Controller
- RESTful 风格接口
- 统一响应格式
- 参数校验

## 使用场景

- 新项目初始化：快速搭建后端框架
- 数据库表结构变更：自动更新相关代码
- 代码规范统一：确保团队代码风格一致
- 学习参考：了解完整的后端代码结构和设计模式

## 注意事项

1. 确保数据库连接配置正确
2. 数据库表需要有注释，以便生成代码注释
3. 建议先在测试环境运行，确认生成结果后再使用
4. 生成的代码可能需要根据实际需求进行调整

## 常见问题

### Q: 如何修改代码生成模板？
A: 修改 `src/main/resources/template/` 目录下的模板文件。

### Q: 如何自定义生成的代码包名？
A: 修改 `BuliderTable.java` 中的包名配置。

### Q: 支持哪些数据库？
A: 目前主要支持 MySQL，理论上支持所有 JDBC 兼容的数据库。

## 版本历史

- **v1.0.0** - 初始版本
  - 支持基础的代码生成功能
  - 支持实体类、Mapper、Service、Controller 生成

## 作者

zhouying-s

## 许可证

本项目仅供学习和参考使用。

## 贡献

欢迎提交 Issue 和 Pull Request！

## 联系方式

如有问题或建议，请通过以下方式联系：
- GitHub: https://github.com/zhouying-s/mybatis-
