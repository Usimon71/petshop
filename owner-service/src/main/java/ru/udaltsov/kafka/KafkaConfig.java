package ru.udaltsov.kafka;

import com.fasterxml.jackson.core.type.TypeReference;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.KafkaListenerContainerFactory;
import org.springframework.kafka.core.*;
import org.springframework.kafka.listener.ConcurrentMessageListenerContainer;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;
import ru.udaltsov.dtos.*;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Bean
    KafkaListenerContainerFactory<ConcurrentMessageListenerContainer<String, OwnerDto>> ownerKafkaListenerContainerFactory(
            ConsumerFactory<String, OwnerDto> consumerFactory
    ) {
        ConcurrentKafkaListenerContainerFactory<String, OwnerDto> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);

        return factory;
    }

    @Bean
    ConsumerFactory<String, OwnerDto> consumerFactorySimpleOwner() {
        JsonDeserializer<OwnerDto> deserializer = new JsonDeserializer<>(new TypeReference<>() {});
        deserializer.addTrustedPackages("*");
        deserializer.setUseTypeHeaders(false);

        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "owner-group");

        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), deserializer);
    }

    @Bean
    KafkaTemplate<String, KafkaResponse<OwnerDto>> kafkaTemplate(ProducerFactory<String, KafkaResponse<OwnerDto>> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }

    @Bean
    KafkaListenerContainerFactory<ConcurrentMessageListenerContainer<String, KafkaRequest<Long>>> kafkaListenerContainerFactory(
            ConsumerFactory<String, KafkaRequest<Long>> consumerFactory,
            KafkaTemplate<String, KafkaResponse<OwnerDto>> kafkaTemplate
    ) {
        var factory = new ConcurrentKafkaListenerContainerFactory<String, KafkaRequest<Long>>();
        factory.setConsumerFactory(consumerFactory);
        factory.setReplyTemplate(kafkaTemplate);

        return factory;
    }

    @Bean
    public ConsumerFactory<String, KafkaRequest<Long>> kafkaOwnerRequestConsumerFactory() {
        JsonDeserializer<KafkaRequest<Long>> deserializer = new JsonDeserializer<>(new TypeReference<>() {});
        deserializer.addTrustedPackages("*");
        deserializer.setUseTypeHeaders(false);

        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "owner-group");

        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), deserializer);
    }

    @Bean
    public ProducerFactory<String, KafkaResponse<OwnerDto>> producerFactory() {
        Map<String, Object> props = Map.of(
                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers,
                ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class,
                ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class
        );
        return new DefaultKafkaProducerFactory<>(props);
    }

    @Bean
    KafkaTemplate<String, KafkaResponse<PagedResponse<OwnerDto>>> kafkaTemplatePage(ProducerFactory<String, KafkaResponse<PagedResponse<OwnerDto>>> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }

    @Bean
    KafkaListenerContainerFactory<ConcurrentMessageListenerContainer<String, KafkaRequest<PageConfig>>> kafkaListenerContainerFactoryPage(
            ConsumerFactory<String, KafkaRequest<PageConfig>> consumerFactory,
            KafkaTemplate<String, KafkaResponse<PagedResponse<OwnerDto>>> kafkaTemplate
    ) {
        var factory = new ConcurrentKafkaListenerContainerFactory<String, KafkaRequest<PageConfig>>();
        factory.setConsumerFactory(consumerFactory);
        factory.setReplyTemplate(kafkaTemplate);

        return factory;
    }

    @Bean
    public ConsumerFactory<String, KafkaRequest<PageConfig>> kafkaOwnerRequestConsumerFactoryPage() {
        JsonDeserializer<KafkaRequest<PageConfig>> deserializer = new JsonDeserializer<>(new TypeReference<>() {});
        deserializer.addTrustedPackages("*");
        deserializer.setUseTypeHeaders(false);

        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "owner-group");

        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), deserializer);
    }

    @Bean
    public ProducerFactory<String, KafkaResponse<PagedResponse<OwnerDto>>> producerFactoryPage() {
        Map<String, Object> props = Map.of(
                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers,
                ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class,
                ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class
        );
        return new DefaultKafkaProducerFactory<>(props);
    }

    @Bean
    KafkaListenerContainerFactory<ConcurrentMessageListenerContainer<String, PetModifyDto>> ownerKafkaListenerContainerFactoryUpdatePet(
            ConsumerFactory<String, PetModifyDto> consumerFactory
    ) {
        ConcurrentKafkaListenerContainerFactory<String, PetModifyDto> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);

        return factory;
    }

    @Bean
    ConsumerFactory<String, PetModifyDto> consumerFactoryPetUpdate() {
        JsonDeserializer<PetModifyDto> deserializer = new JsonDeserializer<>(new TypeReference<>() {});
        deserializer.addTrustedPackages("*");
        deserializer.setUseTypeHeaders(false);

        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "owner-group");

        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), deserializer);
    }

    @Bean
    KafkaTemplate<String, PetDto> kafkaTemplatePetDto(
            ProducerFactory<String, PetDto> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }

    @Bean
    public ProducerFactory<String, PetDto> producerFactoryPetDto() {
        Map<String, Object> props = Map.of(
                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers,
                ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class,
                ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class
        );
        return new DefaultKafkaProducerFactory<>(props);
    }
}
