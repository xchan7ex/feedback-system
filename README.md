# Chat Session Feedback Mini-System

## Overview
This is a full-stack solution for an enterprise feedback system, providing tools for businesses to configure feedback forms and for customers to rate their chat session experience (1-5). 

## Architecture
- **Backend:** Spring Boot, Kotlin, and MongoDB
- **Frontend:** Next.js (React), TailwindCSS
- **Communication:** REST APIs

## Setup Instructions

### Prerequisites
- JDK 17+
- Node.js 18+
- Maven
- (Optional) MongoDB running locally on default port `27017`.
  *(Note: The embedded configuration works if properly configured, but standard `spring-boot-starter-data-mongodb` attempts to connect to localhost:27017 unless embedded is set up).*

### Backend
1. Open a terminal and navigate to the root directory `feedback-system`.
2. Run tests to ensure validation is working:
   ```bash
   ./mvnw clean test
   ```
3. Run the backend server:
   ```bash
   ./mvnw spring-boot:run
   ```
   *The server starts on http://localhost:8080. A `DataLoader` automatically seeds MongoDB with an enterprise configuration and several sample requests on startup.*

### Frontend
1. Open a new terminal and navigate to the `frontend` folder:
   ```bash
   cd frontend
   ```
2. Install dependencies (if not already installed during setup):
   ```bash
   npm install
   ```
3. Start the Next.js development server:
   ```bash
   npm run dev
   ```
   *The client application starts on http://localhost:3000.*

## Testing Scenarios with Demo Data (Seeded by DataLoader)
The backend generates test data upon launch. You can navigate directly to the following URLs in your browser (assuming the frontend is running):

- **Enterprise Configuration Admin UI:**
  `http://localhost:3000/admin/enterprises/ent-demo-123/feedback-form`
  *Provides a live preview and form editor.*

- **Valid Pending Feedback Form:**
  `http://localhost:3000/feedback/req-valid-456`
  *Allows submission of a rating (1-5).*

- **Expired Feedback Form:**
  `http://localhost:3000/feedback/req-expired-789`
  *Shows the configured expired state.*

- **Already Responded Feedback Form:**
  `http://localhost:3000/feedback/req-responded-012`
  *Shows the invalid reply state, preventing duplicate submission.*

## Assumptions Made
1. **Security:** Production-level authentication/authorization is omitted per instructions. Anyone with the enterpriseId can edit the form, and anyone with the feedbackId can view the form if it's pending.
2. **Channel Validation:** Validated channels for 'skipForChannels' are predefined as `WhatsApp, Instagram, Messenger, WebChat`. 
3. **Database:** Spring Data MongoDB was utilized for simple dynamic schema storage, perfect for forms configuration and scale. 
4. **Idempotency:** A customer might click the submit button repeatedly or reload and try to submit again. The backend checks `status == RESPONDED` to prevent duplicate writes and returns a Conflict state (HTTP 409) if it was already processed.
