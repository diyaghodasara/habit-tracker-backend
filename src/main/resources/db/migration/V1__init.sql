-- Habit Tracker Database Schema
-- Version 1.0 - Initial schema creation

-- Enable UUID extension for PostgreSQL
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Users table
CREATE TABLE users (
    user_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(255) NOT NULL,
    email VARCHAR(320) UNIQUE NOT NULL,
    password_hash VARCHAR(255), -- NULL for OAuth2-only users
    google_id VARCHAR(255) UNIQUE, -- NULL for email/password users
    created_at TIMESTAMP WITH TIME ZONE DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT now()
);

-- Habits table
CREATE TABLE habits (
    habit_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT now(),
    is_active BOOLEAN DEFAULT TRUE,
    is_locked BOOLEAN DEFAULT FALSE
);

-- Habit tracking table - records daily completion status
CREATE TABLE habit_tracking (
    tracking_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    habit_id UUID NOT NULL REFERENCES habits(habit_id) ON DELETE CASCADE,
    date DATE NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('COMPLETED', 'MISSED')),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT now(),
    UNIQUE(habit_id, date)
);

-- Streaks table - tracks current and longest streaks per habit
CREATE TABLE streaks (
    streak_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    habit_id UUID NOT NULL REFERENCES habits(habit_id) ON DELETE CASCADE,
    current_streak INT DEFAULT 0 CHECK (current_streak >= 0),
    longest_streak INT DEFAULT 0 CHECK (longest_streak >= 0),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT now(),
    UNIQUE(user_id, habit_id)
);

-- Indexes for performance optimization
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_google_id ON users(google_id);
CREATE INDEX idx_habits_user_id ON habits(user_id);
CREATE INDEX idx_habits_user_id_active ON habits(user_id, is_active);
CREATE INDEX idx_habit_tracking_habit_id ON habit_tracking(habit_id);
CREATE INDEX idx_habit_tracking_habit_id_date ON habit_tracking(habit_id, date);
CREATE INDEX idx_habit_tracking_date ON habit_tracking(date);
CREATE INDEX idx_streaks_user_id ON streaks(user_id);
CREATE INDEX idx_streaks_user_habit ON streaks(user_id, habit_id);

-- Comments for documentation
COMMENT ON TABLE users IS 'User accounts supporting both email/password and OAuth2 (Google) authentication';
COMMENT ON TABLE habits IS 'User habits with optional locking mechanism for deletion protection';
COMMENT ON TABLE habit_tracking IS 'Daily tracking records for habit completion status';
COMMENT ON TABLE streaks IS 'Current and longest streak calculations per habit per user';

COMMENT ON COLUMN users.password_hash IS 'BCrypt hashed password, NULL for OAuth2-only users';
COMMENT ON COLUMN users.google_id IS 'Google OAuth2 subject ID, NULL for email/password users';
COMMENT ON COLUMN habits.is_locked IS 'When TRUE, prevents deletion outside of allowed window (1st of month)';
COMMENT ON COLUMN habit_tracking.status IS 'COMPLETED or MISSED - represents daily habit completion';
COMMENT ON COLUMN streaks.current_streak IS 'Current consecutive completion streak, reset on MISSED';
COMMENT ON COLUMN streaks.longest_streak IS 'Historical maximum streak length achieved';
