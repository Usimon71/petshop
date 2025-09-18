package ru.udaltsov.kafka.owner;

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

    @Value("${spring.kafka.topics.owner.page.request}")
    private String pageRequestTopic;

    private final ReplyingKafkaTemplate<String, KafkaRequest<Long>, KafkaResponse<OwnerDto>> replyingKafkaTemplate;
    private final ReplyingKafkaTemplate<String, KafkaRequest<PageConfig>, KafkaResponse<PagedResponse<OwnerDto>>> replyingKafkaTemplatePage;

    @Autowired
    public GetOwnerRequestDispatchService(
            ReplyingKafkaTemplate<String, KafkaRequest<Long>, KafkaResponse<OwnerDto>> kafkaTemplate,
            ReplyingKafkaTemplate<String, KafkaRequest<PageConfig>, KafkaResponse<PagedResponse<OwnerDto>>> kafkaTemplatePage) {
        this.replyingKafkaTemplate = kafkaTemplate;
        this.replyingKafkaTemplatePage = kafkaTemplatePage;
    }

    public KafkaResponse<OwnerDto> getOwner(Long ownerId) throws Exception {
        ProducerRecord<String, KafkaRequest<Long>> producerRecord = new ProducerRecord<>(requestTopic, new KafkaRequest<>(ownerId));
        var requestReplyFuture = replyingKafkaTemplate.sendAndReceive(producerRecord, Duration.ofSeconds(5));

        return requestReplyFuture.get().value();
    }

    public KafkaResponse<PagedResponse<OwnerDto>> getAllOwners(PageConfig pageConfig) throws Exception {
        ProducerRecord<String, KafkaRequest<PageConfig>> producerRecord =
                new ProducerRecord<>(pageRequestTopic, new KafkaRequest<>(pageConfig));
        var requestedReplyFuture = replyingKafkaTemplatePage.sendAndReceive(producerRecord);

        return requestedReplyFuture.get().value();
    }
}
