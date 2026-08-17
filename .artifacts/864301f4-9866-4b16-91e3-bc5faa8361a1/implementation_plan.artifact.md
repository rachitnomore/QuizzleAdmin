# Implementation Plan - Admin Re-Attempt Request Management

Add a management system to the QuizzleAdmin app to review and process user re-attempt requests.

## User Review Required

> [!IMPORTANT]
> - **Firestore Changes**: The Admin app will update documents in the `ReattemptRequests` collection.
> - **User Access**: Once a request is marked as "approved", the User app (based on existing Step 4 logic) will automatically detect this and unlock exactly one additional quiz attempt.
> - **Data Fetching**: To display the "Previous Score", the Admin app will attempt to fetch the `lastScore` from `Users/{UID}/QuizAttempts/default_quiz` for each pending request.

## Proposed Changes

### Data Model (Admin App)

#### [NEW] [ReattemptRequest.java](file:///C:/Users/HP/AndroidStudioProjects/QuizzleAdmin/app/src/main/java/com/example/quizzleadmin/ReattemptRequest.java)
- POJO to map the `ReattemptRequests` document:
    - `id` (Document ID)
    - `userId`, `username`, `email`, `quizId`, `status`
    - `requestedAt` (Date)
    - `lastScore` (Transient or fetched)

---

### UI Components (Admin App)

#### [MODIFY] [activity_dashboard.xml](file:///C:/Users/HP/AndroidStudioProjects/QuizzleAdmin/app/src/main/res/layout/activity_dashboard.xml)
- Add a new button: `🔔 Re-Attempt Requests` with the requested subtitle style.

#### [NEW] [activity_reattempt_requests.xml](file:///C:/Users/HP/AndroidStudioProjects/QuizzleAdmin/app/src/main/res/layout/activity_reattempt_requests.xml)
- Layout containing a `RecyclerView` and a "No pending requests" empty state `TextView`.

#### [NEW] [item_reattempt_request.xml](file:///C:/Users/HP/AndroidStudioProjects/QuizzleAdmin/app/src/main/res/layout/item_reattempt_request.xml)
- Modern card design displaying:
    - User icon + Username
    - Email
    - Score icon + Last Score
    - Quiz ID
    - Time icon + Requested At
    - [APPROVE] and [REJECT] buttons.

---

### Logic & Integration (Admin App)

#### [MODIFY] [DashboardActivity.java](file:///C:/Users/HP/AndroidStudioProjects/QuizzleAdmin/app/src/main/java/com/example/quizzleadmin/DashboardActivity.java)
- Link the new button to `ReattemptRequestsActivity`.

#### [NEW] [ReattemptRequestsActivity.java](file:///C:/Users/HP/AndroidStudioProjects/QuizzleAdmin/app/src/main/java/com/example/quizzleadmin/ReattemptRequestsActivity.java)
- Logic to:
    - Fetch "pending" requests from `ReattemptRequests` collection.
    - For each request, optionally fetch the user's `lastScore` from their `QuizAttempts` sub-collection.
    - Implement `approveRequest(request)`:
        - Update status to `approved`.
        - Add `processedAt` timestamp.
    - Implement `rejectRequest(request)`:
        - Show confirmation dialog.
        - Update status to `rejected`.
        - Add `processedAt` timestamp.

#### [NEW] [ReattemptRequestAdapter.java](file:///C:/Users/HP/AndroidStudioProjects/QuizzleAdmin/app/src/main/java/com/example/quizzleadmin/ReattemptRequestAdapter.java)
- Standard `RecyclerView.Adapter` to bind request data to the cards.

---

### Configuration (Admin App)

#### [MODIFY] [AndroidManifest.xml](file:///C:/Users/HP/AndroidStudioProjects/QuizzleAdmin/app/src/main/AndroidManifest.xml)
- Register `ReattemptRequestsActivity`.

## Verification Plan

### Automated Tests
- Build `QuizzleAdmin` (`./gradlew app:assembleDebug`).

### Manual Verification
1. **User Side**: Submit a re-attempt request from the User app.
2. **Admin Dashboard**: Verify the "Re-Attempt Requests" button appears and shows a badge/count (optional) or simply navigates correctly.
3. **Request List**: Verify the new request appears with correct user details and previous score.
4. **Approve**:
    - Click Approve.
    - Verify Toast message.
    - Verify request disappears from the "pending" list.
    - Verify Firestore status is "approved".
    - **User App Check**: Verify the quiz is now unlocked for the user.
5. **Reject**:
    - Submit another request.
    - Click Reject.
    - Verify confirmation dialog appears.
    - Click Reject in dialog.
    - Verify Firestore status is "rejected".
    - **User App Check**: Verify the quiz remains locked for the user.
