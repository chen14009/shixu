-- 添加课题附件字段
ALTER TABLE Project_Title ADD file_path NVARCHAR(500) NULL;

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