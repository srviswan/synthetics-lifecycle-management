-- Update the test rule status to ACTIVE
UPDATE enrichment_rule_definitions 
SET status = 'ACTIVE', 
    enabled = true,
    updated_at = NOW(),
    updated_by = 'system'
WHERE rule_id = 'DEBUG-TEST-001'; 