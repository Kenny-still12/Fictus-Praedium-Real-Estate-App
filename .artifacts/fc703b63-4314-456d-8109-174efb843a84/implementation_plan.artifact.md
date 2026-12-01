# Implementation Plan - Activity Sequence & Property Persistence Fixes

This plan addresses the user's observations:
1. **Activity Sequence & Category Flow**: Review and enhance the navigation sequence so that `CriteriaActivity` (and any related steps) dynamically adapts to the chosen category (Buy, Sell, Rent) with clear contextual headers, labels, and validation.
2. **Property Persistence on Back Navigation**: Fix the bug where adding properties in `CriteriaActivity` and navigating back to `CategoryActivity` (or previous screens) discards the added properties due to missing `setResult()` / intent result passing between activities.

## User Review Required

> [!IMPORTANT]
> **Category Flow Architecture**: All three categories (Buy, Sell, Rent) currently share `CriteriaActivity` where properties are added and tagged with the chosen category. We will enhance `CriteriaActivity` to dynamically customize its UI, hints, and badge according to whether the user selected **Buy**, **Sell**, or **Rent**, providing a tailored experience while maintaining a unified, logical sequence.

> [!IMPORTANT]
> **Activity Result Contracts**: To ensure properties and customer data are preserved when navigating backward and forward, we will implement `ActivityResultLauncher` / `setResult(RESULT_OK, intent)` across `CategoryActivity`, `CriteriaActivity`, and `SummaryActivity`.

## Open Questions

- *None at this stage.* The unified criteria entry screen tagged by category, combined with robust intent result passing for state persistence, directly solves both user concerns.

## Proposed Changes

### Activities & State Management

#### [MODIFY] [CategoryActivity.java](file:///C:/Users/kenso/AndroidStudioProjects/FictusPraediumRealEstateApp/app/src/main/java/com/example/fictuspraediumrealestateapp/Activities/CategoryActivity.java)
- Register an `ActivityResultLauncher` to launch `CriteriaActivity` and receive back the updated `customerData` (including any added properties or category adjustments).
- Pass updated `customerData` back to `ProfileCreateActivity` if navigating back, or forward to `CriteriaActivity`.

#### [MODIFY] [CriteriaActivity.java](file:///C:/Users/kenso/AndroidStudioProjects/FictusPraediumRealEstateApp/app/src/main/java/com/example/fictuspraediumrealestateapp/Activities/CriteriaActivity.java)
- Enhance `updateCategoryBadge()` and UI hints to dynamically reflect the selected category (Buy, Sell, or Rent) with category-specific context (e.g. "Property to Buy", "Property to Sell", "Property to Rent").
- When pressing Back (`btnBackToCategory`) or saving/continuing, pack `customerData` into an intent and call `setResult(RESULT_OK, intent)` before finishing or starting the next activity, ensuring all added properties are persisted across back-and-forth navigation.

#### [MODIFY] [SummaryActivity.java](file:///C:/Users/kenso/AndroidStudioProjects/FictusPraediumRealEstateApp/app/src/main/java/com/example/fictuspraediumrealestateapp/Activities/SummaryActivity.java)
- Ensure edit actions (`Edit Profile`, `Edit Category`, `Edit Criteria`) return updated `customerData` cleanly using activity results or intent forwarding.
- Update back navigation from `SummaryActivity` to pass back latest data.

## Verification Plan

### Automated Tests
- Run `gradle_build("app:assembleDebug")` to verify compilation and resource validity.

### Manual Verification
- Deploy and run the app.
- Go through Welcome -> Profile -> Category (e.g., choose "Sell") -> Criteria.
- Add a property and tap "Add Property".
- Tap "Back" to return to Category, change selection to "Rent", and continue forward. Verify state handling.
- Add property, tap "Back", and confirm properties are successfully retained and passed back.
- Reach Summary, verify all details, categories, and properties match.
