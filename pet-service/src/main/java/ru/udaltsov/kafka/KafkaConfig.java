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
import java.util.List;
import java.util.Map;

@Configuration
public class KafkaConfig {
    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Bean
    KafkaListenerContainerFactory<ConcurrentMessageListenerContainer<String, PetDto>> petKafkaListenerContainerFactory(
            ConsumerFactory<String, PetDto> consumerFactory
    ) {
        ConcurrentKafkaListenerContainerFactory<String, PetDto> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);

        return factory;
    }

    @Bean
    ConsumerFactory<String, PetDto> consumerFactorySimplePet() {
        JsonDeserializer<PetDto> deserializer = new JsonDeserializer<>(new TypeReference<>() {});
        deserializer.addTrustedPackages("*");
        deserializer.setUseTypeHeaders(false);

        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "pet-group");

        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), deserializer);
    }

    @Bean
    KafkaTemplate<String, KafkaResponse<PetDto>> kafkaTemplate(ProducerFactory<String, KafkaResponse<PetDto>> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }

    @Bean
    KafkaListenerContainerFactory<ConcurrentMessageListenerContainer<String, KafkaRequest<Long>>> kafkaListenerContainerFactory(
            ConsumerFactory<String, KafkaRequest<Long>> consumerFactory,
            KafkaTemplate<String, KafkaResponse<PetDto>> kafkaTemplate
    ) {
        var factory = new ConcurrentKafkaListenerContainerFactory<String, KafkaRequest<Long>>();
        factory.setConsumerFactory(consumerFactory);
        factory.setReplyTemplate(kafkaTemplate);

        return factory;
    }

    @Bean
    public ConsumerFactory<String, KafkaRequest<Long>> kafkaPetRequestConsumerFactory() {
        JsonDeserializer<KafkaRequest<Long>> deserializer = new JsonDeserializer<>(new TypeReference<>() {});
        deserializer.addTrustedPackages("*");
        deserializer.setUseTypeHeaders(false);

        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "pet-group");

        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), deserializer);
    }

    @Bean
    public ProducerFactory<String, KafkaResponse<PetDto>> producerFactory() {
        Map<String, Object> props = Map.of(
                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers,
                ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class,
                ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class
        );
        return new DefaultKafkaProducerFactory<>(props);
    }

    @Bean
    KafkaTemplate<String, KafkaResponse<PagedResponse<PetDto>>> kafkaTemplatePage(ProducerFactory<String, KafkaResponse<PagedResponse<PetDto>>> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }

    @Bean
    KafkaListenerContainerFactory<ConcurrentMessageListenerContainer<String, KafkaRequest<PageConfig>>> kafkaListenerContainerFactoryPage(
            ConsumerFactory<String, KafkaRequest<PageConfig>> consumerFactory,
            KafkaTemplate<String, KafkaResponse<PagedResponse<PetDto>>> kafkaTemplate
    ) {
        var factory = new ConcurrentKafkaListenerContainerFactory<String, KafkaRequest<PageConfig>>();
        factory.setConsumerFactory(consumerFactory);
        factory.setReplyTemplate(kafkaTemplate);

        return factory;
    }

    @Bean
    public ConsumerFactory<String, KafkaRequest<PageConfig>> kafkaPetRequestConsumerFactoryPage() {
        JsonDeserializer<KafkaRequest<PageConfig>> deserializer = new JsonDeserializer<>(new TypeReference<>() {});
        deserializer.addTrustedPackages("*");
        deserializer.setUseTypeHeaders(false);

        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "pet-group");

        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), deserializer);
    }

    @Bean
    public ProducerFactory<String, KafkaResponse<PagedResponse<PetDto>>> producerFactoryPage() {
        Map<String, Object> props = Map.of(
                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers,
                ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class,
                ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class
        );
        return new DefaultKafkaProducerFactory<>(props);
    }

    @Bean
    KafkaTemplate<String, KafkaResponse<List<PetDto>>> kafkaTemplateFriends(ProducerFactory<String, KafkaResponse<List<PetDto>>> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }

    @Bean
    KafkaListenerContainerFactory<ConcurrentMessageListenerContainer<String, Long>> kafkaListenerContainerFactoryFriends(
            ConsumerFactory<String, Long> consumerFactory,
            KafkaTemplate<String, KafkaResponse<List<PetDto>>> kafkaTemplate
    ) {
        var factory = new ConcurrentKafkaListenerContainerFactory<String, Long>();
        factory.setConsumerFactory(consumerFactory);
        factory.setReplyTemplate(kafkaTemplate);

        return factory;
    }

    @Bean
    public ConsumerFactory<String, Long> kafkaPetRequestConsumerFactoryFriends() {
        JsonDeserializer<Long> deserializer = new JsonDeserializer<>(new TypeReference<>() {});
        deserializer.addTrustedPackages("*");
        deserializer.setUseTypeHeaders(false);

        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "pet-group");

        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), deserializer);
    }

    @Bean
    public ProducerFactory<String, KafkaResponse<List<PetDto>>> producerFactoryFriends() {
        Map<String, Object> props = Map.of(
                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers,
                ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class,
                ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class
        );
        return new DefaultKafkaProducerFactory<>(props);
    }

    
}
