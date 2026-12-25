-- Non-Profit Organization Management System (CSE336 — Team 13)
-- SQLite Database Schema for DatabaseConnection (Singleton)

CREATE TABLE IF NOT EXISTS LookupTable (
    lookupId INTEGER PRIMARY KEY,
    category TEXT NOT NULL,
    value TEXT NOT NULL,
    isActive BOOLEAN NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS Users (
    userId INTEGER PRIMARY KEY,
    name TEXT NOT NULL,
    email TEXT,
    phone TEXT,
    role TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS donations (
    id INTEGER PRIMARY KEY,
    donor_id INTEGER NOT NULL,
    amount REAL NOT NULL,
    status TEXT NOT NULL DEFAULT 'COMPLETED',
    created_at TEXT DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS resource_distributions (
    id INTEGER PRIMARY KEY,
    beneficiary_id INTEGER NOT NULL,
    resource_type TEXT NOT NULL,
    quantity INTEGER NOT NULL,
    dist_date TEXT DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS events (
    id INTEGER PRIMARY KEY,
    title TEXT,
    event_type TEXT,
    location TEXT,
    capacity INTEGER,
    state TEXT NOT NULL DEFAULT 'Planned'
);

CREATE TABLE IF NOT EXISTS event_registrations (
    id INTEGER PRIMARY KEY,
    user_id INTEGER NOT NULL,
    event_id INTEGER NOT NULL,
    ticket TEXT NOT NULL,
    attended BOOLEAN NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS impact_evaluations (
    id INTEGER PRIMARY KEY,
    beneficiary_id INTEGER NOT NULL,
    program_name TEXT NOT NULL,
    score INTEGER NOT NULL,
    notes TEXT,
    evaluated_at TEXT DEFAULT CURRENT_TIMESTAMP
);
