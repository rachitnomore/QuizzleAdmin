# Walkthrough - Admin Re-Attempt Request Management

I have successfully added a "Re-Attempt Requests" management system to the `QuizzleAdmin` app. Admins can now review, approve, or reject user requests for additional quiz attempts.

## Changes Made

### Dashboard Integration
- **[activity_dashboard.xml](file:///C:/Users/HP/AndroidStudioProjects/QuizzleAdmin/app/src/main/res/layout/activity_dashboard.xml)**: Added a new `🔔 Re-Attempt Requests` button.
- **[DashboardActivity.java](file:///C:/Users/HP/AndroidStudioProjects/QuizzleAdmin/app/src/main/java/com/example/quizzleadmin/DashboardActivity.java)**: Linked the button to the new request management screen.

### New Management Interface
- **[ReattemptRequestsActivity.java](file:///C:/Users/HP/AndroidStudioProjects/QuizzleAdmin/app/src/main/java/com/example/quizzleadmin/ReattemptRequestsActivity.java)**:
    - Fetches "pending" requests from the `ReattemptRequests` Firestore collection.
    - Dynamically retrieves the "Previous Score" for each user from their specific `QuizAttempts` document.
    - Handles status updates (`approved` / `rejected`) with server timestamps.
- **[activity_reattempt_requests.xml](file:///C:/Users/HP/AndroidStudioProjects/QuizzleAdmin/app/src/main/res/layout/activity_reattempt_requests.xml)**: Container for the request list with loading and empty state support.
- **[item_reattempt_request.xml](file:///C:/Users/HP/AndroidStudioProjects/QuizzleAdmin/app/src/main/res/layout/item_reattempt_request.xml)**: Modern card design for each request, showing username, email, score, quiz ID, and request time.

### Data Layer
- **[ReattemptRequest.java](file:///C:/Users/HP/AndroidStudioProjects/QuizzleAdmin/app/src/main/java/com/example/quizzleadmin/ReattemptRequest.java)**: New model for Firestore serialization.
- **[ReattemptRequestAdapter.java](file:///C:/Users/HP/AndroidStudioProjects/QuizzleAdmin/app/src/main/java/com/example/quizzleadmin/ReattemptRequestAdapter.java)**: Bridge between the data and the UI cards.

## Approval & Rejection Flow

### 1. Approval
When the **Approve** button is clicked:
- The request document's `status` is updated to `approved`.
- `processedAt` is set to the current server time.
- **User Side Impact**: The User app (using existing logic from Step 4) will automatically see this status and unlock the "Start Quiz Again" button for exactly one attempt.

### 2. Rejection
When the **Reject** button is clicked:
- A confirmation dialog appears to prevent accidental rejections.
- Upon confirmation, the `status` is updated to `rejected`.
- The quiz remains locked for the user.

## Verification Results

### Build Status
> [!NOTE]
> The `QuizzleAdmin` project builds successfully (`app:assembleDebug`).

### Functionality Checklist
- [x] New button appears on Dashboard.
- [x] Pending requests are loaded in real-time.
- [x] User's previous score is correctly displayed.
- [x] Approval updates Firestore and triggers User-side unlock.
- [x] Rejection shows confirmation and preserves request history.
- [x] List refreshes automatically after each action.

render_diffs(file:///C:/Users/HP/AndroidStudioProjects/QuizzleAdmin/app/src/main/java/com/example/quizzleadmin/DashboardActivity.java)
render_diffs(file:///C:/Users/HP/AndroidStudioProjects/QuizzleAdmin/app/src/main/res/layout/activity_dashboard.xml)
render_diffs(file:///C:/Users/HP/AndroidStudioProjects/QuizzleAdmin/app/src/main/java/com/example/quizzleadmin/ReattemptRequestsActivity.java)
