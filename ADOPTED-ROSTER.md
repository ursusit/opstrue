# 家族构件准入清单（opstrue-substrate 0.2.0）

红线：**公共包只放多个产品都需要、且成型后极少改动的代码。** 产品独有的 DTO/POJO、领域模型、
框架绑定件一律不入。本文件是 `scripts/gate.sh` 的比对基准——源文件与本清单不一致即门禁失败。

## 判据（全部可机检）

| # | 判据 | 检查方式 |
|---|---|---|
| 1 | 零反向依赖：不得引用任何产品包 | `grep -r 'io\.github\.logtrue' */src/main/java` 必须 0 命中 |
| 2 | 无产品语义命名（log/center/stream/syslog/grok/agent/kafka/redis/lt_） | 类名与包名扫描 |
| 3 | 产品侧被真实引用 ≥3 处，或由已入族类真实依赖（闭包内） | 全限定名取证，非 import 猜测 |
| 4 | 框架分层：JDK-only 入族；框架绑定件不入（改为产品侧适配） | 依赖扫描；servlet 必须 0 命中 |
| 5 | 产品契约件一律不入：响应信封、分页 DTO、序列化器、审计实现 | 见下方"明确不入" |

## 已入族（41 类，与 `roster.txt` 逐行一致，由 `scripts/gate.sh` 比对）

### true-core（36 类）

| 包 | 数量 | 类 |
|---|---:|---|
| `core.annotation` | 3 | NonNull, NotEmpty, Nullable |
| `core.concurrent` | 5 | BackoffPolicy, CommonThreadFactory, ExponentialBackoffPolicy, Platform, RetryConfig |
| `core.event` | 5 | DomainEvent, EventBus, EventListener, EventPublisher, EventPublisherAware |
| `core.function` | 1 | Tuple |
| `core.id` | 2 | IdGenerator, UuidGenerator |
| `core.lifecycle` | 3 | AbstractLifecycle, InitializationException, Lifecycle |
| `core.regexp` | 5 | JdkRegexp, JdkRegexpMatcher, Regexp, RegexpMatcher, Regexps |
| `core.registry` | 1 | Named |
| `core.struct` | 3 | Holder, MultiKeyMap, Pipeline |
| `core.timing` | 4 | Timeout, Timer, Trigger, TriggerContext |
| `core.util` | 3 | CustomPatternStringFormatter, StringTemplateFormatter, StringTemplates |
| `spring.support` | 1 | SpringContextHolder（spring-context 为 optional） |

### true-contract（5 类）

| 包 | 数量 | 类 |
|---|---:|---|
| `contract.enums` | 3 | CommonEnum, EnumDelegate, Enums |
| `contract.rest.support` | 2 | RestActionException, RestActionExceptions |

外部依赖面（实测）：`org.slf4j`（2 个类）+ `org.springframework`（仅 SpringContextHolder，optional）。
**无 guava、无 jackson、无 mybatis、无 servlet。**

## 明确不入（及原因）

| 件 | 原因 |
|---|---|
| `contract.rest.RestRespBody`（10 字段信封） | LogTrue 前端契约；AlarmTrue 已裁定走 RFC 7807 |
| `contract.paging.*`（PagingRequest / PagingResult / PaginationInterceptor / SqlPaginations / SqlProperties / LikeEscape / DynamicDataSource*） | 分页响应结构是产品 DTO，且绑 MyBatis 3.4 拦截器；生态层用 OpenAPI 约定分页参数语义，不共享类 |
| `contract.json.*`（Jsons 及节点类型） | 入口类 `Jsons` 绑 Jackson 2（`com.fasterxml`），Boot 4 代用 Jackson 3（`tools.jackson`） |
| `contract.enums.EnumSerializer/EnumDeserializer/CommonEnumTypeHandler` | 绑 Jackson 2 / MyBatis TypeHandler |
| `contract.web.security.*`、`contract.rest.support.*Servlet*`、`GlobalRestResponseFilter` | `javax.servlet` 绑定 |
| `true-audit` 整个构件 | 57 类中产品侧引用 ≥10 处的为 **0**，38 类只在构件内部互引；未经第二产品验证，留 LogTrue 名下待评审 |
| `commons.tools.utils.matchers.*`（11 个 matcher）、`LogMessages`、`MessageFieldMap`、`Tools` | 实现/引用 `io.github.logtrue.model.stream` 等产品类型，反向依赖 |
| `core.util.MessageDigests` | javadoc 绑定 LogTrue agent clientId 契约，且会把 commons-codec 带进家族依赖面 |
| `core.util.Collects.diff` + `core.util.CollectionDiffResult` | 契约测试当场抓出的形状问题：两个**完全相同**的集合，`hasDifference()` 仍返回 `true`——"两侧都存在"的元素被同时记进 `updates` 和 `equals` 两个桶（`CollectionDiffResult.java:52-53`）。这是产品侧同步逻辑遗留的语义，第二个消费者一定会读错。重新设计后再申请入族 |
| `core.util` 其余（Dates/Emptys/Nets/Primitives/Reflects/Accessor/…） | 产品侧引用 <3 处，且与 `logsrv-tools` 同类件重复；先留原地，出现第二消费者再按判据 3 升格 |

## 升格与变更纪律

1. 新增入族类必须先有**两个产品的真实引用**，或一个产品的真实引用 + 明确的中立语义（无产品词）。
2. 入族类的**公开签名只增不改**；要改语义即视为 0.x→1.0 级别的破坏性变更，走版本升级 + 变更日志。
3. 任何"为了某个产品方便"而往家族包加的东西，一律先落在该产品自己的模块里。
