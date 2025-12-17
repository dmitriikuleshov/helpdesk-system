-- Триггеры для логирования истории изменений тикетов
-- Автоматически создают записи в ticket_history при:
-- - создании тикета
-- - изменении статуса тикета
-- - изменении назначенного агента

-- Триггер для логирования создания тикета
CREATE OR REPLACE FUNCTION trg_log_ticket_creation()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_status_name VARCHAR(50);
BEGIN
    -- Получаем имя статуса для комментария
    SELECT status_name INTO v_status_name
    FROM ticket_statuses WHERE status_id = NEW.status_id;

    -- Создаем запись в истории при создании тикета
    -- changed_by_user_id: если есть агент, то агент, иначе клиент (кто создал тикет)
    INSERT INTO ticket_history (
        ticket_id,
        changed_by_user_id,
        old_status_id,
        new_status_id,
        old_agent_id,
        new_agent_id,
        comment,
        changed_at
    )
    VALUES (
        NEW.ticket_id,
        COALESCE(NEW.assigned_agent_id, NEW.customer_id),
        NULL,
        NEW.status_id,
        NULL,
        NEW.assigned_agent_id,
        'Тикет создан со статусом ' || COALESCE(v_status_name, 'NULL'),
        CURRENT_TIMESTAMP
    );

    RETURN NEW;
END;
$$;

CREATE TRIGGER log_ticket_creation_trg
AFTER INSERT ON tickets
FOR EACH ROW
EXECUTE FUNCTION trg_log_ticket_creation();

-- Триггер для логирования изменения статуса тикета
CREATE OR REPLACE FUNCTION trg_log_status_change()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_changed_by_user_id INT;
    v_old_status_name VARCHAR(50);
    v_new_status_name VARCHAR(50);
BEGIN
    -- Если статус изменился, создаем запись в истории
    IF (OLD.status_id IS DISTINCT FROM NEW.status_id) THEN
        -- Получаем имена статусов для комментария
        SELECT status_name INTO v_old_status_name
        FROM ticket_statuses WHERE status_id = OLD.status_id;
        
        SELECT status_name INTO v_new_status_name
        FROM ticket_statuses WHERE status_id = NEW.status_id;

        -- Определяем, кто изменил статус:
        -- Приоритет: assigned_agent_id (если есть), иначе customer_id
        v_changed_by_user_id := COALESCE(NEW.assigned_agent_id, OLD.assigned_agent_id, NEW.customer_id, OLD.customer_id);

        -- Создаем запись в истории
        INSERT INTO ticket_history (
            ticket_id,
            changed_by_user_id,
            old_status_id,
            new_status_id,
            old_agent_id,
            new_agent_id,
            comment,
            changed_at
        )
        VALUES (
            NEW.ticket_id,
            v_changed_by_user_id,
            OLD.status_id,
            NEW.status_id,
            OLD.assigned_agent_id,
            NEW.assigned_agent_id,
            'Статус изменен с ' || COALESCE(v_old_status_name, 'NULL') || ' на ' || COALESCE(v_new_status_name, 'NULL'),
            CURRENT_TIMESTAMP
        );
    END IF;

    RETURN NEW;
END;
$$;

CREATE TRIGGER log_status_change_trg
AFTER UPDATE ON tickets
FOR EACH ROW
WHEN (OLD.status_id IS DISTINCT FROM NEW.status_id)
EXECUTE FUNCTION trg_log_status_change();

-- Триггер для логирования изменения назначенного агента в тикете
CREATE OR REPLACE FUNCTION trg_log_agent_change()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_changed_by_user_id INT;
    v_current_status_id INT;
    v_old_agent_name VARCHAR(255);
    v_new_agent_name VARCHAR(255);
BEGIN
    -- Если агент изменился, создаем запись в истории
    IF (OLD.assigned_agent_id IS DISTINCT FROM NEW.assigned_agent_id) THEN
        -- Используем текущий статус из NEW (не нужен дополнительный SELECT)
        v_current_status_id := NEW.status_id;

        -- Получаем имена агентов для комментария (оптимизировано)
        IF OLD.assigned_agent_id IS NOT NULL THEN
            SELECT CONCAT(first_name, ' ', last_name) INTO v_old_agent_name
            FROM users WHERE user_id = OLD.assigned_agent_id;
        END IF;

        IF NEW.assigned_agent_id IS NOT NULL THEN
            SELECT CONCAT(first_name, ' ', last_name) INTO v_new_agent_name
            FROM users WHERE user_id = NEW.assigned_agent_id;
        END IF;

        -- Пытаемся определить, кто изменил агента
        -- Здесь используем customer_id как fallback (клиент создал тикет, но агент может быть назначен админом)
        v_changed_by_user_id := COALESCE(NEW.customer_id, OLD.customer_id);

        -- Создаем запись в истории
        INSERT INTO ticket_history (
            ticket_id,
            changed_by_user_id,
            old_status_id,
            new_status_id,
            old_agent_id,
            new_agent_id,
            comment,
            changed_at
        )
        VALUES (
            NEW.ticket_id,
            v_changed_by_user_id,
            v_current_status_id,
            v_current_status_id,
            OLD.assigned_agent_id,
            NEW.assigned_agent_id,
            CASE
                WHEN OLD.assigned_agent_id IS NULL THEN 'Агент назначен: ' || COALESCE(v_new_agent_name, 'ID ' || NEW.assigned_agent_id::TEXT)
                WHEN NEW.assigned_agent_id IS NULL THEN 'Агент снят с тикета' || CASE WHEN v_old_agent_name IS NOT NULL THEN ' (был: ' || v_old_agent_name || ')' ELSE '' END
                ELSE 'Агент изменен с ' || COALESCE(v_old_agent_name, 'ID ' || OLD.assigned_agent_id::TEXT) ||
                     ' на ' || COALESCE(v_new_agent_name, 'ID ' || NEW.assigned_agent_id::TEXT)
            END,
            CURRENT_TIMESTAMP
        );
    END IF;

    RETURN NEW;
END;
$$;

CREATE TRIGGER log_agent_change_trg
AFTER UPDATE ON tickets
FOR EACH ROW
WHEN (OLD.assigned_agent_id IS DISTINCT FROM NEW.assigned_agent_id)
EXECUTE FUNCTION trg_log_agent_change();

