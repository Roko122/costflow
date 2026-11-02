# Costflow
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
| `TRANSPORT`        | General transportation expenses                      |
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
| Kenttä        | Java-tyyppi    | Kuvaus                    |
|---------------|----------------|---------------------------|
| `id`          | `UUID`         | Unique ID (Primary Key)   |
| `description` | `String`       | Description of income     |
| `amount`      | `BigDecimal`   | Amount of income in euros |
| `source`      | `IncomeSource` | Source of income          |
| `date`        | `LocalDate`    | Date of income            |

### Income categories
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
Base URL: `http://localhost:8080/api/v1/expenses`

### Expenses
| Method | Endpoint                                                   | Description                 |
|--------|------------------------------------------------------------|-----------------------------|
| GET    | `/api/v1/expenses`                                         | Get all expenses            |
| GET    | `/api/v1/expenses/{id}`                                    | Get an expense by ID        |
| POST   | `/api/v1/expenses`                                         | Create a new expense        |
| PUT    | `/api/v1/expenses/{id}`                                    | Update an existing expense  |
| DELETE | `/api/v1/expenses/{id}`                                    | Delete an expense           |
| GET    | `/api/v1/expenses?category=FOOD`                           | Filter expenses by category |
| GET    | `/api/v1/expenses?startDate=2026-10-01&endDate=2026-10-31` | Filter expenses by dates    |

### Incomes
| Method | Endpoint                                                  | Description                |
|--------|-----------------------------------------------------------|----------------------------|
| GET    | `/api/v1/incomes`                                         | Get all incomes            |
| GET    | `/api/v1/incomes/{id}`                                    | Get an income by ID        |
| POST   | `/api/v1/incomes`                                         | Create a new income        |
| PUT    | `/api/v1/expenses/{id}`                                   | Update an existing income  |
| DELETE | `/api/v1/incomes/{id}`                                    | Delete an income           |
| GET    | `/api/v1/expenses?category=SALARY`                        | Filter incomes by category |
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
  "category": "FOOD",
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
  "categoryTotals": {
    "FOOD": 45.50,
    "TRANSPORT": 3.20,
    "ENTERTAINMENT": 15.00,
    "SHOPPING": 25.00
  }
} 
````

## Validation and Error Handling
The API validates incoming data:
- Description cannot be empty.
- Amount must be greater than zero.
- Category must be one of the supported categories.
- Expense date cannot be in the future.

### HTTP status codes:
- `200 OK` - Request successful
- `201 Created` - Expense created
- `204 No Content` - Expense deleted
- `400 Bad Request` - Invalid input
- `404 Not Found` - Expense not found

## CI/CD
GitHub Actions is used to automate the development pipeline.
- Tests are executed automatically when code is pushed to main or a pull request is created.
- A Docker image is build and published to GitHub Container Registry after successful checks.

## Running the application
Clone the repository:
```bash
git clone https://github.com/Roko122/costflow.git
```

Run tests and get JaCoCo test coverage:
```bash
.\mvnw clean test
````

Run the app:
```bash
.\mvnw spring-boot:run
```

### Use of AI
AI was used for project ideation, to help with 
necessary configuration, helping with coding and writing the README.md. 
Everything AI generated was checked and approved by at least one group member.