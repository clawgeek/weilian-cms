# 架构设计说明

## 1. 总体架构

```
                        ┌──────────────────────────────┐
                        │  微信客户端（服务号 H5 / 大屏） │
                        └──────────────┬───────────────┘
                                       │ HTTPS / WSS
                        ┌──────────────▼───────────────┐
                        │       weilian-gateway :8080   │
                        │  路由转发 · 跨域 · 鉴权透传     │
                        └───┬─────────┬─────────┬──────┘
            ┌───────────────┘         │         └───────────────┐
            ▼                         ▼                         ▼
 ┌────────────────────┐   ┌────────────────────┐   ┌────────────────────┐
 │ wechat-service:8081│   │  user-service:8082 │   │ activity-service:8083│
 │ OAuth / 回调验签    │   │  会员档案 · 积分    │   │  活动 / 奖品 / 抽奖引擎│
 │ JS-SDK / 红包报文   │   └────────────────────┘   └──────────────┬─────────┘
 └────────────────────┘                                          │ 中奖/发奖事件
                                                                 ▼
                                                    ┌──────────────────────────┐
                                                    │  RabbitMQ topic exchange │
                                                    │  activity.draw / granted│
                                                    └──────────────┬───────────┘
                                                                  │ 订阅
                                                    ┌──────────────▼───────────┐
                                                    │ screen-service:8084      │
                                                    │ WebSocket 大屏广播        │
                                                    └──────────────────────────┘
```

## 2. 核心链路

### 2.1 用户参与活动

1. H5 页面先经微信网页授权拿到 openid（`wechat-service` 完成 code 换 token / 用户信息）。
2. 前端调用 `POST /activity/draw`，携带活动 ID、openid、昵称、幂等号。
3. `activity-service` 依次完成：活动窗口校验 → 幂等判重 → 每日限次 → 权重随机 → 原子扣库存 → 落库记录。
4. 中奖事件发布到 MQ；大屏服务订阅后通过 WebSocket 广播中奖播报与弹幕。
5. 现金类奖品在生产环境由领奖链路调用微信支付红包接口发放，回写记录状态。

### 2.2 抽奖概率与库存

- 奖品池按 `weight` 做加权随机；总权重为分母，命中区间决定奖品。
- 库存扣减使用条件更新：`UPDATE prize SET remain_stock = remain_stock - 1 WHERE id = ? AND remain_stock > 0`，
  返回影响行数为 0 表示被并发抢占，重新从剩余奖品池选取；全部耗尽则落「谢谢参与」。

### 2.3 幂等与限次

- 幂等键：`campaignId:openid:requestId`，重复提交直接返回首条记录。
- 限次：按 `campaignId + openid + 当日零点` 统计参与次数，超过 `dailyLimit` 拒绝。

## 3. 消息队列拓扑

| 交换机 | 类型 | 路由键 | 发布方 | 订阅方 |
| --- | --- | --- | --- | --- |
| `weilian.activity.exchange` | topic | `activity.draw` | activity-service | screen-service、积分/领奖服务（预留） |
| `weilian.activity.exchange` | topic | `activity.prize.granted` | activity-service | screen-service、账务服务（预留） |
| `weilian.screen.exchange` | topic | `screen.broadcast` | screen-service | 多实例大屏同步（预留 Redis Pub/Sub） |

未配置 RabbitMQ 时，`ActivityEventPublisher` 自动降级为内存实现并打印事件，保证本地演示可独立运行。

## 4. 高可用 / 分布式思路

| 维度 | 设计 | 落地位置 |
| --- | --- | --- |
| 服务扩容 | 业务服务无状态，多实例部署，网关 / Nginx 负载均衡 | gateway 路由、各服务独立进程 |
| 流量削峰 | 抽奖结果与发奖动作异步化，MQ 缓冲瞬时并发 | activity → MQ → screen/领奖 |
| 缓存高可用 | access_token、jsapi_ticket 集中缓存；生产用 Redis 集群 + 分布式锁串行刷新 | AccessTokenService / JsSdkService |
| 数据可靠 | MySQL 主从读写分离；热点计数与库存可走 Redis | 生产部署补充 |
| 降级容错 | MQ 发布失败仅记录日志，不阻断抽奖主流程 | RabbitMqEventPublisher try/catch |
| 配置隔离 | AppSecret、Token 等通过环境变量 / 配置中心注入，不入仓库 | application.yml 占位 + 环境变量 |

## 5. 生产化待补全项

- 注册中心 / 配置中心：Nacos（服务发现与动态配置），网关路由从静态直连改为服务发现 + LB。
- 数据库：MySQL 主从、连接池 Druid/HikariCP 调优、Flyway 版本化 SQL。
- 缓存：Redis 集群承接库存预扣、在线人数、防刷计数。
- 安全：网关统一鉴权（JWT / 微信身份态）、接口限流（令牌桶 / Sentinel）、敏感操作审计。
- 红包资金：接入微信支付商户证书与 V2/V3 红包接口，金额与流水对账。
- 可观测：Prometheus + Grafana 指标、链路追踪、日志聚合。
