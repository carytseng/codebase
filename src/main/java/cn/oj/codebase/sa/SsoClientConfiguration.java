package cn.oj.codebase.sa;

import cn.dev33.satoken.sso.template.SaSsoClientUtil;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import java.net.URI;

@Configuration(proxyBeanMethods = false)
public class SsoClientConfiguration {

    @Bean
    InitializingBean ssoClientSetup(RestClient.Builder builder) {
        var client = builder.build();
        return () -> SaSsoClientUtil.getSsoTemplate().strategy.sendRequest =
                url -> client.get().uri(URI.create(url)).retrieve().body(String.class);
    }
}
