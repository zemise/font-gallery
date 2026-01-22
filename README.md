# Font Gallery / 字体展示

## English
### Overview
Font Gallery includes a Spring Boot backend and a Vite + Vue frontend. The backend
scans local font files and serves APIs; the frontend provides browsing, preview,
and download UI.

### Project Structure
- `backend/backend/` Spring Boot service (Java 17).
- `frontend/` Vite + Vue UI.
- `font/` local font assets used by the backend scanner.

### Quick Start
Backend:
```bash
cd backend/backend
./mvnw spring-boot:run
```
Backend URL: `http://localhost:18080`.

Frontend:
```bash
cd frontend
npm run dev
```
Frontend URL: `http://localhost:18081` (proxies `/api` and `/fonts`).

### Backend Configuration
`backend/backend/src/main/resources/application.yml`:
```yaml
app:
  fonts:
    dir: /absolute/path/to/font
    scanOnStartup: true
    rescanIntervalMinutes: 0
```
Leave `dir` empty to auto-detect the repo `font/` folder.

### API Endpoints
- `GET /api/fonts?page=0&size=60&q=arial` list fonts with pagination and search.
- `GET /fonts/{id}` download a font by ID.
- `GET /api/admin/status` index status and counts.
- `POST /api/admin/rescan` rebuild the index.

### Frontend Notes
- Layout toggle supports grid and row views.
- Preview input applies to row layout; clicking “预览” switches to row view.
- Download buttons link directly to `/fonts/{id}`.

### Common Commands
Backend build:
```bash
cd backend/backend
./mvnw clean package
```

Backend tests:
```bash
cd backend/backend
./mvnw test
```

Frontend build:
```bash
cd frontend
npm run build
```

### Docker
Build and run a single container (frontend on `18081`, backend on `18080`):
```bash
docker build -t font-gallery .
docker run --rm -p 18081:18081 -p 18080:18080 font-gallery
```

Mount a custom font directory (replaces `/app/font` in the container):
```bash
docker run --rm \
  -p 18081:18081 -p 18080:18080 \
  -v /absolute/path/to/font:/app/font \
  font-gallery
```

---

## 中文
### 介绍
Font Gallery 包含 Spring Boot 后端与 Vite + Vue 前端。后端扫描本地字体文件并
提供接口，前端用于浏览、预览与下载字体。

### 项目结构
- `backend/backend/` Spring Boot 服务（Java 17）。
- `frontend/` Vite + Vue 前端。
- `font/` 后端扫描使用的字体资源目录。

### 快速开始
启动后端：
```bash
cd backend/backend
./mvnw spring-boot:run
```
后端地址：`http://localhost:18080`。

启动前端：
```bash
cd frontend
npm run dev
```
前端地址：`http://localhost:18081`（自动代理 `/api` 与 `/fonts`）。

### 后端配置
`backend/backend/src/main/resources/application.yml`：
```yaml
app:
  fonts:
    dir: /absolute/path/to/font
    scanOnStartup: true
    rescanIntervalMinutes: 0
```
`dir` 为空时会自动使用仓库根目录下的 `font/`。

### 接口示例
- `GET /api/fonts?page=0&size=60&q=arial` 分页搜索字体。
- `GET /fonts/{id}` 按 ID 下载字体。
- `GET /api/admin/status` 查看索引状态。
- `POST /api/admin/rescan` 手动重建索引。

### 前端说明
- 支持 grid / row 两种布局切换。
- 预览输入框作用于 row 布局，点击“预览”会切换到 row。
- 下载按钮直接访问 `/fonts/{id}`。

### 常用命令
后端构建：
```bash
cd backend/backend
./mvnw clean package
```

后端测试：
```bash
cd backend/backend
./mvnw test
```

前端构建：
```bash
cd frontend
npm run build
```

### Docker
构建并运行单容器（前端 `18081`，后端 `18080`）：
```bash
docker build -t font-gallery .
docker run --rm -p 18081:18081 -p 18080:18080 font-gallery
```

挂载自定义字体目录（替换容器内 `/app/font`）：
```bash
docker run --rm \
  -p 18081:18081 -p 18080:18080 \
  -v /absolute/path/to/font:/app/font \
  font-gallery
```
