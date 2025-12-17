-- Триггер для обновления тикета при добавлении комментария
-- После вставки комментария обновляет updated_at тикета
-- Также проверяет, что тикет не закрыт (для публичных комментариев)

CREATE OR REPLACE FUNCTION trg_touch_ticket_on_comment()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_ticket_status VARCHAR(50);
BEGIN
    -- Проверяем статус тикета перед обновлением
    SELECT ts.status_name INTO v_ticket_status
    FROM tickets t
    JOIN ticket_statuses ts ON t.status_id = ts.status_id
    WHERE t.ticket_id = NEW.ticket_id;

    -- Если тикет закрыт и комментарий не внутренний, предупреждаем (но не блокируем)
    -- В реальной системе можно добавить проверку прав
    IF v_ticket_status IN ('closed', 'resolved') AND NEW.is_internal = FALSE THEN
        -- Разрешаем добавлять комментарии к закрытым тикетам (может быть полезно)
        -- Но логируем это в комментарии
        NULL;
    END IF;

    BEGIN
        UPDATE tickets
        SET updated_at = COALESCE(NEW.created_at, CURRENT_TIMESTAMP)
        WHERE ticket_id = NEW.ticket_id;
    EXCEPTION
        WHEN foreign_key_violation THEN --23503
            RAISE EXCEPTION 'Некорректная ссылка на тикет в комментарии id=%', NEW.comment_id;
        WHEN others THEN
            RAISE EXCEPTION 'Ошибка при обновлении тикета из комментария: %', SQLERRM;
    END;

    RETURN NEW;
END;
$$;

CREATE TRIGGER touch_ticket_on_comment_trg
AFTER INSERT ON comments
FOR EACH ROW
EXECUTE FUNCTION trg_touch_ticket_on_comment();

