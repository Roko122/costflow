# CostFlow
REST API for tracking personal expenses. 
Allows users to create, view, update and delete expenses and incomes, 
filter them by category and time period, and view summaries of their spending.

## Technologies
- Java 27
- Spring Boot 4.1
- Spring Data JPA
- H2 Database
- Maven
- JUnit 5 & Mockito
- GitHub Actions
- Docker

## Features
- Create, read, update and delete expenses and incomes
- Filter expenses and incomes by category
- View total expenses and incomes by category and time period
- View average daily spending, biggest expense and expense count in the summary
- Validate request data
- Automated unit tests and containerizing

## Data Model
### Expense
| Field         | Type              | Description                |
|---------------|-------------------|----------------------------|
| `id`          | `UUID`            | Unique ID (PK)             |
| `description` | `String`          | Description of expense     |
| `amount`      | `BigDecimal`      | Amount of expense in euros |
| `category`    | `ExpenseCategory` | Category of expense        |
| `date`        | `LocalDate`       | Date of expense            |

### Expense categories
| Category           | Description                                          |
| ------------------ | ---------------------------------------------------- |
| `GROCERIES`        | Groceries and everyday food purchases                |
| `RESTAURANTS`      | Restaurants, cafés and takeaways                     |
| `CAR`              | Car-related expenses, including fuel and maintenance |
| `PUBLIC_TRANSPORT` | Public transportation tickets and passes             |
| `HOUSING`          | Rent and other housing costs                         |
| `UTILITIES`        | Electricity, water and other utility bills           |
| `HEALTH`           | Healthcare, medicine and medical expenses            |
| `CLOTHING`         | Clothes, shoes and accessories                       |
| `ENTERTAINMENT`    | Entertainment and leisure activities                 |
| `SUBSCRIPTIONS`    | Recurring subscriptions and memberships              |
| `SHOPPING`         | General purchases and consumer goods                 |
| `TRAVEL`           | Travel, accommodation and holidays                   |
| `EDUCATION`        | Education, courses and study materials               |
| `PERSONAL_CARE`    | Hygiene, cosmetics and personal care                 |
| `INSURANCE`        | Insurance payments                                   |
| `OTHER`            | Expenses that do not fit other categories            |

### Income
| Field         | Type           | Description               |
|---------------|----------------|---------------------------|
| `id`          | `UUID`         | Unique ID (Primary Key)   |
| `description` | `String`       | Description of income     |
| `amount`      | `BigDecimal`   | Amount of income in euros |
| `source`      | `IncomeSource` | Source of income          |
| `date`        | `LocalDate`    | Date of income            |

### Income sources
| Category          | Description                                                                                             |
|-------------------|---------------------------------------------------------------------------------------------------------|
| `SALARY`          | Salary and wages                                                                                        |
| `SOCIAL_BENEFITS` | Social benefits and financial support, such as student aid, housing allowance and unemployment benefits |
| `BUSINESS`        | Business and self-employment income                                                                     |
| `INVESTMENTS`     | Investment returns and dividends                                                                        |
| `RENTAL_INCOME`   | Rental income from properties                                                                           |
| `GIFT`            | Money received as a gift                                                                                |
| `REFUND`          | Refunds and reimbursements                                                                              |
| `OTHER`           | Income that does not fit other categories                                                               |

## API endpoints
Base URL: `http://localhost:8080/api/v1`

### Expenses
| Method | Endpoint                                                   | Description                 |
|--------|------------------------------------------------------------|-----------------------------|
| GET    | `/api/v1/expenses`                                         | Get all expenses            |
| GET    | `/api/v1/expenses/{id}`                                    | Get an expense by ID        |
| POST   | `/api/v1/expenses`                                         | Create a new expense        |
| PUT    | `/api/v1/expenses/{id}`                                    | Update an existing expense  |
| DELETE | `/api/v1/expenses/{id}`                                    | Delete an expense           |
| GET    | `/api/v1/expenses?category=GROCERIES`                      | Filter expenses by category |
| GET    | `/api/v1/expenses?startDate=2026-10-01&endDate=2026-10-31` | Filter expenses by dates    |

### Incomes
| Method | Endpoint                                                  | Description                |
|--------|-----------------------------------------------------------|----------------------------|
| GET    | `/api/v1/incomes`                                         | Get all incomes            |
| GET    | `/api/v1/incomes/{id}`                                    | Get an income by ID        |
| POST   | `/api/v1/incomes`                                         | Create a new income        |
| PUT    | `/api/v1/incomes/{id}`                                    | Update an existing income  |
| DELETE | `/api/v1/incomes/{id}`                                    | Delete an income           |
| GET    | `/api/v1/incomes?category=SALARY`                         | Filter incomes by category |
| GET    | `/api/v1/incomes?startDate=2026-10-01&endDate=2026-10-31` | Filter incomes by dates    |

### Summary
| Method | Endpoint                                                   | Description                              |
|--------|------------------------------------------------------------|------------------------------------------|
| GET    | `/api/v1/summary`                                          | Get a spending summary                   |
| GET    | `/api/v1/summary?startDate=2026-10-01&endDate=2026-10-31`  | Get a spending summary for a time period |

### Example request
Create a new expense:
```http request
POST http://localhost:8080/api/v1/expenses
Content-Type: application/json
```
```json
{
  "description": "Lunch",
  "amount": 9.50,
  "category": "RESTAURANTS",
  "date": "2026-11-02"
} 
```

### Example response
Expense summary:
````json
{
  "totalIncome": 1500.00,
  "totalExpenses": 88.70,
  "balance": 1411.30,
  "averageDailyExpense": 12.67,
  "biggestExpense": {
    "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
    "description": "Groceries",
    "amount": 45.50,
    "category": "GROCERIES",
    "date": "2026-11-02"
  },
  "expenseCount": 7,
  "categoryTotals": {
    "RESTAURANTS": 45.50,
    "PUBLIC_TRANSPORT": 3.20,
    "ENTERTAINMENT": 15.00,
    "SHOPPING": 25.00
  },
  "sourceTotals": {
    "SALARY": 1200.00,
    "BUSINESS": 300.00
  }
} 
````

## Validation and Error Handling
The API validates incoming data:
- Description cannot be empty.
- Amount must be greater than zero.
- Expense category must be one of the supported categories.
- Income source must be one of the supported sources.
- Expense and Income date cannot be in the future.
- Start date cannot be after end date when searching with dates.

### Error responses
All errors use the same JSON shape:

````json
{
  "status": 404,
  "error": "Not Found",
  "message": "Expense not found with id: 3fa85f64-5717-4562-b3fc-2c963f66afa6"
}
````

- `status` - HTTP status code.
- `error` - HTTP status reason phrase.
- `message` - Human-readable explanation of what went wrong.

### HTTP status codes:
- `200 OK` - Request successful
- `201 Created` - Expense created
- `204 No Content` - Expense deleted
- `400 Bad Request` - Invalid input
- `404 Not Found` - Expense not found

### API documentation (Swagger UI)
The API is documented in a hand-written OpenAPI 3.0 spec: [`src/main/resources/static/openapi.yaml`](src/main/resources/static/openapi.yaml).

When the application is running, the spec is viewable in Swagger UI:
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Static spec: `http://localhost:8080/openapi.yaml`

## CI/CD
GitHub Actions is used to automate the development pipeline.
- Tests are executed automatically when code is pushed to main or a pull request is created.
- A Docker image is build and published to GitHub Container Registry after successful checks.

## Project structure
```
costflow/
├── .github/
│   └── workflows/
│       └── ci-cd.yaml                              # GitHub Actions CI/CD pipeline
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── fi/rkrs/costflow/
│   │   │       ├── CostflowApplication.java        # Spring Boot entry point
│   │   │       ├── controller/
│   │   │       │   ├── ExceptionController.java    # Global exception handling
│   │   │       │   ├── ExpenseController.java      # Expense REST endpoints
│   │   │       │   ├── IncomeController.java       # Income REST endpoints
│   │   │       │   └── SummaryController.java      # Summary REST endpoints
│   │   │       ├── dto/
│   │   │       │   ├── request/
│   │   │       │   │   ├── CreateExpenseRequest.java
│   │   │       │   │   └── CreateIncomeRequest.java
│   │   │       │   └── response/
│   │   │       │       ├── ExpenseResponse.java
│   │   │       │       ├── IncomeResponse.java
│   │   │       │       └── SummaryResponse.java
│   │   │       ├── exception/
│   │   │       │   └── ExpenseNotFoundException.java # Expense not found exception
│   │   │       ├── model/
│   │   │       │   ├── Expense.java                # Expense entity
│   │   │       │   ├── ExpenseCategory.java        # Expense category enum
│   │   │       │   ├── Income.java                 # Income entity
│   │   │       │   └── IncomeSource.java           # Income source enum
│   │   │       ├── repository/
│   │   │       │   ├── ExpenseRepository.java      # Expense JPA repository
│   │   │       │   └── IncomeRepository.java       # Income JPA repository
│   │   │       └── service/
│   │   │           ├── ExpenseService.java         # Expense business logic
│   │   │           ├── IncomeService.java          # Income business logic
│   │   │           └── SummaryService.java         # Summary logic
│   │   └── resources/
│   │       └── application.yaml                    # Main app configuration
│   └── test/
│       ├── java/
│       │   └── fi/rkrs/costflow/
│       │       ├── CostflowApplicationTests.java   # Context-load test
│       │       ├── controller/
│       │       ├── repository/
│       │       └── service/
│       └── resources/
│           ├── application-test.yaml               # Test-profile config
│           └── application.yaml                    # Test configuration
├── config/
│   └── checkstyle/
│       └── checkstyle.xml                          # Checkstyle rules
├── .gitattributes
├── .gitignore
├── Dockerfile
├── .dockerignore
├── LICENSE
├── README.md
├── mvnw
├── mvnw.cmd
└── pom.xml                                         # Maven project descriptor
````

## Running the application
Clone the repository:
```bash
git clone https://github.com/Roko122/costflow.git
```
Check code style with Checkstyle:
```bash
.\mvnw validate
````

Run tests and get JaCoCo test coverage:
```bash
.\mvnw clean test
````

Run the app:
```bash
.\mvnw spring-boot:run
```

## Commit messages and branches
GitHub issue number is added in the end of each commit in parentheses.

Examples:
```
Add a new login button (#12)
Fix incorrect user validation (#45)
```

Branches are named with the type of change followed by the issue number and a
short description.

Examples:
```
feature/12-add-login-button
fix/45-incorrect-user-validation
```

## Use of AI
AI was used for project ideation, to help with necessary configuration, 
helping with coding and writing the README.md, issues and commit messages. 
Everything AI generated was checked and approved by at least one group member.