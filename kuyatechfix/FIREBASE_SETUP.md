# Firebase Production Setup Guide

## 🔍 Current Firebase Status

### ✅ What's Already Configured
- Firebase project: `kuyatechfix` (ID: 245899724701)
- Package name: `com.example.kuyatechfix`
- `google-services.json` is present
- Firebase dependencies in `build.gradle.kts`:
  - Firebase Authentication ✅
  - Firebase Firestore ✅
  - Firebase Realtime Database ✅
  - Firebase Analytics ✅

### ⚠️ Critical Issues - MUST FIX BEFORE PRODUCTION

#### 1. **No Firestore Security Rules** (CRITICAL)
**Current Status:** Default rules (likely open to public or test mode)

**Risk Level:** 🔴 **CRITICAL** - Anyone can read/write your database!

#### 2. **No Firebase App Check** (HIGH)
**Current Status:** Not configured

**Risk Level:** 🟠 **HIGH** - Backend vulnerable to abuse

#### 3. **Exposed API Key in google-services.json** (MEDIUM)
**Current Key:** `AIzaSyBI5InzH5QNGwRuZbi-w-xYuXTDANTrsfQ`

**Risk Level:** 🟡 **MEDIUM** - This is in version control

---

## 🔧 Required Actions

### Step 1: Set Up Firestore Security Rules (CRITICAL - Do This First!)

#### Go to Firebase Console
1. Open [Firebase Console](https://console.firebase.google.com/)
2. Select project: **kuyatechfix**
3. Go to **Firestore Database** → **Rules**

#### Replace Default Rules with Production Rules

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // Helper functions
    function isSignedIn() {
      return request.auth != null;
    }
    
    function isOwner(userId) {
      return request.auth.uid == userId;
    }
    
    // Users collection - users can only read/write their own data
    match /users/{userId} {
      allow read: if isSignedIn() && isOwner(userId);
      allow create: if isSignedIn() && isOwner(userId);
      allow update: if isSignedIn() && isOwner(userId);
      allow delete: if false; // Prevent deletion
    }
    
    // Technicians collection - anyone can read, only technicians can write
    match /technicians/{technicianId} {
      allow read: if isSignedIn();
      allow create: if isSignedIn(); 
      // TODO: Add role check when you implement user roles
      // allow create: if isSignedIn() && request.auth.token.role == 'technician';
      allow update: if isSignedIn() && isOwner(technicianId);
      allow delete: if false; // Prevent deletion
    }
    
    // Bookings collection - customers and assigned technicians can access
    match /bookings/{bookingId} {
      allow read: if isSignedIn() && (
        resource.data.customerId == request.auth.uid ||
        resource.data.technicianId == request.auth.uid
      );
      
      allow create: if isSignedIn() && 
        request.resource.data.customerId == request.auth.uid;
      
      allow update: if isSignedIn() && (
        resource.data.customerId == request.auth.uid ||
        resource.data.technicianId == request.auth.uid
      );
      
      allow delete: if isSignedIn() && 
        resource.data.customerId == request.auth.uid;
    }
    
    // Deny all other access
    match /{document=**} {
      allow read, write: if false;
    }
  }
}
```

#### Publish Rules
Click **Publish** in Firebase Console

---

### Step 2: Set Up Firebase Authentication Rules

#### Enable Email/Password Authentication
1. Go to **Authentication** → **Sign-in method**
2. Ensure **Email/Password** is enabled ✅
3. **Disable** Email link (passwordless sign-in) if not needed

#### Configure Authorized Domains
1. Go to **Authentication** → **Settings** → **Authorized domains**
2. Ensure your production domain is added when you deploy

#### Set Password Policy (Recommended)
1. Go to **Authentication** → **Settings** → **Password policy**
2. Set minimum length: **8 characters** (currently 6 in app)
3. Enable **Require uppercase**
4. Enable **Require numbers**

**Note:** You'll need to update validation in your app to match:

```java
// In MainActivity.java and RegisterActivity.java
if (password.length() < 8) {
    etPassword.setError("Password must be at least 8 characters");
    return false;
}
```

---

### Step 3: Enable Firebase App Check (HIGH PRIORITY)

#### What is App Check?
Protects your backend from abuse by verifying requests come from your authentic app.

#### Setup Steps

1. **Go to Firebase Console**
   - Navigate to **App Check**
   - Click **Get Started**

2. **Register Your App**
   - Select your Android app
   - Choose **Play Integrity** (for production)
   - For development, use **Debug provider**

3. **Add App Check to Your App**

Update `app/build.gradle.kts`:
```kotlin
dependencies {
    // ... existing dependencies ...
    
    // Add App Check
    implementation("com.google.firebase:firebase-appcheck-playintegrity:17.1.1")
    implementation("com.google.firebase:firebase-appcheck-debug:17.1.1")
}
```

4. **Initialize App Check**

Update `KuyaTechFixApplication.java`:
```java
import com.google.firebase.appcheck.FirebaseAppCheck;
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory;

@Override
public void onCreate() {
    super.onCreate();
    
    FirebaseApp.initializeApp(this);
    
    // Initialize App Check
    FirebaseAppCheck firebaseAppCheck = FirebaseAppCheck.getInstance();
    firebaseAppCheck.installAppCheckProviderFactory(
        PlayIntegrityAppCheckProviderFactory.getInstance()
    );
    
    // ... rest of your code ...
}
```

5. **Enforce App Check in Firebase Console**
   - Go to **Firestore Database** → **App Check**
   - Click **Enforce** for Firestore
   - Do the same for other services

---

### Step 4: Set Up Realtime Database Rules (If Using)

You have Realtime Database dependency but may not be using it. If you are:

1. Go to **Realtime Database** → **Rules**
2. Replace with:

```json
{
  "rules": {
    ".read": false,
    ".write": false,
    "technician_locations": {
      "$uid": {
        ".read": "auth != null",
        ".write": "auth != null && auth.uid == $uid"
      }
    }
  }
}
```

---

### Step 5: Configure Firebase Storage Rules (If Needed)

If you plan to store technician images:

1. Go to **Storage** → **Rules**
2. Use these rules:

```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /technician_images/{userId}/{allPaths=**} {
      allow read: if request.auth != null;
      allow write: if request.auth != null && request.auth.uid == userId;
    }
    
    match /{allPaths=**} {
      allow read, write: if false;
    }
  }
}
```

---

### Step 6: Enable Firebase Analytics Events

Already configured! But you can add custom events:

```java
// In your activities
FirebaseAnalytics analytics = FirebaseAnalytics.getInstance(this);

// Track booking creation
Bundle bundle = new Bundle();
bundle.putString("service_type", serviceType);
bundle.putString("technician_id", technicianId);
analytics.logEvent("booking_created", bundle);
```

---

### Step 7: Set Up Firebase Crashlytics (Recommended)

#### Add Crashlytics

Update `app/build.gradle.kts`:
```kotlin
plugins {
    // ... existing plugins ...
    id("com.google.firebase.crashlytics")
}

dependencies {
    // ... existing dependencies ...
    implementation("com.google.firebase:firebase-crashlytics:18.6.0")
}
```

Update root `build.gradle.kts`:
```kotlin
plugins {
    // ... existing plugins ...
    id("com.google.firebase.crashlytics") version "2.9.9" apply false
}
```

Initialize in `KuyaTechFixApplication.java`:
```java
import com.google.firebase.crashlytics.FirebaseCrashlytics;

@Override
public void onCreate() {
    super.onCreate();
    
    // ... existing code ...
    
    // Enable Crashlytics
    FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(true);
}
```

---

## 🔐 Security Best Practices

### 1. **Regenerate google-services.json**
The current file is in version control. For production:
1. Download fresh `google-services.json` from Firebase Console
2. Replace the existing file
3. **Never commit sensitive configs to public repos**

### 2. **Set Up Firebase Admin SDK** (For Backend Operations)
If you need server-side operations:
1. Go to **Project Settings** → **Service Accounts**
2. Generate new private key
3. Store securely (NOT in version control)
4. Use for admin operations only

### 3. **Enable Firebase Monitoring**
1. Go to **Performance** → Enable monitoring
2. Set up alerts for:
   - High error rates
   - Slow database queries
   - Authentication failures

### 4. **Configure Budget Alerts**
1. Go to **Google Cloud Console**
2. Set up billing alerts
3. Monitor Firebase usage

---

## 📊 Firebase Configuration Checklist

### Critical (Do Before Launch)
- [ ] **Set Firestore Security Rules** ⚠️ CRITICAL
- [ ] **Enable Firebase App Check** ⚠️ HIGH
- [ ] **Test security rules thoroughly**
- [ ] **Regenerate google-services.json**

### Recommended
- [ ] **Add Firebase Crashlytics**
- [ ] **Set up Realtime Database rules** (if using)
- [ ] **Configure Storage rules** (if using)
- [ ] **Set up budget alerts**
- [ ] **Enable performance monitoring**
- [ ] **Configure custom analytics events**

### Optional
- [ ] **Set up Firebase Cloud Messaging** (for push notifications)
- [ ] **Enable Firebase Remote Config** (for feature flags)
- [ ] **Set up Firebase Test Lab** (for automated testing)
- [ ] **Configure Firebase Hosting** (if you add a web dashboard)

---

## 🧪 Testing Your Firebase Setup

### Test Firestore Rules
```bash
# Install Firebase CLI
npm install -g firebase-tools

# Login
firebase login

# Initialize
firebase init firestore

# Test rules
firebase emulators:start
```

### Test Authentication
1. Create test accounts with different roles
2. Try to access other users' data (should fail)
3. Try to create bookings (should succeed for own user)
4. Try to read technicians (should succeed)

### Test App Check
1. Build release version
2. Try to access Firestore
3. Check Firebase Console for App Check metrics

---

## 🚨 Current Risk Assessment

| Component | Status | Risk | Action Required |
|-----------|--------|------|-----------------|
| Firestore Rules | ❌ Not Set | 🔴 CRITICAL | Set immediately |
| App Check | ❌ Not Enabled | 🟠 HIGH | Enable before launch |
| Authentication | ✅ Configured | 🟢 LOW | Review settings |
| Analytics | ✅ Enabled | 🟢 LOW | Add custom events |
| Crashlytics | ❌ Not Added | 🟡 MEDIUM | Add for monitoring |
| API Keys | ⚠️ Exposed | 🟡 MEDIUM | Regenerate config |

---

## 📝 Summary

**Your Firebase is NOT production-ready yet.** Here's what you MUST do:

### Immediate Actions (Before ANY Production Use)
1. ✅ Set Firestore Security Rules (30 minutes)
2. ✅ Enable Firebase App Check (1 hour)
3. ✅ Test security rules thoroughly (1 hour)

### Before Launch
4. ✅ Add Crashlytics (30 minutes)
5. ✅ Regenerate google-services.json (5 minutes)
6. ✅ Set up monitoring and alerts (30 minutes)

**Total Time Required:** ~3-4 hours

**Current Firebase Status:** ⚠️ **NOT PRODUCTION READY**

**After Fixes:** ✅ **PRODUCTION READY**

---

Need help with any of these steps? Check the [Firebase Documentation](https://firebase.google.com/docs) or ask for assistance!
