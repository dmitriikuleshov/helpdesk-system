-- Подробная информация о тикетах.
-- Это представление объединяет основные атрибуты тикета,
-- имена клиента и агента, количество комментариев и другую полезную информацию.

CREATE OR REPLACE VIEW v_ticket_summary AS
SELECT
    t.ticket_id,
    t.subject,
    t.description,
    t.created_at,
    t.updated_at,
    t.closed_at,
    -- Информация о клиенте
    t.customer_id,
    c_user.email AS customer_email,
    c_user.first_name  AS customer_first_name,
    c_user.last_name   AS customer_last_name,
    CONCAT(c_user.first_name, ' ', c_user.last_name) AS customer_full_name,
    -- Информация об агенте
    t.assigned_agent_id,
    a_user.email AS agent_email,
    a_user.first_name  AS agent_first_name,
    a_user.last_name   AS agent_last_name,
    CONCAT(a_user.first_name, ' ', a_user.last_name) AS agent_full_name,
    -- Статус и приоритет
    ts.status_id,
    ts.status_name,
    tp.priority_id,
    tp.priority_name,
    tp.priority_level,
    -- Категория
    cat.category_id,
    cat.category_name,
    -- Статистика
    COUNT(DISTINCT com.comment_id) AS comment_count,
    COUNT(DISTINCT th.history_id) AS history_entry_count,
    -- Вычисляемые поля
    CASE 
        WHEN ts.status_name IN ('resolved', 'closed') THEN TRUE
        ELSE FALSE
    END AS is_closed,
    CASE 
        WHEN t.closed_at IS NOT NULL THEN EXTRACT(EPOCH FROM (t.closed_at - t.created_at)) / 3600
        ELSE NULL
    END AS resolution_time_hours,
    CASE 
        WHEN t.assigned_agent_id IS NULL THEN TRUE
        ELSE FALSE
    END AS is_unassigned
FROM tickets t
JOIN users c_user ON t.customer_id = c_user.user_id
LEFT JOIN users a_user ON t.assigned_agent_id = a_user.user_id
JOIN ticket_statuses ts ON t.status_id = ts.status_id
JOIN ticket_priorities tp ON t.priority_id = tp.priority_id
JOIN categories cat ON t.category_id = cat.category_id
LEFT JOIN comments com ON t.ticket_id = com.ticket_id AND com.is_internal = FALSE
LEFT JOIN ticket_history th ON t.ticket_id = th.ticket_id
GROUP BY
    t.ticket_id,
    t.subject,
    t.description,
    t.created_at,
    t.updated_at,
    t.closed_at,
    t.customer_id,
    c_user.email,
    c_user.first_name,
    c_user.last_name,
    t.assigned_agent_id,
    a_user.email,
    a_user.first_name,
    a_user.last_name,
    ts.status_id,
    ts.status_name,
    tp.priority_id,
    tp.priority_name,
    tp.priority_level,
    cat.category_id,
    cat.category_name;

-- Usage example: selecting all open tickets with the number of comments.
-- SELECT *
-- FROM v_ticket_summary
-- WHERE status_name = 'open'
-- ORDER BY created_at DESC;

-- Статистика агентов.
-- Цель представления - показать нагрузку и результаты работы агентов:
-- сколько тикетов назначено, сколько завершено, среднее время решения и т.д.

CREATE OR REPLACE VIEW v_agent_stats AS
SELECT
    u.user_id AS agent_id,
    u.email AS agent_email,
    u.first_name,
    u.last_name,
    CONCAT(u.first_name, ' ', u.last_name) AS agent_full_name,
    u.is_active AS agent_is_active,
    -- Общая статистика
    COUNT(t.ticket_id) AS total_assigned_tickets,
    COUNT(t.ticket_id) FILTER (WHERE ts.status_name IN ('resolved', 'closed')) AS completed_tickets,
    COUNT(t.ticket_id) FILTER (WHERE ts.status_name IN ('open', 'in_progress', 'on_hold')) AS open_tickets,
    COUNT(t.ticket_id) FILTER (WHERE ts.status_name = 'open') AS new_tickets,
    COUNT(t.ticket_id) FILTER (WHERE ts.status_name = 'in_progress') AS in_progress_tickets,
    COUNT(t.ticket_id) FILTER (WHERE ts.status_name = 'on_hold') AS on_hold_tickets,
    COUNT(t.ticket_id) FILTER (WHERE ts.status_name = 'resolved') AS resolved_tickets,
    COUNT(t.ticket_id) FILTER (WHERE ts.status_name = 'closed') AS closed_tickets,
    -- Статистика по приоритетам
    COUNT(t.ticket_id) FILTER (WHERE tp.priority_name = 'critical') AS critical_tickets,
    COUNT(t.ticket_id) FILTER (WHERE tp.priority_name = 'high') AS high_tickets,
    COUNT(t.ticket_id) FILTER (WHERE tp.priority_name = 'medium') AS medium_tickets,
    COUNT(t.ticket_id) FILTER (WHERE tp.priority_name = 'low') AS low_tickets,
    -- Временные метрики
    AVG(EXTRACT(EPOCH FROM (t.closed_at - t.created_at)) / 3600) FILTER (WHERE t.closed_at IS NOT NULL) AS avg_resolution_time_hours,
    MIN(EXTRACT(EPOCH FROM (t.closed_at - t.created_at)) / 3600) FILTER (WHERE t.closed_at IS NOT NULL) AS min_resolution_time_hours,
    MAX(EXTRACT(EPOCH FROM (t.closed_at - t.created_at)) / 3600) FILTER (WHERE t.closed_at IS NOT NULL) AS max_resolution_time_hours,
    -- Процент завершенных тикетов
    CASE 
        WHEN COUNT(t.ticket_id) > 0 THEN 
            ROUND(100.0 * COUNT(t.ticket_id) FILTER (WHERE ts.status_name IN ('resolved', 'closed')) / COUNT(t.ticket_id), 2)
        ELSE 0
    END AS completion_percentage
FROM users u
LEFT JOIN tickets t ON u.user_id = t.assigned_agent_id
LEFT JOIN ticket_statuses ts ON t.status_id = ts.status_id
LEFT JOIN ticket_priorities tp ON t.priority_id = tp.priority_id
WHERE u.role_id = (SELECT role_id FROM roles WHERE role_name = 'agent')
GROUP BY u.user_id, u.email, u.first_name, u.last_name, u.is_active;


-- Usage example: selecting agents sorted by the number of completed tickets.

-- SELECT *
-- FROM v_agent_stats
-- ORDER BY completed_tickets DESC, total_assigned_tickets DESC;


-- Сводка по категориям тикетов.
-- Это представление агрегирует тикеты по категориям, подсчитывает их количество,
-- средний приоритет и другую статистику.

CREATE OR REPLACE VIEW v_category_ticket_stats AS
SELECT
    c.category_id,
    c.category_name,
    -- Общая статистика
    COUNT(t.ticket_id) AS ticket_count,
    COUNT(t.ticket_id) FILTER (WHERE ts.status_name IN ('resolved', 'closed')) AS completed_tickets,
    COUNT(t.ticket_id) FILTER (WHERE ts.status_name IN ('open', 'in_progress', 'on_hold')) AS open_tickets,
    -- Статистика по статусам
    COUNT(t.ticket_id) FILTER (WHERE ts.status_name = 'open') AS open_status_count,
    COUNT(t.ticket_id) FILTER (WHERE ts.status_name = 'in_progress') AS in_progress_status_count,
    COUNT(t.ticket_id) FILTER (WHERE ts.status_name = 'on_hold') AS on_hold_status_count,
    COUNT(t.ticket_id) FILTER (WHERE ts.status_name = 'resolved') AS resolved_status_count,
    COUNT(t.ticket_id) FILTER (WHERE ts.status_name = 'closed') AS closed_status_count,
    -- Статистика по приоритетам
    COUNT(t.ticket_id) FILTER (WHERE tp.priority_name = 'critical') AS critical_count,
    COUNT(t.ticket_id) FILTER (WHERE tp.priority_name = 'high') AS high_count,
    COUNT(t.ticket_id) FILTER (WHERE tp.priority_name = 'medium') AS medium_count,
    COUNT(t.ticket_id) FILTER (WHERE tp.priority_name = 'low') AS low_count,
    -- Средние значения
    AVG(tp.priority_level::NUMERIC) AS avg_priority_level,
    AVG(EXTRACT(EPOCH FROM (t.closed_at - t.created_at)) / 3600) FILTER (WHERE t.closed_at IS NOT NULL) AS avg_resolution_time_hours,
    -- Процент завершенных
    CASE 
        WHEN COUNT(t.ticket_id) > 0 THEN 
            ROUND(100.0 * COUNT(t.ticket_id) FILTER (WHERE ts.status_name IN ('resolved', 'closed')) / COUNT(t.ticket_id), 2)
        ELSE 0
    END AS completion_percentage
FROM categories c
LEFT JOIN tickets t ON c.category_id = t.category_id
LEFT JOIN ticket_statuses ts ON t.status_id = ts.status_id
LEFT JOIN ticket_priorities tp ON t.priority_id = tp.priority_id
GROUP BY c.category_id, c.category_name;

-- Usage example: selecting categories with at least one ticket,
-- sorted by average priority.
-- SELECT *
-- FROM v_category_ticket_stats
-- WHERE ticket_count > 0
-- ORDER BY avg_priority_level DESC, ticket_count DESC;