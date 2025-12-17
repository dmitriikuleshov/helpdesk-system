INSERT INTO roles (role_name)
VALUES ('customer'), ('agent'), ('admin')
ON CONFLICT (role_name) DO NOTHING;


INSERT INTO ticket_statuses (status_name, status_order) 
VALUES
    ('open', 1),
    ('in_progress', 2),
    ('on_hold', 3),
    ('resolved', 4),
    ('closed', 5)
ON CONFLICT (status_name) DO NOTHING;


INSERT INTO ticket_priorities (priority_name, priority_level) 
VALUES
    ('low', 1),
    ('medium', 2),
    ('high', 3),
    ('critical', 4)
ON CONFLICT (priority_name) DO NOTHING;


INSERT INTO categories (category_name, description) 
VALUES
    ('Technical Issues', 'Problems related to software, hardware, or technical infrastructure'),
    ('Billing Questions', 'Questions about invoices, payments, and billing'),
    ('Account Management', 'Account settings, password resets, and profile updates'),
    ('Feature Request', 'Suggestions for new features or improvements'),
    ('General Inquiry', 'General questions and information requests')
ON CONFLICT (category_name) DO NOTHING;

