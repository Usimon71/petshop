package ru.udaltsov.kafka.pet;

import com.fasterxml.jackson.core.type.TypeReference;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.KafkaMessageListenerContainer;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import ru.udaltsov.dtos.*;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Configuration
public class ReplyingKafkaTemplateConfigPet {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${spring.kafka.topics.pet.reply}")
    private String petReplyTopic;

    @Value("${spring.kafka.topics.pet.page.reply}")
    private String petPageReplyTopic;

    @Value("${spring.kafka.topics.pet.friends.reply}")
    private String petFriendsReplyTopic;

    @Bean
    public KafkaMessageListenerContainer<String, KafkaResponse<PetDto>> kafkaMessageListenerContainerPet(
            ConsumerFactory<String, KafkaResponse<PetDto>> consumerFactory
    ) {
        ContainerProperties containerProperties = new ContainerProperties(petReplyTopic);
        return new KafkaMessageListenerContainer<>(consumerFactory, containerProperties);
    }

    @Bean
    public ConsumerFactory<String, KafkaResponse<PetDto>> kafkaPetDtoConsumerFactory() {
        JsonDeserializer<KafkaResponse<PetDto>> deserializer =
                new JsonDeserializer<>(new TypeReference<>() {});
        deserializer.addTrustedPackages("*");
        deserializer.setUseTypeHeaders(false);

        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "pet-consumer-group");

        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), deserializer);
    }

    @Bean
    public ReplyingKafkaTemplate<String, KafkaRequest<Long>, KafkaResponse<PetDto>> replyingKafkaTemplatePet(
            ProducerFactory<String, KafkaRequest<Long>> producerFactory,
            KafkaMessageListenerContainer<String, KafkaResponse<PetDto>> kafkaMessageListenerContainer
    ) {
        Duration replyTimeout = Duration.ofSeconds(5);
        var replyingKafkaTemplate = new ReplyingKafkaTemplate<>(producerFactory, kafkaMessageListenerContainer);
        replyingKafkaTemplate.setDefaultReplyTimeout(replyTimeout);
        return replyingKafkaTemplate;
    }

    @Bean
    public KafkaMessageListenerContainer<String, KafkaResponse<PagedResponse<PetDto>>> kafkaMessageListenerContainerPagePet(
            ConsumerFactory<String, KafkaResponse<PagedResponse<PetDto>>> consumerFactory
    ) {
        ContainerProperties containerProperties = new ContainerProperties(petPageReplyTopic);
        return new KafkaMessageListenerContainer<>(consumerFactory, containerProperties);
    }

    @Bean
    public ConsumerFactory<String, KafkaResponse<PagedResponse<PetDto>>> kafkaPetDtoConsumerFactoryPage() {
        JsonDeserializer<KafkaResponse<PagedResponse<PetDto>>> deserializer =
                new JsonDeserializer<>(new TypeReference<>() {});
        deserializer.addTrustedPackages("*");
        deserializer.setUseTypeHeaders(false);

        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "pet-consumer-group");

        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), deserializer);
    }

    @Bean
    public ReplyingKafkaTemplate<String, KafkaRequest<PageConfig>, KafkaResponse<PagedResponse<PetDto>>> replyingKafkaTemplatePagePet(
            ProducerFactory<String, KafkaRequest<PageConfig>> producerFactory,
            KafkaMessageListenerContainer<String, KafkaResponse<PagedResponse<PetDto>>> kafkaMessageListenerContainer
    ) {
        Duration replyTimeout = Duration.ofSeconds(5);
        var replyingKafkaTemplate = new ReplyingKafkaTemplate<>(producerFactory, kafkaMessageListenerContainer);
        replyingKafkaTemplate.setDefaultReplyTimeout(replyTimeout);

        return replyingKafkaTemplate;
    }

    @Bean
    public KafkaMessageListenerContainer<String, KafkaResponse<List<PetDto>>> kafkaMessageListenerContainerFriends(
            ConsumerFactory<String, KafkaResponse<List<PetDto>>> consumerFactory
    ) {
        ContainerProperties containerProperties = new ContainerProperties(petFriendsReplyTopic);
        return new KafkaMessageListenerContainer<>(consumerFactory, containerProperties);
    }

    @Bean
    public ConsumerFactory<String, KafkaResponse<List<PetDto>>> kafkaPetDtoConsumerFactoryFriends() {
        JsonDeserializer<KafkaResponse<List<PetDto>>> deserializer =
                new JsonDeserializer<>(new TypeReference<>() {});
        deserializer.addTrustedPackages("*");
        deserializer.setUseTypeHeaders(false);

        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "pet-consumer-group");

        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), deserializer);
    }

    @Bean
    public ReplyingKafkaTemplate<String, Long, KafkaResponse<List<PetDto>>> replyingKafkaTemplateFriends(
            ProducerFactory<String, Long> producerFactory,
            KafkaMessageListenerContainer<String, KafkaResponse<List<PetDto>>> kafkaMessageListenerContainer
    ) {
        Duration replyTimeout = Duration.ofSeconds(5);
        var replyingKafkaTemplate = new ReplyingKafkaTemplate<>(producerFactory, kafkaMessageListenerContainer);
        replyingKafkaTemplate.setDefaultReplyTimeout(replyTimeout);

        return replyingKafkaTemplate;
    }
}
