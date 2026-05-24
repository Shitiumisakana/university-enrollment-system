# 高校选课管理系统 - 学生选课基础处理工具

> 研发工程师 Vibe Coding 完整作业项目  
> 技术栈：Java 17 + Spring Boot 3.2.5 + Thymeleaf + 原生 HTML/CSS/JS

---

## 目录

- [项目简介](#项目简介)
- [功能概览](#功能概览)
- [项目结构](#项目结构)
- [快速启动](#快速启动)
- [AI 编程工具说明](#ai-编程工具说明)
- [AI 生成 vs 人工修改](#ai-生成-vs-人工修改)
- [第一题：Java 基础处理工具](#第一题java-基础处理工具)
- [第二题：SQL 编程](#第二题sql-编程)
- [第三题：Spring Boot 实战](#第三题spring-boot-实战)
- [第四题：分析及设计](#第四题分析及设计)

---

## 项目简介

本项目是一个高校选课管理系统的完整实现，涵盖：

1. **Java 基础工具**：选课记录去重、排序、格式化输出
2. **SQL 统计查询**：课程选课人数统计
3. **Spring Boot 3.x Web 应用**：CSV 批量导入、分类展示、关键词检索
4. **系统分析与设计**：ER 图、并发方案、索引设计

---

## 功能概览

| 模块 | 功能 |
|------|------|
| 去重 | 学生ID + 课程ID 完全一致视为重复，直接移除 |
| 排序 | 先按学生ID升序，相同时按课程ID升序 |
| 分类 | 按公共课 / 专业课 / 选修课分类存储与展示 |
| 检索 | 支持学生ID、课程ID、课程名称、课程类型四种关键词 |
| 导入 | 文本框输入 CSV 格式数据，单次支持 ≥500 条批量导入 |
| 性能 | 1000+ 条记录检索/排序响应 ≤1 秒（内存处理） |

---

## 项目结构

```
E:\Java\Work\Test\
├── pom.xml                          # Maven 配置（Spring Boot 3.2.5）
├── README.md                        # 项目说明文档
├── .gitignore
├── sql/
│   ├── schema.sql                   # 数据库表结构
│   └── queries.sql                  # 两道 SQL 题目答案
├── docs/
│   └── design.md                    # 分析及设计文档（ER图、并发、索引）
└── src/
    ├── main/
    │   ├── java/com/enrollment/
    │   │   ├── EnrollmentApplication.java      # 启动类
    │   │   ├── entity/EnrollRecord.java        # 选课记录实体
    │   │   ├── dto/                            # 数据传输对象
    │   │   ├── service/EnrollmentService.java  # 业务逻辑层
    │   │   ├── controller/EnrollmentController.java  # 控制器层
    │   │   └── tool/                           # 第一题基础工具
    │   │       ├── EnrollmentProcessor.java
    │   │       └── EnrollmentProcessorDemo.java
    │   └── resources/
    │       ├── application.properties
    │       ├── templates/index.html            # Thymeleaf 前端页面
    │       └── static/
    │           ├── css/style.css
    │           └── js/app.js
    └── test/                                     # 单元测试
```

---

## 快速启动

### 环境要求

- JDK 17+
- Maven 3.6+

### 运行步骤

```bash
# 1. 进入项目目录
cd E:\Java\Work\Test

# 2. 编译并运行测试
mvn clean test

# 3. 启动 Spring Boot 应用
mvn spring-boot:run

# 4. 浏览器访问
http://localhost:8080
```

### 运行第一题 Demo

```bash
mvn exec:java -Dexec.mainClass="com.enrollment.tool.EnrollmentProcessorDemo"
```

---

## AI 编程工具说明

### 所用 AI 编程工具

**Cursor（Auto Agent，基于 Claude 系列模型）**

### 给 AI 的完整提示词

```
我需要基于 Spring Boot 3.x 框架开发一个高校选课管理系统，请严格遵循以下要求生成完整代码：

【框架与架构】
- 使用 Spring Boot 3.x（Java 17）
- 严格遵循 Controller → Service → Entity 分层设计
- 禁止在 Controller 中编写业务逻辑

【后端功能需求】
1. 在第一题去重、排序基础上，增加"选课分类"功能：
   - 按课程类型（公共课、专业课、选修课）分类存储
   - 支持手动标注（CSV第4列）或自动识别（关键词匹配）
2. 增加"选课检索"功能：
   - 支持按学生ID、课程ID、课程名称、课程类型四种关键词检索
   - 检索不到时返回提示"无匹配选课记录"
3. 性能要求：
   - 1000条以上记录检索/排序响应 ≤1秒
   - 支持单次 ≥500条 CSV 批量导入
4. 去重规则：学生ID + 课程ID 完全一致视为重复
5. 排序规则：先按学生ID升序，相同时按课程ID升序

【页面设计需求】
- 使用 Thymeleaf + 原生 HTML/CSS/JavaScript（不引入 Vue/React 等复杂框架）
- 页面包含两个核心功能：
  ① 数据批量导入：提供文本框，支持用户输入多条 CSV 格式选课数据
     格式示例：S000001,C000001,Java程序设计,专业课（每行一条）
     点击"导入"按钮提交至后端
  ② 数据展示：展示经后端处理（去重、排序、分类）后的选课数据
     可按课程类型 Tab 切换展示；页面加载时展示后台写死的样例数据

【前后端衔接】
- 页面上传的 CSV 数据通过 REST API 提交至 SpringBoot 后端
- 后端经去重、排序、分类处理后，JSON 格式返回前端渲染
- 样例数据通过 GET /api/sample 接口获取

【实体类要求】
- EnrollRecord：studentId(S+6位), courseId(C+6位), courseName, courseType
- toString 格式：学生ID：XXX，课程ID：XXX，课程名称：XXX

请生成：pom.xml、启动类、Entity、DTO、Service、Controller、
Thymeleaf 模板、CSS、JavaScript、单元测试，以及 SQL 文件和设计文档。
```

---

## AI 生成 vs 人工修改

| 文件/模块 | 来源 | 修改说明 |
|-----------|------|----------|
| `pom.xml` | AI 生成 | 无修改，Spring Boot 3.2.5 + Web + Thymeleaf |
| `EnrollRecord.java` | AI 生成 | **人工优化**：新增 `courseType` 字段和 `uniqueKey()` 方法，适配第三题分类与去重需求 |
| `EnrollmentProcessor.java` | AI 生成 | **人工优化**：提取 `SORT_RULE` 常量，复用于 Service 层，保证排序规则一致 |
| `EnrollmentService.java` | AI 生成 | **人工优化**：① 增加 CSV 中英文逗号/分号兼容解析；② 完善 `autoDetectCourseType` 关键词规则；③ 合并导入数据与已有数据后再去重 |
| `EnrollmentController.java` | AI 生成 | 无修改，严格只做请求转发 |
| `index.html` | AI 生成 | **人工优化**：修复标签错误；增加 Tab 分类切换和数据展示表格 |
| `app.js` | AI 生成 | **人工优化**：完善前后端 JSON 交互、Tab 分类过滤、空结果提示、XSS 转义 |
| `style.css` | AI 生成 | **人工优化**：调整配色和表格样式，提升可读性 |
| `queries.sql` | AI 生成 | 无修改 |
| `docs/design.md` | AI 生成 | **人工优化**：补充 Mermaid ER 图语法、索引 DDL 示例 |
| `EnrollmentProcessorTest.java` | AI 生成 | 无修改 |
| `EnrollmentServiceTest.java` | AI 生成 | 无修改 |

---

## 第一题：Java 基础处理工具

### 核心类

- `com.enrollment.entity.EnrollRecord` — 选课记录实体
- `com.enrollment.tool.EnrollmentProcessor` — 去重/排序/输出工具
- `com.enrollment.tool.EnrollmentProcessorDemo` — 命令行演示

### 使用示例

```java
List<EnrollRecord> raw = Arrays.asList(
    new EnrollRecord("S000001", "C000001", "Java程序设计"),
    new EnrollRecord("S000001", "C000001", "Java（重复）"),  // 会被去重
    new EnrollRecord("S000002", "C000003", "计算机网络")
);

EnrollmentProcessor processor = new EnrollmentProcessor();
List<EnrollRecord> result = processor.process(raw);
processor.printRecords(result);
// 输出：学生ID：S000001，课程ID：C000001，课程名称：Java程序设计
```

---

## 第二题：SQL 编程

详见 [`sql/queries.sql`](sql/queries.sql)

**题目1** — 统计每门课程选课人数，按人数降序：

```sql
SELECT c.course_id, c.course_name, COUNT(e.student_id) AS enroll_count
FROM courses c
LEFT JOIN enrollments e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
ORDER BY enroll_count DESC;
```

**题目2** — 选课人数超过50人的专业课，按人数升序：

```sql
SELECT c.course_id, c.course_name, COUNT(e.student_id) AS enroll_count
FROM courses c
INNER JOIN enrollments e ON c.course_id = e.course_id
WHERE c.course_type = '专业课'
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.student_id) > 50
ORDER BY enroll_count ASC;
```

---

## 第三题：Spring Boot 实战

### API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/` | 首页（Thymeleaf 渲染样例数据） |
| GET | `/api/sample` | 获取样例选课数据 |
| POST | `/api/import` | CSV 批量导入 `{ "csvData": "..." }` |
| POST | `/api/search` | 关键词检索 `{ "keyword": "..." }` |

### CSV 导入格式

```
S000001,C000001,Java程序设计,专业课
S000002,C000003,计算机网络,公共课
S000003,C000004,人工智能导论,选修课
```

> 第4列课程类型可省略，系统将根据课程名称关键词自动识别。

---

## 第四题：分析及设计

完整文档见 [`docs/design.md`](docs/design.md)，包含：

1. **核心数据模型**：students、teachers、courses、enrollments 四表及关联关系
2. **ER 图**（Mermaid 格式）
3. **并发风险**：选课超选问题 + 乐观锁解决方案
4. **索引设计**：enrollments 和 courses 表的 BTree 索引及设计理由

---

## 作者

研发工程师 Vibe Coding 作业提交

## License

MIT
