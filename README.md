# Customer Alert Noise Reduction API

<div align="center">

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen)
![SQLite](https://img.shields.io/badge/SQLite-3-blue)
![License](https://img.shields.io/badge/License-MIT-yellow)
![Maven](https://img.shields.io/badge/Maven-3.9-red)

**智能告警降噪系统 - 客户成功平台的告警智能处理服务**

[快速开始](#-快速开始) · [API文档](#-api接口) · [架构设计](#-架构设计) · [贡献指南](CONTRIBUTING.md)

</div>

---

## 项目简介

Customer Alert Noise Reduction API 是一个基于 Java + Spring Boot 的领域规则 API 服务，专为客户成功平台设计，通过智能算法实现告警降噪处理，有效减少告警噪音，提升告警质量。

### 核心特性

- 🔔 **智能告警抑制** - 基于时间窗口的重复告警合并
- 👥 **关键客户保护** - 影子告警机制确保重要客户不漏警
- 📊 **趋势分析** - 基于斜率的连续指标趋势判断
- 🎯 **优先级计算** - 多维度告警优先级智能排序
- 📈 **降噪统计** - 实时监控和报告降噪效果
- 🚀 **高性能** - 轻量级 SQLite 数据库，快速响应
- 🔄 **RESTful API** - 标准化的 REST 接口设计

---

## 架构设计

### 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.2.5 | 应用框架 |
| Spring Data JPA | 3.2.5 | 数据持久化 |
| Hibernate | 6.4.4 | ORM 框架 |
| SQLite | 3.x | 嵌入式数据库 |
| Lombok | 1.18.30 | 代码简化 |
| Jakarta Validation | 3.0.2 | 参数验证 |
| Maven | 3.9+ | 项目构建 |

### 项目结构

```
alert-noise-reduction-api/
├── src/main/java/com/example/alertnoisereduction/
│   ├── controller/           # REST API 控制器层
│   ├── service/              # 业务逻辑服务层
│   ├── repository/           # 数据访问层
│   ├── entity/               # JPA 实体类
│   ├── dto/                  # 数据传输对象
│   │   ├── request/          # 请求 DTO
│   │   └── response/         # 响应 DTO
│   ├── config/               # 配置类
│   └── AlertNoiseReductionApplication.java
├── src/main/resources/
│   └── application.yml       # 应用配置文件
├── data/                     # SQLite 数据库目录
├── pom.xml                   # Maven 依赖配置
├── .gitignore                # Git 忽略文件
├── LICENSE                   # MIT 许可证
└── README.md                 # 项目说明文档
```

### 核心模块

```
┌─────────────────────────────────────────────────────────────┐
│                      REST API Layer                          │
│  (CustomerController, MetricController, AlertController...)  │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│                      Service Layer                           │
│  (MetricIngestionService, AlertRuleConfigService, ...)       │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│                    Repository Layer                          │
│  (CustomerRepository, AlertEventRepository, ...)            │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│                      Database Layer                          │
│                    (SQLite + JPA)                            │
└─────────────────────────────────────────────────────────────┘
```

---

## 核心业务规则

### 1. 告警抑制规则
同一客户同一指标在抑制窗口内合并为一条告警，避免重复告警噪音。

### 2. 关键客户保护
关键客户即使被抑制也要记录影子告警，确保重要客户不漏警。

### 3. 趋势判断规则
连续下降类指标按斜率而不是单点值判断，提供更准确的趋势分析。

### 4. 优先级计算
```
Priority = 基础权重 × 等级乘数 × 偏差乘数 × 时长乘数

其中：
- 等级乘数: P1=3.0, P2=2.0, P3=1.0
- 偏差乘数: 1.0 + (偏差百分比 / 100.0)
- 时长乘数: 1.0 + (持续天数 × 0.1)
```

---

## 数据模型

| 实体 | 说明 | 核心字段 |
|------|------|----------|
| **Customer** | 客户信息 | name, level(P1/P2/P3), owner, isKeyCustomer |
| **UsageMetric** | 使用指标 | customer, metricName, metricDate, metricValue |
| **AlertRule** | 告警规则 | name, metricName, thresholdValue, thresholdType, priorityWeight |
| **SuppressWindow** | 抑制窗口 | alertRule, durationHours, strategy(merge/shadow) |
| **AlertEvent** | 告警事件 | customer, alertRule, status, priorityScore, isSuppressed, isShadow |
| **AlertExplanation** | 告警解释 | alertEvent, hitValue, threshold, deviationPercentage, explanationText |
| **NoiseReport** | 降噪报告 | reportDate, customer, totalTriggered, suppressedCount, noiseReductionRate |

---

## 快速开始

### 前置要求

- JDK 17 或更高版本
- Maven 3.9 或更高版本

### 安装步骤

1. **克隆仓库**

```bash
git clone https://github.com/your-username/alert-noise-reduction-api.git
cd alert-noise-reduction-api
```

2. **编译项目**

```bash
mvn clean compile
```

3. **运行应用**

```bash
mvn spring-boot:run
```

或者打包后运行：

```bash
mvn clean package
java -jar target/alert-noise-reduction-1.0.0.jar
```

4. **访问服务**

服务启动后访问: http://localhost:8000

- 健康检查: http://localhost:8000/health
- API 根路径: http://localhost:8000/

---

## API 接口

### 客户管理

| 方法 | 端点 | 描述 |
|------|------|------|
| POST | `/api/v1/customers/` | 创建客户 |
| GET | `/api/v1/customers/` | 获取客户列表 |
| GET | `/api/v1/customers/{id}` | 获取客户详情 |
| PUT | `/api/v1/customers/{id}` | 更新客户 |
| DELETE | `/api/v1/customers/{id}` | 删除客户 |
| GET | `/api/v1/customers/key/list` | 获取关键客户列表 |

### 使用指标管理

| 方法 | 端点 | 描述 |
|------|------|------|
| POST | `/api/v1/metrics/` | 导入单个指标 |
| POST | `/api/v1/metrics/batch` | 批量导入指标 |
| GET | `/api/v1/metrics/customer/{customerId}` | 获取客户指标 |
| GET | `/api/v1/metrics/customer/{customerId}/trend` | 计算指标趋势 |
| DELETE | `/api/v1/metrics/{id}` | 删除指标 |

### 告警规则配置

| 方法 | 端点 | 描述 |
|------|------|------|
| POST | `/api/v1/rules/` | 创建告警规则 |
| GET | `/api/v1/rules/` | 获取规则列表 |
| GET | `/api/v1/rules/{id}` | 获取规则详情 |
| GET | `/api/v1/rules/{id}/detail` | 获取规则及抑制窗口详情 |
| PUT | `/api/v1/rules/{id}` | 更新规则 |
| DELETE | `/api/v1/rules/{id}` | 删除规则 |
| POST | `/api/v1/rules/{id}/windows` | 添加抑制窗口 |
| GET | `/api/v1/rules/metric/{metricName}` | 获取指标关联的规则 |

### 告警事件管理

| 方法 | 端点 | 描述 |
|------|------|------|
| POST | `/api/v1/alerts/` | 创建告警事件 |
| GET | `/api/v1/alerts/` | 获取告警列表 |
| GET | `/api/v1/alerts/{id}` | 获取告警详情 |
| PUT | `/api/v1/alerts/{id}/status` | 更新告警状态 |
| GET | `/api/v1/alerts/customer/{customerId}` | 获取客户告警 |
| GET | `/api/v1/alerts/status/{status}` | 按状态获取告警 |
| POST | `/api/v1/alerts/{id}/suppress` | 模拟抑制检查 |
| POST | `/api/v1/alerts/{id}/merge` | 执行合并 |
| GET | `/api/v1/alerts/{id}/suppression-info` | 获取抑制信息 |

### 告警解释生成

| 方法 | 端点 | 描述 |
|------|------|------|
| GET | `/api/v1/explanations/event/{id}` | 获取解释 |
| GET | `/api/v1/explanations/event/{id}/full` | 获取完整解释（含事件和规则） |
| POST | `/api/v1/explanations/generate/decline` | 生成下降告警解释 |
| POST | `/api/v1/explanations/generate/absolute` | 生成绝对阈值告警解释 |

### 关键客户升级

| 方法 | 端点 | 描述 |
|------|------|------|
| POST | `/api/v1/escalation/shadow` | 创建影子告警 |
| GET | `/api/v1/escalation/shadows` | 获取影子告警列表 |
| POST | `/api/v1/escalation/escalate/{id}` | 升级告警 |
| GET | `/api/v1/escalation/candidates` | 获取升级候选 |
| POST | `/api/v1/escalation/suppress-but-shadow` | 抑制但创建影子 |

### 降噪效果统计

| 方法 | 端点 | 描述 |
|------|------|------|
| POST | `/api/v1/statistics/reports/daily` | 生成日报 |
| GET | `/api/v1/statistics/reports` | 获取报告列表 |
| GET | `/api/v1/statistics/reports/date-range` | 按日期范围查询 |
| GET | `/api/v1/statistics/summary` | 获取汇总统计 |
| GET | `/api/v1/statistics/trend` | 获取降噪趋势 |
| GET | `/api/v1/statistics/top-noisy` | 获取最多告警客户 |
| GET | `/api/v1/statistics/noise-reduction-rate` | 计算降噪率变化 |
| GET | `/api/v1/statistics/realtime` | 获取实时统计 |

### 领域计算 API

| 方法 | 端点 | 描述 |
|------|------|------|
| POST | `/api/v1/calculation/suppression-check` | 抑制检查 |
| POST | `/api/v1/calculation/merge-check` | 合并检查 |
| POST | `/api/v1/calculation/priority-calculate` | 优先级计算 |
| POST | `/api/v1/calculation/slope-calculate` | 斜率计算 |

---

## 示例代码

### 创建客户

```bash
curl -X POST http://localhost:8000/api/v1/customers/ \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Acme Corporation",
    "level": "P1",
    "owner": "John Doe",
    "isKeyCustomer": true
  }'
```

### 导入指标

```bash
curl -X POST http://localhost:8000/api/v1/metrics/ \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "metricName": "daily_active_users",
    "metricDate": "2026-06-03",
    "metricValue": 1250.5
  }'
```

### 创建告警规则

```bash
curl -X POST http://localhost:8000/api/v1/rules/ \
  -H "Content-Type: application/json" \
  -d '{
    "name": "DAU Drop Alert",
    "metricName": "daily_active_users",
    "thresholdValue": 1000.0,
    "thresholdType": "absolute",
    "windowHours": 24,
    "priorityWeight": 5.0
  }'
```

### 计算优先级

```bash
curl -X POST http://localhost:8000/api/v1/calculation/priority-calculate \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "ruleId": 1,
    "triggeredValue": 850.0,
    "deviationPercentage": 15.0,
    "durationDays": 3
  }'
```

---

## 配置说明

### application.yml

```yaml
server:
  port: 8000

spring:
  application:
    name: alert-noise-reduction
  
  datasource:
    url: jdbc:sqlite:./data/alert_noise_reduction.db
    driver-class-name: org.sqlite.JDBC
  
  jpa:
    database-platform: org.hibernate.community.dialect.SQLiteDialect
    hibernate:
      ddl-auto: update
    show-sql: true

logging:
  level:
    com.example.alertnoisereduction: DEBUG
```

---

## 贡献指南

我们欢迎任何形式的贡献！请查看 [CONTRIBUTING.md](CONTRIBUTING.md) 了解如何参与项目开发。

---

## 许可证

本项目采用 [MIT License](LICENSE) 开源许可证。

---

## 联系方式

- 项目主页: [https://github.com/your-username/alert-noise-reduction-api](https://github.com/your-username/alert-noise-reduction-api)
- 问题反馈: [https://github.com/your-username/alert-noise-reduction-api/issues](https://github.com/your-username/alert-noise-reduction-api/issues)
- 邮箱: your-email@example.com

---

<div align="center">

**如果这个项目对你有帮助，请给我们一个 ⭐️**

Made with ❤️ by AlertNoiseReduction Team

</div>