package com.portfolio;
import java.util.concurrent.TimeUnit;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.config.TopicBuilder;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
@Component public class Publisher {
 private final JdbcTemplate db; private final KafkaTemplate<String,String> kafka;
 public Publisher(JdbcTemplate db,KafkaTemplate<String,String> kafka){this.db=db;this.kafka=kafka;}
 @Bean NewTopic requestTopic(){return TopicBuilder.name("request-created").partitions(3).replicas(1).build();}
 @Scheduled(fixedDelay=2000) @Transactional(rollbackFor=Exception.class) public void publish() throws Exception {
 var rows=db.queryForList("select id,request_id,payload from outbox where published_at is null order by created_at limit 20 for update skip locked");
 for(var row:rows){kafka.send("request-created",row.get("request_id").toString(),row.get("payload").toString()).get(10,TimeUnit.SECONDS);db.update("update outbox set published_at=now() where id=?",row.get("id"));}
 }
}
