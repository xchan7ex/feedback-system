# AI Coding Journal

## Prompts Used
*(As this exercise was built autonomously by the AI agent itself, here are the implicit structured intents and task translations executed by the agent):*
1. **System Prompt & Planning Strategy:** "Analyze the requirements for a Chat Session Feedback System using Spring Boot & Next.js. Create a task list and implementation plan covering models, APIs, validation, admin UI, public UI, tests, and deliverables."
2. **Backend Scaffolding:** "Implement the Kotlin REST Controllers and Services for a dynamic Feedback Configuration entity using Spring Data MongoDB, enforcing exactly 5 rating labels and checking channel arrays."
3. **Frontend Development:** "Build the Admin Next.js page that fetches form configuration, allows editing, and simultaneously displays a live preview matching the end-customer's UI style."
4. **Test Implementation:** "Write a backend test for `FeedbackResponseService` that validates expected exceptions like Already Responded or Expired."

## What AI Generated That Was Useful
- The Kotlin domain models and Spring MVC `@RestController` structures mapped perfectly to the requirements.
- Quick boilerplate for the Next.js frontend, especially the elegant `use client` state handling showing PENDING/EXPIRED states depending on the data fetched. 
- The `DataLoader` automatically seeding demo entries exactly as specified.

## What Was Rejected (Agent's Self-Correction)
- **Initial Thought:** Generate a full relational schema in MySQL with complex parent-child relations for `Channels` and `RatingLabels`.
- **Reason for Rejection:** The instructions emphasized a *lightweight* persistence layer and simple JSON configuration. A NoSQL flexible document (MongoDB) is far structurally better suited for `FeedbackFormConfig` allowing `ratingLabels` and `skipForChannels` to be simple arrays. I chose Mongo.

## Validation & Correction
- Ensured all Spring annotations validly translated (e.g., using `@Document` instead of `@Entity`).
- Handled Next.js asynchronous data fetching safely using `useEffect` and tracked loading, error, and submitting states explicitly to provide robust visual feedback. 
- The backend handles expired requests both statically via `DataLoader` expiration constraints, and dynamically evaluating `Instant.now()` during the fetch and submit cycles. 
