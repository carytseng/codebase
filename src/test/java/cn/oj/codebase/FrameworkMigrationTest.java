package cn.oj.codebase;

import cn.oj.codebase.join.mapper.RsRoleMapper;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "server.address=127.0.0.1",
        "spring.kafka.enabled=false",
        "spring.sql.init.mode=never",
        "spring.datasource.url=jdbc:mysql://127.0.0.1:1/codebase",
        "spring.datasource.username=test",
        "spring.datasource.password=",
        "elasticsearch.hostlist=127.0.0.1:1",
        "logging.config=classpath:logback-smoke-test.xml"
})
class FrameworkMigrationTest {

    @LocalServerPort
    int port;

    @Autowired
    SqlSessionFactory sqlSessionFactory;

    @Autowired
    JsonMapper jsonMapper;

    @Test
    void loadsJoinMapperXml() {
        assertThat(sqlSessionFactory.getConfiguration().hasStatement(RsRoleMapper.class.getName() + ".getRoleMenu"))
                .isTrue();
    }

    @Test
    void servesOpenApiAndProvidesSaTokenRequestContext() throws Exception {
        try (var client = HttpClient.newHttpClient()) {
            var openApi = get(client, "/v3/api-docs");
            assertThat(openApi.statusCode()).isEqualTo(200);
            assertThat(jsonMapper.readTree(openApi.body()).path("paths").has("/es/search")).isTrue();

            var home = get(client, "/");
            assertThat(home.statusCode()).isEqualTo(200);
            assertThat(home.body()).contains("当前会话是否登录：false");
        }
    }

    private HttpResponse<String> get(HttpClient client, String path) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
                .timeout(Duration.ofSeconds(10))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
