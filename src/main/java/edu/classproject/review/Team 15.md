# **FOOD DELIVERY APP - RATINGS AND REVIEWS**

## SYNOPSIS

**Team Name - Works on My Machine**
**Sankalp H S** - PES1UG23AM272
**Sathvik A R** - PES1UG23AM275
**Sandhyarani M** - PES1UG23AM269
**Shruti Pathak** - PES1UG23AM298
## 1. Module Overview

The Ratings and Reviews Module is responsible for collecting user feedback after an order is completed in the Food Delivery Application. It allows customers to rate restaurants and leave reviews based on their completed dining or delivery experience, helping improve service quality and supporting future customer decisions.

---
## 2. Functional Requirements

The module performs the following functions:
- Allow a user to submit a review only for a completed order.
- Enforce rating values in the range of 1 to 5.
- Store review text along with the rating and restaurant reference.
- Display restaurant reviews with an aggregate average rating.
- Support listing and retrieval of reviews for a restaurant.
- Handle invalid submissions gracefully without affecting the main application flow.

---
## 3. Inputs

The Ratings and Reviews Module receives input from other system components such as:
- Completed Order Event
- Restaurant Reference
- Rating Value
- Review Comment

These inputs act as triggers for creating and storing a review.

---
## 4. Processing

When a user submits feedback, the module:
1. Verifies that the order is completed.
2. Validates the rating value is between 1 and 5.
3. Creates a review record with restaurant, order, rating, and comment details.
4. Stores the review through the module’s review repository or service.
5. Computes the aggregate average rating for restaurant review listing.
6. Rejects invalid requests without interrupting the core system workflow.

---
## 5. Outputs

The module produces outputs such as:
- “Review submitted successfully.”
- “Rating must be between 1 and 5.”
- “Review allowed only for completed orders.”
- Restaurant review listings with average rating and user comments

These outputs may appear through:
- Console messages
- Mock review system
- In-memory or database-backed repository

---
## 6. Expected Outcome

- Users can leave ratings and reviews only after successful order completion.
- The system prevents invalid ratings and unauthorized review submissions.
- Restaurant pages show accurate average ratings and review lists.
- The review system remains extensible for future features like helpful votes, moderation, or verified badges.

---
