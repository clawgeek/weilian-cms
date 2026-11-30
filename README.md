<div align="center">

<img src="docs/images/banner.jpg" alt="微联CMS 横幅" width="100%" />

# 微联CMS · 微信营销助手

**第三方微信营销管理平台**：服务号接入 · 抢红包 · 大转盘抽奖 · 开盲盒 · 互动大屏
Spring 微服务 · 消息队列 · 高可用 / 分布式架构设计

[![Java](https://img.shields.io/badge/Java-17-blue)]()
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-green)]()
[![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2023.0-orange)]()
[![License](https://img.shields.io/badge/License-MIT-yellow)]()

</div>

---

## 一、项目简介

微联CMS 是一套面向微信生态的第三方营销活动管理平台。后台基于 Java + Spring 微服务体系，
通过 API 网关统一入口，活动、用户、微信接入、互动大屏各自独立部署；活动参与与中奖事件
经消息队列异步解耦，支撑多用户同时在线参与互动。前端包含后台管理控制台与 H5 活动页。

> 本仓库为可二次开发的工程骨架与参考实现：抽奖概率、库存扣减、幂等限次、事件广播等核心链路
> 已在服务端落地；微信现金红包的真实资金划拨需接入微信支付商户号与商户证书后补全。

## 二、功能特性

| 模块 | 能力 |
| --- | --- |
| 服务号接入 | 网页授权 OAuth2.0（code 换 openid / 用户信息）、服务器配置回调验签（SHA1）、消息与事件接收、JS-SDK 签名 |
| 抢红包 | 红包活动配置、按权重中奖、库存原子扣减、中奖记录；红包报文按微信支付 V2 规范组装 |
| 大转盘抽奖 | 奖品池权重概率、转盘扇区序号、每日限次、中奖结果回传前端动画 |
| 开盲盒 | 盲盒活动参与、奖品随机开出、库存与幂等控制 |
| 互动大屏 | WebSocket 实时推送在线人数、中奖播报、弹幕广播；MQ 事件订阅多实例同步 |
| 后台管理 | 活动 / 奖品 / 中奖记录配置与查询、大屏状态与弹幕测试、服务号接入信息 |
| 会员体系 | openid 档案绑定、积分累计 |

## 三、技术栈

- **后端**：Java 17、Spring Boot 3.2、Spring Cloud Gateway、Spring Data JPA、Spring WebSocket、Spring AMQP
- **中间件**：MySQL 8、Redis 7、RabbitMQ 3（本地演示可降级为内存实现 + H2）
- **前端**：原生 HTML / CSS / JavaScript，Ant Design 浅色设计风格
- **构建**：Maven 多模块工程

## 四、模块结构

| 模块 | 端口 | 职责 |
| --- | --- | --- |
| `weilian-gateway` | 8080 | 统一网关：路由转发、全局跨域、鉴权透传 |
| `weilian-wechat-service` | 8081 | 服务号 OAuth、回调验签、JS-SDK 签名、红包报文组装 |
| `weilian-user-service` | 8082 | 会员档案、积分 |
| `weilian-activity-service` | 8083 | 活动 / 奖品 / 抽奖引擎、幂等限次、事件发布 |
| `weilian-screen-service` | 8084 | 互动大屏 WebSocket、中奖与弹幕广播、MQ 订阅 |
| `weilian-common` | — | 统一返回结构、枚举、MQ Topic 与事件模型 |
| `admin-web/` | — | 后台管理控制台静态页 |
| `h5/` | — | H5 活动页（红包 / 转盘 / 盲盒） |

## 五、快速开始

### 5.1 环境要求

- JDK 17+、Maven 3.9+
- （可选）Docker / Docker Compose 启动中间件

### 5.2 启动中间件（可选）

```bash
docker compose up -d mysql redis rabbitmq
```

### 5.3 编译打包

```bash
mvn -DskipTests package
```

### 5.4 启动服务（按顺序）

```bash
java -jar modules/weilian-gateway/target/weilian-gateway-1.0.0.jar
java -jar modules/weilian-wechat-service/target/weilian-wechat-service-1.0.0.jar
java -jar modules/weilian-user-service/target/weilian-user-service-1.0.0.jar
java -jar modules/weilian-activity-service/target/weilian-activity-service-1.0.0.jar
java -jar modules/weilian-screen-service/target/weilian-screen-service-1.0.0.jar
```

- 后台控制台：`admin-web/index.html`
- H5 活动页：`h5/index.html`
- 网关入口：`http://localhost:8080`

> 不启动中间件时，活动事件默认走内存实现，数据库默认使用 H2 内存库，便于本地演示。

### 5.5 环境变量

| 变量 | 说明 | 默认 |
| --- | --- | --- |
| `WX_APPID` / `WX_SECRET` | 服务号 AppID / AppSecret（仅服务端保存） | 演示占位 |
| `WX_TOKEN` | 服务器配置 Token | `weilian-token` |
| `WX_AES_KEY` | 安全模式 EncodingAESKey | 空 |
| `MQ_TYPE` | `rabbit` 启用 RabbitMQ，`memory` 内存降级 | `memory` |
| `MQ_HOST` / `MQ_PORT` / `MQ_USER` / `MQ_PASSWORD` | RabbitMQ 连接 | localhost / 5672 / guest |

## 六、接口一览

### 微信接入（wechat-service）

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/wechat/oauth/url?redirectUri=&state=&scope=` | 生成网页授权跳转地址 |
| GET | `/wechat/oauth/callback?code=&state=` | code 换 openid 与用户信息 |
| GET | `/wechat/jsconfig?url=` | 获取 JS-SDK `wx.config` 签名参数 |
| GET/POST | `/wechat/callback` | 服务器配置 URL 校验 / 消息事件接收 |

### 会员（user-service）

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/user/member/bind` | 绑定 / 更新会员档案 |
| GET | `/user/member/{openid}` | 查询会员 |
| POST | `/user/member/{openid}/points?delta=` | 积分增减 |

### 活动（activity-service）

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/activity/campaign` | 创建活动 |
| GET | `/activity/campaign/list` | 活动列表 |
| GET | `/activity/campaign/{id}/prizes` | 活动奖品池 |
| POST | `/activity/campaign/{id}/prize` | 添加奖品 |
| POST | `/activity/draw` | 参与抽奖（红包 / 转盘 / 盲盒） |
| POST | `/activity/record/{id}/settle` | 奖品发放确认 |
| GET | `/activity/records/my?openid=` | 我的参与记录 |
| GET | `/activity/winners/latest?limit=` | 最新中奖 |

### 大屏（screen-service）

| 方法 / 协议 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/screen/state` | 在线人数 + 最近中奖 |
| POST | `/screen/barrage` | 广播弹幕 |
| WS | `/screen/ws` | 大屏实时推送通道 |

## 七、高可用与分布式设计

- **无状态服务**：各微服务不保存会话，可水平扩容，网关前置 Nginx / LB 负载均衡。
- **消息队列削峰**：抽奖中奖、奖品发放等事件经 RabbitMQ topic 交换机投递，大屏、积分、领奖等下游独立订阅，服务间解耦；MQ 不可用时降级为内存日志，不阻断主链路。
- **库存防超发**：奖品库存使用条件更新（`remainStock > 0` 才扣减），数据库原子操作兜底。
- **接口幂等**：参与记录以 `活动ID:openid:requestId` 作为幂等键，重复提交返回同一结果。
- **限流与风控**：支持每人每日参与次数上限；生产可在网关层接入令牌桶限流与黑名单校验。
- **缓存**：access_token / jsapi_ticket 集中缓存；生产环境接入 Redis 集群，多实例通过分布式锁串行刷新凭证。
- **数据层**：MySQL 主从 + 读写分离；热点库存与在线计数可落到 Redis。

详见 [`docs/architecture.md`](docs/architecture.md)。

## 八、微信接入要点（依据官方文档）

- **网页授权**：引导跳转 `https://open.weixin.qq.com/connect/oauth2/authorize` 拿到 `code`，后端用 code 调用
  `https://api.weixin.qq.com/sns/oauth2/access_token` 换网页授权 `access_token` 与 `openid`，
  `snsapi_userinfo` 作用域下再调用 `sns/userinfo` 拉取昵称头像；`secret` 与 `access_token` 只在服务端使用。
- **消息回调校验**：将 `token、timestamp、nonce`（安全模式再加 `encrypt`）字典序排序拼接后 SHA1，
  与微信传来的 `signature` 比对；校验通过后原样返回 `echostr` 完成服务器配置。
- **JS-SDK**：服务端缓存 `jsapi_ticket`，按 `jsapi_ticket / noncestr / timestamp / url` 拼接串 SHA1 生成签名。
- **现金红包**：金额单位为分，默认 1–200 元；发送频率默认 30 笔/秒；`SYSTEMERROR` 不得更换商户订单号重试，避免重复发放。

## 九、参考实现与文档

- 官方文档：[微信网页授权](https://developers.weixin.qq.com/doc/service/guide/h5/auth)、[消息与事件推送](https://developers.weixin.qq.com/doc/service/guide/dev/push/)、[发放红包接口](https://pay.weixin.qq.com/doc/v2/merchant/4011974053)
- 开源参考：[jeecgboot/jeewx-boot](https://github.com/jeecgboot/jeewx-boot)（Java 微信管家 + 大转盘等活动插件）、SpringBoot + Redis 转盘抽奖实践、RabbitMQ 异步发奖模式

## 十、目录结构

```
weilian-cms/
├── admin-web/            # 后台管理控制台
├── h5/                   # H5 活动页
├── docs/                 # 架构文档与图片素材
├── docker-compose.yml    # MySQL / Redis / RabbitMQ 基础设施
├── pom.xml               # 父 POM（依赖版本统一管理）
└── modules/
    ├── weilian-common/
    ├── weilian-gateway/
    ├── weilian-wechat-service/
    ├── weilian-user-service/
    ├── weilian-activity-service/
    └── weilian-screen-service/
```

## License

[MIT](LICENSE)
