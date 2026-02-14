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

实战部署：

```nginx
server
{
    listen 80;
    listen 443 ssl;
    listen 443 quic;
    http2 on;
    server_name link.0ms.top;
    index index.html index.htm default.htm default.html;
    root /www/wwwroot/shortlink;
    include /www/server/panel/vhost/nginx/extension/shortlink/*.conf;
    #CERT-APPLY-CHECK--START
    # 用于SSL证书申请时的文件验证相关配置 -- 请勿删除
    include /www/server/panel/vhost/nginx/well-known/shortlink.conf;
    #CERT-APPLY-CHECK--END

    #SSL-START SSL相关配置，请勿删除或修改下一行带注释的404规则
    #error_page 404/404.html;
    #HTTP_TO_HTTPS_START
    set $isRedcert 1;
    if ($server_port != 443) {
        set $isRedcert 2;
    }
    if ( $uri ~ /\.well-known/ ) {
        set $isRedcert 1;
    }
    if ($isRedcert != 1) {
        rewrite ^(/.*)$ https://$host$1 permanent;
    }
    #HTTP_TO_HTTPS_END
    ssl_certificate    /www/server/panel/vhost/cert/shortlink/fullchain.pem;
    ssl_certificate_key    /www/server/panel/vhost/cert/shortlink/privkey.pem;
    ssl_protocols TLSv1.1 TLSv1.2 TLSv1.3;
    ssl_ciphers EECDH+CHACHA20:EECDH+CHACHA20-draft:EECDH+AES128:RSA+AES128:EECDH+AES256:RSA+AES256:EECDH+3DES:RSA+3DES:!MD5;
    ssl_prefer_server_ciphers on;
    ssl_session_tickets on;
    ssl_session_cache shared:SSL:10m;
    ssl_session_timeout 10m;
    add_header Strict-Transport-Security "max-age=31536000";
    add_header Alt-Svc 'quic=":443"; h3=":443"; h3-29=":443"; h3-27=":443";h3-25=":443"; h3-T050=":443"; h3-Q050=":443";h3-Q049=":443";h3-Q048=":443"; h3-Q046=":443"; h3-Q043=":443"';
    error_page 497  https://$host$request_uri;


    #SSL-END

    #REWRITE-START 伪静态相关配置
    include /www/server/panel/vhost/rewrite/java_shortlink.conf;
    #REWRITE-END

    #禁止访问的文件或目录
    location ~ ^/(\.user.ini|\.htaccess|\.git|\.svn|\.project|LICENSE|README.md|package.json|package-lock.json|\.env) {
        return 404;
    }

    #一键申请SSL证书验证目录相关设置
    location /.well-known/ {
        root /www/wwwroot/java_node_ssl;
    }

    #禁止在证书验证目录放入敏感文件
    if ( $uri ~ "^/\.well-known/.*\.(php|jsp|py|js|css|lua|ts|go|zip|tar\.gz|rar|7z|sql|bak)$" ) {
        return 403;
    }

    #STATIC-START 静态资源相关配置
    location / {
         root /www/wwwroot/shortlink/dist;
         index index.html;
         try_files $uri $uri/ /index.html;
    }
    #STATIC-END

    #PROXY-LOCAl-START 代理本地服务的相关配置
    #PROXY-START/api/shortlink/
    location /api/short-link/v1/ {
        proxy_pass http://127.0.0.1:8002;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header REMOTE-HOST $remote_addr;        proxy_set_header X-Host $host:$server_port;
        proxy_set_header X-Scheme $scheme;
        proxy_connect_timeout 30s;
        proxy_read_timeout 86400s;
        proxy_send_timeout 30s;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
    }
    #PROXY-END/api/shortlink/

    
    #PROXY-LOCAl-END

    access_log  /www/wwwlogs/shortlink.log;
    error_log  /www/wwwlogs/shortlink.error.log;
}
```

首页nginx配置：

```yaml
# 短链接规则 - 必须在静态资源规则前面.放在location的第一个避免被覆盖
    location ~ "^/[a-zA-Z0-9]{6}$" {
        proxy_pass http://127.0.0.1:8002;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_connect_timeout 3s;
        proxy_read_timeout 5s;
        proxy_send_timeout 5s;
    }
```

