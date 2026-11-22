-- A PUT without "status" used to set user_story.status / task.status to NULL (the update mappers
-- copied null values). Such rows disappeared from the sprint board. Put them back to TODO, then
-- make the columns mandatory so that it cannot happen again.

UPDATE user_story SET status = 'TODO' WHERE status IS NULL;
ALTER TABLE user_story ALTER COLUMN status SET DEFAULT 'TODO';
ALTER TABLE user_story ALTER COLUMN status SET NOT NULL;

UPDATE task SET status = 'TODO' WHERE status IS NULL;
ALTER TABLE task ALTER COLUMN status SET DEFAULT 'TODO';
ALTER TABLE task ALTER COLUMN status SET NOT NULL;
