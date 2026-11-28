# VoyageCraft Travel Package & Reservation Platform

**Project:** PS030 – Multi-Destination Travel Package & Reservation Orchestration Platform  
**Course:** 24SDCS03A – SOA Programming and Microservices  
**Team:** PS30-S-55-02

## Overview

VoyageCraft is a microservices-based travel reservation system for managing travel packages, creating bookings, and processing payments. Its design separates package catalog, reservation, and payment responsibilities into services that communicate to complete a travel booking.

The platform is intended to support package availability management, authenticated traveler requests, service discovery, API routing, and booking/payment status updates.

## Services and components

| Component | Responsibility |
| --- | --- |
| Package Service | Manage travel package information and availability. |
| Booking Service | Create and manage traveler reservations and coordinate the booking flow. |
| Payment Service | Process payment requests and report transaction outcomes. |
| Auth Service | Handle traveler authentication and JWT-related operations. |
| API Gateway | Provide the client entry point and route requests to services. |
| Eureka Server | Maintain the service registry for service registration and discovery. |

> Update these descriptions if the implemented responsibilities differ. In particular, document the actual JWT issuer and validation arrangement used by your services.

## Architecture and booking flow

```text
Traveler / Client
       |
       v
  API Gateway ------> Auth Service
       |
       v
 Booking Service
    |         |
    v         v
Payment     Package
Service     Service
    \         /
     Eureka discovery
```

A typical booking request is routed through the API Gateway to the Booking Service. The Booking Service coordinates with the Payment Service and Package Service, then returns the outcome to the client. Services register with Eureka so service locations can be discovered dynamically. The exact order of calls, capacity update behavior, and failure/rollback behavior depend on the implementation.

## Main capabilities

- Create, view, update, and delete travel packages, where supported by the Package Service.
- Submit and manage reservations through the Booking Service.
- Process payment requests through the Payment Service.
- Authenticate travelers using JWT-based security.
- Route client requests through an API Gateway.
- Register and discover services through Eureka.
- Track package availability and booking/payment outcomes.

Only list capabilities that are implemented and working in your current project. If load balancing, role-based authorization, input validation, or compensation for failed payments is implemented, describe its behavior here.

## Technology stack

Fill in the exact versions and technologies used in this repository:

- Language: `[...]`
- Framework: `[...]`
- Service discovery: `[...]`
- API Gateway: `[...]`
- Persistence/database: `[...]`
- Authentication/security: `[...]`
- Build tool: `[...]`
- Container/deployment platform: `[...]`

## Prerequisites

Document the versions required by your project before running it:

- `[...]` JDK / runtime
- `[...]` build tool
- `[...]` database or other external services
- Optional: Docker / Docker Compose

## Configuration

Configure each service using the configuration mechanism in the project (for example, application properties, environment variables, or a configuration server). Do not commit production secrets.

| Setting | Used by | Description |
| --- | --- | --- |
| `[...]` | Eureka Server / clients | Eureka registry URL or discovery settings. |
| `[...]` | API Gateway | Gateway port and route configuration. |
| `[...]` | Services | Service ports and application settings. |
| `[...]` | Data services | Database URL, username, and password. |
| `[...]` | Auth / protected services | JWT signing or verification configuration. |

Replace the bracketed names with the actual property or environment variable names. Provide safe local-development examples in a separate `.env.example` file if appropriate; never include real credentials or signing keys.

## Run locally

The repository contents were not available when this README was prepared, so replace the placeholders below with the actual commands and startup order for your project.

1. Start the required database and supporting services.
2. Start the Eureka Server and wait for it to become ready.
3. Start the Package, Payment, Booking, and Auth services.
4. Start the API Gateway after its routes and discovery settings are configured.
5. Open the API documentation or send requests to the gateway's configured local address.

Example command template (replace with real module paths and commands):

```bash
# Start an individual service
cd <service-directory>
<build-tool-command>
```

If the project uses Docker Compose, replace the template above with the verified compose command and document required environment variables.

## API overview

Document the actual paths, HTTP methods, authentication requirements, and example payloads for your API. Suggested groups:

| Service | Example operations to document |
| --- | --- |
| Package Service | List packages; get a package; create, update, or remove a package. |
| Booking Service | Create a booking; retrieve bookings; update or cancel a booking. |
| Payment Service | Submit a payment; retrieve transaction status. |
| Auth Service | Register or authenticate a traveler; obtain a JWT. |

Add the real gateway base URL, endpoint paths, request/response samples, and status codes. Do not treat these suggested operations as implemented until verified against the code.

## Security

The system brief calls for JWT authentication. Document the implemented flow here:

1. Explain how a traveler obtains a token.
2. Show how the token is sent to protected endpoints (commonly `Authorization: Bearer <token>`).
3. Identify which routes require authentication and any role restrictions.
4. Describe how services validate tokens and how CORS is configured, if applicable.

Never publish a real JWT, password, private key, or secret in this README.

## Data and availability

Describe which service owns each data type, the database technology and schema, and how package capacity is checked and updated during booking. Explain what happens when payment fails or concurrent booking requests compete for the remaining capacity. Be precise about transactional guarantees and any known limitations.

## Testing

Add the actual commands and results for the tests included in the repository:

```bash
<unit-test-command>
<integration-test-command>
```

Summarize the test coverage for service logic, API behavior, security, persistence, service discovery, and booking/payment interactions. Remove any test category that is not covered.

## Deployment

Describe the deployment target, required configuration, service startup/health checks, and any container or orchestration files included in the repository. Do not claim the system is deployed unless a deployment is available.

## Team

**Team PS30-S-55-02** — add each member's name and their actual contribution here.

## Known limitations

- Add current limitations, such as incomplete payment compensation, limited concurrency protection, or development-only configuration.
- If there are no known limitations, replace this section with the verified production-readiness details.

## License

Add the license and attribution information that applies to this project.
