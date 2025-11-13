# 🔥 Firestore Setup Guide - Copy & Paste Ready

## Step-by-Step Instructions

### Step 1: Open Firestore Database
1. Go to [Firebase Console](https://console.firebase.google.com)
2. Select your project: **kuyatechfix**
3. Click **"Firestore Database"** in the left sidebar
4. You should see the Rules tab

---

### Step 2: Create the "technicians" Collection
1. Click the **"Data"** tab at the top
2. Click **"Start collection"** (or "+ Start collection" button)
3. In the popup:
   - **Collection ID:** `technicians`
   - Click **"Next"**

---

### Step 3: Add Technician #1 - Juan Dela Cruz

**Document ID:** Leave as **Auto-ID** (or type `tech1`)

Click **"Add field"** for each field below:

| Field Name | Field Type | Value |
|------------|-----------|-------|
| `name` | string | `Juan Dela Cruz` |
| `skill` | string | `Appliance Repair` |
| `phone` | string | `09123456789` |
| `imageUri` | string | `https://ui-avatars.com/api/?name=Juan+Dela+Cruz&background=2196F3&color=fff&size=200` |

Click **"Save"**

---

### Step 4: Add Technician #2 - Fredz Santos

1. Click **"Add document"** button
2. **Document ID:** Leave as **Auto-ID** (or type `tech2`)

| Field Name | Field Type | Value |
|------------|-----------|-------|
| `name` | string | `Fredz Santos` |
| `skill` | string | `Fridge Technician` |
| `phone` | string | `09987654321` |
| `imageUri` | string | `https://ui-avatars.com/api/?name=Fredz+Santos&background=03DAC6&color=fff&size=200` |

Click **"Save"**

---

### Step 5: Add Technician #3 - Maria Cruz

1. Click **"Add document"** button
2. **Document ID:** Leave as **Auto-ID** (or type `tech3`)

| Field Name | Field Type | Value |
|------------|-----------|-------|
| `name` | string | `Maria Cruz` |
| `skill` | string | `Computer Technician` |
| `phone` | string | `09112233445` |
| `imageUri` | string | `https://ui-avatars.com/api/?name=Maria+Cruz&background=FF5722&color=fff&size=200` |

Click **"Save"**

---

### Step 6: Add More Technicians (Optional)

**Technician #4 - Pedro Reyes**

| Field Name | Field Type | Value |
|------------|-----------|-------|
| `name` | string | `Pedro Reyes` |
| `skill` | string | `Phone Technician` |
| `phone` | string | `09556677889` |
| `imageUri` | string | `https://ui-avatars.com/api/?name=Pedro+Reyes&background=4CAF50&color=fff&size=200` |

**Technician #5 - Ana Santos**

| Field Name | Field Type | Value |
|------------|-----------|-------|
| `name` | string | `Ana Santos` |
| `skill` | string | `Network Specialist` |
| `phone` | string | `09223344556` |
| `imageUri` | string | `https://ui-avatars.com/api/?name=Ana+Santos&background=9C27B0&color=fff&size=200` |

---

## ✅ Verification

After adding the technicians:

1. You should see 3-5 documents in the `technicians` collection
2. Each document should have 4 fields: `name`, `skill`, `phone`, `imageUri`
3. Run your app
4. Navigate to the Technicians screen
5. You should see all technicians loaded successfully!

---

## 🎯 Quick Copy-Paste Values

### For Field Values (copy one at a time):

**Technician 1:**
```
name: Juan Dela Cruz
skill: Appliance Repair
phone: 09123456789
imageUri: https://ui-avatars.com/api/?name=Juan+Dela+Cruz&background=2196F3&color=fff&size=200
```

**Technician 2:**
```
name: Fredz Santos
skill: Fridge Technician
phone: 09987654321
imageUri: https://ui-avatars.com/api/?name=Fredz+Santos&background=03DAC6&color=fff&size=200
```

**Technician 3:**
```
name: Maria Cruz
skill: Computer Technician
phone: 09112233445
imageUri: https://ui-avatars.com/api/?name=Maria+Cruz&background=FF5722&color=fff&size=200
```

---

## 🚨 Common Issues

**Issue:** "Failed to load technicians"
- **Solution:** Make sure you're in **Firestore Database**, not Realtime Database
- Check that collection name is exactly `technicians` (lowercase, plural)

**Issue:** App crashes when loading
- **Solution:** Make sure all 4 fields are added for each technician
- Field names must match exactly (case-sensitive)

**Issue:** No technicians showing
- **Solution:** Check Firestore Rules are set to allow read access (test mode)

---

## 📱 Test Your App

1. Build and run the app
2. Navigate to Technicians screen
3. You should see the list of technicians with their names, skills, and phone numbers
4. Check Logcat for "TechnicianActivity" logs to see detailed loading info

---

**Done! Your Firestore database is now set up correctly.** 🎉
