-- Tables of the booking service. Database.init() runs this script when the service starts.
-- Each statement ends with ";". IF NOT EXISTS: the script can run every time.

CREATE TABLE IF NOT EXISTS rooms (
    id        INTEGER PRIMARY KEY,
    name      TEXT    NOT NULL UNIQUE,
    capacity  INTEGER NOT NULL,
    computers INTEGER NOT NULL          -- SQLite has no BOOLEAN: 0 = false, 1 = true
);

CREATE TABLE IF NOT EXISTS bookings (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    room_id    INTEGER NOT NULL REFERENCES rooms(id),
    date       TEXT    NOT NULL,        -- ISO date: 2026-12-01
    slot       INTEGER NOT NULL,        -- 1 to 6
    booked_by  TEXT    NOT NULL,
    purpose    TEXT    NOT NULL DEFAULT '',
    created_at TEXT    NOT NULL         -- ISO instant: 2026-11-20T10:15:30Z
);

-- TODO 3.1: a room can only have one booking in each slot of each day.

INSERT OR IGNORE INTO rooms (id, name, capacity, computers) VALUES
    (1, 'Classroom A101', 30, 0),
    (2, 'Classroom A102', 30, 0),
    (3, 'Computer lab B201', 24, 1),
    (4, 'Computer lab B202', 20, 1),
    (5, 'Meeting room C001', 8, 0),
    (6, 'Assembly hall', 120, 0);
