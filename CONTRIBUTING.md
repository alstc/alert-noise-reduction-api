# Contributing to Customer Alert Noise Reduction API

感谢您对 Customer Alert Noise Reduction API 项目的关注！我们欢迎任何形式的贡献。

## 如何贡献

### 报告 Bug

如果您发现了 bug，请：

1. 检查 [Issues](https://github.com/your-username/alert-noise-reduction-api/issues) 确保该 bug 尚未被报告
2. 如果没有找到相关问题，请创建一个新的 issue，使用 [Bug Report](https://github.com/your-username/alert-noise-reduction-api/issues/new?template=bug_report.md) 模板
3. 在 issue 中提供详细的信息，包括：
   - Bug 的详细描述
   - 重现步骤
   - 预期行为
   - 实际行为
   - 环境信息（操作系统、Java 版本等）
   - 相关的日志或截图

### 提出新功能

如果您有新功能的建议：

1. 检查 [Issues](https://github.com/your-username/alert-noise-reduction-api/issues) 确保该功能建议尚未被提出
2. 如果没有找到相关建议，请创建一个新的 issue，使用 [Feature Request](https://github.com/your-username/alert-noise-reduction-api/issues/new?template=feature_request.md) 模板
3. 在 issue 中详细描述：
   - 功能的用途和价值
   - 您期望的实现方式
   - 您考虑过的替代方案

### 提交代码

如果您想直接贡献代码：

1. **Fork 本仓库**
   ```bash
   # 在 GitHub 上点击 Fork 按钮
   ```

2. **克隆您的 fork**
   ```bash
   git clone https://github.com/your-username/alert-noise-reduction-api.git
   cd alert-noise-reduction-api
   ```

3. **创建一个新分支**
   ```bash
   git checkout -b feature/your-feature-name
   # 或者
   git checkout -b fix/your-bug-fix
   ```

4. **进行您的更改**
   - 遵循项目的代码风格
   - 添加必要的注释
   - 确保代码通过编译
   - 添加或更新测试（如果适用）

5. **提交您的更改**
   ```bash
   git add .
   git commit -m "feat: add your feature description"
   # 或者
   git commit -m "fix: describe your bug fix"
   ```

   提交消息格式建议遵循 [Conventional Commits](https://www.conventionalcommits.org/) 规范：
   - `feat:` 新功能
   - `fix:` Bug 修复
   - `docs:` 文档更新
   - `style:` 代码格式（不影响代码运行的变动）
   - `refactor:` 重构（既不是新增功能，也不是修改 bug 的代码变动）
   - `test:` 增加测试
   - `chore:` 构建过程或辅助工具的变动

6. **推送到您的 fork**
   ```bash
   git push origin feature/your-feature-name
   ```

7. **创建 Pull Request**
   - 在 GitHub 上访问您的 fork
   - 点击 "New Pull Request"
   - 选择您的分支
   - 填写 PR 描述，说明您的更改内容和原因
   - 等待代码审查

## 开发指南

### 环境要求

- JDK 17 或更高版本
- Maven 3.9 或更高版本
- IDE（推荐 IntelliJ IDEA 或 Eclipse）

### 构建项目

```bash
# 编译项目
mvn clean compile

# 运行测试
mvn test

# 打包项目
mvn clean package

# 运行应用
mvn spring-boot:run
```

### 代码风格

- 遵循 Java 代码规范
- 使用 Lombok 简化代码
- 使用有意义的变量和方法命名
- 添加必要的注释说明复杂逻辑

### 测试

在提交代码之前，请确保：

- 所有测试通过
- 代码能够成功编译
- 新功能有相应的测试用例

## 项目结构

```
src/main/java/com/example/alertnoisereduction/
├── controller/        # REST API 控制器
├── service/           # 业务逻辑服务
├── repository/        # 数据访问层
├── entity/            # JPA 实体类
├── dto/               # 数据传输对象
│   ├── request/      # 请求 DTO
│   └── response/     # 响应 DTO
└── config/           # 配置类
```

### 添加新功能

1. 在 `entity/` 中定义数据模型（如果需要）
2. 在 `repository/` 中创建数据访问接口
3. 在 `service/` 中实现业务逻辑
4. 在 `dto/` 中创建请求和响应模型
5. 在 `controller/` 中创建 REST API 端点

## 代码审查

所有的 Pull Request 都需要经过代码审查。审查者会检查：

- 代码质量和风格
- 功能的正确性
- 测试覆盖率
- 文档完整性
- 是否符合项目规范

## 行为准则

- 尊重所有贡献者
- 保持友好和专业的交流
- 接受建设性的批评
- 关注问题本身，而不是个人

## 获取帮助

如果您在贡献过程中遇到问题：

- 查看 [README.md](README.md) 了解项目信息
- 搜索现有的 [Issues](https://github.com/your-username/alert-noise-reduction-api/issues)
- 创建新的 issue 提问
- 联系项目维护者

## 许可证

通过贡献代码，您同意您的贡献将根据 [MIT License](LICENSE) 进行许可。

---

再次感谢您的贡献！