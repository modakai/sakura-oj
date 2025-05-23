# Sakura OJ - 在线编程评测系统

<div align="center">
  <img src="./logo.png" alt="Sakura OJ Logo" width="200"/>
</div>

## 项目介绍

Sakura OJ 是一款功能完善的在线编程评测系统，致力于为编程爱好者、学生和教育机构提供一个高效、安全的代码评测平台。本系统支持多种编程语言，提供实时评测、题目管理、用户管理、竞赛组织等多种功能。

## 系统架构

Sakura OJ 采用前后端分离的微服务架构，包含以下主要组件：

### 1. 后端 API 服务 (sakura-oj-api)

基于 Spring Boot 开发的后端服务，提供 RESTful API 接口，负责业务逻辑处理、数据管理和安全认证。

### 2. 前端 Web 应用 (sakura-oj-web)

使用 Vue3 + TypeScript + Vite 构建的现代化前端应用，提供友好的用户界面和交互体验。

### 3. 代码执行沙箱 (sakura-oj-sandbox)

独立的代码执行环境，负责安全地运行和评测用户提交的代码，防止恶意代码对系统造成危害。

## 核心功能

- **用户管理**：注册、登录、个人资料管理
- **题目管理**：创建、编辑、分类管理编程题目
- **代码提交与评测**：支持多种编程语言的代码提交和自动评测
- **竞赛组织**：创建和管理编程竞赛，实时排行榜
- **数据分析**：提供用户提交记录、评测结果统计和分析

## 技术栈

- **后端**：Spring Boot, MyBatis, MySQL, Redis
- **前端**：Vue3, TypeScript, Vite, Arco Design
- **沙箱**：Java, Docker
- **其他**：Maven, Docker, Docker-Compose

## 安装指南

### 前提条件

- JDK 17+
- Node.js 18+
- MySQL 8.0+
- Docker & Docker-Compose
- Maven 3.8+

### 后端服务安装

```bash
# 克隆仓库
git clone https://github.com/your-username/sakura-oj.git
cd sakura-oj

# 编译后端服务
cd sakura-oj-api
mvn clean package

# 启动后端必备服务
docker-compose up -d
```
```bash
# 编译oj-api服务
cd ../sakura-oj-api
mvn clean package

# 启动沙箱服务
java -jar target/sakura-oj-api.jar
```

### 前端应用安装

```bash
# 安装依赖
cd ../sakura-oj-web
npm install

# 开发模式启动
npm run dev

# 或构建生产版本
npm run build
```

### 沙箱环境安装

```bash
# 编译沙箱服务
cd ../sakura-oj-sandbox
mvn clean package

# 启动沙箱服务
java -jar target/sakura-oj-sandbox.jar
```

## 开发指南

详细的开发文档和API参考请查看 [doc](./doc/) 目录。

## 许可证

本项目采用 [Apache License 2.0](LICENSE) 开源许可证。

## 贡献指南

欢迎提交问题报告和贡献代码。在提交 Pull Request 前，请确保您的代码符合项目的编码规范和测试要求。

## 联系我们

如有问题或建议，请提交 GitHub Issue 或联系项目维护者。 