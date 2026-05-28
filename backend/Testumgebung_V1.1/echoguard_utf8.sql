DROP MATERIALIZED VIEW IF EXISTS noise_hours CASCADE;
DROP MATERIALIZED VIEW IF EXISTS noise_days CASCADE;
DROP MATERIALIZED VIEW IF EXISTS daily_noise_summary CASCADE;
DROP MATERIALIZED VIEW IF EXISTS noise_minutes CASCADE;

DROP TABLE IF EXISTS sensor_data CASCADE;
DROP TABLE IF EXISTS noise_events CASCADE;
DROP TABLE IF EXISTS sensor_analysis CASCADE;

--1 Haupt Tabelle
CREATE TABLE public.sensor_data (
    "time" timestamp with time zone NOT NULL,
    host text,
    topic text,
    value double precision NOT NULL
);
SELECT create_hypertable('sensor_data', 'time');

CREATE MATERIALIZED VIEW noise_minutes
WITH (timescaledb.continuous) AS
SELECT time_bucket('1 minute', time) AS bucket,
       avg(value) as avg_db,
       max(value) as max_db,
       min(value) as min_db
FROM sensor_data
GROUP BY bucket;


CREATE MATERIALIZED VIEW noise_hours
WITH (timescaledb.continuous) AS
SELECT time_bucket('1 hour', bucket) AS bucket,
       avg(avg_db) as avg_db,
       max(max_db) as max_db,
       min(min_db) as min_db

FROM noise_minutes
GROUP BY 1;

CREATE MATERIALIZED VIEW noise_days
WITH (timescaledb.continuous) AS
SELECT time_bucket('1 day', bucket) AS bucket,
       avg(avg_db) as avg_db,
       max(max_db) as max_db,
       min(min_db) as min_db
FROM noise_hours
GROUP BY 1;

--Zu viel Rechenlast eigentlich
CREATE MATERIALIZED VIEW noise_seconds
WITH (timescaledb.continuous) AS
SELECT time_bucket('1 second', time) AS bucket,
       avg(value) as avg_db,
       max(value) as max_db,
       min(value) as min_db
FROM sensor_data
GROUP BY bucket;

-- Aktualisiere die Minuten-View jede Minute
SELECT add_continuous_aggregate_policy('noise_minutes',
    start_offset => INTERVAL '2 hours', --puffer
    end_offset => INTERVAL '1 minute',
    schedule_interval => INTERVAL '1 minutes');

-- Aktualisiere die Stunden-View jede Stunde
SELECT add_continuous_aggregate_policy('noise_hours',
    start_offset => INTERVAL '4 hours',
    end_offset => INTERVAL '1 hour',
    schedule_interval => INTERVAL '1 hour');

-- Aktualisiere die Day-View jeden Tag
SELECT add_continuous_aggregate_policy('noise_days',
    start_offset => INTERVAL '3 days',
    end_offset => INTERVAL '1 day',
    schedule_interval => INTERVAL '1 day');

-- Aktualisiere die Sekunden-View jede Sekunde
SELECT add_continuous_aggregate_policy('noise_seconds',
    start_offset => INTERVAL '1 minute',
    end_offset => INTERVAL '1 second',
    schedule_interval => INTERVAL '30 second');

--LÃ¶schen der 14 Tage alte Daten
SELECT add_retention_policy('sensor_data', INTERVAL '14 days');
SELECT add_retention_policy('noise_seconds', INTERVAL '14 days');
SELECT add_retention_policy('noise_minutes', INTERVAL '14 days');
SELECT add_retention_policy('noise_hours', INTERVAL '14 days');
SELECT add_retention_policy('noise_days', INTERVAL '14 days');

-- Tabelle fÃ¼r die ML-Ergebnisse pro Messpunkt
CREATE TABLE public.sensor_analysis (
    "time" timestamp with time zone NOT NULL,
    value double precision NOT NULL,
    status text,           --'GREEN','YELLOW','RED'
    threshold_yellow double precision,
    threshold_red double precision,
    ideal double precision,
    is_alarm boolean DEFAULT false
);
SELECT create_hypertable('sensor_analysis', 'time');

-- Tabelle fÃ¼r die Warnungen
CREATE TABLE public.noise_events (
    event_id SERIAL PRIMARY KEY,
    start_time timestamp with time zone NOT NULL,
    end_time timestamp with time zone,
    max_db double precision,
    avg_db double precision
);--Keine Hypertable wegen Updates, wenig Speicher, id,

--Weil keine Retention Policy geht, procedure zum lÃ¤schen alle 14 Tage
CREATE OR REPLACE PROCEDURE purge_events(job_id int, config jsonb)
LANGUAGE PLPGSQL AS $$
BEGIN
  DELETE FROM public.noise_events WHERE start_time < NOW() - INTERVAL '14 days';
END
$$;
SELECT add_job('purge_events', '1 day'); --alle 24h


-- Wie oft kommt welcher Status an einem Tag vor (Tagesbericht)
CREATE MATERIALIZED VIEW daily_noise_summary
WITH (timescaledb.continuous) AS
SELECT time_bucket('1 day', time) AS bucket,
       avg(value) as avg_db,
       max(value) as max_db,
       min(value) as min_db,
       count(*) FILTER (WHERE status = 'GREEN') as green,
       count(*) FILTER (WHERE status = 'YELLOW') as yellow,
       count(*) FILTER (WHERE status = 'RED') as red,
       count(*) FILTER (WHERE is_alarm = true) as alarm
FROM sensor_analysis
GROUP BY bucket;

-- Aktualisiere den tÃ¤glichen Statusbericht jeden Tag
SELECT add_continuous_aggregate_policy('daily_noise_summary',
    start_offset => INTERVAL '3 days', --ausfallsicherheit
    end_offset => INTERVAL '1 hour',
    schedule_interval => INTERVAL '1 day'
);

-- Scheduler damit immer um 0 uhr der Tagesbericht erstellt wird


SELECT add_retention_policy('sensor_analysis', INTERVAL '14 days');
SELECT add_retention_policy('daily_noise_summary', INTERVAL '14 days');
