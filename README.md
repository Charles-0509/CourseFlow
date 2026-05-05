# CourseFlow

CourseFlow 是一个面向“数据库系统原理与实践”课程设计的学生选课管理系统。系统采用前后端分离架构，围绕 MySQL 数据库建模、多表关联查询、事务控制、角色权限和统计分析展开。

## 技术栈

- 前端：Vue 3、Vite、Element Plus、Pinia、Axios、Lucide Icons
- 后端：Spring Boot 3、Spring Security、JWT、MyBatis Plus
- 数据库：MySQL 9.7 LTS
- 测试：JUnit 5、Spring MockMvc、H2 MySQL 兼容模式

## 核心功能

- 管理员：学生管理、教师管理、课程管理、开课管理、院系/专业维护、选课统计
- 学生：课程查询、按课程名/教师/类型/学期筛选、选课、退课、查看课表和成绩
- 教师：查看授课课程、查看选课名单、录入和修改成绩
- 数据库能力：外键约束、唯一约束、容量限制、重复选课拦截、事务更新选课人数、多表联合查询、聚合统计

## 账号规则

管理员账号固定为：

- `admin` / `admin123`

学生账号为 12 位纯数字：

- 前 4 位：入学年份
- 第 5-7 位：学院号
- 第 8-9 位：专业号
- 第 10-12 位：同专业下序号

示例：

- `202400101001` 表示 2024 年入学，001 学院，01 专业，001 号学生
- 默认密码：`Sztu@` + 账号后六位，例如 `Sztu@101001`

教师账号为 5 位纯数字，从 `00001` 开始递增。

- 示例：`00001`
- 默认密码：账号先补足 6 位后拼接 `Sztu@`，例如 `Sztu@000001`

系统登录时会按账号数字位数判断学生或教师角色。

## 样例数据

初始化脚本会生成：

- 150 个学生账号
  - 2023、2024、2025 每个年级 50 人
  - 每个年级中，001 学院 25 人、002 学院 25 人
  - 学生姓名从 `学生001` 到 `学生150`
- 50 个教师账号
  - `00001` 到 `00050`
  - 教师姓名从 `老师01` 到 `老师50`
- 2 个学院
  - `001`：中德智能制造学院
  - `002`：人工智能学院
- 若干课程、开课记录和选课记录

常用演示账号：

- 管理员：`admin` / `admin123`
- 学生：`202400101001` / `Sztu@101001`
- 教师：`00001` / `Sztu@000001`

## 项目结构

```text
CourseFlow/
├── backend/          # Spring Boot 后端
├── frontend/         # Vue 3 前端
├── database/         # MySQL 建表与样例数据脚本
├── scripts/          # Windows 和 Linux 部署脚本
├── DESIGN.md         # 前端视觉设计规范
└── README.md
```

## Windows 调试部署

确保本机已经安装 Java、Maven、Node.js 和 MySQL Server。

默认数据库账号：

- 用户名：`codex`
- 密码：`Codex`

如果该账号还没有数据库权限，需要使用 root 或 DBA 账号执行：

```sql
CREATE DATABASE IF NOT EXISTS course_selection DEFAULT CHARACTER SET utf8mb4 DEFAULT COLLATE utf8mb4_0900_ai_ci;
GRANT ALL PRIVILEGES ON course_selection.* TO 'codex'@'%';
FLUSH PRIVILEGES;
```

启动开发环境：

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\windows-dev.ps1
```

启动后访问：

- 前端：http://localhost:5173
- 后端：http://localhost:8080

脚本默认会检测 MySQL 中是否已有 `course_selection` 数据库：已有则保留现有数据，没有才导入表结构和样例数据。

跳过数据库检测：

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\windows-dev.ps1 -SkipDb
```

强制重置为样例数据：

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\windows-dev.ps1 -ResetDb
```

只初始化数据库：

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\init-db.ps1
```

## Linux 演示部署

确保服务器已安装 Java、Maven、Node.js、npm 和 MySQL Server。

```bash
chmod +x scripts/linux-deploy.sh
DB_USER=codex DB_PASSWORD=Codex ./scripts/linux-deploy.sh
```

启动后访问：

- 后端：http://服务器IP:8080
- 前端：http://服务器IP:5173

强制重置数据库：

```bash
RESET_DB=true DB_USER=codex DB_PASSWORD=Codex ./scripts/linux-deploy.sh
```

如果数据库已由 DBA 预先创建并授权：

```bash
SKIP_CREATE_DATABASE=true DB_USER=codex DB_PASSWORD=Codex ./scripts/linux-deploy.sh
```

如果已经提前构建并上传了后端 jar 和前端 dist：

```bash
SKIP_BUILD=true DB_USER=codex DB_PASSWORD=Codex ./scripts/linux-deploy.sh
```

## 手动运行

后端：

```powershell
cd backend
C:\SDK\apache-maven-3.9.15\bin\mvn.cmd -DskipTests package
java -jar .\target\student-course-selection-1.0.0.jar
```

前端：

```powershell
cd frontend
npm install
npm run dev
```

## 测试

后端测试：

```powershell
cd backend
C:\SDK\apache-maven-3.9.15\bin\mvn.cmd test
```

前端构建测试：

```powershell
cd frontend
npm run build
```

当前测试覆盖：

- 登录认证
- 学生课程查询
- 学生选课与退课
- 重复选课拦截
- 满员课程拦截
- 教师录入成绩
- 学生越权访问管理员接口拦截

## 数据库脚本

- `database/schema.sql`：建表、约束、索引
- `database/seed.sql`：初始化学院、专业、用户、学生、教师、课程、开课与选课样例数据

后端默认连接：

```text
jdbc:mysql://localhost:3306/course_selection
```
