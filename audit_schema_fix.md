# Drop and recreate audit_logs table with correct schema

# Add this to application.properties to enable DDL auto-update
spring.jpa.hibernate.ddl-auto=update

# If you need to manually drop the table, run this SQL:
# DROP TABLE IF EXISTS audit_logs;

# The new table will be created automatically with the correct schema:
# - entity_id will be nullable
# - old_values and new_values will be TEXT instead of OID
