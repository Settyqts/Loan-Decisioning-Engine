# Loan Decisioning Engine (LDE)

## Project Overview
The Loan Decisioning Engine is a loan evaluation and approval workflow application. It evaluates loan eligibility, calculates risk, manages approval stages, generates EMI repayment schedules, and records repayment transactions.

## Technology Stack
- Backend: Java 21, Spring Boot, Spring Data JPA
- Frontend: React.js, Vite
- Database: Microsoft SQL Server
- Build Tool: Maven
- API Security: HTTP Basic Authentication

## Main Features
1. Loan eligibility evaluation using income, credit score, FOIR, and loan amount.
2. Risk classification: LOW, MEDIUM, and HIGH.
3. Configurable eligibility rules.
4. Multi-stage loan approval workflow.
5. EMI and repayment schedule generation.
6. EMI payment status recording.
7. Audit logging of important operations.
8. Authenticated API access.

## Database
Database name: LDE_DB

Main tables:
- LoanApplications
- EligibilityRules
- DecisionEvaluations
- ApprovalWorkflowStages
- ApprovalActions
- LoanRepaymentSchedules
- AuditLogs

## Backend Setup
1. Configure SQL Server and create the LDE_DB database.
2. Configure database credentials using environment variables.
3. Configure API username and password using environment variables.
4. Open PowerShell in the backend directory.
5. Run:

   .\mvnw.cmd spring-boot:run

Backend URL: http://localhost:8080

## Frontend Setup
Open another PowerShell window:

    cd frontend
    npm install
    npm run dev

Frontend URL: http://localhost:5173

## API Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | /api/decisions/{applicationId}/evaluate | Evaluate loan eligibility |
| POST | /api/approvals/{applicationId}/start | Start approval workflow |
| POST | /api/approvals/{applicationId}/action | Process approval action |
| GET | /api/approvals/{applicationId} | Get approval history |
| GET | /api/repayments/{applicationId} | Get repayment schedule |
| POST | /api/repayments/{applicationId}/{installmentNumber}/pay | Record EMI payment |

## Important Notes
- EMI payment functionality records payment status; it is not connected to a real payment gateway.
- Loan application creation and audit history retrieval are not yet integrated into the frontend.
- Approval roles and payment identities require stronger server-side authorization before production use.
- Automated tests and production security hardening remain necessary.

## Project Structure

    LDE/
    ├── backend/
    ├── database/
    ├── docs/
    ├── frontend/
    └── README.md

## Project Status
Core backend decisioning, approval workflow, repayment schedule, payment status recording, and frontend API connectivity have been implemented.
