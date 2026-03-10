# Play Store Publishing Checklist for Wallpaper Rotate

## ✅ Completed

### 1. Package Name Changed
- ✅ Changed from `com.example.wallpaper` to `com.wallpaperrotate.app`
- ✅ Updated in build.gradle.kts, AndroidManifest.xml, and all Kotlin files

### 2. Production Ad IDs Added
- ✅ Banner Ad: `ca-app-pub-7436647128164281/5186256371`
- ✅ Interstitial Ad: `ca-app-pub-7436647128164281/6327129411`
- ✅ App ID already configured: `ca-app-pub-7436647128164281~9385248035`

### 3. App Signing Configuration
- ✅ Added signingConfigs block in build.gradle.kts
- ⚠️ **ACTION REQUIRED:** Generate keystore file

### 4. App Information
- ✅ App Name: "Wallpaper Rotate"
- ✅ Version: 1.0 (versionCode: 1)
- ✅ Description added in strings.xml

### 5. Privacy Policy
- ✅ Privacy policy document created (PRIVACY_POLICY.md)
- ⚠️ **ACTION REQUIRED:** Host this online and get URL

---

## 🔴 TODO - Required Before Publishing

### 1. Generate Release Keystore
Run this command in PowerShell:
```powershell
keytool -genkey -v -keystore "C:\Users\singh\AndroidStudioProjects\wallpaper\app\wallpaper-release-key.jks" -keyalg RSA -keysize 2048 -validity 10000 -alias wallpaper
```
- You'll be asked for passwords - **SAVE THESE PASSWORDS SECURELY!**
- Enter your information (name, organization, etc.)
- Store the keystore file safely (you'll need it for all future updates)

### 2. Update Keystore Passwords in build.gradle.kts
After generating keystore, update these lines in `app/build.gradle.kts`:
```kotlin
storePassword = "your_store_password_here"  // Replace with your password
keyPassword = "your_key_password_here"      // Replace with your password
```

### 3. Host Privacy Policy Online
Options:
- **GitHub Pages** (Free): Upload PRIVACY_POLICY.md to a GitHub repo and enable Pages
- **Google Sites** (Free): Copy content to Google Sites
- **Your website**: If you have one
- **Get the URL** for Play Store submission

### 4. Create App Icon
- Current icon is default launcher icon
- **Create custom 512x512 PNG** icon for Play Store
- Update launcher icons in `app/src/main/res/mipmap-*` folders
- Tool: Use Android Asset Studio or hire designer

### 5. Prepare Store Graphics
**Required:**
- High-res icon: 512x512 PNG
- Feature graphic: 1024x500 JPEG/PNG
- At least 2 screenshots (phone)

**Recommended:**
- 4-8 screenshots showing app features
- 7-inch tablet screenshots (optional)
- 10-inch tablet screenshots (optional)

### 6. Build Release APK/AAB
After setting up keystore, run:
```powershell
cd C:\Users\singh\AndroidStudioProjects\wallpaper
.\gradlew bundleRelease
```
This creates: `app/build/outputs/bundle/release/app-release.aab`

### 7. Test Release Build
Before uploading:
- Install the release build on a real device
- Test all features (add images, rotation, shuffle)
- Verify ads are showing
- Check permission requests work

### 8. Google Play Console Setup
1. Go to https://play.google.com/console
2. Create developer account ($25 one-time fee)
3. Create new app
4. Fill out store listing:
   - **Title:** Wallpaper Rotate
   - **Short description:** Auto-rotate wallpapers on schedule
   - **Full description:** (Use description from strings.xml, expand it)
   - **Category:** Personalization
   - Upload icon and screenshots
5. Add privacy policy URL
6. Complete content rating questionnaire
7. Select target countries
8. Set pricing (Free)

### 9. Final Checks
- [ ] Test with real AdMob IDs (not test IDs)
- [ ] All strings are properly named (no "example" text)
- [ ] App works on Android 7.0+ (minSdk 24)
- [ ] Permissions are properly requested
- [ ] No crashes or ANRs
- [ ] Privacy policy URL is accessible

---

## 📝 Store Listing Text (Ready to Use)

### Title (max 30 chars)
```
Wallpaper Rotate
```

### Short Description (max 80 chars)
```
Auto-rotate wallpapers on schedule - daily or custom intervals
```

### Full Description (max 4000 chars)
```
🎨 Wallpaper Rotate - Keep Your Phone Fresh Daily!

Tired of the same wallpaper every day? Wallpaper Rotate automatically changes your home screen and lock screen wallpapers based on your schedule!

✨ KEY FEATURES:

📅 Flexible Scheduling
• Set interval-based rotation (minutes, hours, or days)
• Schedule daily wallpaper changes at specific times
• Separate schedules for home screen and lock screen

🖼️ Easy Management
• Add multiple wallpapers from your gallery
• Simple tap-to-delete interface
• Shuffle feature for random order
• Visual preview of all wallpapers

⚡ Smart & Reliable
• Survives device restarts
• Exact alarm timing for precise changes
• Low battery consumption
• Works offline (no internet needed except for ads)

🎯 Personalization
• Choose your favorite images
• Create different collections for home and lock screens
• Set your preferred rotation speed

💪 Lightweight & Fast
• Modern Material Design interface
• Smooth animations
• No bloatware
• Minimal storage usage

Perfect for:
✓ People who love variety
✓ Photo enthusiasts
✓ Anyone who wants a fresh look daily
✓ Users who collect wallpapers

🔒 Privacy First
• All images stay on your device
• No cloud upload or storage
• No personal data collection
• Full control over your content

Download now and give your phone a new look every day!

Note: Contains ads to support development
```

### Keywords for App Store Optimization (ASO)
```
wallpaper, changer, automatic, rotate, scheduler, daily, background, personalization, home screen, lock screen, slideshow
```

---

## 🚀 Publishing Steps (In Order)

1. ✅ Generate keystore
2. ✅ Update passwords in build.gradle.kts
3. ✅ Host privacy policy and get URL
4. ✅ Create app icon and update launcher icons
5. ✅ Take screenshots (4-8 screens)
6. ✅ Build release AAB: `.\gradlew bundleRelease`
7. ✅ Test release build on device
8. ✅ Register Google Play developer account ($25)
9. ✅ Create app in Play Console
10. ✅ Fill store listing (use text above)
11. ✅ Upload AAB file
12. ✅ Complete content rating
13. ✅ Set pricing and distribution
14. ✅ Submit for review

**Estimated Review Time:** 1-3 days

---

## 📧 Support Email Template

**Subject Line Ideas:**
- Wallpaper Rotate Support
- Help with Wallpaper Rotation
- Feature Request for Wallpaper Rotate

**Response Template:**
```
Thank you for using Wallpaper Rotate!

How can I help you today?

For common issues:
1. Make sure exact alarm permission is granted in Settings
2. Ensure wallpapers are added before starting rotation
3. Check that rotation is started (shows "Active" badge)

Feel free to reply with your specific question or issue.

Best regards,
Wallpaper Rotate Team
```

---

## 🎯 Post-Launch Checklist

After publishing:
- [ ] Monitor reviews and ratings
- [ ] Respond to user feedback
- [ ] Check crash reports in Play Console
- [ ] Monitor ad performance in AdMob
- [ ] Plan future updates based on feedback
- [ ] Share app link on social media

**App Link Format:**
```
https://play.google.com/store/apps/details?id=com.wallpaperrotate.app
```

---

Good luck with your launch! 🚀
