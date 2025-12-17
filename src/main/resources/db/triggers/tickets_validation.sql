-- Триггер для валидации ролей при создании и обновлении тикетов
-- Гарантирует, что customer_id ссылается на активного клиента
-- и assigned_agent_id ссылается на агента (если указан)

CREATE OR REPLACE FUNCTION trg_check_ticket_roles()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_customer_role  VARCHAR(50);
    v_customer_active BOOLEAN;
    v_agent_role     VARCHAR(50);
BEGIN
    -- проверка клиента
    SELECT r.role_name, u.is_active
    INTO v_customer_role, v_customer_active
    FROM users u
    JOIN roles r ON u.role_id = r.role_id
    WHERE u.user_id = NEW.customer_id;

    IF v_customer_role IS NULL THEN
        RAISE EXCEPTION 'Клиент с id=% не найден', NEW.customer_id;
    ELSIF v_customer_role <> 'customer' THEN
        RAISE EXCEPTION 'Пользователь id=% не является клиентом', NEW.customer_id;
    ELSIF v_customer_active IS FALSE THEN
        RAISE EXCEPTION 'Клиент id=% деактивирован и не может создавать тикеты', NEW.customer_id;
    END IF;

    -- проверка агента, если он указан
    IF NEW.assigned_agent_id IS NOT NULL THEN
        SELECT r.role_name
        INTO v_agent_role
        FROM users u
        JOIN roles r ON u.role_id = r.role_id
        WHERE u.user_id = NEW.assigned_agent_id;

        IF v_agent_role IS NULL THEN
            RAISE EXCEPTION 'Агент с id=% не найден', NEW.assigned_agent_id;
        ELSIF v_agent_role <> 'agent' THEN
            RAISE EXCEPTION 'Пользователь id=% не является агентом', NEW.assigned_agent_id;
        END IF;
    END IF;

    RETURN NEW;
END;
$$;

CREATE TRIGGER check_ticket_roles_trg
BEFORE INSERT OR UPDATE ON tickets
FOR EACH ROW
EXECUTE FUNCTION trg_check_ticket_roles();

