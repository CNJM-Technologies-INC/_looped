-- =====================================================================
-- COMPANY DATABASE DESIGN STANDARDS (DB Bible)
-- =====================================================================
-- CNJM Technologies INC
-- Author: James Mwangi Njenga (Camresh)
-- Date: 2025
-- =====================================================================
-- Purpose: This document outlines the SQL standards, conventions, and
-- design philosophy for all SQL-based systems created under
-- CNJM Technologies INC.
--
-- This is the foundational reference for writing, reviewing, and
-- maintaining all database-related work in the organization.
-- =====================================================================

/*
================================================================================
1. NAMING CONVENTIONS
================================================================================

1.1 Table Names
---------------
- Use lowercase letters only.
- Use snake_case to separate words.
- Table names must be plural to indicate collections.
  Example: users, product_categories, sales_transactions

1.2 Column Names
----------------
- Use lowercase snake_case.
- Be descriptive and avoid abbreviations unless standard.
- Foreign keys must use the exact name as the primary key in the referenced table.
  Example:
    Table: users
    Column: user_id
    Another Table: sales (must use user_id as FK)

1.3 Indexes
-----------
- Index names must be of the format:
    index_[table_name]_[column_name]
  Example: index_users_email

1.4 Constraints
---------------
- Use descriptive names:
    pk_[table_name]                  -- primary key
    fk_[child_table]_[parent_table]  -- foreign key
    uq_[table_name]_[column_name]    -- unique constraint
    ck_[table_name]_[rule_description] -- check constraint
  Example: fk_sales_users, uq_users_email

1.5 Enums
---------
- Do not use PostgreSQL ENUM types.
- Instead, create lookup tables with the enum value as the primary key.
- Include a `description` column for human-readable context.

  Example:
    CREATE TABLE gender (
        gender TEXT PRIMARY KEY,
        description TEXT
    );

    INSERT INTO gender (gender, description)
    VALUES
        ('male', 'Identifies as Male'),
        ('female', 'Identifies as Female'),
        ('other', 'Other or Non-Binary');

================================================================================
2. KEYS AND RELATIONSHIPS
================================================================================

2.1 Primary Keys
----------------
- All tables must have a primary key.
- Use SERIAL or BIGSERIAL (or UUID if necessary).
- Name it consistently, usually as [entity]_id.

2.2 Foreign Keys
----------------
- Must match the primary key name in the parent table.
- Cascade options must be defined explicitly.
  - ON DELETE CASCADE / RESTRICT / SET NULL
  - ON UPDATE CASCADE

2.3 Composite Keys
------------------
- Avoid unless absolutely necessary.
- Prefer synthetic keys over natural or compound keys for scalability.

================================================================================
3. NORMALIZATION GUIDELINES
================================================================================

3.1 Normalize to Third Normal Form (3NF)
----------------------------------------
- Avoid duplication of data.
- Separate repeating groups and multi-valued fields into related tables.

3.2 Derivable Data
------------------
- Do NOT store a value that can be derived through a query.
  Example: Do not store full_name if it can be constructed from first_name and last_name.
- Exception: If the data is queried extremely frequently, caching in a derived table is acceptable.

3.3 Denormalization
-------------------
- Allowed ONLY when justified by performance.
- Must be documented and benchmarked.

================================================================================
4. AUDITING AND TIMESTAMPING
================================================================================

4.1 Timestamps
--------------
- Tables must include:
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    updated_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP

- If soft delete is needed:
    is_deleted   BOOLEAN DEFAULT FALSE
    deleted_at   TIMESTAMP NULLABLE

4.2 Created/Updated By
----------------------
- For tables requiring traceability, include:
    created_by INTEGER REFERENCES users(user_id)
    updated_by INTEGER REFERENCES users(user_id)

================================================================================
5. INDEXING STRATEGY
================================================================================

5.1 Index Frequently Queried Fields
-----------------------------------
- Add indexes on columns used in:
    - WHERE clauses
    - JOIN conditions
    - ORDER BY statements
    - Foreign keys

5.2 Naming Indexes
------------------
- Use the format:
    index_[table_name]_[column_name]
  Example:
    CREATE INDEX index_users_email ON users(email);

5.3 Do Not Over-index
---------------------
- Indexes slow down inserts and updates.
- Only index what improves performance measurably.

================================================================================
6. PERFORMANCE STANDARDS
================================================================================

6.1 Scalability Assumption
--------------------------
- Assume the system must scale to handle 1 billion records.
- Design tables and queries with bulk operations in mind.
- Always test queries with realistic data volumes.

6.2 Query Efficiency
--------------------
- Avoid unnecessary joins.
- Use CTEs or materialized views when dealing with expensive aggregations.
- Denormalize where joins hurt performance and caching is acceptable.

6.3 Partitioning and Sharding
-----------------------------
- Consider table partitioning for time-series or branch-based data.
- Multi-tenancy design patterns (e.g., branch_id) must be included early.

================================================================================
7. LOGIC AND TRIGGERS
================================================================================

7.1 API First Logic
-------------------
- Business logic must be handled in the API layer (e.g., FastAPI).
- Database should only enforce:
    - Referential integrity
    - Unique constraints
    - Critical cascading behavior

7.2 Triggers
------------
- Use triggers only when:
    - Enforcing audit trails
    - Auto-updating timestamps
    - Cascading sensitive field changes

- Document every trigger using a structured comment block.

================================================================================
8. SECURITY
================================================================================

8.1 Principle of Least Privilege
--------------------------------
- Minimize access per role.
- Do not expose direct write access to critical tables unless absolutely necessary.

8.2 Data Sensitivity
--------------------
- Do not store unnecessary Personally Identifiable Information (PII).
- Encrypt sensitive data at the application level.

8.3 Soft Deletes
----------------
- Always prefer soft deletes (is_deleted) over hard DELETEs.
- Retain historical data unless legally obligated to delete.

================================================================================
9. DOCUMENTATION
================================================================================

9.1 Comments
------------
- Use COMMENT ON statements for:
    - Tables
    - Columns
    - Views
    - Constraints (optional but encouraged)

  Example:
    COMMENT ON COLUMN users.email IS 'Primary email address of the user';

9.2 ERD and Schema Files
------------------------
- Maintain visual ERD diagrams in /docs/ERD/
- Version schema SQL files in /sql/vX.Y.Z/

================================================================================
10. MCP AND AI INTEGRATION
================================================================================

10.1 AI Integration Strategy
----------------------------
- Structure data to be machine-readable and semantically clear.
- Maintain normalized, clean datasets with proper naming.
- Prepare AI-facing views with readable field names (no cryptic codes).

10.2 Example: MCP Consumption-Ready Table
-----------------------------------------
CREATE VIEW ai_sales_summary AS
SELECT
    s.sale_id,
    s.branch_id,
    s.sale_date,
    u.user_name,
    p.product_name,
    s.quantity,
    s.total_price
FROM sales s
JOIN users u ON s.user_id = u.user_id
JOIN products p ON s.product_id = p.product_id;

================================================================================
11. KENYAN CONTEXT COMPLIANCE
================================================================================

11.1 Local Financial Systems
----------------------------
- Include support for:
    - M-Pesa payments (transaction IDs, phone numbers)
    - KRA VAT tracking (vouchers, receipts)

11.2 Legal Requirements
-----------------------
- Track minimum age for purchases (e.g. alcohol: 18+)
- Store legal identifiers (e.g. national ID) only when needed and protect them

11.3 Offline Mode
-----------------
- Ensure the system supports queued transactions when offline
- Sync with main server upon reconnect

================================================================================
END OF COMPANY STANDARDS DOCUMENT

Learned at SKY WORLD LIMITED by camresh, tested in the RealWorld and they work.

Follow the to the dot.
================================================================================
*/
