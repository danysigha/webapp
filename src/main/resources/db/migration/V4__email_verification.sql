-- Add email verification columns to users table
ALTER TABLE users
ADD COLUMN email_verified BOOLEAN NOT NULL DEFAULT false,
ADD COLUMN verification_token UUID,
ADD COLUMN token_expiry TIMESTAMP WITH TIME ZONE;
