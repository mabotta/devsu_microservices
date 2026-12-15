\getenv customers_database CUSTOMERS_DATABASE_NAME
\getenv customers_username CUSTOMERS_DATABASE_USERNAME
\getenv customers_password CUSTOMERS_DATABASE_PASSWORD
\getenv accounts_database ACCOUNTS_DATABASE_NAME
\getenv accounts_username ACCOUNTS_DATABASE_USERNAME
\getenv accounts_password ACCOUNTS_DATABASE_PASSWORD

SELECT format('CREATE ROLE %I LOGIN PASSWORD %L', :'customers_username', :'customers_password')
WHERE NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = :'customers_username')
\gexec

SELECT format('ALTER ROLE %I WITH LOGIN PASSWORD %L', :'customers_username', :'customers_password')
\gexec

SELECT format('CREATE ROLE %I LOGIN PASSWORD %L', :'accounts_username', :'accounts_password')
WHERE NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = :'accounts_username')
\gexec

SELECT format('ALTER ROLE %I WITH LOGIN PASSWORD %L', :'accounts_username', :'accounts_password')
\gexec

SELECT format('CREATE DATABASE %I OWNER %I', :'customers_database', :'customers_username')
WHERE NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = :'customers_database')
\gexec

SELECT format('CREATE DATABASE %I OWNER %I', :'accounts_database', :'accounts_username')
WHERE NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = :'accounts_database')
\gexec

SELECT format('ALTER DATABASE %I OWNER TO %I', :'customers_database', :'customers_username')
\gexec

SELECT format('ALTER DATABASE %I OWNER TO %I', :'accounts_database', :'accounts_username')
\gexec
