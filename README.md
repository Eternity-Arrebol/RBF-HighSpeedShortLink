## RBF高性能短链接系统
# 🚀 RBF Short Link

一个基于 **Spring Boot + Redis + RocketMQ + MySQL** 构建的高性能短链接服务系统，支持高并发生成、访问统计、延迟过期处理及异步削峰。

------

## 📌 项目简介

本项目是一个面向高并发场景设计的短链接系统，具备：

- 高性能短链接生成
- 高并发跳转支持
- Redis缓存优化
- RocketMQ异步解耦
- 延迟失效处理
- 访问统计与数据分析
- 防刷与安全控制（sentinel实现）

------

## 🏗️ 技术架构

### 核心技术栈

| 技术           | 作用                       |
| -------------- | -------------------------- |
| Spring Boot    | 核心开发框架               |
| MyBatis-Plus   | ORM 持久层                 |
| MySQL          | 数据存储                   |
| Redis          | 缓存、布隆过滤器、分布式锁 |
| RocketMQ       | 异步削峰、统计解耦         |
| ShardingSphere | 分库分表                   |
| Nginx          | 反向代理与负载均衡         |

------

## 🧠 系统架构设计

```
用户请求
   ↓
Nginx 负载均衡
   ↓
Spring Boot 应用层
   ↓
---------------------------
|  1. Redis缓存查询      |
|  2. 布隆过滤器过滤     |
|  3. 分布式锁控制       |
---------------------------
   ↓
MySQL 持久化
   ↓
RocketMQ 异步统计处理
```

### 核心设计思想

- **缓存优先**：访问短链优先查 Redis
- **布隆过滤器**：防止缓存穿透
- **异步削峰**：访问统计通过 RocketMQ 异步处理
- **延迟任务**：定时扫描即将过期短链
- **幂等控制**：利用唯一索引 + 版本号机制

------

## 🔥 核心功能模块

### 1️⃣ 短链接生成

- 支持自定义过期时间
- 支持分布式唯一ID生成
- 支持防重复生成
- Redis 预热缓存

------

### 2️⃣ 短链接跳转

- O(1) 查询性能
- 本地缓存 + Redis 双级缓存
- 布隆过滤器防穿透
- 访问次数统计

------

### 3️⃣ 访问统计

- PV / UV 统计
- 地区/IP 记录
- 异步写入数据库
- RocketMQ 削峰处理

------

### 4️⃣ 过期处理机制

- Redis TTL 自动失效
- 定时任务扫描数据库
- RocketMQ 延迟消息处理

性能:能够承担2k 的qps；
## Nginx 生产部署（SPA + 反向代理）
```nginx
server {
    listen 80;
    server_name 192.168.30.4;
    index index.html;
    access_log /www/sites/192.168.30.4/log/access.log main;
    error_log /www/sites/192.168.30.4/log/error.log;

    location ~ ^/(\.user.ini|\.htaccess|\.git|\.env|\.svn|\.project|LICENSE|README.md) {
        return 404;
    }
    location ^~ /.well-known/acme-challenge {
        allow all;
        root /usr/share/nginx/html;
    }
    if ( $uri ~ "^/\.well-known/.*\.(php|jsp|py|js|css|lua|ts|go|zip|tar\.gz|rar|7z|sql|bak)$" ) {
        return 403;
    }

    root /www/sites/192.168.30.4/index;

    location /api/ {
        proxy_pass http://127.0.0.1:8002;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    location /v1/ {
        proxy_pass http://127.0.0.1:8002;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    location ~* \.(?:js|css|png|jpg|jpeg|gif|svg|ico|webp|avif|woff2?)$ {
        expires 30d;
        add_header Cache-Control "public, max-age=2592000, immutable";
        try_files $uri =404;
    }

    location / {
        try_files $uri $uri/ /index.html;
    }
}
```
