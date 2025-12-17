-- Триггер для автоматического обновления временных меток тикетов
-- Обновляет updated_at при любом изменении заявки
-- Выставляет closed_at, когда статус становится resolved/closed
-- Очищает closed_at, если тикет переводится из закрытого статуса обратно в открытый

CREATE OR REPLACE FUNCTION trg_auto_update_ticket_timestamps()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_new_status_name VARCHAR(50);
    v_old_status_name VARCHAR(50);
BEGIN
    -- updated_at всегда = сейчас
    NEW.updated_at := CURRENT_TIMESTAMP;

    -- Получаем имена статусов
    SELECT status_name INTO v_new_status_name
    FROM ticket_statuses
    WHERE status_id = NEW.status_id;

    SELECT status_name INTO v_old_status_name
    FROM ticket_statuses
    WHERE status_id = OLD.status_id;

    -- Если статус изменился на resolved/closed и closed_at не проставлен, то проставляем
    IF v_new_status_name IN ('resolved', 'closed')
       AND NEW.closed_at IS NULL
       AND (OLD.status_id IS NULL OR v_old_status_name NOT IN ('resolved', 'closed')) THEN
        NEW.closed_at := CURRENT_TIMESTAMP;
    END IF;

    -- Если статус изменился с закрытого на открытый, очищаем closed_at
    IF v_old_status_name IN ('resolved', 'closed')
       AND v_new_status_name NOT IN ('resolved', 'closed')
       AND NEW.closed_at IS NOT NULL THEN
        NEW.closed_at := NULL;
    END IF;

    -- Запрещаем убирать дату закрытия, если статус остался закрытым
    IF OLD.closed_at IS NOT NULL
       AND NEW.closed_at IS NULL
       AND v_new_status_name IN ('resolved', 'closed') THEN
        RAISE EXCEPTION 'Нельзя очистить поле closed_at для тикета в закрытом статусе (id=%)',
                        NEW.ticket_id;
    END IF;

    RETURN NEW;
END;
$$;

CREATE TRIGGER auto_update_ticket_timestamps_trg
BEFORE UPDATE ON tickets
FOR EACH ROW
EXECUTE FUNCTION trg_auto_update_ticket_timestamps();

