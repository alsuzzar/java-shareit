# java-shareit

ShareIt is a backend service for lending and borrowing items.
It was developed as part of Yandex Practicum’s Java Developer course and reviewed by a course reviewer.
It follows the requirements of the course assignment.
Postman tests are developed by course management team.

## Current status

The user, item, booking, and comment features are implemented in the current version.
Item requests are currently in development.

## How it works

- Users create profiles and add items they are willing to share.
- Other users can search available items and request bookings.
- Item owners approve or reject booking requests.
- Users can view their bookings; item owners can view bookings for their items.
Both lists support filtering by state.
- A user can comment on an item after an approved booking has ended.

## Tech stack

- Java 21
- Spring Boot 3.3.2
- Spring Web
- Spring Data JPA
- PostgreSQL 16
- Maven
- Docker Compose

## Run locally

Prerequisites: Java 21, Maven, and Docker Desktop.

Build the application from the project root:

```bash
mvn clean package
```

Start the API and PostgreSQL:

```bash
docker compose up --build -d
```

Check that both containers are running:

```bash
docker compose ps
```

The API is available at `http://localhost:8080`.
The database tables are initialized from `src/main/resources/schema.sql`.

Stop the containers:

```bash
docker compose down
```

## API

Requests made on behalf of a user require the `X-Sharer-User-Id` header.
It is required for creating, listing, updating, or deleting a user's items; adding an item comment; and all booking endpoints.
It is not required for `/users`, item search, or retrieving a single item.

### Users

| Method   | Path          | Description    |
|----------|---------------|----------------|
| `POST`   | `/users`      | Create a user  |
| `GET`    | `/users`      | List all users |
| `GET`    | `/users/{id}` | Get a user     |
| `PATCH`  | `/users/{id}` | Update a user  |
| `DELETE` | `/users/{id}` | Delete a user  |

### Items

| Method   | Path                        | Description                                                      |
|----------|-----------------------------|------------------------------------------------------------------|
| `POST`   | `/items`                    | Add an item                                                      |
| `GET`    | `/items`                    | List items owned by the specified user                           |
| `GET`    | `/items/{itemId}`           | Get an item                                                      |
| `GET`    | `/items/search?text={text}` | Search available items by name or description (case-insensitive) |
| `PATCH`  | `/items/{itemId}`           | Partially update an item                                         |
| `DELETE` | `/items/{itemId}`           | Delete an item                                                   |
| `POST`   | `/items/{itemId}/comment`   | Add a comment to an item                                         |

### Bookings

| Method  | Path                                   | Description                        |
|---------|----------------------------------------|------------------------------------|
| `POST`  | `/bookings`                            | Create a booking                   |
| `PATCH` | `/bookings/{bookingId}?approved=true`  | Approve a booking                  |
| `PATCH` | `/bookings/{bookingId}?approved=false` | Reject a booking                   |
| `GET`   | `/bookings/{bookingId}`                | Get a booking                      |
| `GET`   | `/bookings?state={state}`              | List the user's bookings           |
| `GET`   | `/bookings/owner?state={state}`        | List bookings for the user's items |

## Example requests

Create two users: an owner and a booker.

```bash
curl -X POST http://localhost:8080/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Anna",
    "email": "anna@example.com"
  }'
```

```bash
curl -X POST http://localhost:8080/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Ben",
    "email": "ben@example.com"
  }'
```

Add an item as the owner. Replace `1` with the owner's ID.

```bash
curl -X POST http://localhost:8080/items \
  -H "Content-Type: application/json" \
  -H "X-Sharer-User-Id: 1" \
  -d '{
    "name": "Drill",
    "description": "Cordless drill",
    "available": true
  }'
```

Create a booking as the booker.
Replace the IDs with the values returned by the API.
Replace the example values below with a future time interval before sending the request.

```bash
curl -X POST http://localhost:8080/bookings \
  -H "Content-Type: application/json" \
  -H "X-Sharer-User-Id: 2" \
  -d '{
    "itemId": 1,
    "start": "2027-12-10T10:00:00",
    "end": "2027-12-11T10:00:00"
  }'
```

Partially update an item by changing only its availability.

```bash
curl -X PATCH http://localhost:8080/items/1 \
  -H "Content-Type: application/json" \
  -H "X-Sharer-User-Id: 1" \
  -d '{
    "available": false
  }'
```

Add a comment after an approved booking has ended.
Replace the IDs with the booker’s and item’s IDs.

```bash
curl -X POST http://localhost:8080/items/1/comment \
  -H "Content-Type: application/json" \
  -H "X-Sharer-User-Id: 2" \
  -d '{
    "text": "The drill worked well."
  }'
```

Delete an item as its owner.
Replace the IDs with the owner’s and item’s IDs.

```bash
curl -X DELETE http://localhost:8080/items/1 \
  -H "X-Sharer-User-Id: 1"
```