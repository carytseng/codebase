package cn.oj.codebase.mq.kafka.config;

import cn.oj.codebase.mq.kafka.model.KafkaMessage;
import org.apache.kafka.common.header.internals.RecordHeaders;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;
import org.springframework.test.util.ReflectionTestUtils;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

class KafkaConfigTest {

    @Test
    void keepsEpochMillisAndReadsExistingTypeHeaders() {
        var config = new KafkaConfig();
        ReflectionTestUtils.setField(config, "bootstrapServers", "127.0.0.1:1");
        var producer = (DefaultKafkaProducerFactory<String, Object>) config.producerFactory();
        var headers = new RecordHeaders();
        var message = KafkaMessage.builder().id("sample").createTime(new Date(1_700_000_000_000L)).build();
        var topic = "test";

        try (var serializer = producer.getValueSerializerSupplier().get();
             var deserializer = new JacksonJsonDeserializer<>()) {
            var bytes = serializer.serialize(topic, headers, message);
            assertThat(JsonMapper.shared().readTree(bytes).path("createTime").asLong()).isEqualTo(1_700_000_000_000L);
            deserializer.configure(config.consumerFactory().getConfigurationProperties(), false);
            assertThat(deserializer.deserialize(topic, headers, bytes)).isEqualTo(message);

            var legacyHeaders = new RecordHeaders().add("__TypeId__", "message".getBytes(StandardCharsets.UTF_8));
            assertThat(deserializer.deserialize(topic, legacyHeaders, bytes)).isEqualTo(message);
        }
    }
}
