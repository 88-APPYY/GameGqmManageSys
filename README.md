# 游戏特殊代码管理系统

一个用于管理各类游戏秘籍/特殊代码的 Web 应用，支持按游戏分类管理代码、记录代码效果与状态。

## 技术栈

- 前端：Vue 3 + Vite + Axios
- 后端：Spring Boot 3 + Spring Data JPA
- 数据库：H2（内嵌，开箱即用）

## 项目结构

```
├── frontend/        # Vue 3 前端
│   ├── src/
│   │   ├── api/     # Axios 接口封装
│   │   └── App.vue  # 主页面
│   └── index.html
└── backend/         # Spring Boot 后端
    └── src/main/java/com/gamecodes/
```

## 快速启动

**后端**

```bash
cd backend
./mvnw spring-boot:run
```

服务默认运行在 `http://localhost:8080`

**前端**

```bash
cd frontend
npm install
npm run dev
```

前端默认运行在 `http://localhost:5173`

## API 接口

### 游戏管理

| 方法   | 路径            | 说明         |
|--------|-----------------|--------------|
| GET    | /api/games      | 获取所有游戏 |
| POST   | /api/games      | 新增游戏     |
| PUT    | /api/games/{id} | 更新游戏     |
| DELETE | /api/games/{id} | 删除游戏     |

### 代码管理

| 方法   | 路径                        | 说明                     |
|--------|-----------------------------|--------------------------|
| GET    | /api/codes?gameId={id}      | 获取代码（可按游戏筛选） |
| POST   | /api/codes                  | 新增代码                 |
| PUT    | /api/codes/{id}             | 更新代码                 |
| DELETE | /api/codes/{id}             | 删除代码                 |

## 数据模型

**GameCode 字段**

- `code` - 代码内容
- `description` - 代码描述
- `effect` - 代码效果
- `status` - 状态（有效/无效/未验证等）
- `game` - 所属游戏
