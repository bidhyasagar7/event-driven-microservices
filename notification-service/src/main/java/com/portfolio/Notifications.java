package com.portfolio;
import java.util.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/notifications")
public class Notifications {
 private final JdbcTemplate db; private final ObjectMapper mapper;
 public Notifications(JdbcTemplate db,ObjectMapper mapper){this.db=db;this.mapper=mapper;}
 @KafkaListener(topics="request-created") public void consume(String payload) throws Exception {
 var event=mapper.readValue(payload,Event.class);
 db.update("insert into notifications(event_id,request_id,title) values (?,?,?) on conflict(event_id) do nothing",event.eventId(),event.requestId(),event.title());
 }
 @GetMapping public List<Map<String,Object>> list(){return db.queryForList("select * from notifications order by created_at desc");}
}
