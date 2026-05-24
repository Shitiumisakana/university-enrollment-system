# 分析及设计文档

## 1. 核心数据模型

### 1.1 实体说明

| 表名 | 说明 | 核心字段 |
|------|------|----------|
| students（学生表） | 存储学生基本信息 | student_id(PK), student_name, gender, major, grade, phone |
| teachers（教师表） | 存储教师信息 | teacher_id(PK), teacher_name, department, title, phone |
| courses（课程表） | 存储课程信息 | course_id(PK), course_name, course_type, capacity, teacher_id(FK), credit |
| enrollments（选课记录表） | 存储学生选课关系 | student_id(PK,FK), course_id(PK,FK), enroll_time |

### 1.2 表间关联关系

- **students ↔ enrollments**：一对多。一名学生可选多门课，每条选课记录对应一名学生。
- **courses ↔ enrollments**：一对多。一门课可被多名学生选择，每条选课记录对应一门课。
- **teachers ↔ courses**：一对多。一名教师可教授多门课程，每门课程对应一名授课教师。

### 1.3 ER 图

```mermaid
erDiagram
    STUDENTS ||--o{ ENROLLMENTS : selects
    COURSES  ||--o{ ENROLLMENTS : has
    TEACHERS ||--o{ COURSES     : teaches

    STUDENTS {
        varchar student_id PK
        varchar student_name
        char    gender
        varchar major
        varchar grade
        varchar phone
    }

    TEACHERS {
        varchar teacher_id PK
        varchar teacher_name
        varchar department
        varchar title
        varchar phone
    }

    COURSES {
        varchar course_id PK
        varchar course_name
        varchar course_type
        int     capacity
        varchar teacher_id FK
        decimal credit
    }

    ENROLLMENTS {
        varchar student_id PK_FK
        varchar course_id  PK_FK
        datetime enroll_time
    }
```

---

## 2. 并发风险分析

### 2.1 核心并发问题：超选（Over-enrollment）

选课高峰期，大量学生同时请求选择同一门热门课程。典型并发场景：

1. 学生 A 和 B 同时查询某课程剩余容量为 1；
2. 两人均通过容量校验；
3. 两人同时写入 enrollments 表；
4. 最终选课人数超过 capacity，造成超选。

### 2.2 解决方案：数据库乐观锁 + 原子扣减容量

在 courses 表增加 `version` 字段，选课时使用事务 + 乐观锁更新：

```sql
UPDATE courses
SET capacity = capacity - 1, version = version + 1
WHERE course_id = 'C000001'
  AND capacity > 0
  AND version = #{currentVersion};
```

- 若 UPDATE 影响行数为 0，说明容量已满或版本冲突，返回"选课失败，请重试"；
- 前端引导用户刷新后重新选课。

**优点**：实现简单，无需引入 Redis 等中间件，适合中小型系统；通过数据库行锁保证同一课程并发更新的原子性。

---

## 3. 索引设计

### 3.1 enrollments（选课记录表）

| 索引名 | 字段 | 类型 | 设计理由 |
|--------|------|------|----------|
| PRIMARY | (student_id, course_id) | 聚簇索引 | 联合主键，天然支持按学生/课程精确查询，防止重复选课 |
| idx_enroll_course_id | course_id | 普通(BTree) | 高频场景：统计某课程选课人数（题目1、题目2的 GROUP BY） |
| idx_enroll_student_id | student_id | 普通(BTree) | 高频场景：查询某学生的全部选课记录 |
| idx_enroll_time | enroll_time | 普通(BTree) | 按时间范围查询选课记录（如统计某时段选课量） |

### 3.2 courses（课程表）

| 索引名 | 字段 | 类型 | 设计理由 |
|--------|------|------|----------|
| PRIMARY | course_id | 聚簇索引 | 主键，JOIN 和单条查询的基础 |
| idx_course_type | course_type | 普通(BTree) | 按课程类型筛选（如题目2：筛选专业课） |
| idx_course_name | course_name | 普通(BTree) | 支持按课程名称模糊/精确检索 |
| idx_course_teacher | teacher_id | 普通(BTree) | 查询某教师所授全部课程 |

```sql
CREATE INDEX idx_enroll_course_id  ON enrollments(course_id);
CREATE INDEX idx_enroll_student_id ON enrollments(student_id);
CREATE INDEX idx_enroll_time       ON enrollments(enroll_time);
CREATE INDEX idx_course_type       ON courses(course_type);
CREATE INDEX idx_course_name       ON courses(course_name);
CREATE INDEX idx_course_teacher    ON courses(teacher_id);
```
