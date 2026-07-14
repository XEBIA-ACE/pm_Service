# Real-Time Data Integration for Dashboard

| | |
|---|---|
| **ID** | US-002 |
| **Feature** | F-01 — Project Management |
| **Epic** | EP-002 — Resource Allocation and Management |
| **Status** | Draft |
| **Date** | 2026-07-14 |

## Background

Part of feature *Project Management*.

## Acceptance Criteria

### Story

- [ ] Given the dashboard is connected to project management tools, When data is updated, Then the dashboard shows the data without delays.

### Epic

- [ ] Given a project manager when accessing the dashboard then they can see real-time resource allocation.
- [ ] Given a resource manager when predicting future needs then they receive suggestions based on current data.

## Proposed Solution

### Functional Specification

## S-001

### Purpose

This specification details the requirements for enabling real-time data integration for the "Real-Time Resource Allocation Dashboard" within the Project Management Service.

### Scope

The specification encompasses updates to the Project Management Service to handle real-time data updates that reflect promptly on the dashboard.

### Non-Goals

1. Data storage optimizations
2. Historical data analysis
3. UI design changes
4. User authentication mechanisms
5. Network performance enhancements
6. Security improvements 
7. Data backup procedures
8. Integration with non-project management tools
9. Project creation workflows
10. Project deletion workflows

### Key Entities

- **Project**: 
  - Attributes: projectId (String), projectName (String), projectStatus (String)
  - Relationships: none

- **Dashboard**:
  - Attributes: dashboardId (String), projectData (List of Project)
  - Relationships: Projects (1-to-many)

### Functional Requirements

1. **FR-001**: The Project Management Service SHALL update the dashboard in real time upon changes in project data.
2. **FR-002**: The service MUST ensure the dashboard reflects data changes instantly without any observable delay.
3. **FR-003**: The service MUST subscribe to changes in connected project management tools and broadcast updates to the dashboard.
4. **FR-004**: Data pushed to the dashboard SHALL be validated for consistency and completeness.
5. **FR-005**: The service SHOULD reject updates that include malformed or incomplete project data.
6. **FR-006**: The service MUST handle scenarios where connected project management tools are temporarily unavailable.
7. **FR-007**: The service SHALL log any data update failure or delay for audit and debugging purposes.

### Assumptions

- **A-001**: Updates from the project management tools provide sufficient information for dashboard display. (Refer: FR-001, FR-003)
- **A-002**: The dashboard component is capable of rendering updates in real time as delivered by the service. (Refer: FR-002)

### Success Criteria

1. **SC-001**: The dashboard update latency SHALL be less than 1 second 95% of the time.
2. **SC-002**: The consistency error rate for real-time data updates SHALL be less than 1%.

### Priority Levels

- **P1**: FR-001, FR-002
- **P2**: FR-004, FR-005, FR-006, FR-007
- **P3**: FR-003

### Edge Cases

1. **EC-001**: Given a network disruption, When a data update is initiated, Then the service SHALL queue updates until the connection is restored.
2. **EC-002**: Given malformed project data, When an update attempt occurs, Then the service MUST reject the data and log the error.
3. **EC-003**: Given simultaneous updates from multiple tools, When updates are processed, Then the service SHALL ensure data coherence.

### Independent Testability

- Preconditions: Dashboard is active, user is logged in, connected project management tools are functional.
- User Action: Update project data in a connected tool.
- Observable Outcome: Dashboard reflects the updated data with no more than 1-second latency.

### Technical Design

## S-001

### Contracts & Interfaces

#### API Contracts

1. **WebSocket Endpoint**: A new WebSocket endpoint SHALL be implemented for the dashboard to subscribe to real-time updates.
   - **Path**: `/api/v1/dashboard/updates`
   - **Message Format**: 
     - **eventType**: Enum ("PROJECT_UPDATE", "CONNECTION_STATUS")
     - **payload**: JSON object containing project details conforming to:
       - **projectId**: String
       - **projectName**: String
       - **projectStatus**: String

2. **Event Listener Interface**
   - **Method**: `onProjectUpdate(String projectId, String projectName, String projectStatus)`
   - **Description**: This interface method SHALL handle inbound project data updates from external project management tools.

#### Data Schema

1. **Database Changes**: No modifications to the existing database schema for project data storage since data storage optimizations are outside the current scope.

### Test Strategy

#### Test Cases

1. **WebSocket Connection Test**:
   - **Objective**: Ensure the WebSocket `/api/v1/dashboard/updates` connects successfully.
   - **Validates**: Successful opening handshake with the client.

2. **Real-Time Data Delivery Test**:
   - **Objective**: Verify real-time project updates are pushed to the client.
   - **Validates**: Delivery of updates within 1-second latency (FR-001, FR-002).

3. **Invalid Data Rejection Test**:
   - **Objective**: Ensure that malformed project data is detected and rejected.
   - **Validates**: Logging and rejection of malformed data (FR-005).

4. **Service Unavailability Test**:
   - **Objective**: Test how the system handles unavailability scenarios from upstream tools.
   - **Validates**: Event queuing during disconnection (FR-006, EC-001).

5. **Data Consistency Test**:
   - **Objective**: Ensure consistency across simultaneous updates from multiple sources.
   - **Validates**: Consistent final state after processing updates (FR-004, EC-003).

### Implementation Approach

#### Core Implementation

1. **WebSocket Configuration**:
   - **Class**: `WebSocketConfig`
   - **Responsibilities**: Configure the `/api/v1/dashboard/updates` endpoint, manage connection lifecycle.

2. **Event Handling Class**:
   - **Class**: `ProjectUpdateListener`
   - **Methods**:
     - `onProjectUpdate`: Implement the interface to handle incoming project updates.
     - **Algorithm**: Validate data, check for completion, then push updates to the WebSocket session.

3. **Error Logging Class**:
   - **Class**: `AuditLogger`
   - **Responsibilities**: Log any rejected updates or connection failures for audit purposes (FR-007).
  
4. **Resilience Mechanism**:
   - **Class**: `UpdateResilienceProcessor`
   - **Responsibilities**: Queue updates when tools are unavailable and dispatch upon reconnection.

#### Inter-Service Communication

- Utilize a message broker (e.g., RabbitMQ) to listen to project updates from external tools for subsequent real-time dashboard propagation.

### Architectural Decision Records (ADRs)

1. **ADR-001: Use of WebSocket for Real-Time Updates**
   - **Context**: Need for immediate data propagation to the dashboard.
   - **Decision**: WebSocket chosen for immediate push of updates.
   - **Rationale**: Provides low-latency connection, easily integrated with existing stack.
   - **Alternative**: Long-polling, rejected for higher latency and verbosity.

2. **ADR-002: Event Consistency through Centralized Logging**
   - **Context**: Need for reliability in data consistency validation.
   - **Decision**: Centralized logging and auditing for update failures.
   - **Rationale**: Easier tracking and debugging of inconsistencies.
   - **Alternative**: Decentralized logs, rejected for complexity in aggregation.

### Simplicity Gate Assessment

- Design rated as `appropriate`: Each element serves at least one functional requirement directly.
- FR-NNN elements fully mapped to implementation.
  
### Affected Services and API Changes

- **Service Affected**: Project Management Service (S-001)
- **New Endpoint**: WebSocket `/api/v1/dashboard/updates` for real-time data integration.

## Affected Services

- `S-001`

## API Changes

_No API changes identified._

## Open Questions / Gaps

_No gaps identified._