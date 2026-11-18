-- UserStory.priority / status used to be stored as ORDINAL numbers (no @Enumerated(EnumType.STRING)).
-- Convert them to enum names, only where the columns are still numeric: on new databases
-- (created by V1) and already-converted ones, this is a no-op.
-- The ordinal -> name mapping matches the declaration order of enums/Status.java and enums/Priority.java
-- at the time the data was written.

DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.columns
               WHERE table_schema = current_schema() AND table_name = 'user_story'
                 AND column_name = 'status' AND data_type IN ('smallint', 'integer')) THEN
        ALTER TABLE user_story DROP CONSTRAINT IF EXISTS user_story_status_check;
        ALTER TABLE user_story ALTER COLUMN status TYPE varchar(255) USING (
            CASE status WHEN 0 THEN 'TODO' WHEN 1 THEN 'IN_PROGRESS' WHEN 2 THEN 'DONE' END);
        ALTER TABLE user_story ADD CONSTRAINT user_story_status_check
            CHECK (status IN ('TODO', 'IN_PROGRESS', 'DONE'));
    END IF;

    IF EXISTS (SELECT 1 FROM information_schema.columns
               WHERE table_schema = current_schema() AND table_name = 'user_story'
                 AND column_name = 'priority' AND data_type IN ('smallint', 'integer')) THEN
        ALTER TABLE user_story DROP CONSTRAINT IF EXISTS user_story_priority_check;
        ALTER TABLE user_story ALTER COLUMN priority TYPE varchar(255) USING (
            CASE priority WHEN 0 THEN 'MUST_HAVE' WHEN 1 THEN 'SHOULD_HAVE'
                          WHEN 2 THEN 'COULD_HAVE' WHEN 3 THEN 'WONT_HAVE' END);
        ALTER TABLE user_story ADD CONSTRAINT user_story_priority_check
            CHECK (priority IN ('MUST_HAVE', 'SHOULD_HAVE', 'COULD_HAVE', 'WONT_HAVE'));
    END IF;
END $$;
