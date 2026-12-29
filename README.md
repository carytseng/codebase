# codebase
自用代码快速开发库

> 用于日常工作快速cv，留存代码最佳实践

## 构建与运行

需要 JDK 25 LTS。设置 `JAVA_HOME` 后，使用项目自带的 Maven Wrapper：

```sh
./mvnw -version
./mvnw clean package
java -jar target/codebase-0.0.1-SNAPSHOT.jar
```

`./mvnw test` 包含 Spring Boot 启动、OpenAPI、MyBatis 映射和 Kafka 消息格式测试，无需启动外部服务。

项目使用 Spring Boot 4.1 / Spring Framework 7、MyBatis-Plus 3.5、Spring Kafka 4.1 和 Sa-Token 1.46。Web 和 Kafka 使用 Jackson 3；Elasticsearch 客户端保留 8.x 及其 Jackson 2 映射器，不要求把 Elasticsearch 服务端升级到 9.x。Docker 基础镜像使用 Java 25。

部署前请核对 `application.yml` 中的 MySQL、Elasticsearch 和可选 Kafka 配置。Sa-Token 客户端配置前缀改为 `sa-token.sso-client`；如需调用 `/sso/myinfo`，应另外配置认证中心的 `get-data-url`（默认 `/sso/getData`）、`client` 和 `secret-key`。
