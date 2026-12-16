package com.portfolio;
import org.springframework.context.annotation.*;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.config.TopicBuilder;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.util.backoff.FixedBackOff;
@Configuration class KafkaErrors {
 @Bean NewTopic deadLetterTopic(){return TopicBuilder.name("request-created.DLT").partitions(3).replicas(1).build();}
 @Bean DefaultErrorHandler errorHandler(KafkaTemplate<String,String> template){var recoverer=new DeadLetterPublishingRecoverer(template);recoverer.setFailIfSendResultIsError(true);return new DefaultErrorHandler(recoverer,new FixedBackOff(2000L,3L));}
}
