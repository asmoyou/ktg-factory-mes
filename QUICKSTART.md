# 苦糖果 MES Quickstart（极简版）

本地联调最少步骤，详细配置请看对应 `application*.yml`。

## 1. 启动外部依赖（Docker）
```bash
# 在仓库根目录
mkdir -p mysql/data mysql/conf.d mysql/init redis/data minio/data
docker-compose up -d
```
> MySQL/Redis/MinIO 均由 `docker-compose.yaml` 提供，默认账户见文件。

## 2. 导入数据库
将 `mes-service/doc/实施文档` 下最新的 `ktgmes_*.sql.gz` 解压为 `.sql` 放到 `./mysql/init`，重启 MySQL 容器或手动导入到库 `j2eedb`。

## 3. 配置后端（如默认即可跳过）
- `mes-service/ktg-admin/src/main/resources/application-druid.yml`：改 MySQL url/账号/密码。  
- `mes-service/ktg-admin/src/main/resources/application.yml`：Redis 密码、`ktg-mes.profile` 上传目录（需预先创建，如 `D:/ktg/upload`），MinIO 地址（默认 `http://localhost:9000`）。

## 4. 启动后端
- **开发模式（推荐）**：直接进入 `ktg-admin` 目录执行
  ```bash
  cd mes-service/ktg-admin
  mvn spring-boot:run -DskipTests
  ```
  > 首次运行前需先安装依赖：在 `mes-service` 目录执行 `mvn install -DskipTests`  
  > 或 IDE 直接运行 `com.ktg.RuoYiApplication` 启动类（最简单）。
- **打包模式**：在 `mes-service` 目录下
  ```bash
  cd mes-service
  mvn clean package -DskipTests -pl ktg-admin -am
  java -jar ktg-admin/target/ktg-admin.jar   # 默认 8080
  ```

## 5. 配置并启动前端
在 `mes-web` 根目录新建 `.env.development`：
```
VUE_APP_BASE_API=/dev-api
VUE_APP_TITLE=苦糖果MES
```
然后：
```bash
cd mes-web
npm install --registry=https://registry.npmmirror.com
npm run dev   # 默认 80，可 --port 8081
```

## 6. 访问
- 前端：http://localhost:80  
- 后端接口代理：`/dev-api` → `http://localhost:8080`（已在 `vue.config.js` 配好）  
- Swagger（若启用）：http://localhost:8080/dev-api/swagger-ui/index.html  
- 账号示例：如沿用 RuoYi 默认，可尝试 `admin/admin123`（以导入库为准）。

## 7. 常见问题速查
- DB 连接失败：检查 `application-druid.yml` 与 MySQL 容器端口/密码。  
- Redis 报错：`spring.redis.password` 与容器保持一致（默认 `123456`）。  
- 上传失败：确认 `ktg-mes.profile` 目录存在且可写。  
- MinIO：控制台 http://localhost:9001，创建桶并与配置一致。

