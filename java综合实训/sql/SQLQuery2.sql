USE master;
GO

IF EXISTS (SELECT * FROM sys.databases WHERE name = 'TrainingSelectionDB')
BEGIN
    ALTER DATABASE [TrainingSelectionDB] SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE [TrainingSelectionDB];
END
GO

CREATE DATABASE [TrainingSelectionDB];
GO

USE [TrainingSelectionDB];
GO

-- (1) 教师信息表
CREATE TABLE Teacher (
    tea_id VARCHAR(20) NOT NULL,
    tea_name NVARCHAR(50) NOT NULL,
    title NVARCHAR(30) NULL,
    [password] VARCHAR(32) NOT NULL,
    college NVARCHAR(100) NULL,
    major NVARCHAR(100) NULL,
    CONSTRAINT PK_Teacher PRIMARY KEY (tea_id)
);
GO

-- (2) 实训题目表
CREATE TABLE Project_Title (
    proj_id INT IDENTITY(1,1) NOT NULL,
    proj_name NVARCHAR(100) NOT NULL,
    content NVARCHAR(MAX) NOT NULL,
    tea_id VARCHAR(20) NOT NULL,
    [status] INT NOT NULL CONSTRAINT DF_Project_Status DEFAULT 0,
    file_path NVARCHAR(500) NULL,
    CONSTRAINT PK_Project_Title PRIMARY KEY (proj_id),
    CONSTRAINT FK_Project_Teacher FOREIGN KEY (tea_id) REFERENCES Teacher(tea_id) ON DELETE CASCADE
);
GO

-- (3) 学生组队与选题表
CREATE TABLE Team (
    team_id INT IDENTITY(1,1) NOT NULL,
    team_name NVARCHAR(50) NOT NULL,
    proj_id INT NULL,
    create_time DATETIME NOT NULL CONSTRAINT DF_Team_CreateTime DEFAULT GETDATE(),
    CONSTRAINT PK_Team PRIMARY KEY (team_id),
    CONSTRAINT UQ_Team_Name UNIQUE (team_name)
);
GO

-- 删除旧的唯一约束（如果存在），并用过滤索引替代
ALTER TABLE Team DROP CONSTRAINT IF EXISTS UQ_Team_Project;
CREATE UNIQUE INDEX IX_Team_Project ON Team(proj_id) WHERE proj_id IS NOT NULL;
GO

-- (4) 学生信息表
CREATE TABLE Student (
    stu_id VARCHAR(20) NOT NULL,
    stu_name NVARCHAR(50) NOT NULL,
    team_id INT NULL,
    is_leader CHAR(1) NOT NULL CONSTRAINT DF_Student_IsLeader DEFAULT '0',
    [password] VARCHAR(32) NOT NULL,
    college NVARCHAR(100) NULL,
    major NVARCHAR(100) NULL,
    CONSTRAINT PK_Student PRIMARY KEY (stu_id),
    CONSTRAINT CK_Student_IsLeader CHECK (is_leader IN ('0', '1')),
    CONSTRAINT FK_Student_Team FOREIGN KEY (team_id) REFERENCES Team(team_id) ON DELETE SET NULL
);
GO

-- (5) 考勤与日志文档表
CREATE TABLE Attendance_Log (
    log_id INT IDENTITY(1,1) NOT NULL,
    stu_id VARCHAR(20) NOT NULL,
    record_date DATE NOT NULL CONSTRAINT DF_Log_Date DEFAULT CAST(GETDATE() AS DATE),
    sign_status CHAR(1) NOT NULL CONSTRAINT DF_Log_Sign DEFAULT '0',
    dev_log NVARCHAR(MAX) NULL,
    file_path NVARCHAR(255) NULL,
    CONSTRAINT PK_Attendance_Log PRIMARY KEY (log_id),
    CONSTRAINT CK_Log_SignStatus CHECK (sign_status IN ('0', '1')),
    CONSTRAINT FK_Log_Student FOREIGN KEY (stu_id) REFERENCES Student(stu_id) ON DELETE CASCADE
);
GO

-- (6) 公告管理表
CREATE TABLE Announcement (
    anno_id INT IDENTITY(1,1) NOT NULL,
    title NVARCHAR(150) NOT NULL,
    content NVARCHAR(MAX) NOT NULL,
    publish_time DATETIME NOT NULL CONSTRAINT DF_Anno_Time DEFAULT GETDATE(),
    publisher NVARCHAR(50) NOT NULL,
    CONSTRAINT PK_Announcement PRIMARY KEY (anno_id)
);
GO

-- 开发日志历史表（每次提交新增一条）
CREATE TABLE DevLog_History (
    log_id INT IDENTITY(1,1) NOT NULL,
    stu_id VARCHAR(20) NOT NULL,
    submit_time DATETIME NOT NULL CONSTRAINT DF_Log_SubmitTime DEFAULT GETDATE(),
    dev_log NVARCHAR(MAX) NULL,
    file_path NVARCHAR(255) NULL,
    CONSTRAINT PK_DevLog_History PRIMARY KEY (log_id),
    CONSTRAINT FK_DevLog_Student FOREIGN KEY (stu_id) REFERENCES Student(stu_id) ON DELETE CASCADE
);
GO


USE [TrainingSelectionDB];
GO


-- ===== 公告模块 =====

-- 重建公告表（原表结构简单，无法满足新需求）
IF EXISTS (SELECT * FROM sys.tables WHERE name = 'Announcement')
BEGIN
    DROP TABLE Announcement;
END
GO

CREATE TABLE Announcement (
    anno_id INT IDENTITY(1,1) NOT NULL,
    title NVARCHAR(150) NOT NULL,
    content NVARCHAR(MAX) NOT NULL,
    tea_id VARCHAR(20) NOT NULL,
    publish_time DATETIME NOT NULL CONSTRAINT DF_Anno_Time DEFAULT GETDATE(),
    target_type INT NOT NULL CONSTRAINT DF_Anno_TargetType DEFAULT 1,
    target_desc NVARCHAR(100) NULL,
    CONSTRAINT PK_Announcement PRIMARY KEY (anno_id),
    CONSTRAINT FK_Anno_Teacher FOREIGN KEY (tea_id) REFERENCES Teacher(tea_id) ON DELETE CASCADE
);
GO

-- 公告接收人表
CREATE TABLE Announcement_Receiver (
    id INT IDENTITY(1,1) NOT NULL,
    anno_id INT NOT NULL,
    stu_id VARCHAR(20) NOT NULL,
    is_read CHAR(1) NOT NULL CONSTRAINT DF_Receiver_IsRead DEFAULT '0',
    read_time DATETIME NULL,
    CONSTRAINT PK_Announcement_Receiver PRIMARY KEY (id),
    CONSTRAINT FK_Receiver_Anno FOREIGN KEY (anno_id) REFERENCES Announcement(anno_id) ON DELETE CASCADE,
    CONSTRAINT FK_Receiver_Student FOREIGN KEY (stu_id) REFERENCES Student(stu_id) ON DELETE CASCADE,
    CONSTRAINT CK_Receiver_IsRead CHECK (is_read IN ('0', '1')),
    CONSTRAINT UQ_Receiver_AnnoStu UNIQUE (anno_id, stu_id)
);
GO

-- ==================== 插入初始数据 ====================

-- 插入教师
INSERT INTO Teacher (tea_id, tea_name, title, [password], college, major) VALUES 
('T001', N'余文君', N'副教授', '123456', N'计算机学院', N'软件工程'),
('T002', N'张老师', N'讲师', '123456', N'计算机学院', N'计算机科学与技术');

-- 插入学生（初始未组队）
INSERT INTO Student (stu_id, stu_name, [password], team_id, is_leader, college, major) VALUES 
('S202601', N'学生甲', '123456', NULL, '0', N'计算机学院', N'软件工程'),
('S202602', N'学生乙', '123456', NULL, '0', N'计算机学院', N'计算机科学与技术'),
('S202603', N'学生丙', '123456', NULL, '0', N'计算机学院', N'软件工程');

-- 插入课题（由T001和T002发布）
INSERT INTO Project_Title (proj_name, content, tea_id, [status], file_path) VALUES
(N'基于Spring Boot的实训管理系统', N'开发一套实训选题与过程考核管理平台，包含教师出题、学生组队选题、考勤签到、文档提交等功能。', 'T001', 1, NULL),
(N'基于深度学习的图像分类系统', N'使用卷积神经网络对CIFAR-10数据集进行分类，要求准确率达到85%以上。', 'T002', 1, NULL);

-- 插入团队（先不关联课题）
INSERT INTO Team (team_name, proj_id, create_time) VALUES
(N'软件工程小分队', NULL, GETDATE()),
(N'AI先锋队', NULL, GETDATE());

-- 更新团队选题（分别对应T001和T002的课题）
-- 假设课题ID为1和2（IDENTITY自增默认从1开始）
UPDATE Team SET proj_id = 1 WHERE team_id = 1;
UPDATE Team SET proj_id = 2 WHERE team_id = 2;

-- 将学生加入团队并设定组长
UPDATE Student SET team_id = 1, is_leader = '1' WHERE stu_id = 'S202601';
UPDATE Student SET team_id = 2, is_leader = '1' WHERE stu_id = 'S202602';
UPDATE Student SET team_id = 1, is_leader = '0' WHERE stu_id = 'S202603';

-- 插入考勤记录（每个学生至少一条）
INSERT INTO Attendance_Log (stu_id, record_date, sign_status, dev_log, file_path) VALUES
('S202601', CAST(GETDATE() AS DATE), '1', N'完成项目需求分析', NULL),
('S202602', CAST(GETDATE() AS DATE), '1', N'搭建深度学习环境', NULL),
('S202603', CAST(GETDATE() AS DATE), '1', N'学习Spring Boot入门', NULL);

-- 插入日志历史（每个学生多次提交，时间稍有差异）
INSERT INTO DevLog_History (stu_id, submit_time, dev_log, file_path) VALUES
('S202601', GETDATE(), N'需求分析v1', NULL),
('S202601', DATEADD(hour, 2, GETDATE()), N'需求分析v2', NULL),
('S202602', GETDATE(), N'环境配置完成', NULL),
('S202603', GETDATE(), N'Spring Boot Hello World', NULL);
GO