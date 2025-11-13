# API Keys Setup Guide

## Google Maps API Key

To run this application, you need to configure your Google Maps API key.

### Steps:

1. **Get a Google Maps API Key**
   - Go to [Google Cloud Console](https://console.cloud.google.com/)
   - Create a new project or select existing one
   - Enable "Maps SDK for Android"
   - Create credentials (API Key)
   - Restrict the key to Android apps with your package name: `com.example.kuyatechfix`

2. **Add the API Key to local.properties**
   
   Open or create `local.properties` file in the project root and add:
   ```properties
   MAPS_API_KEY=YOUR_ACTUAL_API_KEY_HERE
   ```

3. **Important Security Notes**
   - Never commit `local.properties` to version control (already in .gitignore)
   - For production, use Firebase Remote Config or Google Cloud Secret Manager
   - Restrict API keys by package name and SHA-1 fingerprint

### Current API Key Location
The API key that was previously hardcoded has been moved to a secure configuration.
**Old key**: AIzaSyB13Pz9Qdp9FIm0Xi160r65unatk1MKv48

⚠️ **IMPORTANT**: Regenerate this key immediately as it has been exposed in version control!

## Firebase Configuration

The `google-services.json` file is already included but should be regenerated for production:

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select your project
3. Download a fresh `google-services.json`
4. Replace the existing file in `app/` directory

## Production Checklist

- [ ] Regenerate exposed Google Maps API key
- [ ] Regenerate Firebase configuration
- [ ] Enable ProGuard/R8 for release builds
- [ ] Set up proper API key restrictions
- [ ] Configure Firebase App Check
- [ ] Set up Firestore security rules
