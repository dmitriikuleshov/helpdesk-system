
```bash
git clone https://github.com/dmitriikuleshov/helpdesk-system
cd helpdesk
```


Профиль dev включает автозаполнение бд тестовыми данными.

Профиль prod запускает пустую систему.

Файл .env уже содержит рабочие значения для dev профиля:

```
SPRING_PROFILES_ACTIVE=dev
DB_HOST=postgres
DB_NAME=helpdesk
DB_USER=helpdesk_app
DB_PASSWORD=your_secure_password
```

Для prod изменить на:

```
SPRING_PROFILES_ACTIVE=prod
DB_PASSWORD=ваш_пароль
DB_NAME=helpdesk
DB_USER=helpdesk_app
DB_PASSWORD=your_secure_password
```


Запуск проекта:

```bash
docker compose up --build
```


Swagger:


http://localhost:8080/swagger-ui.html    # Swagger UI

http://localhost:8080/api-docs           # OpenAPI JSON

