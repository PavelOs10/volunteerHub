# Запуск VolunteerHub на Windows (VS Code)

Пошаговая инструкция. Всё вместе займёт **~30 минут** (в основном скачивание).

---

## Шаг 1. Установить необходимое ПО

Скачай и установи **три программы** по порядку. Все ссылки официальные.

### 1.1 Java 17 (JDK)

Нужна именно **17-я** версия (LTS).

- **Скачать:** https://adoptium.net/temurin/releases/?version=17
- Выбери: **OS = Windows**, **Architecture = x64**, **Package Type = JDK**, **Version = 17 - LTS**
- Скачай файл с расширением `.msi`, запусти, нажимай «Next».
- **Важно:** на шаге установки поставь галочку **«Set JAVA_HOME variable»** и **«Add to PATH»**.

**Проверка.** Открой **PowerShell** (кнопка Windows → набери «PowerShell»):

```powershell
java -version
```

Должно вывести `openjdk version "17.x.x"`. Если нет — перезапусти PowerShell или компьютер.

---

### 1.2 Maven

- **Скачать:** https://maven.apache.org/download.cgi → **Binary zip archive** (`apache-maven-3.9.x-bin.zip`)
- Распакуй архив в `C:\Program Files\Maven\` (чтобы получилось `C:\Program Files\Maven\apache-maven-3.9.x\bin\mvn.cmd`).
- **Добавь Maven в PATH:**
  1. Нажми Win → набери «**Изменение системных переменных среды**» → открой
  2. Кнопка «**Переменные среды…**»
  3. В нижнем блоке «Системные переменные» найди **Path** → «Изменить» → «Создать» → вставь:
     ```
     C:\Program Files\Maven\apache-maven-3.9.x\bin
     ```
     (замени `3.9.x` на свою версию)
  4. OK → OK → OK

**Проверка** (открой **новое** окно PowerShell):
```powershell
mvn -v
```
Должно показать `Apache Maven 3.9.x` и `Java version: 17.x.x`.

---

### 1.3 PostgreSQL

- **Скачать:** https://www.postgresql.org/download/windows/ → «Download the installer» → PostgreSQL **16** (или 15) for Windows x86-64.
- Запусти установщик, нажимай «Next».
- **На шаге «Password»** запомни пароль пользователя `postgres` — он понадобится позже. Рекомендую простой: `postgres`.
- Порт оставь по умолчанию: **`5432`**.
- Остальные шаги — «Next».
- В конце установщик предложит запустить **Stack Builder** — можно отказаться (крестик).

**Проверка:**
```powershell
psql --version
```
Должно вывести `psql (PostgreSQL) 16.x`.

Если команды нет — добавь в PATH:
```
C:\Program Files\PostgreSQL\16\bin
```

---

## Шаг 2. Создать базу данных

Открой **PowerShell** и выполни:

```powershell
psql -U postgres
```

Введи пароль, который задал при установке PostgreSQL. Попадёшь в консоль psql (`postgres=#`). Там набери:

```sql
CREATE DATABASE volunteerhub WITH ENCODING 'UTF8';
\q
```

> `\q` — выход из psql.

Теперь загрузи схему и тестовые данные. **Перейди в папку проекта** и выполни:

```powershell
cd C:\путь\к\volunteer-hub-v9
psql -U postgres -d volunteerhub -f database\schema.sql
```

Введи пароль ещё раз. В ответе увидишь много `CREATE TABLE`, `CREATE INDEX`, `INSERT 0 N` — это значит, всё прошло успешно.

---

## Шаг 3. Настроить подключение к БД

Открой файл **`src\main\resources\db.properties`** в любом редакторе.

Убедись, что пароль совпадает с тем, что ты задал при установке PostgreSQL:

```properties
db.url=jdbc:postgresql://localhost:5432/volunteerhub
db.user=postgres
db.password=postgres
db.driver=org.postgresql.Driver
```

Если твой пароль другой — поменяй строку `db.password=...`.

---

## Шаг 4. Открыть проект в VS Code

### 4.1 Установи VS Code

https://code.visualstudio.com/ → кнопка «Download for Windows» → запусти установщик.

### 4.2 Установи расширения

В VS Code открой вкладку **Extensions** (Ctrl+Shift+X) и установи:

- **Extension Pack for Java** (Microsoft) — всё сразу: Language Support, Debugger, Maven, Test Runner
- **Debugger for Java** — обычно уже в пакете выше

### 4.3 Открой проект

File → Open Folder → выбери папку `volunteer-hub-v9` (ту, где лежит `pom.xml`).

При первом открытии VS Code **автоматически** подтянет Maven-зависимости (увидишь прогресс-бар внизу — «Importing Maven project...»). Подожди пару минут.

---

## Шаг 5. Запуск

Открой в VS Code встроенный терминал (Ctrl+`) и выполни:

```powershell
mvn clean package cargo:run
```

При первом запуске Maven скачает Tomcat 10 (~20 МБ) — подожди 1-2 минуты.

Когда увидишь в консоли:

```
[INFO] [talledLocalContainer] Tomcat 10.x.x Embedded started on port [8080]
[INFO] Press Ctrl-C to stop the container...
```

Сервер запущен.

### Открой в браузере: http://localhost:8080/volunteer-hub/

---

## Демо-доступы

Все пароли одинаковые — **`password123`**:

| Email | Роль |
|---|---|
| `admin@vhub.ru` | 👑 Администратор (доступ к админ-панели) |
| `demo@mail.ru` | 👤 Обычный пользователь (баланс 1000 ₽) |
| `anna@mail.ru` | 👤 «Прокачанный» юзер (уровень 4, 5 достижений) |

---

## Как остановить

В терминале VS Code нажми **Ctrl+C**. Подтверди `Y` если спросит.

---

## Полезные команды

| Что делаю | Команда |
|---|---|
| Собрать WAR без запуска | `mvn clean package` |
| Запустить после сборки | `mvn cargo:run` |
| Пересобрать + запустить | `mvn clean package cargo:run` |
| Очистить БД и заново залить | `psql -U postgres -d volunteerhub -f database\schema.sql` |

---

## Если что-то не работает

### «`mvn` не является внутренней командой»
→ Не добавил Maven в PATH. Вернись к шагу **1.2**. Открой **новое** окно PowerShell после изменения PATH.

### «Connection to localhost:5432 refused»
→ PostgreSQL не запущен. Открой «Службы» (Win+R → `services.msc`), найди **postgresql-x64-16** → ПКМ → «Запустить».

### «password authentication failed for user postgres»
→ Пароль в `db.properties` не совпадает с тем, что ты задал при установке PostgreSQL. Исправь строку `db.password=...`.

### «Port 8080 is already in use»
→ Какая-то программа занимает порт 8080. Закрой её или поменяй порт: открой `pom.xml`, найди `<cargo.servlet.port>8080</cargo.servlet.port>` и поставь `8090` (не забудь потом открывать http://localhost:8090/volunteer-hub/).

### «UnsupportedClassVersionError»
→ VS Code использует неправильную Java. Нажми Ctrl+Shift+P → «Java: Configure Java Runtime» → выбери JDK 17.

### В браузере ошибка «This site can't be reached»
→ Подожди немного — Tomcat стартует 10–30 секунд при первом запуске.

---

## Где хранятся загруженные файлы?

Аватары, логотипы организаций и обложки проектов сохраняются на диске в папке:

```
C:\Users\ТВОЁ_ИМЯ\volunteerhub-uploads\
├── avatars\      ← аватары пользователей
├── logos\        ← логотипы организаций
└── projects\     ← обложки проектов и новостей
```

Они **не удаляются** при `mvn clean` — можно спокойно пересобирать проект.

---

Если что-то пошло не так — просто перезапусти PowerShell после изменения переменных среды, это решает 80% проблем.
