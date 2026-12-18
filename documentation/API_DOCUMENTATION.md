# Smart Queue - REST API Documentation

Base URL: `http://localhost:8080`. Send `Authorization: Bearer <JWT>` on every request except those marked *Public*.

Errors use one JSON shape:

```json
{
  "timestamp": "2026-12-13T10:15:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "fieldErrors": {
    "email": "Enter a valid email address"
  }
}
```

| Status | Meaning |
|---|---|
| 400 | Validation error or invalid state change |
| 401 | Missing/invalid JWT or bad credentials |
| 403 | Role not allowed or not the owner of the resource |
| 404 | Resource not found |
| 409 | Conflict: duplicate data, active token already exists, concurrent update |

## Authentication

### Register customer

`POST /api/auth/register`

- **Access:** Public
- **Description:** Creates a customer account and returns a JWT.
- **Success status:** 201

Request body:

```json
{
  "fullName": "Demo Customer",
  "email": "customer@smartqueue.com",
  "password": "Customer@123",
  "phone": "9000000005"
}
```

Response:

```json
{
  "token": "<JWT>",
  "userId": 5,
  "fullName": "Demo Customer",
  "email": "customer@smartqueue.com",
  "role": "CUSTOMER"
}
```

### Login

`POST /api/auth/login`

- **Access:** Public
- **Description:** Logs in any role and returns a JWT.
- **Success status:** 200

Request body:

```json
{
  "email": "customer@smartqueue.com",
  "password": "Customer@123"
}
```

Response:

```json
{
  "token": "<JWT>",
  "userId": 5,
  "fullName": "Demo Customer",
  "email": "customer@smartqueue.com",
  "role": "CUSTOMER"
}
```

### Current user

`GET /api/auth/me`

- **Access:** Any logged-in user
- **Description:** Profile of the token owner.
- **Success status:** 200

Response:

```json
{
  "id": 5,
  "fullName": "Demo Customer",
  "email": "customer@smartqueue.com",
  "phone": "9000000005",
  "role": "CUSTOMER"
}
```

## Catalogue

### List branches

`GET /api/branches`

- **Access:** Public
- **Description:** Active branches.
- **Success status:** 200

Response:

```json
[
  {
    "id": 1,
    "name": "Main Branch",
    "code": "BR001",
    "address": "MG Road",
    "city": "Hyderabad",
    "active": true
  }
]
```

### List services

`GET /api/services`

- **Access:** Public
- **Description:** Active banking services.
- **Success status:** 200

Response:

```json
[
  {
    "id": 1,
    "name": "Cash Deposit",
    "code": "CD",
    "description": "Deposit cash into an account",
    "avgServiceMinutes": 4,
    "active": true
  }
]
```

## Tokens

### Generate token

`POST /api/tokens`

- **Access:** CUSTOMER
- **Description:** Creates a token and returns its queue position and estimated wait.
- **Success status:** 201

Request body:

```json
{
  "branchId": 1,
  "serviceId": 1
}
```

Response:

```json
{
  "id": 12,
  "tokenNumber": "CD-003",
  "status": "WAITING",
  "businessDate": "2026-12-13",
  "branchId": 1,
  "branchName": "Main Branch",
  "serviceId": 1,
  "serviceName": "Cash Deposit",
  "serviceCode": "CD",
  "counterId": null,
  "counterName": null,
  "customerName": "Demo Customer",
  "position": 3,
  "peopleAhead": 2,
  "estimatedWaitMinutes": 4,
  "nowServing": "CD-001",
  "createdAt": "2026-12-13T10:15:00",
  "calledAt": null,
  "startedAt": null,
  "completedAt": null
}
```

### My tokens (history)

`GET /api/tokens/my`

- **Access:** CUSTOMER
- **Description:** All tokens of the customer, newest first.
- **Success status:** 200

Response:

```json
[
  {
    "id": 12,
    "tokenNumber": "CD-003",
    "status": "WAITING",
    "businessDate": "2026-12-13",
    "branchId": 1,
    "branchName": "Main Branch",
    "serviceId": 1,
    "serviceName": "Cash Deposit",
    "serviceCode": "CD",
    "counterId": null,
    "counterName": null,
    "customerName": "Demo Customer",
    "position": 3,
    "peopleAhead": 2,
    "estimatedWaitMinutes": 4,
    "nowServing": "CD-001",
    "createdAt": "2026-12-13T10:15:00",
    "calledAt": null,
    "startedAt": null,
    "completedAt": null
  }
]
```

### My active tokens

`GET /api/tokens/my/active`

- **Access:** CUSTOMER
- **Description:** Tokens that are WAITING, CALLED or SERVING.
- **Success status:** 200

Response:

```json
[
  {
    "id": 12,
    "tokenNumber": "CD-003",
    "status": "WAITING",
    "businessDate": "2026-12-13",
    "branchId": 1,
    "branchName": "Main Branch",
    "serviceId": 1,
    "serviceName": "Cash Deposit",
    "serviceCode": "CD",
    "counterId": null,
    "counterName": null,
    "customerName": "Demo Customer",
    "position": 3,
    "peopleAhead": 2,
    "estimatedWaitMinutes": 4,
    "nowServing": "CD-001",
    "createdAt": "2026-12-13T10:15:00",
    "calledAt": null,
    "startedAt": null,
    "completedAt": null
  }
]
```

### Get token

`GET /api/tokens/{id}`

- **Access:** CUSTOMER (own) / STAFF / ADMIN
- **Description:** One token with live position data.
- **Success status:** 200

Response:

```json
{
  "id": 12,
  "tokenNumber": "CD-003",
  "status": "WAITING",
  "businessDate": "2026-12-13",
  "branchId": 1,
  "branchName": "Main Branch",
  "serviceId": 1,
  "serviceName": "Cash Deposit",
  "serviceCode": "CD",
  "counterId": null,
  "counterName": null,
  "customerName": "Demo Customer",
  "position": 3,
  "peopleAhead": 2,
  "estimatedWaitMinutes": 4,
  "nowServing": "CD-001",
  "createdAt": "2026-12-13T10:15:00",
  "calledAt": null,
  "startedAt": null,
  "completedAt": null
}
```

### Cancel token

`PUT /api/tokens/{id}/cancel`

- **Access:** CUSTOMER (own)
- **Description:** Cancels a WAITING or CALLED token.
- **Success status:** 200

Response:

```json
{
  "id": 12,
  "tokenNumber": "CD-003",
  "status": "CANCELLED",
  "businessDate": "2026-12-13",
  "branchId": 1,
  "branchName": "Main Branch",
  "serviceId": 1,
  "serviceName": "Cash Deposit",
  "serviceCode": "CD",
  "counterId": null,
  "counterName": null,
  "customerName": "Demo Customer",
  "position": 0,
  "peopleAhead": 0,
  "estimatedWaitMinutes": 0,
  "nowServing": "CD-001",
  "createdAt": "2026-12-13T10:15:00",
  "calledAt": null,
  "startedAt": null,
  "completedAt": null
}
```

## Queue

### Queue of one service

`GET /api/queue/{serviceId}?branchId=1`

- **Access:** Any logged-in user
- **Description:** Live state of one service queue.
- **Success status:** 200

Response:

```json
{
  "branchId": 1,
  "branchName": "Main Branch",
  "serviceId": 1,
  "serviceName": "Cash Deposit",
  "serviceCode": "CD",
  "waitingCount": 3,
  "avgServiceMinutes": 4,
  "nowServing": [
    {
      "tokenNumber": "CD-001",
      "counterName": "Counter 1",
      "status": "SERVING"
    }
  ],
  "nextTokens": [
    "CD-002",
    "CD-003",
    "CD-004"
  ]
}
```

### Queues of a branch

`GET /api/queue/branch/{branchId}`

- **Access:** Any logged-in user
- **Description:** Live state of every service queue of a branch.
- **Success status:** 200

Response:

```json
[
  {
    "branchId": 1,
    "branchName": "Main Branch",
    "serviceId": 1,
    "serviceName": "Cash Deposit",
    "serviceCode": "CD",
    "waitingCount": 3,
    "avgServiceMinutes": 4,
    "nowServing": [
      {
        "tokenNumber": "CD-001",
        "counterName": "Counter 1",
        "status": "SERVING"
      }
    ],
    "nextTokens": [
      "CD-002",
      "CD-003",
      "CD-004"
    ]
  }
]
```

## Notifications

### My notifications

`GET /api/notifications/my`

- **Access:** Any logged-in user
- **Description:** Latest 30 notifications.
- **Success status:** 200

Response:

```json
[
  {
    "id": 1,
    "type": "TOKEN_GENERATED",
    "message": "Your token CD-003 ...",
    "tokenId": 12,
    "tokenNumber": "CD-003",
    "read": false,
    "createdAt": "2026-12-13T10:15:00"
  }
]
```

### Mark notification read

`PUT /api/notifications/{id}/read`

- **Access:** Any logged-in user
- **Description:** Marks one notification as read.
- **Success status:** 200

Response:

```json
{
  "id": 1,
  "type": "TOKEN_GENERATED",
  "message": "Your token CD-003 ...",
  "tokenId": 12,
  "tokenNumber": "CD-003",
  "read": true,
  "createdAt": "2026-12-13T10:15:00"
}
```

## Staff

### Counter queue

`GET /api/staff/queue`

- **Access:** STAFF
- **Description:** Counter info, current token and waiting list.
- **Success status:** 200

Response:

```json
{
  "staffName": "Ravi Kumar",
  "employeeCode": "EMP001",
  "branchId": 1,
  "branchName": "Main Branch",
  "counterId": 1,
  "counterName": "Counter 1",
  "counterServiceId": null,
  "counterServiceName": null,
  "current": {
    "id": 12,
    "tokenNumber": "CD-003",
    "status": "CALLED",
    "businessDate": "2026-12-13",
    "branchId": 1,
    "branchName": "Main Branch",
    "serviceId": 1,
    "serviceName": "Cash Deposit",
    "serviceCode": "CD",
    "counterId": 1,
    "counterName": "Counter 1",
    "customerName": "Demo Customer",
    "position": 0,
    "peopleAhead": 0,
    "estimatedWaitMinutes": 0,
    "nowServing": "CD-001",
    "createdAt": "2026-12-13T10:15:00",
    "calledAt": "2026-12-13T10:20:00",
    "startedAt": null,
    "completedAt": null
  },
  "waiting": [
    {
      "id": 12,
      "tokenNumber": "CD-003",
      "status": "WAITING",
      "businessDate": "2026-12-13",
      "branchId": 1,
      "branchName": "Main Branch",
      "serviceId": 1,
      "serviceName": "Cash Deposit",
      "serviceCode": "CD",
      "counterId": null,
      "counterName": null,
      "customerName": "Demo Customer",
      "position": 3,
      "peopleAhead": 2,
      "estimatedWaitMinutes": 4,
      "nowServing": "CD-001",
      "createdAt": "2026-12-13T10:15:00",
      "calledAt": null,
      "startedAt": null,
      "completedAt": null
    }
  ],
  "waitingCount": 1,
  "servedToday": 5,
  "skippedToday": 0
}
```

### Call next

`POST /api/staff/call-next`

- **Access:** STAFF
- **Description:** Locks and calls the next waiting token. Optional serviceId for all-service counters.
- **Success status:** 200

Request body:

```json
{
  "serviceId": null
}
```

Response:

```json
{
  "id": 12,
  "tokenNumber": "CD-003",
  "status": "CALLED",
  "businessDate": "2026-12-13",
  "branchId": 1,
  "branchName": "Main Branch",
  "serviceId": 1,
  "serviceName": "Cash Deposit",
  "serviceCode": "CD",
  "counterId": 1,
  "counterName": "Counter 1",
  "customerName": "Demo Customer",
  "position": 0,
  "peopleAhead": 0,
  "estimatedWaitMinutes": 0,
  "nowServing": "CD-001",
  "createdAt": "2026-12-13T10:15:00",
  "calledAt": "2026-12-13T10:20:00",
  "startedAt": null,
  "completedAt": null
}
```

### Start serving

`PUT /api/staff/tokens/{id}/start`

- **Access:** STAFF
- **Description:** CALLED -> SERVING.
- **Success status:** 200

Response:

```json
{
  "id": 12,
  "tokenNumber": "CD-003",
  "status": "SERVING",
  "businessDate": "2026-12-13",
  "branchId": 1,
  "branchName": "Main Branch",
  "serviceId": 1,
  "serviceName": "Cash Deposit",
  "serviceCode": "CD",
  "counterId": 1,
  "counterName": "Counter 1",
  "customerName": "Demo Customer",
  "position": 0,
  "peopleAhead": 0,
  "estimatedWaitMinutes": 0,
  "nowServing": "CD-001",
  "createdAt": "2026-12-13T10:15:00",
  "calledAt": "2026-12-13T10:20:00",
  "startedAt": "2026-12-13T10:21:00",
  "completedAt": null
}
```

### Complete service

`PUT /api/staff/tokens/{id}/complete`

- **Access:** STAFF
- **Description:** SERVING -> COMPLETED.
- **Success status:** 200

Response:

```json
{
  "id": 12,
  "tokenNumber": "CD-003",
  "status": "COMPLETED",
  "businessDate": "2026-12-13",
  "branchId": 1,
  "branchName": "Main Branch",
  "serviceId": 1,
  "serviceName": "Cash Deposit",
  "serviceCode": "CD",
  "counterId": 1,
  "counterName": "Counter 1",
  "customerName": "Demo Customer",
  "position": 0,
  "peopleAhead": 0,
  "estimatedWaitMinutes": 0,
  "nowServing": "CD-001",
  "createdAt": "2026-12-13T10:15:00",
  "calledAt": "2026-12-13T10:20:00",
  "startedAt": null,
  "completedAt": "2026-12-13T10:25:00"
}
```

### Skip token

`PUT /api/staff/tokens/{id}/skip`

- **Access:** STAFF
- **Description:** CALLED -> SKIPPED (customer absent).
- **Success status:** 200

Response:

```json
{
  "id": 12,
  "tokenNumber": "CD-003",
  "status": "SKIPPED",
  "businessDate": "2026-12-13",
  "branchId": 1,
  "branchName": "Main Branch",
  "serviceId": 1,
  "serviceName": "Cash Deposit",
  "serviceCode": "CD",
  "counterId": 1,
  "counterName": "Counter 1",
  "customerName": "Demo Customer",
  "position": 0,
  "peopleAhead": 0,
  "estimatedWaitMinutes": 0,
  "nowServing": "CD-001",
  "createdAt": "2026-12-13T10:15:00",
  "calledAt": "2026-12-13T10:20:00",
  "startedAt": null,
  "completedAt": null
}
```

## Admin - Services

### List all services

`GET /api/admin/services`

- **Access:** ADMIN
- **Description:** Active and inactive services.
- **Success status:** 200

Response:

```json
[
  {
    "id": 1,
    "name": "Cash Deposit",
    "code": "CD",
    "description": "Deposit cash into an account",
    "avgServiceMinutes": 4,
    "active": true
  }
]
```

### Create service

`POST /api/admin/services`

- **Access:** ADMIN
- **Description:** Adds a banking service (own queue).
- **Success status:** 201

Request body:

```json
{
  "name": "Loan Enquiry",
  "code": "LE",
  "description": "Loan information",
  "avgServiceMinutes": 10,
  "active": true
}
```

Response:

```json
{
  "id": 8,
  "name": "Loan Enquiry",
  "code": "LE",
  "description": "Deposit cash into an account",
  "avgServiceMinutes": 10,
  "active": true
}
```

### Update service

`PUT /api/admin/services/{id}`

- **Access:** ADMIN
- **Description:** Updates a service.
- **Success status:** 200

Request body:

```json
{
  "name": "Cash Deposit",
  "code": "CD",
  "description": "Deposit cash",
  "avgServiceMinutes": 5,
  "active": true
}
```

Response:

```json
{
  "id": 1,
  "name": "Cash Deposit",
  "code": "CD",
  "description": "Deposit cash into an account",
  "avgServiceMinutes": 5,
  "active": true
}
```

### Delete service

`DELETE /api/admin/services/{id}`

- **Access:** ADMIN
- **Description:** Deletes an unused service, otherwise deactivates it.
- **Success status:** 200

Response:

```json
{
  "message": "Service deleted"
}
```

## Admin - Branches

### List all branches

`GET /api/admin/branches`

- **Access:** ADMIN
- **Description:** Active and inactive branches.
- **Success status:** 200

Response:

```json
[
  {
    "id": 1,
    "name": "Main Branch",
    "code": "BR001",
    "address": "MG Road",
    "city": "Hyderabad",
    "active": true
  }
]
```

### Create branch

`POST /api/admin/branches`

- **Access:** ADMIN
- **Description:** Adds a branch.
- **Success status:** 201

Request body:

```json
{
  "name": "Gachibowli Branch",
  "code": "BR002",
  "address": "Financial District",
  "city": "Hyderabad",
  "active": true
}
```

Response:

```json
{
  "id": 2,
  "name": "Gachibowli Branch",
  "code": "BR002",
  "address": "MG Road",
  "city": "Hyderabad",
  "active": true
}
```

### Update branch

`PUT /api/admin/branches/{id}`

- **Access:** ADMIN
- **Description:** Updates a branch.
- **Success status:** 200

Request body:

```json
{
  "name": "Main Branch",
  "code": "BR001",
  "address": "MG Road",
  "city": "Hyderabad",
  "active": true
}
```

Response:

```json
{
  "id": 1,
  "name": "Main Branch",
  "code": "BR001",
  "address": "MG Road",
  "city": "Hyderabad",
  "active": true
}
```

## Admin - Counters

### List counters

`GET /api/admin/counters`

- **Access:** ADMIN
- **Description:** All counters with assigned staff.
- **Success status:** 200

Response:

```json
[
  {
    "id": 1,
    "branchId": 1,
    "branchName": "Main Branch",
    "name": "Counter 1",
    "serviceId": null,
    "serviceName": null,
    "active": true,
    "staffId": 1,
    "staffName": "Ravi Kumar"
  }
]
```

### Create counter

`POST /api/admin/counters`

- **Access:** ADMIN
- **Description:** Adds a counter. serviceId null = serves all services.
- **Success status:** 201

Request body:

```json
{
  "branchId": 1,
  "name": "Counter 5",
  "serviceId": null,
  "active": true
}
```

Response:

```json
{
  "id": 6,
  "branchId": 1,
  "branchName": "Main Branch",
  "name": "Counter 5",
  "serviceId": null,
  "serviceName": null,
  "active": true,
  "staffId": null,
  "staffName": null
}
```

### Update counter

`PUT /api/admin/counters/{id}`

- **Access:** ADMIN
- **Description:** Updates a counter.
- **Success status:** 200

Request body:

```json
{
  "branchId": 1,
  "name": "Counter 1",
  "serviceId": 1,
  "active": true
}
```

Response:

```json
{
  "id": 1,
  "branchId": 1,
  "branchName": "Main Branch",
  "name": "Counter 1",
  "serviceId": null,
  "serviceName": null,
  "active": true,
  "staffId": 1,
  "staffName": "Ravi Kumar"
}
```

### Delete counter

`DELETE /api/admin/counters/{id}`

- **Access:** ADMIN
- **Description:** Deletes an unused counter, otherwise deactivates it.
- **Success status:** 200

Response:

```json
{
  "message": "Counter deleted"
}
```

## Admin - Staff

### List staff

`GET /api/admin/staff`

- **Access:** ADMIN
- **Description:** All staff members.
- **Success status:** 200

Response:

```json
[
  {
    "id": 1,
    "userId": 2,
    "fullName": "Ravi Kumar",
    "email": "staff1@smartqueue.com",
    "phone": "9000000002",
    "employeeCode": "EMP001",
    "branchId": 1,
    "branchName": "Main Branch",
    "counterId": 1,
    "counterName": "Counter 1",
    "active": true
  }
]
```

### Register staff

`POST /api/admin/staff`

- **Access:** ADMIN
- **Description:** Creates a staff account (optionally with a counter).
- **Success status:** 201

Request body:

```json
{
  "fullName": "Kiran Rao",
  "email": "kiran@smartqueue.com",
  "password": "Staff@123",
  "phone": "9000000010",
  "employeeCode": "EMP010",
  "branchId": 1,
  "counterId": 4,
  "active": true
}
```

Response:

```json
{
  "id": 4,
  "userId": 2,
  "fullName": "Kiran Rao",
  "email": "kiran@smartqueue.com",
  "phone": "9000000002",
  "employeeCode": "EMP010",
  "branchId": 1,
  "branchName": "Main Branch",
  "counterId": 4,
  "counterName": "Counter 4",
  "active": true
}
```

### Update staff

`PUT /api/admin/staff/{id}`

- **Access:** ADMIN
- **Description:** Updates a staff member (password optional).
- **Success status:** 200

Request body:

```json
{
  "fullName": "Ravi Kumar",
  "email": "staff1@smartqueue.com",
  "password": "",
  "phone": "9000000002",
  "employeeCode": "EMP001",
  "branchId": 1,
  "counterId": 1,
  "active": true
}
```

Response:

```json
{
  "id": 1,
  "userId": 2,
  "fullName": "Ravi Kumar",
  "email": "staff1@smartqueue.com",
  "phone": "9000000002",
  "employeeCode": "EMP001",
  "branchId": 1,
  "branchName": "Main Branch",
  "counterId": 1,
  "counterName": "Counter 1",
  "active": true
}
```

### Assign counter

`PUT /api/admin/staff/{id}/assign-counter`

- **Access:** ADMIN
- **Description:** Assigns (or with null removes) the counter of a staff member.
- **Success status:** 200

Request body:

```json
{
  "counterId": 2
}
```

Response:

```json
{
  "id": 1,
  "userId": 2,
  "fullName": "Ravi Kumar",
  "email": "staff1@smartqueue.com",
  "phone": "9000000002",
  "employeeCode": "EMP001",
  "branchId": 1,
  "branchName": "Main Branch",
  "counterId": 2,
  "counterName": "Counter 2",
  "active": true
}
```

### Deactivate staff

`DELETE /api/admin/staff/{id}`

- **Access:** ADMIN
- **Description:** Deactivates the account and frees the counter.
- **Success status:** 200

Response:

```json
{
  "message": "Staff member deactivated and unassigned from the counter"
}
```

## Admin - Reports

### Tokens report

`GET /api/admin/tokens?date=2026-12-13&status=COMPLETED&serviceId=1`

- **Access:** ADMIN
- **Description:** All tokens of a day; every filter is optional.
- **Success status:** 200

Response:

```json
[
  {
    "id": 12,
    "tokenNumber": "CD-003",
    "status": "WAITING",
    "businessDate": "2026-12-13",
    "branchId": 1,
    "branchName": "Main Branch",
    "serviceId": 1,
    "serviceName": "Cash Deposit",
    "serviceCode": "CD",
    "counterId": null,
    "counterName": null,
    "customerName": "Demo Customer",
    "position": 3,
    "peopleAhead": 2,
    "estimatedWaitMinutes": 4,
    "nowServing": "CD-001",
    "createdAt": "2026-12-13T10:15:00",
    "calledAt": null,
    "startedAt": null,
    "completedAt": null
  }
]
```

### Queue monitor

`GET /api/admin/queues`

- **Access:** ADMIN
- **Description:** Live state of every queue of every branch.
- **Success status:** 200

Response:

```json
[
  {
    "branchId": 1,
    "branchName": "Main Branch",
    "serviceId": 1,
    "serviceName": "Cash Deposit",
    "serviceCode": "CD",
    "waitingCount": 3,
    "avgServiceMinutes": 4,
    "nowServing": [
      {
        "tokenNumber": "CD-001",
        "counterName": "Counter 1",
        "status": "SERVING"
      }
    ],
    "nextTokens": [
      "CD-002",
      "CD-003",
      "CD-004"
    ]
  }
]
```

### Analytics

`GET /api/admin/analytics?days=7`

- **Access:** ADMIN
- **Description:** Daily statistics and trends.
- **Success status:** 200

Response:

```json
{
  "totalToday": 20,
  "waitingNow": 4,
  "inProgressNow": 2,
  "completedToday": 12,
  "cancelledToday": 1,
  "skippedToday": 1,
  "avgWaitMinutes": 6.5,
  "avgServiceMinutes": 4.2,
  "activeCounters": 4,
  "activeStaff": 3,
  "totalCustomers": 25,
  "byService": [
    {
      "name": "Cash Deposit",
      "count": 8
    }
  ],
  "byStatus": [
    {
      "status": "COMPLETED",
      "count": 12
    }
  ],
  "dailyTrend": [
    {
      "date": "2026-12-13",
      "generated": 20,
      "completed": 12,
      "cancelled": 1
    }
  ],
  "hourly": [
    {
      "hour": 10,
      "count": 6
    }
  ],
  "counterPerformance": [
    {
      "counterName": "Main Branch / Counter 1",
      "served": 7
    }
  ]
}
```

## WebSocket (STOMP)

Endpoint: `ws://localhost:8080/ws` (native WebSocket). Send the JWT in the STOMP CONNECT header `Authorization: Bearer <JWT>`.

| Destination | Who | Payload |
|---|---|---|
| `/topic/queue/{branchId}/{serviceId}` | any logged-in user | `QueueSnapshot` (waiting count, now serving, next tokens) |
| `/topic/staff/{branchId}` | STAFF, ADMIN | `QueueEvent` {type, branchId, serviceId, tokenId, tokenNumber} |
| `/topic/customer/{userId}` | the customer with that id only | `SocketNotification` {type, message, tokenId, tokenNumber} |
