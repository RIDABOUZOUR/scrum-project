-- At most one ACTIVE sprint per project, enforced by the database (the service checks it too,
-- but two concurrent "start" requests could both pass that check).
--
-- Before the sprint state machine existed, PUT could set any sprint to ACTIVE, so older data may
-- violate the rule. In that case the migration stops with the list of projects to fix by hand
-- (complete the extra sprints), instead of picking which sprint to keep.

DO $$
DECLARE
    offenders text;
BEGIN
    SELECT string_agg(project_id::text, ', ') INTO offenders
    FROM (SELECT project_id FROM sprint WHERE status = 'ACTIVE'
          GROUP BY project_id HAVING count(*) > 1) duplicates;

    IF offenders IS NOT NULL THEN
        RAISE EXCEPTION 'Projects with more than one ACTIVE sprint: %. '
            'Set all but one of their sprints to COMPLETED, then restart the backend.', offenders;
    END IF;
END $$;

CREATE UNIQUE INDEX IF NOT EXISTS uk_sprint_one_active_per_project
    ON sprint (project_id)
    WHERE status = 'ACTIVE';
