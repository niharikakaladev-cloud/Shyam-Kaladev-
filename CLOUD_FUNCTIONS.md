# Firebase Cloud Functions (Node.js)

Since users shouldn't be able to arbitrarily increment their `walletBalance` from the client app (which is a major security risk for reward apps), use Firebase Cloud Functions.

### 1. Initialize Functions
Run this in your terminal:
```bash
firebase init functions
```
Choose `JavaScript` or `TypeScript`.

### 2. `index.js`

```javascript
const functions = require('firebase-functions');
const admin = require('firebase-admin');
admin.initializeApp();

const db = admin.firestore();

// 1. Process Spin Reward Securely
exports.processSpinReward = functions.https.onCall(async (data, context) => {
    if (!context.auth) {
        throw new functions.https.HttpsError('unauthenticated', 'User must be logged in.');
    }

    const uid = context.auth.uid;
    const userRef = db.collection('users').doc(uid);

    return db.runTransaction(async (transaction) => {
        const userDoc = await transaction.get(userRef);
        if (!userDoc.exists) {
            throw new functions.https.HttpsError('not-found', 'User not found.');
        }

        const userData = userDoc.data();
        
        // Basic Anti-Fraud: Check daily spin limit
        if (userData.todaySpins >= 10) {
            throw new functions.https.HttpsError('failed-precondition', 'Daily spin limit reached.');
        }

        // Generate random reward on the SERVER side, not client
        const rewards = [0, 10, 20, 50, 100];
        const earnedPoints = rewards[Math.floor(Math.random() * rewards.length)];

        // Update user balance
        transaction.update(userRef, {
            walletBalance: userData.walletBalance + earnedPoints,
            totalEarned: userData.totalEarned + earnedPoints,
            todaySpins: userData.todaySpins + 1,
            lastSpinDate: admin.firestore.FieldValue.serverTimestamp()
        });

        // Record Transaction if they won something
        if (earnedPoints > 0) {
            const txRef = db.collection('transactions').doc();
            transaction.set(txRef, {
                userId: uid,
                amount: earnedPoints,
                type: 'reward',
                source: 'spin',
                status: 'completed',
                timestamp: admin.firestore.FieldValue.serverTimestamp()
            });
        }

        return { success: true, reward: earnedPoints };
    });
});

// 2. Process Withdrawal Request
exports.requestWithdrawal = functions.https.onCall(async (data, context) => {
    if (!context.auth) {
        throw new functions.https.HttpsError('unauthenticated', 'User must be logged in.');
    }

    const uid = context.auth.uid;
    const amount = data.amount;
    const upiId = data.upiId;

    if (amount < 1000) { // Configurable minimum
        throw new functions.https.HttpsError('invalid-argument', 'Minimum withdrawal is 1000 points.');
    }

    const userRef = db.collection('users').doc(uid);

    return db.runTransaction(async (transaction) => {
        const userDoc = await transaction.get(userRef);
        const userData = userDoc.data();

        if (userData.walletBalance < amount) {
            throw new functions.https.HttpsError('failed-precondition', 'Insufficient balance.');
        }

        // Deduct balance immediately
        transaction.update(userRef, {
            walletBalance: userData.walletBalance - amount
        });

        // Create pending withdrawal
        const txRef = db.collection('transactions').doc();
        transaction.set(txRef, {
            userId: uid,
            amount: amount,
            type: 'withdrawal',
            source: 'withdrawal_upi',
            status: 'pending',
            upiId: upiId,
            timestamp: admin.firestore.FieldValue.serverTimestamp()
        });

        return { success: true, message: "Withdrawal requested successfully." };
    });
});
```

### 3. Deploy Functions
```bash
firebase deploy --only functions
```
