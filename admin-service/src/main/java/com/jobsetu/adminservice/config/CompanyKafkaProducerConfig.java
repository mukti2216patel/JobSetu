package com.jobsetu.adminservice.config;

import com.jobsetu.events.CompanyVerificationEvent;
import io.confluent.kafka.serializers.AbstractKafkaSchemaSerDeConfig;
import io.confluent.kafka.serializers.KafkaAvroSerializer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class CompanyKafkaProducerConfig {

    private final String bootstrapServers = "localhost:9092";
    private final String schemaRegistryUrl = "http://localhost:8081";

    /**
     * ProducerFactory for CompanyVerificationEvent
     */
    @Bean
    public ProducerFactory<String, CompanyVerificationEvent> companyVerificationProducerFactory() {
        Map<String, Object> configProps = new HashMap<>();
        configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, KafkaAvroSerializer.class);
        configProps.put(AbstractKafkaSchemaSerDeConfig.SCHEMA_REGISTRY_URL_CONFIG, schemaRegistryUrl);
        return new DefaultKafkaProducerFactory<>(configProps);
    }

    @Bean
    @Qualifier("companyVerificationKafkaTemplate")
    public KafkaTemplate<String, CompanyVerificationEvent> companyVerificationKafkaTemplate() {
        return new KafkaTemplate<>(companyVerificationProducerFactory());
    }
}
