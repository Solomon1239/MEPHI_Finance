# Personal Finance CLI (Java)

Консольное backend-приложение для управления личными финансами:
- несколько пользователей (регистрация/логин по логину и паролю),
- доходы и расходы по категориям,
- бюджеты на категории расходов + предупреждения (80% и превышение),
- статистика (общая и по категориям, фильтр по датам и выбранным категориям),
- вывод отчёта в консоль или в файл,
- сохранение кошелька в файл при `logout`/`exit` и загрузка при `login`,
- экспорт/импорт снимка кошелька (JSON/CSV),
- переводы между пользователями (фиксирует расход у отправителя и доход у получателя).

## Запуск

```bash
mvn -q test
mvn -q package
java -jar target/personal-finance-cli-1.0.0-shaded.jar
```

После запуска введите `help`.

## Команды

- `register <login> <password>`
- `login <login> <password>`
- `logout`
- `whoami`
- `add-income <category> <amount> [note]`
- `add-expense <category> <amount> [note]`
- `set-budget <category> <amount>`
- `remove-budget <category>`
- `categories`
- `stats [--cat <category>]... [--from YYYY-MM-DD] [--to YYYY-MM-DD]`
- `output console`
- `output file <path>`
- `export wallet json <path>`
- `export wallet csv <path>`
- `import wallet json <path>`
- `import wallet csv <path>`
- `transfer <toLogin> <amount> [note]`
- `save`
- `exit`

### Пример

```text
> register alice 1234
> register bob 1234
> login alice 1234
alice> add-income "Зарплата" 20000
alice> add-expense Еда 300
alice> set-budget Еда 4000
alice> stats
alice> transfer bob 1500 "на подарок"
alice> logout
> login bob 1234
bob> stats
```

## Где хранятся данные
- `data/users.json` — список пользователей (логин + хеш пароля)
- `data/wallet_<login>.json` — кошелёк конкретного пользователя

Папка `data/` создаётся рядом с запуском приложения.

## Архитектура

- `core` - модели домена (`Wallet`, `Operation`, `User`).
- `service` - бизнес-логика (доходы/расходы/бюджеты/статистика/переводы/экспорт).
- `infra` - хранилища и вывод (JSON storage, output в консоль/файл, in-memory repositories).
- `app` - CLI (парсинг команд, цикл чтения).
