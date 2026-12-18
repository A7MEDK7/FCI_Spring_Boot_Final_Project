# Clinic System API

REST API for a small clinic: doctors, patients, and the appointments booked between them.
Java 17 + Spring Boot 3, split into four Maven modules following Clean Architecture.

## Stack

| Layer | Technology |
| --- | --- |
| Language | Java 17 |
| Framework | Spring Boot 3.2.5 (Web, Data JPA, Validation) |
| ORM | Hibernate 6 |
| Database | PostgreSQL (schema created by hand, `ddl-auto=validate`) |
| Build | Maven (multi-module) |
| Testing | Postman collection in `postman/` |

## Modules

The project is one Maven reactor with four modules. Dependencies point inwards only:
`api -> application -> domain` and `api -> infrastructure -> domain`.

```
clinic-system
├── clinic-domain          entities, enums, exceptions, repository contracts
│   └── src/main/java/com/clinic/domain
│       ├── entity         Doctor, Patient, Appointment
│       ├── enums          AppointmentStatus
│       ├── exception      NotFoundException, ConflictException
│       └── contract       DoctorRepository, PatientRepository, AppointmentRepository
├── clinic-application     use cases: DTOs, mappers, services
│   └── src/main/java/com/clinic/application
│       ├── contract       service interfaces
│       ├── dto            requests and responses
│       ├── mapper         entity <-> DTO
│       └── service        service implementations
├── clinic-infrastructure  persistence: Spring Data JPA + adapters
│   └── src/main/java/com/clinic/infrastructure/repositories
└── clinic-api             controllers, error handling, Spring Boot entry point
    └── src/main/java/com/clinic/api
        ├── controller
        └── exception
```

Why the repository contracts live in the domain module: the services need persistence, but they
must not depend on JPA. `com.clinic.domain.contract.*` declares what the domain needs, and
`com.clinic.infrastructure.repositories.*Impl` implements it with Spring Data. Swapping the
database later means rewriting the infrastructure module only.

## Running the project

**1. Create the database**

In pgAdmin: right click *Databases* -> *Create* -> name it `clinic`.
Or from a terminal: `createdb clinic`.

**2. Run the schema script**

Open `db/schema.sql` in the pgAdmin Query Tool and execute it. It creates the three tables and
inserts two doctors, two patients, and two appointments.

The application never creates or alters tables (`spring.jpa.hibernate.ddl-auto=validate`).
If an entity does not match its table, the application refuses to start and prints the column
that failed, which is exactly what we want: the schema is the source of truth.

**3. Check the connection settings**

`clinic-api/src/main/resources/application.yml` holds the URL, username, and password.

**4. Run it**

Open the project in IntelliJ IDEA (it detects the Maven reactor), wait for the import, then run
`ClinicSystemApplication`. Or from the terminal:

```bash
mvn clean install
mvn -pl clinic-api spring-boot:run
```

The API starts on `http://localhost:8080`.

## Endpoints

| Method | Path | Description | Success |
| --- | --- | --- | --- |
| GET | `/api/doctors` | all doctors | 200 |
| GET | `/api/doctors/{id}` | one doctor | 200 |
| POST | `/api/doctors` | create a doctor | 201 |
| PUT | `/api/doctors/{id}` | update a doctor | 200 |
| DELETE | `/api/doctors/{id}` | delete a doctor | 204 |
| GET | `/api/doctors/{id}/appointments` | appointments of one doctor | 200 |
| GET | `/api/patients` | all patients | 200 |
| GET | `/api/patients/{id}` | one patient (with computed `age`) | 200 |
| POST | `/api/patients` | create a patient | 201 |
| PUT | `/api/patients/{id}` | update a patient | 200 |
| DELETE | `/api/patients/{id}` | delete a patient | 204 |
| GET | `/api/patients/{id}/appointments` | appointments of one patient | 200 |
| GET | `/api/appointments` | all appointments | 200 |
| GET | `/api/appointments/{id}` | one appointment | 200 |
| POST | `/api/appointments` | book an appointment | 201 |
| PUT | `/api/appointments/{id}` | move / edit an appointment (409 when `DONE`) | 200 |
| DELETE | `/api/appointments/{id}` | delete a cancelled or finished appointment (409 when `BOOKED`) | 204 |
| PUT | `/api/appointments/{id}/cancel` | cancel (BOOKED -> CANCELLED) | 200 |
| PUT | `/api/appointments/{id}/done` | close (BOOKED -> DONE) | 200 |

Request bodies:

```json
// POST /api/doctors, PUT /api/doctors/{id}
{ "name": "Dr. Hany Fathy", "specialty": "Cardiology", "room": "A12" }

// POST /api/patients, PUT /api/patients/{id}
{ "name": "Youssef Ali", "phone": "01012345678", "birthDate": "1999-04-12" }

// POST /api/appointments, PUT /api/appointments/{id}
{ "doctorId": 1, "patientId": 1, "startsAt": "2027-01-05T10:00:00", "reason": "Chest pain" }
```

`status` is never accepted from the client. A new appointment is always `BOOKED`.

## Business rules

| # | Rule | Status |
| --- | --- | --- |
| 1 | A doctor cannot have two appointments at the same moment | 409 |
| 2 | A patient cannot have two appointments at the same moment | 409 |
| 3 | A doctor cannot have more than 8 appointments per day | 409 |
| 4 | Only `BOOKED` appointments can be cancelled or closed | 409 |
| 5 | A patient phone number is unique | 409 |
| 6 | A doctor or patient with appointments cannot be deleted | 409 |
| 7 | A `DONE` appointment cannot be edited: a finished visit is a historical record | 409 |
| 8 | A `BOOKED` appointment cannot be deleted; cancel it or close it first | 409 |

Rules 1-3 are checked on create and on update. When an appointment is updated, its own row is
excluded from the check so it does not conflict with itself.

Rules 4, 7 and 8 follow the life of an appointment. It is created `BOOKED`, and from there it is
either cancelled or closed:

| Status | `PUT` (edit) | `DELETE` | `PUT .../cancel` | `PUT .../done` |
| --- | --- | --- | --- | --- |
| `BOOKED` | yes | no, 409 | yes | yes |
| `CANCELLED` | yes | yes | no, 409 | no, 409 |
| `DONE` | no, 409 | yes | no, 409 | no, 409 |

A cancelled appointment stays editable because that visit never took place and its slot may still
need fixing. A finished one is history: its doctor, patient, time and reason are frozen, so it can
only be read or deleted. Delete removes the row for good, so a booked appointment has to leave the
calendar by being cancelled or closed first.

## Validation

Requests are validated with Bean Validation before they reach the service layer:

- `name`, `specialty` (doctor) and `name` (patient) are required.
- `phone` must be 11 digits and start with `01`.
- `birthDate` must be in the past.
- `startsAt` must be in the future.
- `doctorId` and `patientId` must exist (404 when they do not).

## Error responses

Every error returns the same JSON shape, so the client handles one format:

```json
{
  "timestamp": "2026-12-18T12:34:40.712Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/patients",
  "fieldErrors": {
    "phone": "phone must be 11 digits and start with 01"
  }
}
```

| Status | When |
| --- | --- |
| 400 | validation failed (with `fieldErrors`), malformed JSON, non numeric id |
| 404 | the requested id does not exist, or a `doctorId` / `patientId` in the body does not exist |
| 409 | a business rule broke, or a row is still referenced by appointments |
| 500 | anything unexpected |

`fieldErrors` only appears on validation errors.

## Postman

Import `postman/clinic-system.postman_collection.json`. The collection covers every endpoint
and one request per error case (400, 404, 409), including editing a `DONE` appointment (rule 7) and
deleting a `BOOKED` one (rule 8). Each request carries a small test that checks the expected status,
so *Run collection* shows a green run when everything behaves.

Run the folders in order: 1 -> 2 -> 3 -> 4. The later requests reuse ids created by the earlier
ones through collection variables, and the last folder books eight appointments in one day to
prove rule 3.
