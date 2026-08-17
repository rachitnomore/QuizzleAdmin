# Interactive Dashboard Statistics Walkthrough

I have successfully updated the **QuizzleAdmin** Dashboard to include a modern 2x2 grid of interactive statistics cards. These cards provide real-time insights into your quiz system's engagement and health.

## New Dashboard Overview

At the top of the dashboard, you will now see four cards:

### 1. 👥 Users
- **Data Source**: Counts total documents in the `Users` collection.
- **Interaction**: Clicking this card opens the **Registered Users** screen.

### 2. 📝 Questions
- **Data Source**: Counts total documents in the `Questions` collection.
- **Interaction**: Clicking this card opens the **Manage Questions** screen.

### 3. 🎯 Attempts
- **Data Source**: Uses a **Firestore Collection Group Query** to count every document in any `QuizResults` subcollection across all users.
- **Interaction**: Clicking this card opens the **User Quiz Activity** screen.

### 4. 🔔 Requests
- **Data Source**: Counts documents in the `ReattemptRequests` collection where the `status` is specifically `"pending"`.
- **Interaction**: Clicking this card opens the **Re-Attempt Requests** screen.

## Technical Implementation Details

### Firestore Count Aggregation
The app uses the high-performance `count().get(AggregateSource.SERVER)` API. This is more efficient than fetching all documents, as it only returns the total count, saving bandwidth and Firestore read costs.

### Dynamic Loading & Error Handling
- **Loading State**: Displays `...` while the server counts are being calculated.
- **Auto-Refresh**: Statistics refresh automatically every time you return to the Dashboard (`onResume`).
- **Resilience**: If a query fails (e.g., network error), the card displays `--` instead of crashing, and the error is logged to Logcat for debugging.

### UI Consistency
- **Responsive Layout**: Wrapped in a `NestedScrollView` to ensure all elements are accessible on any screen size.
- **Branding**: Uses Quizzle purple for the numbers and a clean Material Design aesthetic with rounded corners and subtle elevations.

## Verification

- **Build**: Successfully built using Gradle (`clean :app:assembleDebug`).
- **Security**: Preserved existing Admin UID verification (`o0DcQqF3O2bAuplt6110mqicov72`).

> [!IMPORTANT]
> If you see a `FAILED_PRECONDITION` error in Logcat specifically for the **Attempts** count, it means Firestore needs a **Collection Group Index** for the `QuizResults` collection. Click the link provided in the Logcat error message to create it instantly in the Firebase Console.
