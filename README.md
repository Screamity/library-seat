# 静阅 · 图书馆座位时段预约系统

面向高校图书馆的**空间时段预约**系统：学生按小时预约座位，到馆后签到核销；管理员维护区域/座位、查看预约、导出报表、管理违约名单。

不是图书借阅系统，重点解决「座位被占但无人使用」的问题。

![学生选座页](docs/screenshots/09-student-home.png)

---

## 功能一览

### 学生端

- 学号注册 / 登录，BCrypt 密码加密
- 按区域、日期（今天起 3 天）查看座位 × 时段网格
- 点击起点与终点，选择最多 4 个**连续**时段预约
- 预约成功生成 6 位签到码
- 我的预约：状态筛选、分页、取消、签到、签到码复制
- 信用分：初始 100 分，查看扣分记录、封禁时间与信用规则

### 管理端

- 数据看板：今日预约、当前在座、占用率、今日违约、低信用人数
- 区域管理：楼层、开放时间段、增删改
- 座位管理：单个添加、批量生成（前缀 + 起止编号 + 补零）、停用/启用、删除
- 预约记录：日期 / 学号 / 区域 / 状态筛选，分页
- **Excel 导出**：按筛选条件导出 `.xlsx`
- 签到核销：按 6 位签到码或学号查询并核销
- 违约名单：低信用学生、违约记录、封禁状态

### 核心规则

| 规则 | 说明 |
|---|---|
| 时段粒度 | 整点 slot，例如 08:00-21:00 共 13 个时段 |
| 可约范围 | 今天起 3 天内（含今天共 4 天） |
| 连续时段 | 单次最多 4 个，必须连续、同一座位、同一天 |
| 防重复 | `reservation_slot` 唯一索引：同一座位同一时段只能一条有效占用；同一学生同一天同一时段也只能一条 |
| 取消 | 仅预约开始前可取消，取消立即释放时段 |
| 签到 | 预约开始～结束之间可签到 |
| 违约 | 超时未签到，每小时自动扫描 + 启动补扫，置为违约、扣 10 分、释放时段 |
| 信用限制 | 低于 80 分时预约功能暂停 3 天，到期自动恢复 |

---

## 页面预览

| 登录 | 管理端工作台 |
|---|---|
| ![登录](docs/screenshots/01-login.png) | ![工作台](docs/screenshots/02-admin-dashboard.png) |

| 学生选座 | 选择连续时段 |
|---|---|
| ![选座](docs/screenshots/09-student-home.png) | ![选择时段](docs/screenshots/10-student-home-selected.png) |

| 我的预约 | 信用分 |
|---|---|
| ![我的预约](docs/screenshots/11-student-reservations.png) | ![信用分](docs/screenshots/12-student-credit.png) |

| 签到核销 | 座位管理 |
|---|---|
| ![核销](docs/screenshots/06-admin-checkin.png) | ![座位](docs/screenshots/04-admin-seats.png) |

移动端：学生选座页与预约页均做了响应式适配，表格可横向滑动。

![移动端](docs/screenshots/13-student-home-mobile.png)

---

## 技术栈

| 层 | 技术 |
|---|---|
| 语言 / 运行时 | Java 8 |
| 框架 | Spring Boot 2.7.18 |
| 持久层 | MyBatis-Plus 3.5.7 |
| 数据库 | MySQL 8.0 |
| 模板 | Thymeleaf 3 |
| 前端 | Bootstrap 5.3.3（**已本地内置**，断网可演示）+ 原生 JS |
| 密码 | Spring Security Crypto（BCrypt） |
| Excel | Apache POI 5.2.5 |
| 构建 | Maven 3.8+（附 Maven Wrapper） |

> 说明：技术栈按 Java 8 兼容选型，Spring Boot 2.7 为最终版本。代码全部使用 `javax.*` 与 Java 8 语法，可直接用 JDK 8 打开构建。

---

## 环境要求

- JDK **8**（推荐，本项目实测环境）；11 / 17 也可，最高兼容到 21
- MySQL **8.0** 或更高版本（服务需已启动）
- Maven 3.8+（或直接使用项目自带的 `mvnw`，首次会从阿里云镜像下载 Maven 3.9.6）
- 浏览器：Chrome / Edge 等现代浏览器

---

## 快速开始

### 1. 修改数据库配置

打开 `src/main/resources/application.yml`，修改 `spring.datasource` 下的用户名和密码：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/library_seat?createDatabaseIfNotExist=true&useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
    username: root
    password: "123456"
```

默认连接 `localhost:3306`，账号 `root / 123456`，请按你的本机环境修改。

### 2. 启动

**Windows**：双击 `start.bat`（会自动使用已打包的 jar，或在缺失时用 Maven 启动）。

**命令行**：

```bash
# 开发模式
mvn spring-boot:run

# 或先打包再运行
mvn clean package
java -Dfile.encoding=UTF-8 -jar target/library-seat.jar
```

首次启动会自动：

1. 创建 `library_seat` 数据库（依赖 `createDatabaseIfNotExist=true`，需要账号有建库权限）
2. 创建 6 张表
3. 导入演示数据

> 如果你的 MySQL 账号没有建库权限，请手动执行：
>
> ```bash
> mysql -u root -p < sql/01-schema.sql
> mysql -u root -p < sql/02-data.sql
> ```

### 3. 访问

浏览器打开 <http://localhost:8080>

### 演示账号

| 角色 | 账号 | 密码 | 说明 |
|---|---|---|---|
| 管理员 | `admin` | `admin123` | 工作台、区域、座位、预约、核销、违约 |
| 学生 | `20230001` | `123456` | 张三，有预约记录 |
| 学生 | `20230002` | `123456` | 李四 |
| 学生 | `20230003` | `123456` | 王五，信用 70 分，演示封禁状态 |
| 学生 | `20230004` | `123456` | 赵六，有一条当前时段待核销预约 |

登录页也提供「演示账号一键填充」按钮。

---

## 配置说明

`application.yml` 中 `app.*` 可按需调整：

```yaml
app:
  init:
    enabled: true          # 首次启动自动建表
    demo-data: true        # 空库自动导入演示数据
  reservation:
    advance-days: 3        # 可预约未来天数（含今天共 4 天）
    max-slots: 4           # 单次最多连续预约时段
  credit:
    initial: 100           # 初始信用分
    min-score: 80          # 低于该分数限制预约
    violation-deduct: 10   # 每次违约扣分
    ban-days: 3            # 暂停预约天数
  login:
    max-failures: 5        # 连续登录失败次数
    lock-minutes: 5        # 锁定时长
```

修改端口：`server.port: 8080`。

---

## 目录结构

```
.
├─ pom.xml
├─ start.bat / start.sh              # 一键启动
├─ mvnw / mvnw.cmd / .mvn/           # Maven Wrapper
├─ README.md
├─ sql/
│  ├─ 01-schema.sql                  # 手动建库建表
│  ├─ 02-data.sql                    # 演示数据
│  └─ 99-reset-demo.sql              # 清空数据（再执行 02 恢复）
├─ docs/
│  ├─ 系统说明.md                    # 架构图 / ER 图 / 流程图
│  └─ screenshots/
└─ src/main/
   ├─ java/com/library/seat/
   │  ├─ common/       # 常量、Session、异常、分页
   │  ├─ config/       # 拦截器、MyBatis-Plus、初始化、限流、异常处理
   │  ├─ controller/   # 学生端 + 管理端
   │  ├─ dto/ vo/      # 表单与视图对象
   │  ├─ entity/ mapper/ service/ task/ util/
   │  └─ LibrarySeatApplication.java
   └─ resources/
      ├─ application.yml
      ├─ db/           # 自动初始化使用的 schema / demo 数据
      ├─ mapper/       # 自定义 SQL
      ├─ templates/    # Thymeleaf 页面
      └─ static/       # 本地 Bootstrap、样式、JS
```

---

## 数据库设计

| 表 | 说明 |
|---|---|
| `user` | 学生 / 管理员，信用分、封禁截止时间 |
| `area` | 区域，开放开始/结束整点 |
| `seat` | 座位，所属区域、可用状态 |
| `reservation` | 预约主表，日期、时段、状态、签到码 |
| `reservation_slot` | 预约时段明细，**唯一索引防冲突核心** |
| `credit_log` | 信用分变动日志 |

关键索引：

```sql
UNIQUE KEY uk_seat_date_slot (seat_id, reserve_date, slot_index)
UNIQUE KEY uk_user_date_slot (user_id, reserve_date, slot_index)
```

预约提交时先做业务预检查（友好提示），再由唯一索引兜底；并发下后插入者会触发唯一键冲突并回滚，返回「该时段刚被其他同学预约」。

更完整的表结构、状态机与流程图见 [docs/系统说明.md](docs/系统说明.md)。

---

## 演示数据重置

演示数据全部使用 `CURDATE()` 相对生成，任意一天导入都有「今天 / 明天」的记录。

```bash
# 1. 清空业务数据
mysql -u root -p < sql/99-reset-demo.sql
# 2. 重新导入演示数据
mysql -u root -p < sql/02-data.sql
```

也可以直接 `DROP DATABASE library_seat;` 后重启应用，自动初始化会重新建表并导入数据。

---

## 常见问题（FAQ）

### 1. 启动报 `Access denied for user 'root'@'localhost'`

`application.yml` 中的数据库账号或密码不正确。改成你本机 MySQL 的账号密码后重新启动。

### 2. 启动报 `Unknown database 'library_seat'`

连接串已带 `createDatabaseIfNotExist=true`，但账号没有建库权限。请手动执行 `sql/01-schema.sql`，或给账号授予 CREATE 权限。

### 3. 端口 8080 被占用

修改 `application.yml`：

```yaml
server:
  port: 8081
```

或结束占用进程：

```bat
netstat -ano | findstr :8080
taskkill /F /PID <进程号>
```

### 4. 页面中文乱码

- 数据库字符集需为 `utf8mb4`（建库脚本已指定）
- Windows 下请通过 `start.bat` 启动（内部执行 `chcp 65001` 并设置 `-Dfile.encoding=UTF-8`）
- 直接命令行启动时使用：`java -Dfile.encoding=UTF-8 -jar target/library-seat.jar`

### 5. Maven 依赖下载慢

在 `~/.m2/settings.xml` 中配置阿里云镜像：

```xml
<mirrors>
  <mirror>
    <id>aliyunmaven</id>
    <mirrorOf>*</mirrorOf>
    <url>https://maven.aliyun.com/repository/public</url>
  </mirror>
</mirrors>
```

### 6. IDEA 打开后 Lombok 报错

安装 Lombok 插件，并在 `Settings → Build → Compiler → Annotation Processors` 中启用注解处理。

### 7. 为什么预约被拒绝？

按提示判断：

- 「仅可预约今天起 3 天内的时段」：日期超出可约窗口
- 「所选时段已开始或已过期」：今天已过去的整点
- 「所选时段座位已被预约」：该座位已被占用
- 「您当天该时段已有预约」：同一学生同一天同一时段只能约一个座位
- 「预约功能已暂停至…」：信用分低于阈值，处于封禁期

### 8. 违约没有自动产生？

违约扫描在**每小时整点**执行，应用启动时也会补扫一次。请确认应用持续运行，并查看控制台日志。手动验证时，可插入一条过期未签到的 `RESERVED` 预约后重启应用。

### 9. Excel 导出没有数据？

导出使用当前筛选条件。日期、学号、区域、状态组合过窄时可能为 0 条；重置筛选后重试。

### 10. 如何修改预约天数、扣分规则？

见上文「配置说明」，修改 `application.yml` 后重启即可，无需改代码。

---

## 二次开发说明

- 页面路由与职责集中在 `controller/`，业务规则集中在 `service/`
- 首页座位网格由 `ReservationService#buildGrid` 组装，前端交互在 `static/js/seat-grid.js`
- 预约冲突的最终防线是 `reservation_slot` 的两条唯一索引，不要移除
- 定时任务在 `task/ViolationScanTask`
- 角色拦截在 `config/AuthInterceptor`，`/admin/**` 与 `/student/**` 相互隔离

可扩展方向：研讨间预约、候补排队、信用分自动恢复、前后端分离版（Vue3 + REST）、微信小程序端。

---

## 说明

- 本项目为单机演示 / 课程设计 / 小型部署场景，默认使用 Session 登录，未引入完整 Spring Security、CSRF 防护和分布式锁。
- 交付不含图书借阅、在线支付、微信登录、消息推送、论文代写等内容。
- Bootstrap、Apache POI 等第三方依赖遵循各自开源协议。
