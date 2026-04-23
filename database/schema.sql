-- ============================================================
-- VolunteerHub — схема базы данных PostgreSQL
-- ============================================================
-- Создание БД:
--   createdb volunteerhub
--   psql -d volunteerhub -f schema.sql
-- ============================================================

DROP TABLE IF EXISTS event_participants CASCADE;
DROP TABLE IF EXISTS user_achievements CASCADE;
DROP TABLE IF EXISTS chat_messages CASCADE;
DROP TABLE IF EXISTS forum_replies CASCADE;
DROP TABLE IF EXISTS forum_topics CASCADE;
DROP TABLE IF EXISTS reviews CASCADE;
DROP TABLE IF EXISTS donations CASCADE;
DROP TABLE IF EXISTS news_likes CASCADE;
DROP TABLE IF EXISTS news CASCADE;
DROP TABLE IF EXISTS events CASCADE;
DROP TABLE IF EXISTS projects CASCADE;
DROP TABLE IF EXISTS organizations CASCADE;
DROP TABLE IF EXISTS achievements CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- ============================================================
-- Пользователи
-- ============================================================
CREATE TABLE users (
    id              SERIAL PRIMARY KEY,
    username        VARCHAR(50)  NOT NULL UNIQUE,
    email           VARCHAR(120) NOT NULL UNIQUE,
    password_hash   VARCHAR(120) NOT NULL,
    full_name       VARCHAR(120),
    phone           VARCHAR(30),
    city            VARCHAR(80),
    bio             TEXT,
    avatar_url      VARCHAR(255) DEFAULT '/assets/img/default-avatar.svg',
    role            VARCHAR(20)  NOT NULL DEFAULT 'USER'
                    CHECK (role IN ('USER', 'ADMIN')),
    balance         DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    total_donated   DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    volunteer_hours INTEGER       NOT NULL DEFAULT 0,
    xp              INTEGER       NOT NULL DEFAULT 0,
    level           INTEGER       NOT NULL DEFAULT 1,
    is_blocked      BOOLEAN       NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP     NOT NULL DEFAULT NOW(),
    last_login      TIMESTAMP
);

CREATE INDEX idx_users_email    ON users(email);
CREATE INDEX idx_users_username ON users(username);

-- ============================================================
-- Благотворительные организации
-- ============================================================
CREATE TABLE organizations (
    id            SERIAL PRIMARY KEY,
    name          VARCHAR(150) NOT NULL UNIQUE,
    description   TEXT,
    logo_url      VARCHAR(255),
    website       VARCHAR(255),
    email         VARCHAR(120),
    phone         VARCHAR(30),
    address       VARCHAR(255),
    category      VARCHAR(50),      -- дети, животные, экология, медицина ...
    is_verified   BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at    TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- ============================================================
-- Волонтёрские проекты (они же благотворительные сборы)
-- ============================================================
CREATE TABLE projects (
    id              SERIAL PRIMARY KEY,
    organization_id INTEGER      NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    title           VARCHAR(200) NOT NULL,
    short_desc      VARCHAR(500),
    full_desc       TEXT,
    image_url       VARCHAR(255),
    category        VARCHAR(50),
    goal_amount     DECIMAL(12,2) NOT NULL DEFAULT 0,
    collected       DECIMAL(12,2) NOT NULL DEFAULT 0,
    latitude        DECIMAL(10,7),
    longitude       DECIMAL(10,7),
    location_name   VARCHAR(150),
    status          VARCHAR(20)   NOT NULL DEFAULT 'ACTIVE'
                    CHECK (status IN ('ACTIVE','FINISHED','PAUSED')),
    created_at      TIMESTAMP     NOT NULL DEFAULT NOW(),
    deadline        DATE
);

CREATE INDEX idx_projects_org    ON projects(organization_id);
CREATE INDEX idx_projects_status ON projects(status);

-- ============================================================
-- Пожертвования
-- ============================================================
CREATE TABLE donations (
    id          SERIAL PRIMARY KEY,
    user_id     INTEGER      NOT NULL REFERENCES users(id)    ON DELETE CASCADE,
    project_id  INTEGER      NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    amount      DECIMAL(12,2) NOT NULL CHECK (amount > 0),
    message     VARCHAR(500),
    is_anonymous BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_donations_user    ON donations(user_id);
CREATE INDEX idx_donations_project ON donations(project_id);

-- ============================================================
-- Новости (лента)
-- ============================================================
CREATE TABLE news (
    id          SERIAL PRIMARY KEY,
    author_id   INTEGER      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title       VARCHAR(200) NOT NULL,
    content     TEXT         NOT NULL,
    image_url   VARCHAR(255),
    views       INTEGER      NOT NULL DEFAULT 0,
    likes_count INTEGER      NOT NULL DEFAULT 0,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE news_likes (
    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    news_id INTEGER NOT NULL REFERENCES news(id)  ON DELETE CASCADE,
    PRIMARY KEY (user_id, news_id)
);

-- ============================================================
-- События (календарь)
-- ============================================================
CREATE TABLE events (
    id              SERIAL PRIMARY KEY,
    organization_id INTEGER      REFERENCES organizations(id) ON DELETE SET NULL,
    title           VARCHAR(200) NOT NULL,
    description     TEXT,
    location        VARCHAR(200),
    latitude        DECIMAL(10,7),
    longitude       DECIMAL(10,7),
    event_date      TIMESTAMP    NOT NULL,
    max_participants INTEGER,
    xp_reward       INTEGER      NOT NULL DEFAULT 50,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE event_participants (
    event_id   INTEGER NOT NULL REFERENCES events(id) ON DELETE CASCADE,
    user_id    INTEGER NOT NULL REFERENCES users(id)  ON DELETE CASCADE,
    joined_at  TIMESTAMP NOT NULL DEFAULT NOW(),
    PRIMARY KEY (event_id, user_id)
);

-- ============================================================
-- Форум
-- ============================================================
CREATE TABLE forum_topics (
    id         SERIAL PRIMARY KEY,
    author_id  INTEGER      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title      VARCHAR(200) NOT NULL,
    content    TEXT         NOT NULL,
    category   VARCHAR(50),
    views      INTEGER      NOT NULL DEFAULT 0,
    is_pinned  BOOLEAN      NOT NULL DEFAULT FALSE,
    is_closed  BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE forum_replies (
    id         SERIAL PRIMARY KEY,
    topic_id   INTEGER   NOT NULL REFERENCES forum_topics(id) ON DELETE CASCADE,
    author_id  INTEGER   NOT NULL REFERENCES users(id)        ON DELETE CASCADE,
    content    TEXT      NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ============================================================
-- Отзывы о сайте
-- ============================================================
CREATE TABLE reviews (
    id         SERIAL PRIMARY KEY,
    user_id    INTEGER   NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    rating     INTEGER   NOT NULL CHECK (rating BETWEEN 1 AND 5),
    content    TEXT      NOT NULL,
    is_approved BOOLEAN  NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ============================================================
-- Достижения (геймификация)
-- ============================================================
CREATE TABLE achievements (
    id          SERIAL PRIMARY KEY,
    code        VARCHAR(50)  NOT NULL UNIQUE,
    title       VARCHAR(100) NOT NULL,
    description VARCHAR(300),
    icon        VARCHAR(10),
    xp_reward   INTEGER      NOT NULL DEFAULT 100,
    threshold   INTEGER      NOT NULL DEFAULT 1,
    metric      VARCHAR(30)  NOT NULL    -- donations_count, total_donated, events_joined ...
);

CREATE TABLE user_achievements (
    user_id        INTEGER NOT NULL REFERENCES users(id)        ON DELETE CASCADE,
    achievement_id INTEGER NOT NULL REFERENCES achievements(id) ON DELETE CASCADE,
    unlocked_at    TIMESTAMP NOT NULL DEFAULT NOW(),
    PRIMARY KEY (user_id, achievement_id)
);

-- ============================================================
-- Чат (общий)
-- ============================================================
CREATE TABLE chat_messages (
    id         SERIAL PRIMARY KEY,
    user_id    INTEGER   NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    content    VARCHAR(1000) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_chat_created ON chat_messages(created_at DESC);

-- ============================================================
-- Тестовые данные (seed)
-- ============================================================
-- Пароли у всех: "password123" (хэш BCrypt)
-- Сгенерируй свои через BCryptUtil.hash() при первом запуске, это демо-хэш.
INSERT INTO users (username, email, password_hash, full_name, city, role, xp, level, volunteer_hours, total_donated, balance) VALUES
('admin',   'admin@vhub.ru',  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Админ Админович',     'Москва',         'ADMIN', 5000, 10, 120, 50000, 10000),
('anna',    'anna@mail.ru',   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Анна Волкова',         'Санкт-Петербург','USER',  1200, 4,  30,  5000,  3000),
('petr',    'petr@mail.ru',   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Пётр Иванов',          'Казань',         'USER',  800,  3,  20,  2500,  1500),
('maria',   'maria@mail.ru',  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Мария Сидорова',       'Новосибирск',    'USER',  450,  2,  12,  1000,  500),
('demo',    'demo@mail.ru',   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Демонстрационный юзер','Екатеринбург',   'USER',  0,    1,  0,   0,     1000);

INSERT INTO organizations (name, description, category, is_verified, website, email, address) VALUES
('Фонд «Подари жизнь»',      'Помощь детям с онкологическими заболеваниями', 'дети',     TRUE,  'https://podari-zhizn.ru', 'info@pz.ru',   'Москва, ул. Доватора 15'),
('«Друзья природы»',          'Защита животных и экологические инициативы',   'экология', TRUE,  'https://eco.ru',          'eco@eco.ru',   'СПб, Невский пр. 100'),
('«Старость в радость»',      'Помощь пожилым людям в домах-интернатах',       'пожилые',  TRUE,  'https://starikam.org',    'help@st.ru',   'Москва'),
('«Найди меня»',              'Поиск пропавших людей и бездомных животных',    'поиск',    FALSE, NULL,                      'find@me.ru',   NULL),
('«Добрый Свет»',             'Благотворительные обеды и ночлег для нуждающихся','помощь', TRUE,  NULL,                      'light@dob.ru', 'Казань');

INSERT INTO projects (organization_id, title, short_desc, full_desc, category, goal_amount, collected, latitude, longitude, location_name, deadline) VALUES
(1, 'Помощь Ване, 6 лет',           'Лечение редкого заболевания крови',
    'Ваня — шестилетний мальчик из Ярославля. Ему нужна срочная операция и курс химиотерапии в специализированной клинике. Родители не могут оплатить лечение самостоятельно.',
    'дети',     800000, 340000, 55.7558, 37.6173, 'Москва',          '2026-08-30'),
(2, 'Приют «Хвостики»',              'Кормим и лечим 80 собак ежемесячно',
    'Приют содержит более 80 собак. Нужен корм, лекарства, оплата ветеринара и тёплые вольеры к зиме.',
    'экология', 150000,  95000, 59.9311, 30.3609, 'Санкт-Петербург', '2026-06-15'),
(3, 'Тёплая зима бабушкам',          'Одежда, обогреватели, продукты',
    'Закупаем тёплые вещи, одеяла и обогреватели для 45 пожилых людей в доме-интернате «Берёзка».',
    'пожилые',  200000, 180000, 55.7887, 49.1221, 'Казань',          '2026-07-01'),
(4, 'Поиск пропавших в лесу',        'Оборудование для поисковых отрядов',
    'Покупаем рации, фонари, GPS-навигаторы и термобельё для поисково-спасательных отрядов.',
    'поиск',    350000,  75000, 54.9884, 73.3242, 'Омск',             '2026-09-20'),
(5, 'Горячие обеды бездомным',       'Ежедневное питание на улицах города',
    'Каждый день кормим 150 человек. Нужны продукты, термоконтейнеры, аренда кухни.',
    'помощь',   120000, 110000, 55.7963, 49.1088, 'Казань',           '2026-05-30'),
(2, 'Спасём берёзовую рощу',         'Посадка 5000 деревьев',
    'Восстановление рощи после вырубки. Высадка 5000 молодых берёз силами волонтёров.',
    'экология', 80000,   15000, 56.8389, 60.6057, 'Екатеринбург',     '2026-10-10');

INSERT INTO news (author_id, title, content, views) VALUES
(1, 'Запуск платформы VolunteerHub!',
    'Мы рады представить новую платформу для объединения волонтёров и благотворителей со всей страны. Здесь вы найдёте проверенные организации, сможете делать пожертвования, участвовать в событиях и получать достижения.',
    342),
(1, 'Итоги акции «Тёплая осень»',
    'Благодаря вам мы собрали 450 000 рублей и помогли более чем 200 пожилым людям. Спасибо каждому, кто не остался в стороне!',
    180),
(2, 'Новые эко-волонтёры нужны!',
    'Присоединяйтесь к посадке деревьев в Екатеринбурге 15 мая. Нужны 50 рук. XP и достижения гарантированы.',
    95);

INSERT INTO events (organization_id, title, description, location, latitude, longitude, event_date, max_participants, xp_reward) VALUES
(2, 'Посадка берёз в Екатеринбурге', 'Встречаемся в 09:00 у парка Маяковского. Лопаты выдаются.',    'Парк Маяковского, Екатеринбург', 56.8389, 60.6057, '2026-05-15 09:00:00', 50,  150),
(3, 'Концерт для бабушек',           'Поём, играем и просто общаемся с жителями дома-интерната.',     'Дом-интернат «Берёзка», Казань', 55.7887, 49.1221, '2026-05-22 14:00:00', 20,  100),
(5, 'Кухня добра: варим суп',        'Помогаем на кухне благотворительной столовой.',                 'Казань, ул. Баумана 10',         55.7963, 49.1088, '2026-05-10 08:00:00', 15,  80),
(2, 'Уборка набережной',              'Собираем мусор на берегу Невы. Перчатки и пакеты наши.',        'Санкт-Петербург, Наб. Фонтанки', 59.9311, 30.3609, '2026-06-05 11:00:00', 100, 120);

INSERT INTO forum_topics (author_id, title, content, category, views, is_pinned) VALUES
(1, 'Правила форума — прочитай перед созданием темы', 'Уважайте друг друга, не спамьте, не оскорбляйте организации и участников. Политика — за пределами форума.', 'общее', 421, TRUE),
(2, 'Как выбрать первую организацию?',                 'Всем привет! Начинаю свой путь волонтёра. Подскажите, на что обратить внимание при выборе первого проекта?', 'новички', 156, FALSE),
(3, 'Ищу единомышленников в Казани',                    'Хочу собрать группу для еженедельных посещений детского дома. Кто со мной?', 'мероприятия', 89, FALSE);

INSERT INTO forum_replies (topic_id, author_id, content) VALUES
(2, 3, 'Смотри на верификацию организации (галочка на странице) и прозрачность отчётов.'),
(2, 4, 'Начни с малого — разовое пожертвование или одно событие. Не бросайся сразу в большие проекты.'),
(3, 4, 'Я из Казани! Напиши в личку.');

INSERT INTO reviews (user_id, rating, content) VALUES
(2, 5, 'Отличная платформа! Всё удобно, сразу видно куда идут деньги. Поставил галочку в сердечко.'),
(3, 4, 'Хорошая идея, геймификация мотивирует. Не хватает мобильного приложения.'),
(4, 5, 'Сделала первое пожертвование через сайт — всё быстро и прозрачно.'),
(5, 4, 'Красивый дизайн, но хотелось бы больше проектов из регионов.');

INSERT INTO achievements (code, title, description, icon, xp_reward, threshold, metric) VALUES
('FIRST_DONATE',     'Первый шаг',        'Сделать первое пожертвование',                   '🌱',   50,   1,   'donations_count'),
('GENEROUS_HEART',   'Щедрое сердце',      'Пожертвовать в сумме 1 000 ₽',                    '💝',  100,   1000,'total_donated'),
('BIG_DONOR',        'Большой донор',     'Пожертвовать в сумме 10 000 ₽',                  '💎',  500,   10000,'total_donated'),
('REGULAR',          'Постоянный',        'Сделать 5 пожертвований',                       '🔁',  200,   5,   'donations_count'),
('MARATHON',         'Марафонец',         'Сделать 25 пожертвований',                      '🏃',  1000, 25,   'donations_count'),
('EVENT_ROOKIE',     'Активист',          'Записаться на 1 событие',                       '📅',  100,  1,    'events_joined'),
('EVENT_VETERAN',    'Ветеран событий',    'Поучаствовать в 10 событиях',                    '🏆',  700,  10,   'events_joined'),
('TALKER',           'Оратор',            'Создать 5 тем на форуме',                       '💬',  150,  5,    'forum_topics'),
('REVIEWER',         'Рецензент',         'Оставить отзыв о платформе',                    '⭐',   75,   1,    'reviews_count'),
('LEGEND',           'Легенда',           'Достигнуть 10 уровня',                          '👑',  2000, 10,   'level');

INSERT INTO user_achievements (user_id, achievement_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 10),
(2, 1), (2, 2), (2, 3), (2, 4), (2, 6),
(3, 1), (3, 2), (3, 6),
(4, 1), (4, 9);

INSERT INTO chat_messages (user_id, content) VALUES
(2, 'Всем привет! Кто сегодня едет на посадку деревьев?'),
(3, 'Я! Встретимся у метро?'),
(4, 'Ребята, спасибо за помощь в прошлый раз — было супер!'),
(1, 'Отличная идея с акцией «Тёплая осень», пишите в форум кто хочет повторить.');

-- ============================================================
-- Готово! Пользователи для тестирования:
--   admin@vhub.ru / password123  (ADMIN)
--   demo@mail.ru  / password123  (USER, баланс 1000 ₽)
-- ============================================================
