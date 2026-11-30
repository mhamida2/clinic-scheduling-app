PRAGMA foreign_keys = ON;

BEGIN TRANSACTION;

INSERT INTO patients (patient_id, name, email)
VALUES
    (1, 'Alex Smith', 'alex@example.com'),
    (2, 'Jordan Lee', 'jordan@example.com')
    ON CONFLICT (patient_id) DO NOTHING;

INSERT INTO providers (provider_id, name, specialty)
VALUES (1, 'Dr. Taylor', 'Family Medicine')
    ON CONFLICT (provider_id) DO NOTHING;

INSERT INTO time_slots (
    slot_id, provider_id, start_time, end_time
)
VALUES
    (1, 1, '2026-12-10 09:00:00', '2026-12-10 09:30:00'),
    (2, 1, '2026-12-10 09:30:00', '2026-12-10 10:00:00')
    ON CONFLICT (slot_id) DO NOTHING;

COMMIT;