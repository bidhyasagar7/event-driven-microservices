package com.portfolio;
import java.util.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
@RestController @RequestMapping("/api/requests")
public class Requests {
 private final RequestWriter writer; private final JdbcTemplate db;
 public Requests(RequestWriter writer,JdbcTemplate db){this.writer=writer;this.db=db;}
 public record Input(@NotBlank @Size(max=200) String title){}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> create(@Valid @RequestBody Input input) throws Exception {return writer.create(input.title());}
 @GetMapping public List<Map<String,Object>> list(){return db.queryForList("select * from requests order by created_at desc");}
 @GetMapping("/outbox") public List<Map<String,Object>> outbox(){return db.queryForList("select id,request_id,created_at,published_at from outbox order by created_at desc");}
}
@Service class RequestWriter {
 private final JdbcTemplate db; private final ObjectMapper mapper;
 RequestWriter(JdbcTemplate db,ObjectMapper mapper){this.db=db;this.mapper=mapper;}
 @Transactional(rollbackFor=Exception.class) public Map<String,Object> create(String title) throws Exception {
 var id=UUID.randomUUID(); var event=new Event(UUID.randomUUID(),id,title);
 db.update("insert into requests(id,title) values (?,?)",id,title);
 db.update("insert into outbox(id,request_id,payload) values (?,?,?)",event.eventId(),id,mapper.writeValueAsString(event));
 return Map.of("id",id,"title",title);
 }
}
