# Database Scripts Structure

Эта директория содержит все SQL скрипты для инициализации и управления базой данных.

## Структура

```
db/
├── schema/          # Схемы таблиц и справочные данные
│   ├── create_tables.sql          # Создание всех таблиц
│   └── init_reference_data.sql    # Инициализация справочных данных (статусы, приоритеты, роли)
│
├── views/           # Представления (views)
│   └── views.sql                  # Все представления для аналитики и отчетов
│
├── triggers/        # Триггеры (разделены по функциональности)
│   ├── tickets_validation.sql    # Валидация ролей при создании/обновлении тикетов
│   ├── tickets_timestamps.sql    # Автоматическое обновление временных меток тикетов
│   ├── tickets_history.sql       # Логирование истории изменений тикетов (создание, статус, агент)
│   ├── comments_validation.sql   # Валидация прав на внутренние комментарии
│   └── comments_ticket_update.sql # Обновление тикета при добавлении комментария
│
├── indexes/         # Индексы
│   └── indexes.sql                # Индексы для оптимизации производительности
│
├── data/           # Тестовые данные
│   └── fill_tables_realistic_data.sql  # Реалистичные тестовые данные (только для dev)
│
└── init/           # Скрипты инициализации
    └── 01-init-db.sh              # Скрипт автоматической инициализации БД
```

## Порядок выполнения

При инициализации базы данных скрипты выполняются в следующем порядке:

1. **schema/create_tables.sql** - создание всех таблиц
2. **schema/init_reference_data.sql** - заполнение справочных данных
3. **views/views.sql** - создание представлений
4. **triggers/** - создание триггеров (в порядке зависимостей):
   - `tickets_validation.sql` - валидация тикетов
   - `tickets_timestamps.sql` - временные метки тикетов
   - `tickets_history.sql` - история изменений тикетов
   - `comments_validation.sql` - валидация комментариев
   - `comments_ticket_update.sql` - обновление тикета при комментариях
5. **indexes/indexes.sql** - создание индексов

## Использование

### Автоматическая инициализация (Docker)

Скрипт `init/01-init-db.sh` автоматически выполняется при запуске контейнера PostgreSQL.

### Ручное выполнение

Для ручного выполнения используйте `psql`:

```bash
psql -U postgres -d helpdesk -f db/schema/create_tables.sql
psql -U postgres -d helpdesk -f db/schema/init_reference_data.sql
psql -U postgres -d helpdesk -f db/views/views.sql
psql -U postgres -d helpdesk -f db/triggers/tickets_validation.sql
psql -U postgres -d helpdesk -f db/triggers/tickets_timestamps.sql
psql -U postgres -d helpdesk -f db/triggers/tickets_history.sql
psql -U postgres -d helpdesk -f db/triggers/comments_validation.sql
psql -U postgres -d helpdesk -f db/triggers/comments_ticket_update.sql
psql -U postgres -d helpdesk -f db/indexes/indexes.sql
```

### Тестовые данные

Тестовые данные загружаются автоматически через `TestDataLoader` в dev профиле (если включено в `application-dev.yml`).

