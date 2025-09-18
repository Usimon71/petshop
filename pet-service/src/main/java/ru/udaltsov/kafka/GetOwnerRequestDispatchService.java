package ru.udaltsov.kafka;

import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.stereotype.Service;
import ru.udaltsov.dtos.*;

import java.time.Duration;

@Service
public class GetOwnerRequestDispatchService {

    @Value("${spring.kafka.topics.owner.request}")
    private String requestTopic;

    private final ReplyingKafkaTemplate<String, KafkaRequest<Long>, KafkaResponse<OwnerDto>> replyingKafkaTemplate;
    @Autowired
    public GetOwnerRequestDispatchService(
            ReplyingKafkaTemplate<String, KafkaRequest<Long>, KafkaResponse<OwnerDto>> kafkaTemplate) {
        this.replyingKafkaTemplate = kafkaTemplate;
    }

    public KafkaResponse<OwnerDto> getOwner(Long ownerId) throws Exception {
        ProducerRecord<String, KafkaRequest<Long>> producerRecord = new ProducerRecord<>(requestTopic, new KafkaRequest<>(ownerId));
        var requestReplyFuture = replyingKafkaTemplate.sendAndReceive(producerRecord, Duration.ofSeconds(5));

        return requestReplyFuture.get().value();
    }
}
