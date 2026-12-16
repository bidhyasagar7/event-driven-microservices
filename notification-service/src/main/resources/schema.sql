CREATE TABLE IF NOT EXISTS notifications (event_id UUID PRIMARY KEY, request_id UUID NOT NULL, title TEXT NOT NULL, created_at TIMESTAMPTZ DEFAULT now());
