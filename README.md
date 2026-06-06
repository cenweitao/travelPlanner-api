# TravelPlanner API

这是给当前 iOS App 使用的 Java 后端服务（Spring Boot）。

## 功能

- 提供和现有 App 数据结构对应的 JSON 接口
- 默认使用 MySQL，启动后自动建表和初始化数据
- 提供 MySQL 导入脚本，便于手工初始化数据库

## 运行

要求：JDK 21+

先准备 MySQL（默认连接 `127.0.0.1:3306/travel`，用户名 `root`，密码 `123456`）。

如果本机没有 MySQL，可用 Docker 快速启动：

```bash
docker run --name travel-mysql \
	-e MYSQL_ROOT_PASSWORD=123456 \
	-e MYSQL_DATABASE=travel \
	-p 3306:3306 \
	-d mysql:8
```

```bash
cd travelplanner-api
./mvnw spring-boot:run
```

如果你本机没有 Maven Wrapper，也可以用系统 Maven：

```bash
cd travelplanner-api
mvn spring-boot:run
```

服务默认地址：

- API 根路径：http://localhost:8080/api/v1

数据库连接可通过环境变量覆盖：

- `DB_URL`
- `DB_USER`
- `DB_PASSWORD`

## 主要接口

- GET /api/v1/bootstrap
- GET /api/v1/places
- GET /api/v1/places/{placeId}
- GET /api/v1/theme-routes
- GET /api/v1/theme-routes/{routeId}
- GET /api/v1/trips/current
- GET /api/v1/packing-items
- PATCH /api/v1/packing-items/{itemId}
- GET /api/v1/journal-entries
- POST /api/v1/journal-entries
- GET /api/v1/tickets
- GET /api/v1/favorites
- POST /api/v1/favorites/{placeId}
- DELETE /api/v1/favorites/{placeId}

## MySQL 导入 SQL

目录：

- sql/mysql/schema.sql
- sql/mysql/data.sql

导入示例：

```bash
mysql -h127.0.0.1 -uroot -p123456 travel < sql/mysql/schema.sql
mysql -h127.0.0.1 -uroot -p123456 travel < sql/mysql/data.sql
```

## 给 iOS 的接口建议

你可以把 TravelStore 中 SampleData 的初始化替换为：

1. App 启动时调用 GET /api/v1/bootstrap
2. 将 places、trip、packingItems、journalEntries、transportTickets、themeRoutes、favoritePlaceIds 一次性反序列化
3. 列表筛选继续在前端做，写操作调用对应 PATCH/POST/DELETE 接口
# travelPlanner-api
# travelPlanner-api
