package com.portfolio;
import java.util.UUID;
public record Event(UUID eventId, UUID requestId, String title) {}
