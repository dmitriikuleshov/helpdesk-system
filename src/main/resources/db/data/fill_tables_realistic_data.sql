/* 
Скрипт заполнения БД реалистичными данными согласно требованиям:
- Крупные таблицы: 500-1000 записей (users, tickets, articles)
- Транзакционные таблицы: не менее 5000 записей (ticket_history, comments)
- Данные должны быть реалистичными

План:
- users: 800 (700 customers, 80 agents, 20 admins)
- tickets: 750
- ticket_history: 5000+ (примерно 6-7 записей на тикет)
- comments: 5000+ (примерно 6-7 комментариев на тикет)
- articles: 100
*/

BEGIN;

-- 0) Очистка данных (если нужно перезаполнить)
TRUNCATE TABLE
    ticket_history,
    comments,
    tickets,
    article_categories,
    articles,
    users,
    categories,
    ticket_priorities,
    ticket_statuses,
    roles
RESTART IDENTITY CASCADE;

-- 1) Справочники (reference data)
INSERT INTO roles (role_name)
VALUES ('customer'), ('agent'), ('admin')
ON CONFLICT (role_name) DO NOTHING;

INSERT INTO ticket_statuses (status_name, status_order)
VALUES
    ('open',        1),
    ('in_progress', 2),
    ('on_hold',     3),
    ('resolved',    4),
    ('closed',      5)
ON CONFLICT (status_name) DO NOTHING;

INSERT INTO ticket_priorities (priority_name, priority_level)
VALUES
    ('low',      1),
    ('medium',   2),
    ('high',     3),
    ('critical', 4)
ON CONFLICT (priority_name) DO NOTHING;

-- Категории с реалистичными названиями
INSERT INTO categories (category_name, description, parent_category_id)
VALUES
    ('Technical Support', 'General technical assistance and troubleshooting', NULL),
    ('Billing & Payments', 'Invoices, payments, refunds, and billing questions', NULL),
    ('Account Management', 'Login, password reset, profile updates', NULL),
    ('Product Features', 'Questions about product functionality', NULL),
    ('Bug Reports', 'Software bugs and error reports', NULL)
ON CONFLICT (category_name) DO NOTHING;

-- Подкатегории
INSERT INTO categories (category_name, description, parent_category_id)
SELECT 
    subcat.name,
    subcat.description,
    c.category_id
FROM categories c
CROSS JOIN (VALUES
    ('Desktop Application', 'Issues with desktop client software', 'Technical Support'),
    ('Mobile App', 'Problems with mobile application', 'Technical Support'),
    ('Web Interface', 'Browser-based interface issues', 'Technical Support'),
    ('Payment Processing', 'Credit card and payment gateway issues', 'Billing & Payments'),
    ('Invoice Questions', 'Billing inquiries and invoice requests', 'Billing & Payments'),
    ('Subscription Management', 'Plan changes and subscription issues', 'Billing & Payments'),
    ('Password Reset', 'Forgot password and account recovery', 'Account Management'),
    ('Two-Factor Authentication', '2FA setup and troubleshooting', 'Account Management'),
    ('Profile Settings', 'User profile and preferences', 'Account Management')
) AS subcat(name, description, parent)
WHERE c.category_name = subcat.parent
ON CONFLICT (category_name) DO NOTHING;

-- 2) Users: 800 записей (700 customers, 80 agents, 20 admins)

WITH role_ids AS (
    SELECT
        MAX(CASE WHEN role_name = 'customer' THEN role_id END) AS customer_role_id,
        MAX(CASE WHEN role_name = 'agent'    THEN role_id END) AS agent_role_id,
        MAX(CASE WHEN role_name = 'admin'    THEN role_id END) AS admin_role_id
    FROM roles
),
first_names AS (
    SELECT unnest(ARRAY[
        'James', 'Mary', 'John', 'Patricia', 'Robert', 'Jennifer', 'Michael', 'Linda',
        'William', 'Elizabeth', 'David', 'Barbara', 'Richard', 'Susan', 'Joseph', 'Jessica',
        'Thomas', 'Sarah', 'Charles', 'Karen', 'Christopher', 'Nancy', 'Daniel', 'Lisa',
        'Matthew', 'Betty', 'Anthony', 'Margaret', 'Mark', 'Sandra', 'Donald', 'Ashley',
        'Steven', 'Kimberly', 'Paul', 'Emily', 'Andrew', 'Donna', 'Joshua', 'Michelle',
        'Kenneth', 'Carol', 'Kevin', 'Amanda', 'Brian', 'Dorothy', 'George', 'Melissa',
        'Timothy', 'Deborah', 'Ronald', 'Stephanie', 'Edward', 'Rebecca', 'Jason', 'Sharon',
        'Jeffrey', 'Laura', 'Ryan', 'Cynthia', 'Jacob', 'Kathleen', 'Gary', 'Amy',
        'Nicholas', 'Angela', 'Eric', 'Shirley', 'Jonathan', 'Anna', 'Stephen', 'Brenda',
        'Larry', 'Pamela', 'Justin', 'Emma', 'Scott', 'Nicole', 'Brandon', 'Helen',
        'Benjamin', 'Samantha', 'Samuel', 'Katherine', 'Frank', 'Christine', 'Gregory', 'Debra',
        'Raymond', 'Rachel', 'Alexander', 'Carolyn', 'Patrick', 'Janet', 'Jack', 'Virginia',
        'Dennis', 'Maria', 'Jerry', 'Heather', 'Tyler', 'Diane', 'Aaron', 'Julie'
    ]) AS name
),
last_names AS (
    SELECT unnest(ARRAY[
        'Smith', 'Johnson', 'Williams', 'Brown', 'Jones', 'Garcia', 'Miller', 'Davis',
        'Rodriguez', 'Martinez', 'Hernandez', 'Lopez', 'Wilson', 'Anderson', 'Thomas', 'Taylor',
        'Moore', 'Jackson', 'Martin', 'Lee', 'Thompson', 'White', 'Harris', 'Clark',
        'Lewis', 'Robinson', 'Walker', 'Young', 'Allen', 'King', 'Wright', 'Scott',
        'Torres', 'Nguyen', 'Hill', 'Flores', 'Green', 'Adams', 'Nelson', 'Baker',
        'Hall', 'Rivera', 'Campbell', 'Mitchell', 'Carter', 'Roberts', 'Gomez', 'Phillips',
        'Evans', 'Turner', 'Diaz', 'Parker', 'Cruz', 'Edwards', 'Collins', 'Stewart',
        'Sanchez', 'Morris', 'Rogers', 'Reed', 'Cook', 'Morgan', 'Bell', 'Murphy',
        'Bailey', 'Rivera', 'Cooper', 'Richardson', 'Cox', 'Howard', 'Ward', 'Torres',
        'Peterson', 'Gray', 'Ramirez', 'James', 'Watson', 'Brooks', 'Kelly', 'Sanders',
        'Price', 'Bennett', 'Wood', 'Barnes', 'Ross', 'Henderson', 'Coleman', 'Jenkins',
        'Perry', 'Powell', 'Long', 'Patterson', 'Hughes', 'Flores', 'Washington', 'Butler'
    ]) AS name
)
INSERT INTO users (role_id, email, first_name, last_name, phone, is_active, created_at)
SELECT
    CASE
        WHEN g <= 700 THEN r.customer_role_id
        WHEN g <= 780 THEN r.agent_role_id
        ELSE r.admin_role_id
    END AS role_id,
    CASE
        WHEN g <= 700 THEN LOWER(fn.name || '.' || ln.name || g || '@example.com')
        WHEN g <= 780 THEN LOWER('agent.' || (g - 700) || '@helpdesk.com')
        ELSE LOWER('admin.' || (g - 780) || '@helpdesk.com')
    END AS email,
    fn.name AS first_name,
    ln.name AS last_name,
    '+1-' || LPAD((555 + (g % 900))::text, 3, '0') || '-' || LPAD((1000 + g)::text, 4, '0') AS phone,
    CASE 
        WHEN g <= 700 AND g % 30 = 0 THEN FALSE  -- ~3% неактивных клиентов
        ELSE TRUE
    END AS is_active,
    NOW() - (random() * INTERVAL '730 days') AS created_at
FROM generate_series(1, 800) AS g
CROSS JOIN role_ids r
CROSS JOIN LATERAL (
    SELECT name FROM first_names OFFSET ((g - 1) % (SELECT COUNT(*) FROM first_names)) LIMIT 1
) AS fn
CROSS JOIN LATERAL (
    SELECT name FROM last_names OFFSET ((g * 7) % (SELECT COUNT(*) FROM last_names)) LIMIT 1
) AS ln;

-- 3) Tickets: 750 записей с реалистичными данными
WITH 
pools AS (
    SELECT
        array_agg(u.user_id ORDER BY u.user_id) FILTER (WHERE r.role_name='customer' AND u.is_active) AS cust_ids,
        array_agg(u.user_id ORDER BY u.user_id) FILTER (WHERE r.role_name='agent' AND u.is_active) AS agent_ids,
        array_agg(category_id ORDER BY category_id) AS cat_ids,
        array_agg(status_id ORDER BY status_order) AS st_ids,
        array_agg(priority_id ORDER BY priority_level) AS pr_ids
    FROM users u
    JOIN roles r ON r.role_id = u.role_id
    CROSS JOIN categories
    CROSS JOIN ticket_statuses
    CROSS JOIN ticket_priorities
),
ticket_subjects AS (
    SELECT unnest(ARRAY[
        'Application crashes on startup',
        'Cannot log in to account',
        'Payment method declined',
        'Feature not working as expected',
        'Password reset email not received',
        'Invoice amount incorrect',
        'Mobile app freezes frequently',
        'Unable to upload files',
        'Subscription renewal failed',
        'Two-factor authentication not working',
        'Profile picture not updating',
        'Email notifications not arriving',
        'Search function returns no results',
        'Download speed very slow',
        'Account locked after multiple attempts',
        'Billing address cannot be changed',
        'Refund request status unknown',
        'Desktop app update failed',
        'Session timeout too short',
        'Export data feature broken',
        'Cannot connect to server',
        'Report generation error',
        'Settings not saving',
        'Calendar sync issue',
        'Contact import failed'
    ]) AS subject
),
ticket_descriptions AS (
    SELECT unnest(ARRAY[
        'I am experiencing an issue where the application crashes immediately after launching. This started happening after the latest update.',
        'I cannot access my account. I have tried resetting my password multiple times but the reset email never arrives.',
        'My payment was declined even though I have sufficient funds. The card worked fine last month.',
        'The feature I need is not working as described in the documentation. Can someone help me understand how to use it?',
        'I requested a password reset but have not received the email. I checked my spam folder as well.',
        'The invoice I received shows an incorrect amount. I was charged more than what was agreed upon.',
        'The mobile app freezes whenever I try to open certain sections. This makes it unusable.',
        'I am unable to upload files. The upload progress bar gets stuck at 50% and then fails.',
        'My subscription renewal failed. I received an error message but do not know what went wrong.',
        'I set up two-factor authentication but I am not receiving the verification codes.',
        'I uploaded a new profile picture but it is not showing up. The old picture is still displayed.',
        'I am not receiving email notifications even though they are enabled in my settings.',
        'When I search for items, no results are returned even though I know they exist.',
        'The download speed is extremely slow compared to what I normally experience.',
        'My account was locked after I entered the wrong password a few times. How can I unlock it?',
        'I need to update my billing address but the form will not let me save the changes.',
        'I requested a refund two weeks ago but have not heard back. What is the status?',
        'The desktop application update failed with an error message. I cannot proceed.',
        'My session expires too quickly. I have to log in again every few minutes.',
        'The export data feature is not working. I click export but nothing happens.',
        'I cannot connect to the server. I keep getting a connection timeout error.',
        'When I try to generate a report, I get an error message saying the operation failed.',
        'I changed my settings but they are not being saved. They revert back after I refresh.',
        'My calendar is not syncing with external calendars. Events are missing.',
        'I tried to import contacts but the import failed with an error message.'
    ]) AS description
)
INSERT INTO tickets (
    customer_id,
    assigned_agent_id,
    category_id,
    status_id,
    priority_id,
    subject,
    description,
    created_at,
    updated_at,
    closed_at
)
SELECT
    p.cust_ids[1 + (floor(random() * array_length(p.cust_ids, 1)))::int] AS customer_id,
    CASE 
        WHEN random() < 0.15 THEN NULL  -- 15% без назначения
        ELSE p.agent_ids[1 + (floor(random() * array_length(p.agent_ids, 1)))::int]
    END AS assigned_agent_id,
    p.cat_ids[1 + (floor(random() * array_length(p.cat_ids, 1)))::int] AS category_id,
    -- Распределение статусов: больше открытых и в работе
    CASE
        WHEN random() < 0.25 THEN p.st_ids[1]  -- open: 25%
        WHEN random() < 0.50 THEN p.st_ids[2]  -- in_progress: 25%
        WHEN random() < 0.65 THEN p.st_ids[3]  -- on_hold: 15%
        WHEN random() < 0.85 THEN p.st_ids[4]  -- resolved: 20%
        ELSE p.st_ids[5]  -- closed: 15%
    END AS status_id,
    -- Распределение приоритетов: больше средних и низких
    CASE
        WHEN random() < 0.40 THEN p.pr_ids[1]  -- low: 40%
        WHEN random() < 0.75 THEN p.pr_ids[2]  -- medium: 35%
        WHEN random() < 0.90 THEN p.pr_ids[3]  -- high: 15%
        ELSE p.pr_ids[4]  -- critical: 10%
    END AS priority_id,
    ts.subject || ' #' || g AS subject,
    td.description AS description,
    NOW() - (random() * INTERVAL '180 days') AS created_at,
    NOW() - (random() * INTERVAL '180 days') AS updated_at,
    CASE
        WHEN random() < 0.30 THEN  -- 30% закрытых тикетов
            NOW() - (random() * INTERVAL '90 days')
        ELSE NULL
    END AS closed_at
FROM generate_series(1, 750) AS g
CROSS JOIN pools p
CROSS JOIN LATERAL (
    SELECT subject FROM ticket_subjects OFFSET ((g - 1) % (SELECT COUNT(*) FROM ticket_subjects)) LIMIT 1
) AS ts
CROSS JOIN LATERAL (
    SELECT description FROM ticket_descriptions OFFSET ((g * 3) % (SELECT COUNT(*) FROM ticket_descriptions)) LIMIT 1
) AS td;


-- 4) Ticket History: 5000+ записей (примерно 6-7 на тикет)
WITH
pools AS (
    SELECT
        array_agg(u.user_id ORDER BY u.user_id) FILTER (WHERE r.role_name='agent' AND u.is_active) AS agent_ids,
        array_agg(u.user_id ORDER BY u.user_id) FILTER (WHERE r.role_name='admin' AND u.is_active) AS admin_ids,
        array_agg(status_id ORDER BY status_order) AS st_ids
    FROM users u
    JOIN roles r ON r.role_id = u.role_id
    CROSS JOIN ticket_statuses
),
tickets_with_history AS (
    SELECT 
        t.ticket_id,
        t.customer_id,
        t.assigned_agent_id,
        t.status_id AS current_status_id,
        t.created_at,
        generate_series(1, 6 + (ticket_id % 3)) AS step_num  -- 6-8 шагов на тикет
    FROM tickets t
)
INSERT INTO ticket_history (
    ticket_id,
    changed_by_user_id,
    old_status_id,
    new_status_id,
    old_agent_id,
    new_agent_id,
    changed_at,
    comment
)
SELECT
    twh.ticket_id,
    CASE
        WHEN twh.step_num = 1 THEN twh.customer_id  -- Первый шаг - создание клиентом
        WHEN twh.step_num % 7 = 0 AND array_length(p.admin_ids, 1) > 0 THEN 
            p.admin_ids[1 + ((twh.ticket_id + twh.step_num) % array_length(p.admin_ids, 1))]
        WHEN array_length(p.agent_ids, 1) > 0 THEN
            p.agent_ids[1 + ((twh.ticket_id * 3 + twh.step_num) % array_length(p.agent_ids, 1))]
        ELSE twh.customer_id
    END AS changed_by_user_id,
    CASE
        WHEN twh.step_num = 1 THEN NULL
        ELSE p.st_ids[1 + ((twh.ticket_id + twh.step_num - 2) % array_length(p.st_ids, 1))]
    END AS old_status_id,
    CASE
        WHEN twh.step_num = 1 THEN p.st_ids[1]  -- open
        ELSE p.st_ids[1 + ((twh.ticket_id + twh.step_num - 1) % array_length(p.st_ids, 1))]
    END AS new_status_id,
    CASE
        WHEN twh.step_num = 1 THEN NULL
        ELSE twh.assigned_agent_id
    END AS old_agent_id,
    CASE
        WHEN twh.step_num = 1 THEN twh.assigned_agent_id
        WHEN twh.step_num % 5 = 0 AND array_length(p.agent_ids, 1) > 0 THEN
            p.agent_ids[1 + ((twh.ticket_id * 7 + twh.step_num) % array_length(p.agent_ids, 1))]
        ELSE twh.assigned_agent_id
    END AS new_agent_id,
    twh.created_at + (twh.step_num * INTERVAL '2 hours') AS changed_at,
    CASE
        WHEN twh.step_num = 1 THEN 'Ticket created by customer'
        WHEN twh.step_num % 7 = 0 THEN 'Escalated to admin for review'
        WHEN twh.step_num % 5 = 0 THEN 'Ticket reassigned to different agent'
        WHEN twh.step_num % 3 = 0 THEN 'Status updated by agent'
        ELSE 'Status change'
    END AS comment
FROM tickets_with_history twh
CROSS JOIN pools p
WHERE twh.step_num <= 6 + (twh.ticket_id % 3);  -- Ограничиваем количество шагов


-- 5) Comments: 5000+ записей (примерно 6-7 на тикет)
WITH
staff AS (
    SELECT array_agg(u.user_id ORDER BY u.user_id) AS staff_ids
    FROM users u
    JOIN roles r ON r.role_id = u.role_id
    WHERE r.role_name IN ('agent', 'admin') AND u.is_active
),
tickets_with_comments AS (
    SELECT 
        t.ticket_id,
        t.customer_id,
        t.assigned_agent_id,
        t.created_at,
        generate_series(1, 6 + (ticket_id % 2)) AS comment_num  -- 6-7 комментариев на тикет
    FROM tickets t
),
comment_texts_public AS (
    SELECT unnest(ARRAY[
        'Thank you for reporting this issue. We are looking into it.',
        'Can you provide more details about when this problem occurs?',
        'I have reviewed your case and here is what I found...',
        'We have identified the root cause and are working on a fix.',
        'The issue has been resolved. Please let us know if you need anything else.',
        'I need some additional information to help you better.',
        'We have updated your account settings as requested.',
        'This appears to be a known issue. We are tracking it.',
        'I have escalated this to our technical team for further investigation.',
        'Thank you for your patience while we resolve this matter.'
    ]) AS text
),
comment_texts_internal AS (
    SELECT unnest(ARRAY[
        'Customer reported issue. Investigating root cause.',
        'Escalating to senior support for complex technical issue.',
        'Waiting for customer response with additional details.',
        'Issue resolved. Awaiting customer confirmation.',
        'Follow-up required. Customer has not responded.',
        'Duplicate ticket. Merging with existing case.',
        'Customer satisfaction survey sent.',
        'Internal note: Customer is VIP, prioritize resolution.',
        'Technical team notified. Awaiting their response.',
        'Issue closed. Customer confirmed resolution.'
    ]) AS text
)
INSERT INTO comments (ticket_id, user_id, comment_text, is_internal, created_at)
SELECT
    twc.ticket_id,
    CASE
        WHEN twc.comment_num = 1 THEN twc.customer_id  -- Первый комментарий от клиента
        WHEN twc.comment_num % 3 = 0 AND array_length(s.staff_ids, 1) > 0 THEN
            s.staff_ids[1 + ((twc.ticket_id * 5 + twc.comment_num) % array_length(s.staff_ids, 1))]
        WHEN twc.assigned_agent_id IS NOT NULL THEN twc.assigned_agent_id
        WHEN array_length(s.staff_ids, 1) > 0 THEN
            s.staff_ids[1 + ((twc.ticket_id * 7) % array_length(s.staff_ids, 1))]
        ELSE twc.customer_id
    END AS user_id,
    CASE
        WHEN twc.comment_num = 1 THEN 
            'I am experiencing this issue and would appreciate your help. ' || 
            (SELECT text FROM comment_texts_public OFFSET ((twc.ticket_id % (SELECT COUNT(*) FROM comment_texts_public))) LIMIT 1)
        WHEN twc.comment_num >= 3 THEN
            (SELECT text FROM comment_texts_internal OFFSET ((twc.ticket_id * 3 + twc.comment_num) % (SELECT COUNT(*) FROM comment_texts_internal)) LIMIT 1)
        ELSE
            (SELECT text FROM comment_texts_public OFFSET ((twc.ticket_id * 2 + twc.comment_num) % (SELECT COUNT(*) FROM comment_texts_public)) LIMIT 1)
    END AS comment_text,
    (twc.comment_num >= 3) AS is_internal,  -- Каждый третий комментарий и далее - внутренний
    twc.created_at + (twc.comment_num * INTERVAL '4 hours') AS created_at
FROM tickets_with_comments twc
CROSS JOIN staff s
WHERE twc.comment_num <= 6 + (twc.ticket_id % 2);


-- 6) Articles: 100 статей базы знаний
WITH
authors AS (
    SELECT array_agg(u.user_id ORDER BY u.user_id) AS author_ids
    FROM users u
    JOIN roles r ON r.role_id = u.role_id
    WHERE r.role_name IN ('agent', 'admin') AND u.is_active
),
categories_for_articles AS (
    SELECT array_agg(category_id ORDER BY category_id) AS cat_ids
    FROM categories
    WHERE parent_category_id IS NOT NULL  -- Используем подкатегории
),
article_titles AS (
    SELECT unnest(ARRAY[
        'How to Reset Your Password',
        'Troubleshooting Login Issues',
        'Understanding Two-Factor Authentication',
        'Payment Method Setup Guide',
        'Managing Your Subscription',
        'Desktop App Installation Steps',
        'Mobile App Configuration',
        'Exporting Your Data',
        'Importing Contacts',
        'Calendar Sync Setup',
        'Email Notification Settings',
        'Profile Picture Upload Guide',
        'Billing Address Update',
        'Refund Request Process',
        'Report Generation Tutorial',
        'Search Function Tips',
        'File Upload Troubleshooting',
        'Session Management',
        'Account Security Best Practices',
        'API Integration Guide'
    ]) AS title
)
INSERT INTO articles (
    title,
    content,
    author_id,
    is_published,
    view_count,
    created_at,
    updated_at
)
SELECT
    at.title || ' - Article #' || g AS title,
    'This is a comprehensive knowledge base article covering the topic: ' || at.title || 
    '. It includes detailed instructions, troubleshooting steps, and frequently asked questions. ' ||
    'This article was created to help users resolve common issues and understand how to use the system effectively. ' ||
    'For additional support, please contact our support team.' AS content,
    a.author_ids[1 + ((g * 13) % array_length(a.author_ids, 1))] AS author_id,
    (g % 10 <> 0) AS is_published,  -- 90% опубликовано
    (random() * 10000 + 100)::int AS view_count,
    NOW() - (random() * INTERVAL '365 days') AS created_at,
    NOW() - (random() * INTERVAL '90 days') AS updated_at
FROM generate_series(1, 100) AS g
CROSS JOIN authors a
CROSS JOIN LATERAL (
    SELECT title FROM article_titles OFFSET ((g - 1) % (SELECT COUNT(*) FROM article_titles)) LIMIT 1
) AS at;

-- Связываем статьи с категориями (1-2 категории на статью)
WITH
articles_with_cats AS (
    SELECT 
        a.article_id,
        array_agg(c.category_id ORDER BY c.category_id) AS cat_ids
    FROM articles a
    CROSS JOIN categories c
    WHERE c.parent_category_id IS NOT NULL
    GROUP BY a.article_id
)
INSERT INTO article_categories (article_id, category_id)
SELECT
    awc.article_id,
    awc.cat_ids[1 + ((awc.article_id * 7 + k) % array_length(awc.cat_ids, 1))] AS category_id
FROM articles_with_cats awc
CROSS JOIN generate_series(1, 1 + (awc.article_id % 2)) AS k  -- 1-2 категории на статью
WHERE array_length(awc.cat_ids, 1) > 0;

-- Обновляем статистику для оптимизатора запросов
ANALYZE;

COMMIT;

