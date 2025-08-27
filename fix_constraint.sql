-- Check current constraint definition
SELECT conname, pg_get_constraintdef(c.oid) 
FROM pg_constraint c 
JOIN pg_class t ON c.conrelid = t.oid 
WHERE t.relname = 'audit_logs' AND conname = 'audit_logs_action_check';

-- Drop the existing constraint
ALTER TABLE audit_logs DROP CONSTRAINT IF EXISTS audit_logs_action_check;

-- Recreate the constraint with all enum values including LOGIN_SUCCESS
ALTER TABLE audit_logs ADD CONSTRAINT audit_logs_action_check 
CHECK (action IN ('CREATE', 'UPDATE', 'DELETE', 'LOGIN', 'LOGIN_SUCCESS', 'LOGOUT', 'LOGIN_FAILED', 'PASSWORD_CHANGE', 'ROLE_CHANGE', 'ACCOUNT_ENABLED', 'ACCOUNT_DISABLED', 'VIEW', 'EXPORT', 'IMPORT'));
