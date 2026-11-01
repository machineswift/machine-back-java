# 🌿 Git规范文档

## 📋 分支管理规范

### 🌳 分支类型

| 分支类型      | 命名规范                         | 说明            | 示例                          |
|-----------|------------------------------|---------------|-----------------------------|
| **主分支**   | `master`                     | 生产环境分支，稳定可发布  | `master`                    |
| **开发分支**  | `dev`                        | 开发环境分支，集成最新功能 | `dev`                       |
| **功能分支**  | `feat/{feature-name}`        | 新功能开发分支       | `feat/user-authentication`  |
| **修复分支**  | `fix/{bug-description}`      | 问题修复分支        | `fix/login-bug`             |
| **重构分支**  | `refactor/{module-name}`     | 代码重构分支        | `refactor/module-structure` |
| **性能分支**  | `perf/{optimization}`        | 性能优化分支        | `perf/table-rendering`      |
| **发布分支**  | `release/{version}`          | 发布准备分支        | `release/2026.10.01`        |
| **热修复分支** | `hotfix/{issue-description}` | 紧急修复分支        | `hotfix/security-patch`     |

### 🔄 分支工作流

```mermaid
graph TD
    A[master] --> B[dev]
    B --> C[feat/feature-1]
    B --> D[feat/feature-2]
    C --> E[完成开发]
    D --> F[完成开发]
    E --> B
    F --> B
    B --> G[release/2026.10.01]
    G --> H[测试通过]
    H --> A
    A --> I[hotfix/urgent-fix]
    I --> A
    I --> B
```

## 📝 提交信息规范

### 🎯 提交类型

| 类型         | 说明               | 示例                                |
|--------------|--------------------|-------------------------------------|
| **feat**     | 新功能             | `feat(user-auth): 添加用户认证功能` |
| **fix**      | 问题修复           | `fix(login): 修复登录验证逻辑`      |
| **docs**     | 文档更新           | `docs(readme): 更新项目说明文档`    |
| **style**    | 代码风格调整       | `style(eslint): 调整代码格式化规则` |
| **refactor** | 代码重构           | `refactor(service): 重构用户服务层` |
| **perf**     | 性能优化           | `perf(query): 优化数据库查询性能`   |
| **test**     | 测试相关           | `test(unit): 添加用户服务单元测试`  |
| **chore**    | 构建工具、依赖更新 | `chore(deps): 升级Spring Boot版本`  |
| **ci**       | 持续集成           | `ci(gitlab): 配置 GitLab CI 流水线` |
| **revert**   | 回滚提交           | `revert: 回滚feat/user-auth提交`    |

### 📋 提交信息格式

```
<type>(<scope>): <description>

[optional body]

[optional footer(s)]
```

**格式说明：**
- **type**: 提交类型（必填）
- **scope**: 影响范围（可选）
- **description**: 简短描述（必填）
- **body**: 详细描述（可选）
- **footer**: 相关issue或breaking change（可选）

### ✅ 提交信息示例

#### 新功能
```bash
feat(user): 添加用户注册功能

- 支持邮箱注册
- 支持手机号注册
- 添加邮箱验证
- 添加手机验证码验证

Closes #123
```

#### 问题修复
```bash
fix(auth): 修复JWT token过期处理

修复token过期后自动刷新逻辑，避免重复请求

Fixes #456
```

#### 重构
```bash
refactor(service): 重构用户服务层

- 提取公共方法
- 优化异常处理
- 统一返回格式

BREAKING CHANGE: 用户服务接口返回值格式变更
```

## 🚀 分支命名规范

### 📝 命名规则

1. **使用小写字母和连字符**
2. **描述性命名，清晰表达意图**
3. **避免使用特殊字符**
4. **长度控制在50字符以内**

### 🎯 命名示例

#### 功能分支
```bash
# 新功能
feat/user-authentication
feat/payment-integration
feat/data-export

# 功能增强
feat/enhance-search-performance
feat/add-bulk-operations
```

#### 修复分支
```bash
# Bug修复
fix/login-validation-error
fix/memory-leak-issue
fix/api-timeout-problem

# 安全修复
fix/security-vulnerability
fix/xss-protection
```

#### 重构分支
```bash
# 代码重构
refactor/user-service-layer
refactor/database-connection
refactor/api-response-format

# 架构重构
refactor/microservice-architecture
refactor/cache-strategy
```

#### 性能优化
```bash
# 性能优化
perf/database-query-optimization
perf/frontend-rendering
perf/api-response-caching
```

## 🔧 发布流程规范

### 📦 版本发布流程

```bash
# 1. 确保开发分支是最新的
git checkout dev
git pull origin dev

# 2. 创建发布分支
git checkout -b release/2026.10.01
git push -u origin release/2026.10.01

# 3. 更新版本号
mvn versions:set -DnewVersion=2026.10.01-RELEASE -DgenerateBackupPoms=false

# 4. 提交版本变更
git add .
git commit -m "chore: 更新版本号为2026.10.01-RELEASE"
git push origin release/2026.10.01

# 5. 创建发布标签
git tag 2026.10.01
git push origin 2026.10.01

# 6. 合并到主分支
git checkout master
git merge release/2026.10.01
git push origin master

# 7. 更新开发分支版本号
git checkout dev
mvn versions:set -DnewVersion=2026.11.01-RELEASE -DgenerateBackupPoms=false
git add .
git commit -m "chore: 更新版本号为2026.11.01-RELEASE"
git push origin dev

# 8. 删除发布分支
git branch -d release/2026.10.01
git push origin --delete release/2026.10.01
```

### 🏷️ 版本号规范

发布版本采用日期驱动的版本号（CalVer），格式为：

```
{YYYY}.{MM}.{DD}-RELEASE
```

- **日期**：以发布计划日期命名，如 `2026.10.01`
- **后缀**：正式版本统一以 `-RELEASE` 结尾

**示例：**
- `2026.10.01-RELEASE` - 正式发布版本
- `2026.11.01-RELEASE` - 下一计划版本

## 📚 常用命令

### 🔧 基础命令
```bash
# 查看状态
git status

# 添加文件
git add .

# 提交变更
git commit -m "feat: 添加新功能"

# 推送分支
git push origin branch-name

# 拉取更新
git pull origin branch-name
```

### 🌿 分支操作
```bash
# 创建分支
git checkout -b feature/new-feature

# 切换分支
git checkout branch-name

# 删除分支
git branch -d branch-name

# 查看分支
git branch -a
```

### 🔄 合并操作
```bash
# 合并分支
git merge source-branch

# 变基操作
git rebase target-branch

# 解决冲突
git add .
git commit -m "resolve conflicts"
```

---

[返回项目首页](../../README.md) · [架构规范](ARCHITECTURE.md)