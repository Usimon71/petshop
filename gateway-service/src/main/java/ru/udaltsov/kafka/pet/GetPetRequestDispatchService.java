package ru.udaltsov.kafka.pet;

import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.stereotype.Service;
import ru.udaltsov.dtos.*;

import java.util.List;

@Service
public class GetPetRequestDispatchService {
    
    @Value("${spring.kafka.topics.pet.request}")
    private String requestTopic;

    @Value("${spring.kafka.topics.pet.page.request}")
    private String pageRequestTopic;

    @Value("${spring.kafka.topics.pet.friends.request}")
    private String friendsTopic;

    private final ReplyingKafkaTemplate<String, KafkaRequest<Long>, KafkaResponse<PetDto>> replyingKafkaTemplate;
    private final ReplyingKafkaTemplate<String, KafkaRequest<PageConfig>, KafkaResponse<PagedResponse<PetDto>>> replyingKafkaTemplatePage;
    private final ReplyingKafkaTemplate<String, Long, KafkaResponse<List<PetDto>>> replyingKafkaTemplateFriends;

    @Autowired
    public GetPetRequestDispatchService(
            ReplyingKafkaTemplate<String, KafkaRequest<Long>, KafkaResponse<PetDto>> kafkaTemplate,
            ReplyingKafkaTemplate<String, KafkaRequest<PageConfig>, KafkaResponse<PagedResponse<PetDto>>> kafkaTemplatePage,
            ReplyingKafkaTemplate<String, Long, KafkaResponse<List<PetDto>>> kafkaTemplateFriends) {
        this.replyingKafkaTemplate = kafkaTemplate;
        this.replyingKafkaTemplatePage = kafkaTemplatePage;
        this.replyingKafkaTemplateFriends = kafkaTemplateFriends;
    }

    public KafkaResponse<PetDto> getPet(Long petId) throws Exception {
        ProducerRecord<String, KafkaRequest<Long>> producerRecord = new ProducerRecord<>(requestTopic, new KafkaRequest<>(petId));
        var requestReplyFuture = replyingKafkaTemplate.sendAndReceive(producerRecord);

        return requestReplyFuture.get().value();
    }

    public KafkaResponse<PagedResponse<PetDto>> getAllPets(PageConfig pageConfig) throws Exception {
        ProducerRecord<String, KafkaRequest<PageConfig>> producerRecord =
                new ProducerRecord<>(pageRequestTopic, new KafkaRequest<>(pageConfig));
        var requestedReplyFuture = replyingKafkaTemplatePage.sendAndReceive(producerRecord);

        return requestedReplyFuture.get().value();
    }

    public List<PetDto> getFriends(Long petId) throws Exception {
        ProducerRecord<String, Long> producerRecord =
                new ProducerRecord<>(friendsTopic, petId);

        var requestedReplyFuture = replyingKafkaTemplateFriends.sendAndReceive(producerRecord);

        return requestedReplyFuture.get().value().getPayload();
    }
}
