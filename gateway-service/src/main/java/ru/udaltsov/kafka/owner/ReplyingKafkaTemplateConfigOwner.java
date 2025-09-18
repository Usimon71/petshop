package ru.udaltsov.kafka.owner;

import com.fasterxml.jackson.core.type.TypeReference;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.*;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.KafkaMessageListenerContainer;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import ru.udaltsov.dtos.*;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class ReplyingKafkaTemplateConfigOwner {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${spring.kafka.topics.owner.reply}")
    private String ownerReplyTopic;

    @Value("${spring.kafka.topics.owner.page.reply}")
    private String ownerPageReplyTopic;

    @Bean
    public KafkaMessageListenerContainer<String, KafkaResponse<OwnerDto>> kafkaMessageListenerContainerOwner(
            ConsumerFactory<String, KafkaResponse<OwnerDto>> consumerFactory
    ) {
        ContainerProperties containerProperties = new ContainerProperties(ownerReplyTopic);
        return new KafkaMessageListenerContainer<>(consumerFactory, containerProperties);
    }

    @Bean
    public ConsumerFactory<String, KafkaResponse<OwnerDto>> kafkaOwnerDtoConsumerFactory() {
        JsonDeserializer<KafkaResponse<OwnerDto>> deserializer =
                new JsonDeserializer<>(new TypeReference<>() {});
        deserializer.addTrustedPackages("*");
        deserializer.setUseTypeHeaders(false);

        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "owner-consumer-group");

        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), deserializer);
    }

    @Bean
    public ReplyingKafkaTemplate<String, KafkaRequest<Long>, KafkaResponse<OwnerDto>> replyingKafkaTemplateOwner(
            ProducerFactory<String, KafkaRequest<Long>> producerFactory,
            KafkaMessageListenerContainer<String, KafkaResponse<OwnerDto>> kafkaMessageListenerContainer
    ) {
        Duration replyTimeout = Duration.ofSeconds(5);
        var replyingKafkaTemplate = new ReplyingKafkaTemplate<>(producerFactory, kafkaMessageListenerContainer);
        replyingKafkaTemplate.setDefaultReplyTimeout(replyTimeout);
        return replyingKafkaTemplate;
    }

    @Bean
    public KafkaMessageListenerContainer<String, KafkaResponse<PagedResponse<OwnerDto>>> kafkaMessageListenerContainerPageOwner(
            ConsumerFactory<String, KafkaResponse<PagedResponse<OwnerDto>>> consumerFactory
    ) {
        ContainerProperties containerProperties = new ContainerProperties(ownerPageReplyTopic);
        return new KafkaMessageListenerContainer<>(consumerFactory, containerProperties);
    }

    @Bean
    public ConsumerFactory<String, KafkaResponse<PagedResponse<OwnerDto>>> kafkaOwnerDtoConsumerFactoryPage() {
        JsonDeserializer<KafkaResponse<PagedResponse<OwnerDto>>> deserializer =
                new JsonDeserializer<>(new TypeReference<>() {});
        deserializer.addTrustedPackages("*");
        deserializer.setUseTypeHeaders(false);

        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "owner-consumer-group");

        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), deserializer);
    }

    @Bean
    public ReplyingKafkaTemplate<String, KafkaRequest<PageConfig>, KafkaResponse<PagedResponse<OwnerDto>>> replyingKafkaTemplatePageOwner(
            ProducerFactory<String, KafkaRequest<PageConfig>> producerFactory,
            KafkaMessageListenerContainer<String, KafkaResponse<PagedResponse<OwnerDto>>> kafkaMessageListenerContainer
    ) {
        Duration replyTimeout = Duration.ofSeconds(5);
        var replyingKafkaTemplate = new ReplyingKafkaTemplate<>(producerFactory, kafkaMessageListenerContainer);
        replyingKafkaTemplate.setDefaultReplyTimeout(replyTimeout);

        return replyingKafkaTemplate;
    }
}
