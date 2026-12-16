package com.portfolio;
import org.junit.jupiter.api.Test;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
class EventTest { @Test void eventRoundTrip() throws Exception { var mapper=new ObjectMapper(); var event=new Event(UUID.randomUUID(),UUID.randomUUID(),"Review request"); assertEquals(event,mapper.readValue(mapper.writeValueAsString(event),Event.class)); } }
