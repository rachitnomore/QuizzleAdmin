# Implementation Plan - Interactive Dashboard Statistics

Add dynamic statistic cards to the QuizzleAdmin dashboard to provide a real-time overview of users, questions, quiz attempts, and pending requests.

## User Review Required

> [!IMPORTANT]
> To count total quiz attempts across all users, the app will use a **Firestore Collection Group Query** on the `QuizResults` collection. If this is the first time such a query is used in the project, Firestore may require you to create a "Collection Group Index" for it. If a `FAILED_PRECONDITION` error appears in Logcat, please click the link provided in the error message to create the index.

## Proposed Changes

### Dashboard Layout

#### [MODIFY] [activity_dashboard.xml](file:///C:/Users/HP/AndroidStudioProjects/QuizzleAdmin/app/src/main/res/layout/activity_dashboard.xml)
- Wrap the existing buttons in a `NestedScrollView` to support scrolling.
- Add a 2x2 grid (using `GridLayout` or nested `LinearLayout`s) of `MaterialCardView` elements at the top.
- Each card will contain:
    - An icon (Users, Questions, Attempts, Requests).
    - A title label.
    - A value `TextView` (initially showing "...").
- Preserve the existing navigation buttons below the stats.

### Dashboard Logic

#### [MODIFY] [DashboardActivity.java](file:///C:/Users/HP/AndroidStudioProjects/QuizzleAdmin/app/src/main/java/com/example/quizzleadmin/DashboardActivity.java)
- Initialize the new statistic `TextView`s and Cards.
- Implement a `fetchStatistics()` method to query Firestore:
    - **Users**: `db.collection("Users").count().get(AggregateSource.SERVER)`
    - **Questions**: `db.collection("Questions").count().get(AggregateSource.SERVER)`
    - **Attempts**: `db.collectionGroup("QuizResults").count().get(AggregateSource.SERVER)`
    - **Requests**: `db.collection("ReattemptRequests").whereEqualTo("status", "pending").count().get(AggregateSource.SERVER)`
- Update the UI with the fetched counts.
- Add click listeners to the cards for navigation:
    - Users Card -> `UsersActivity`
    - Questions Card -> `ManageQuestionsActivity`
    - Attempts Card -> `UserActivityActivity`
    - Requests Card -> `ReattemptRequestsActivity`
- Call `fetchStatistics()` in `onResume()` to ensure data is fresh.

## Verification Plan

### Automated Tests
- Build the project using `./gradlew assembleDebug` to ensure no compilation errors.

### Manual Verification
1. **Initial Load**: Verify stats show "..." and then update to numbers.
2. **Users**: Register a new user in QuizzleUser and verify the count increases on the Admin Dashboard.
3. **Questions**: Add/Delete a question and verify the count updates.
4. **Attempts**: Complete a quiz and verify the total attempts count increases.
5. **Requests**: Create a re-attempt request and verify the "Requests" card shows the correct pending count.
6. **Navigation**: Click each card and verify it opens the correct corresponding screen.
7. **Error Handling**: Temporarily disconnect internet and verify stats show "--" instead of crashing.
