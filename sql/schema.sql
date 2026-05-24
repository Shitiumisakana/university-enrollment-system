-- 高校选课管理系统 - 数据库表结构

CREATE TABLE IF NOT EXISTS students (
    student_id   VARCHAR(20)  PRIMARY KEY COMMENT '学生ID，格式 S+6位数字',
    student_name VARCHAR(50)  NOT NULL COMMENT '学生姓名',
    gender       CHAR(1)      COMMENT '性别 M/F',
    major        VARCHAR(50)  COMMENT '所属专业',
    grade        VARCHAR(10)  COMMENT '年级',
    phone        VARCHAR(20)  COMMENT '联系电话',
    created_at   DATETIME     DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS teachers (
    teacher_id   VARCHAR(20)  PRIMARY KEY COMMENT '教师ID，格式 T+6位数字',
    teacher_name VARCHAR(50)  NOT NULL COMMENT '教师姓名',
    department   VARCHAR(50)  COMMENT '所属院系',
    title        VARCHAR(20)  COMMENT '职称',
    phone        VARCHAR(20)  COMMENT '联系电话',
    created_at   DATETIME     DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS courses (
    course_id    VARCHAR(20)  PRIMARY KEY COMMENT '课程ID，格式 C+6位数字',
    course_name  VARCHAR(50)  NOT NULL COMMENT '课程名称',
    course_type  VARCHAR(20)  NOT NULL COMMENT '课程类型：公共课/专业课/选修课',
    capacity     INT          NOT NULL DEFAULT 100 COMMENT '课程容量',
    teacher_id   VARCHAR(20)  COMMENT '授课教师ID',
    credit       DECIMAL(3,1) COMMENT '学分',
    created_at   DATETIME     DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_course_teacher FOREIGN KEY (teacher_id) REFERENCES teachers(teacher_id)
);

CREATE TABLE IF NOT EXISTS enrollments (
    student_id   VARCHAR(20)  NOT NULL COMMENT '学生ID',
    course_id    VARCHAR(20)  NOT NULL COMMENT '课程ID',
    enroll_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '选课时间',
    PRIMARY KEY (student_id, course_id),
    CONSTRAINT fk_enroll_student FOREIGN KEY (student_id) REFERENCES students(student_id),
    CONSTRAINT fk_enroll_course  FOREIGN KEY (course_id)  REFERENCES courses(course_id)
);
