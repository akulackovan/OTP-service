# OTP-service

Backend-приложение, которое поможет защитить операции с помощью временных кодов. Основная цель сервиса — обеспечить безопасность при выполнении различных действий, требующих подтверждения.

## Требования

- Java 21
- Docker и Docker Compose
- Maven
- Настроенные .properties файлы для каналов доставки OTP


### Запуск

```
mvn spring-boot:run
```

### Запуск базы данных

```
cd src/main/resources/database
docker-compose up -d
```

## API

### Регистрация

`POST /api/auth/register`

**Параметры:**
- `login` - логин пользователя
- `password` - пароль пользователя
- `email` - email пользователя
- `phone` - телефон пользователя
- `telegram` - telegram пользователя
- `role` - роль пользователя: USER или ADMIN. При отсутствии выставляется USER

**Пример запроса:**
```
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "login": "user",
    "password": "password",
    "email": "user@example.com",
    "phone": "89001234567",
    "telegram": "john_doe",
    "role": "USER"
  }'
```

### Логин

`POST /api/auth/login`

**Параметры:**
- `login` - логин пользователя
- `password` - пароль пользователя

**Пример запроса:**
```
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "login": "user",
    "password": "password"
  }'
```

**Успешный ответ (200 OK):**
```
{
  "token": "eyJhbGciOiJIUzI1NiIs...",
  "message": "Успешный вход"
}
```

### Получить пользователей (администратор)

`GET /api/admin/users`


**Пример запроса:**
```
curl -X GET http://localhost:8080/api/admin/users \
  -H "Authorization: Bearer <token>"
```

### Удалить пользователя (администратор)

`DELETE /api/admin/users/{id}`


**Пример запроса:**
```
curl -X DELETE http://localhost:8080/api/admin/users/2 \
  -H "Authorization: Bearer <token>"
```

### Изменить конфигурацию OTP (администратор)

`POST /api/admin/change_otp_config`

**Параметры:**
- `codeLength` - длина OTP кода (4-10 символов)
- `ttlSeconds` - время жизни в секундах (30-600)

**Пример запроса:**
```
curl -X POST http://localhost:8080/api/admin/change_otp_config \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{
    "codeLength": 8,
    "ttlSeconds": 300
  }'
```

### Отправить OTP-код

`POST /api/otp/send_otp`

**Параметры:**
- `deliveryType` - способ доставки: EMAIL, SMS, TELEGRAM, FILE
- `operation` - операция

**Пример запроса:**
```
curl -X POST http://localhost:8080/api/otp/send_otp \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{
    "deliveryType": "EMAIL",
    "operation": "LOGIN"
  }'
```

### Проверить OTP-код

`POST /api/otp/check_otp_code`

**Параметры:**
- `code` - код для проверки. Проверятся последний код с данной операцией для пользователя.
- `operation` - операция
- 
**Пример запроса:**
```
curl -X POST http://localhost:8080/api/otp/check_otp_code \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{
    "code": "123456",
    "operation": "LOGIN"
  }'
```

### Коды ошибок

| HTTP Status | Описание |
|-------------|----------|
| 200 OK | Успешный запрос |
| 400 Bad Request | Неверные параметры запроса |
| 401 Unauthorized | Отсутствует или недействительный токен |
| 403 Forbidden | Недостаточно прав (требуется ADMIN) |
| 409 Conflict | Конфликт (пользователь уже существует) |
| 500 Internal Server Error | Ошибка сервера |

## Фоновые задачи

Приложение автоматически каждую минуту проверяет и помечает просроченные OTP-коды (статус EXPIRED).

## Сервисы для проверки OTP-кодов

### Telegram

Для работы Telegram уведомлений:
1. Создать бота через @BotFather
2. Получить токен
3. Внести изменения в telegram.properties
4. Пользователь должен начать чат для получения chat_id

### SMPP

Для работы SMPP уведомлений:
1. Установить SMPP эмулятор
2. Внести изменения в sms.properties

### Email

Для работы Email уведомлений:
1. Внести изменения в email.properties

### FILE

Для внесения данных о коде в файл:
1. Внести изменения в file.properties



## Структура проекта

```
├───logs
├───src
│   ├───main
│   │   ├───java
│   │   │   └───org
│   │   │       └───otp
│   │   │           ├───controller      # REST контроллеры
│   │   │           ├───dao              # Доступ к данным
│   │   │           ├───dto             # Объекты передачи данных
│   │   │           │   ├───request
│   │   │           │   └───response
│   │   │           ├───exception        # Обработка ошибок
│   │   │           ├───model
│   │   │           ├───security         # JWT аутентификация
│   │   │           ├───service         # Бизнес-логика
│   │   │           ├───util            # Утилиты
│   │   │           └───validator        # Валидация
│   │   └───resources                   # Конфигурационные файлы
│   │       └───database                # SQL скрипты и docker-compose
```


## База данных

Таблицы
- users - пользователи
- otp_code - OTP коды
- otp_config - конфигурация OTP

Создание таблиц представлено в src/main/resources/database/init.sql