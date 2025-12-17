-- Триггер для валидации прав на создание внутренних комментариев
-- Не дает оставлять внутренние комментарии пользователям, которые не являются агентами или админами

CREATE OR REPLACE FUNCTION trg_check_internal_comment_role()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_role_name VARCHAR(50);
BEGIN
    IF NEW.is_internal THEN
        SELECT r.role_name
        INTO v_role_name
        FROM users u
        JOIN roles r ON u.role_id = r.role_id
        WHERE u.user_id = NEW.user_id;

        IF v_role_name IS NULL THEN
            RAISE EXCEPTION USING
                ERRCODE = '23503',  -- foreign_key_violation
                MESSAGE = 'Пользователь id=' || NEW.user_id || ' не найден';
        ELSIF v_role_name NOT IN ('agent', 'admin') THEN
            RAISE EXCEPTION USING
                ERRCODE = '23514',  -- check_constraint_violation (для бизнес-логических ограничений)
                MESSAGE = 'Пользователь id=' || NEW.user_id || ' не может создавать внутренние комментарии';
        END IF;
    END IF;

    RETURN NEW;
END;
$$;

CREATE TRIGGER check_internal_comment_role_trg
BEFORE INSERT ON comments
FOR EACH ROW
EXECUTE FUNCTION trg_check_internal_comment_role();

