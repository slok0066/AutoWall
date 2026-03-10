# AutoWall - Production Ready Checklist

## ✅ COMPLETED

### 1. App Configuration
- ✅ Package name changed to `com.autowall.app`
- ✅ App name set to "AutoWall"
- ✅ All Kotlin files updated with new package
- ✅ Privacy policy created and updated

### 2. AdMob Integration
- ✅ Banner Ad ID: `ca-app-pub-7436647128164281/5186256371`
- ✅ Interstitial Ad ID: `ca-app-pub-7436647128164281/6327129411`
- ✅ Test IDs removed, production IDs active
- ✅ AdMob App ID configured in manifest

### 3. Code Quality
- ✅ Wallpaper rotation loops correctly (1→2→3→1...)
- ✅ Index resets to 1st wallpaper on Start
- ✅ Smooth shuffle animation with rotation
- ✅ Exact alarm permission handling
- ✅ Boot receiver for schedule restoration
- ✅ State persistence across app restarts

### 4. Build Configuration
- ✅ Release build optimized (minify + shrink enabled)
- ✅ ProGuard rules configured
- ✅ Signing config template added

---

## 🔴 TODO - CRITICAL STEPS

### Step 1: Generate Release Keystore
Run this command in terminal:
```powershell
keytool -genkey -v -keystore "C:\Users\singh\AndroidStudioProjects\wallpaper\app\autowall-release-key.jks" -keyalg RSA -keysize 2048 -validity 10000 -alias autowall
```

**Important:**
- Enter a strong password (SAVE IT!)
- Fill in your details (name, organization, etc.)
- The keystore will be saved in the `app/` folder

### Step 2: Update Signing Passwords
Edit `app/build.gradle.kts`:
```kotlin
storePassword = "YOUR_ACTUAL_PASSWORD"  // From Step 1
keyPassword = "YOUR_ACTUAL_PASSWORD"    // From Step 1
```

### Step 3: Host Privacy Policy
1. Upload `PRIVACY_POLICY.md` to:
   - **Option A:** GitHub Pages (free)
   - **Option B:** Google Sites (free)
   - **Option C:** Your own website
2. Get the public URL (e.g., `https://yourname.github.io/autowall-privacy`)
3. **You'll need this URL for Play Store submission**

### Step 4: Update Contact Email in Privacy Policy
Edit `PRIVACY_POLICY.md` line 94:
```
**Email:** your_email@gmail.com
```

### Step 5: Create App Icon
Current icon is default Android. Create custom icons:
- **512x512 PNG** - High-res icon for Play Store
- Update launcher icons in:
  - `app/src/main/res/mipmap-hdpi/`
  - `app/src/main/res/mipmap-mdpi/`
  - `app/src/main/res/mipmap-xhdpi/`
  - `app/src/main/res/mipmap-xxhdpi/`
  - `app/src/main/res/mipmap-xxxhdpi/`

**Tools to create icons:**
- Android Studio → Image Asset Studio
- Online: https://romannurik.github.io/AndroidAssetStudio/

### Step 6: Build Release APK/AAB
After completing Steps 1-2, run:
```powershell
cd C:\Users\singh\AndroidStudioProjects\wallpaper
.\gradlew bundleRelease
```

Output will be in:
```
app/build/outputs/bundle/release/app-release.aab
```

### Step 7: Test Release Build
1. Install the release APK on a real device
2. Test all features:
   - Add wallpapers
   - Start rotation (interval mode)
   - Start rotation (daily mode)
   - Stop rotation
   - Shuffle wallpapers
   - Restart device (test boot receiver)
   - Verify ads display correctly

### Step 8: Prepare Play Store Assets

#### Required Screenshots (at least 2, max 8):
- Take screenshots showing:
  1. Main screen with wallpapers
  2. Rotation settings (interval mode)
  3. Daily schedule mode
  4. Wallpaper grid

#### Feature Graphic:
- 1024 x 500 PNG
- Shows app name and key feature

#### Store Listing Text:

**Short Description (80 chars max):**
```
Automatically rotate wallpapers on schedule - daily or by interval
```

**Full Description (4000 chars max):**
```
AutoWall - Automatic Wallpaper Changer

Transform your phone's look effortlessly with AutoWall! Set your favorite images to rotate automatically on your home screen and lock screen.

KEY FEATURES:

🔄 AUTOMATIC ROTATION
• Set wallpapers to change at custom intervals (minutes, hours, or days)
• Schedule daily wallpaper changes at a specific time
• Separate settings for home screen and lock screen

📸 EASY MANAGEMENT
• Add multiple wallpapers from your gallery
• Simple drag-and-drop to reorder
• Shuffle feature for random order
• Delete wallpapers with one tap

⏰ FLEXIBLE SCHEDULING
• Interval Mode: Change every X minutes/hours/days
• Daily Mode: Change at a specific time each day
• Continues working even after device restart

🎨 PERSONALIZATION
• Use your own photos as wallpapers
• Create different collections for home and lock screens
• Mix and match your favorite images

✨ SMART & EFFICIENT
• Lightweight and battery-friendly
• Works reliably in the background
• No internet required (except for ads)
• Clean, modern Material Design interface

Perfect for:
- Photo enthusiasts who want to showcase their collection
- Users who like variety and fresh looks daily
- Anyone tired of manual wallpaper changes

Privacy First:
- All images stay on YOUR device only
- No data collection or cloud storage
- Full control over your content

Download AutoWall now and give your phone a fresh look every day!
```

### Step 9: Google Play Console Setup

1. **Create Developer Account:**
   - Go to https://play.google.com/console
   - Pay $25 one-time registration fee
   - Complete identity verification

2. **Create New App:**
   - App name: AutoWall
   - Default language: English (United States)
   - App or Game: App
   - Free or Paid: Free

3. **Fill Out Store Listing:**
   - Upload screenshots
   - Upload feature graphic
   - Add short and full descriptions
   - Category: Personalization
   - Contact email: your_email@gmail.com
   - Privacy policy URL: (from Step 3)

4. **Content Rating:**
   - Complete questionnaire
   - AutoWall should be rated "Everyone"

5. **Target Audience:**
   - Target age: 13+
   - Ads: Yes (using AdMob)

6. **Data Safety:**
   - Does your app collect any data? → No
   - Does your app share data? → No
   - Ads: Yes

7. **App Content:**
   - Complete all required sections
   - Declare AdMob usage

8. **Upload AAB:**
   - Go to Production → Create new release
   - Upload `app-release.aab`
   - Fill release notes
   - Submit for review

### Step 10: Post-Submission
- Review typically takes 1-3 days
- Monitor email for Google's response
- Address any issues if rejected
- Once approved, app goes live!

---

## 📋 PRODUCTION VERIFICATION

Before building release, verify:
- [ ] All test IDs replaced with real AdMob IDs
- [ ] Package name is NOT "com.example.*"
- [ ] App name is correct ("AutoWall")
- [ ] Privacy policy URL is set in Play Console
- [ ] Keystore is generated and passwords updated
- [ ] Version code = 1, version name = "1.0"
- [ ] All features tested on real device
- [ ] No debug logs or test code remaining

---

## 🚀 CURRENT STATUS

**Package:** `com.autowall.app`
**App Name:** AutoWall
**Version:** 1.0 (versionCode: 1)
**AdMob:** Production IDs active ✅
**Code:** Production ready ✅

**Next Step:** Generate keystore and build release APK/AAB

---

## 📞 SUPPORT

If you encounter issues:
1. Check logs: `.\gradlew build --stacktrace`
2. Clean build: `.\gradlew clean`
3. Invalidate Android Studio caches: File → Invalidate Caches → Restart
