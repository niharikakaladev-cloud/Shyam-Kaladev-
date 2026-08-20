# Firebase & Firestore Setup for Niharika Earning

## Firestore Data Schema

### 1. `users` (Collection)
- **Document ID**: Firebase Auth UID
- `uid` (String): Firebase User ID
- `name` (String): User's Full Name
- `mobileNumber` (String): +CountryCode Number
- `walletBalance` (Number): Current Points Balance
- `totalEarned` (Number): Lifetime Earnings
- `referralCode` (String): Unique 6-8 char code
- `referredBy` (String, nullable): UID of referrer
- `role` (String): "user" or "admin"
- `isSuspended` (Boolean): false
- `todaySpins` (Number): Resets daily
- `lastSpinDate` (Timestamp): Server timestamp of last spin

### 2. `transactions` (Collection)
- **Document ID**: Auto-generated
- `userId` (String): Reference to `users` UID
- `amount` (Number): Points added or deducted
- `type` (String): "reward", "withdrawal", "referral"
- `source` (String): "spin", "quiz", "task", "withdrawal_upi"
- `status` (String): "completed", "pending", "rejected"
- `timestamp` (Timestamp): Server timestamp
- `upiId` (String, optional): Used for withdrawals

### 3. `quiz_questions` (Collection)
- **Document ID**: Auto-generated
- `question` (String)
- `options` (Array of Strings)
- `correctOptionIndex` (Number)
- `rewardPoints` (Number)
- `isActive` (Boolean)

### 4. `tasks` (Collection)
- **Document ID**: Auto-generated
- `title` (String)
- `description` (String)
- `rewardPoints` (Number)
- `link` (String)
- `requiredDurationSeconds` (Number)
- `isActive` (Boolean)

---

## Firestore Security Rules

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // Helper functions
    function isAuthenticated() {
      return request.auth != null;
    }
    
    function isAdmin() {
      return isAuthenticated() && get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'admin';
    }

    // Users Collection
    match /users/{userId} {
      // User can read their own data; Admins can read all
      allow read: if isAuthenticated() && (request.auth.uid == userId || isAdmin());
      // Only Cloud Functions or Admins should update balance directly to prevent cheating
      allow write: if isAdmin();
      // Users can update their own profile EXCEPT walletBalance, totalEarned, role
      allow update: if isAuthenticated() && request.auth.uid == userId
                    && !request.resource.data.diff(resource.data).affectedKeys().hasAny(['walletBalance', 'totalEarned', 'role']);
    }

    // Transactions Collection
    match /transactions/{transactionId} {
      // Users can see their own history
      allow read: if isAuthenticated() && (resource.data.userId == request.auth.uid || isAdmin());
      // Creating withdrawals is allowed if pending, otherwise rely on Cloud Functions
      allow create: if isAuthenticated() && request.resource.data.userId == request.auth.uid
                    && request.resource.data.type == 'withdrawal'
                    && request.resource.data.status == 'pending';
      allow update, delete: if isAdmin();
    }

    // Quiz & Tasks Collections
    match /quiz_questions/{quizId} {
      // Anyone logged in can read active quizzes
      allow read: if isAuthenticated();
      // Only Admins can modify
      allow write: if isAdmin();
    }

    match /tasks/{taskId} {
      allow read: if isAuthenticated();
      allow write: if isAdmin();
    }
  }
}
```

## Setup Instructions

1. **Firebase Console**: Go to [console.firebase.google.com](https://console.firebase.google.com).
2. **Create Project**: Name it "Niharika Earning".
3. **Add Android App**: 
   - Package name: `com.aistudio.niharikaearning.kzdqps`
   - Download `google-services.json` and place it in the `app/` folder of this project.
4. **Authentication**: Enable Phone Authentication in Firebase Auth. Add SHA-1 and SHA-256 fingerprints to your Firebase settings (from Play Console or local keystore).
5. **Firestore**: Enable Firestore Database and paste the Security Rules above.
6. **Billing**: Cloud Functions for secure reward processing requires the Blaze (pay-as-you-go) plan.

## Build Instructions (APK/AAB)

To generate a signed APK or AAB for release:
1. Open this project in Android Studio.
2. Go to `Build` > `Generate Signed Bundle / APK...`
3. Choose `APK` (for testing) or `Android App Bundle` (for Play Store).
4. Create a new Keystore or use an existing one.
5. Select the `release` build variant and click `Finish`.
