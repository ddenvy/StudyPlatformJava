# Учебная платформа для онлайн-курса по ORM и Hibernate

Веб-приложение на базе Spring Boot для управления учебными курсами, студентами, заданиями и тестированием знаний.

## Технологический стек

- Java 17
- Spring Boot 3.2.0
- Spring Data JPA / Hibernate
- PostgreSQL
- Maven
- Lombok
- Springdoc OpenAPI (Swagger)

## Требования к окружению

- JDK 17 или выше
- Maven 3.6+
- PostgreSQL 12+ (для работы приложения)
- H2 (для тестов, подключается автоматически)

## Установка и запуск

### Вариант 1: Запуск через Docker (рекомендуется)

#### Требования
- Docker и Docker Compose установлены

#### Быстрый старт

```bash
# Запуск всего стека (PostgreSQL + приложение)
docker-compose up -d

# Просмотр логов
docker-compose logs -f app

# Остановка
docker-compose down

# Остановка с удалением данных БД
docker-compose down -v
```

Приложение будет доступно по адресу: http://localhost:8080

#### Для разработки (с hot reload)

```bash
docker-compose -f docker-compose.dev.yml up
```

### Вариант 2: Локальный запуск

#### 1. Настройка базы данных PostgreSQL

Создайте базу данных:

```sql
CREATE DATABASE study_platform;
```

#### 2. Настройка переменных окружения (опционально)

Вы можете настроить подключение к БД через переменные окружения:

```bash
# Windows PowerShell
$env:DB_URL="jdbc:postgresql://localhost:5432/study_platform"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="your_password"
$env:SPRING_PROFILES_ACTIVE="dev"

# Linux/Mac
export DB_URL=jdbc:postgresql://localhost:5432/study_platform
export DB_USERNAME=postgres
export DB_PASSWORD=your_password
export SPRING_PROFILES_ACTIVE=dev
```

Или используйте значения по умолчанию из `application.yml`.

#### 3. Запуск приложения

```bash
mvn clean install
mvn spring-boot:run
```

Приложение будет доступно по адресу: http://localhost:8080

### 4. Документация API

После запуска приложения документация Swagger доступна по адресу:
- http://localhost:8080/swagger-ui.html
- http://localhost:8080/api-docs

### 5. Postman коллекция

Для удобного тестирования API создана коллекция Postman:
- Импортируйте `StudyPlatform.postman_collection.json` в Postman
- Импортируйте `StudyPlatform.postman_environment.json` для переменных окружения
- Подробная инструкция в файле `POSTMAN_GUIDE.md`

## Структура проекта

```
src/
├── main/
│   ├── java/com/studyplatform/
│   │   ├── entity/          # JPA сущности
│   │   ├── repository/      # Spring Data JPA репозитории
│   │   ├── service/         # Бизнес-логика
│   │   ├── controller/      # REST контроллеры
│   │   ├── dto/             # Объекты передачи данных
│   │   ├── exception/       # Исключения и обработчики
│   │   ├── config/          # Конфигурационные классы
│   │   └── util/            # Утилиты
│   └── resources/
│       └── application.yml  # Конфигурация приложения
└── test/
    └── java/com/studyplatform/
        └── integration/     # Интеграционные тесты
```

## Модель данных

Приложение использует 15 сущностей с различными типами связей:

- **User** - пользователи системы (студенты, преподаватели, администраторы)
- **Profile** - профили пользователей (1-1 с User)
- **Category** - категории курсов
- **Course** - учебные курсы
- **Enrollment** - записи студентов на курсы
- **Module** - модули курса
- **Lesson** - уроки модуля
- **Assignment** - задания к урокам
- **Submission** - решения заданий от студентов
- **Quiz** - тесты
- **Question** - вопросы теста
- **AnswerOption** - варианты ответов
- **QuizSubmission** - результаты прохождения тестов
- **CourseReview** - отзывы о курсах
- **Tag** - теги для курсов

## Основные функции

- Управление курсами, модулями и уроками
- Регистрация студентов на курсы
- Создание и проверка домашних заданий
- Проведение тестирования знаний
- Система отзывов о курсах

## REST API

### Курсы
- `POST /api/courses` - создание курса
- `GET /api/courses` - список всех курсов
- `GET /api/courses/{id}` - получение курса по ID
- `GET /api/courses/{id}/details` - получение курса с модулями и уроками
- `PUT /api/courses/{id}` - обновление курса
- `DELETE /api/courses/{id}` - удаление курса
- `GET /api/courses/category/{categoryId}` - курсы по категории
- `GET /api/courses/teacher/{teacherId}` - курсы преподавателя

### Модули и уроки
- `POST /api/courses/{courseId}/modules` - создание модуля
- `GET /api/courses/{courseId}/modules` - модули курса
- `POST /api/modules/{moduleId}/lessons` - создание урока
- `GET /api/modules/{moduleId}/lessons` - уроки модуля

### Записи на курс
- `POST /api/courses/{courseId}/enroll?userId={userId}` - запись студента на курс
- `DELETE /api/courses/{courseId}/enroll/{userId}` - отписка от курса
- `GET /api/users/{userId}/courses` - курсы студента
- `GET /api/courses/{courseId}/students` - студенты курса

### Задания и решения
- `POST /api/lessons/{lessonId}/assignments` - создание задания
- `GET /api/assignments/{id}` - получение задания
- `GET /api/courses/{courseId}/assignments` - задания курса
- `POST /api/assignments/{assignmentId}/submit?studentId={studentId}` - отправка решения
- `GET /api/assignments/{assignmentId}/submissions` - решения по заданию
- `GET /api/users/{userId}/submissions` - решения студента
- `PUT /api/submissions/{id}/grade` - оценивание решения

### Тесты
- `POST /api/modules/{moduleId}/quiz` - создание теста
- `GET /api/quizzes/{id}` - получение теста
- `GET /api/modules/{moduleId}/quiz` - тест модуля
- `POST /api/quizzes/{quizId}/questions` - добавление вопроса
- `GET /api/quizzes/{quizId}/questions` - вопросы теста
- `POST /api/quizzes/{quizId}/submit` - прохождение теста
- `GET /api/users/{userId}/quiz-submissions` - результаты студента
- `GET /api/quizzes/{quizId}/submissions` - результаты теста

### Отзывы
- `POST /api/courses/{courseId}/reviews?studentId={studentId}` - создание отзыва
- `GET /api/courses/{courseId}/reviews` - отзывы о курсе

### Пользователи
- `POST /api/users` - создание пользователя
- `GET /api/users` - список пользователей
- `GET /api/users/{id}` - пользователь по ID
- `PUT /api/users/{id}` - обновление пользователя
- `DELETE /api/users/{id}` - удаление пользователя

### Категории и теги
- `POST /api/categories` - создание категории
- `GET /api/categories` - список категорий
- `POST /api/tags` - создание тега
- `GET /api/tags` - список тегов

## Структура базы данных

### Типы связей

**Один к одному (1-1):**
- User ↔ Profile
- Module ↔ Quiz

**Один ко многим (1-M):**
- Category → Course
- Course → Module
- Module → Lesson
- Lesson → Assignment
- Assignment → Submission
- Quiz → Question
- Question → AnswerOption
- Course → Enrollment
- Course → CourseReview
- User → Enrollment (как студент)
- User → Course (как преподаватель)
- User → Submission
- User → QuizSubmission
- User → CourseReview

**Многие ко многим (M-M):**
- Course ↔ Tag (через таблицу course_tag)
- User ↔ Course (через сущность Enrollment)

### Особенности реализации

- Все связи OneToMany и ManyToMany используют ленивую загрузку (LAZY)
- Связи ManyToOne также настроены на LAZY для оптимизации
- Каскадные операции настроены для родительских сущностей
- Уникальные ограничения для предотвращения дублирования записей

## Тестирование

### Запуск тестов локально

```bash
mvn test
```

Интеграционные тесты используют H2 in-memory базу данных и запускаются автоматически.

### Запуск тестов в Docker

```bash
# Сборка образа
docker build -t study-platform .

# Запуск тестов в контейнере
docker run --rm study-platform mvn test
```

### Типы тестов

- **Repository тесты** - проверка CRUD операций репозиториев
- **Service тесты** - проверка бизнес-логики сервисов
- **Lazy Loading тесты** - демонстрация проблем ленивой загрузки и их решения

## Предзаполнение данными

При запуске приложения (в профиле dev) автоматически создаются тестовые данные:
- Категории курсов
- Пользователи (преподаватель и студенты)
- Курс "Основы Hibernate и JPA" с модулями, уроками, заданиями и тестами

## Лицензия

Этот проект создан в учебных целях.

