# 🔧 BUILD TROUBLESHOOTING GUIDE

## Jika Project Masih Error, Lakukan Ini:

### STEP 1: Clean Gradle Cache
```bash
cd "D:\SEMESTER 5\Lost&Found\Lost&Found"
gradlew.bat clean --refresh-dependencies
```

### STEP 2: Invalidate Android Studio Cache
```
File → Invalidate Caches → Invalidate and Restart
```

### STEP 3: Re-sync Gradle
```
File → Sync with Gradle Files
```

### STEP 4: Rebuild Project
```
Build → Clean Project
Build → Rebuild Project
```

### STEP 5: Jika Masih Error
Jalankan: `debug_build.bat` dan lihat detailed error message

---

## COMMON ERRORS & SOLUTIONS

### Error: "Cannot resolve symbol 'R'"
**Cause:** XML resource reference error
**Solution:**
1. Check AndroidManifest.xml valid XML
2. Check layout files have correct IDs
3. Clean build cache: `gradlew.bat clean`

### Error: "Unresolved reference 'findViewById'"
**Cause:** Missing import
**Solution:** Ensure `import android.widget.*` exists

### Error: "Class not found: AppDatabase"
**Cause:** Kapt not processing annotations
**Solution:** Ensure `kotlin("kapt")` in build.gradle.kts

### Error: "Package not found: androidx.room"
**Cause:** Room dependency missing
**Solution:** Ensure Room dependencies added in build.gradle.kts

### Error: "Gradle sync failed"
**Cause:** SDK path issue
**Solution:** Check local.properties SDK path is correct

---

## MANUAL BUILD STEPS

### Method 1: Command Line (BEST)
```bash
cd "D:\SEMESTER 5\Lost&Found\Lost&Found"
gradlew.bat clean
gradlew.bat build
```

### Method 2: Use Android Studio
1. Open Lost&Found project
2. File → Sync with Gradle Files
3. Build → Clean Project
4. Build → Build Project
5. Wait for build to complete

### Method 3: Use Batch Script
```
Double-click: compile.bat
or
Double-click: debug_build.bat
```

---

## VERIFICATION CHECKLIST

Before building, verify:
- [x] AndroidManifest.xml is valid XML
- [x] All layout files exist
- [x] local.properties has correct SDK path
- [x] build.gradle.kts has all dependencies
- [x] No syntax errors in Kotlin files

---

## IF BUILD STILL FAILS

1. **Copy the error message completely**
2. **Look for which file has error** (filename:lineNumber)
3. **Check that specific file and line**
4. **Verify against this guide**

### Common File Issues:

**If error in `build.gradle.kts`:**
- Check syntax (missing commas, parentheses)
- Check dependencies format
- Check plugin format

**If error in `AndroidManifest.xml`:**
- Check XML is well-formed
- Check all tags closed properly
- Check permissions added before <application>
- Check all activities registered inside <application>

**If error in Activity files:**
- Check imports are correct
- Check findViewById IDs match layout file
- Check class extends AppCompatActivity
- Check onCreate() method signature

---

## NUCLEAR OPTION - Full Clean

If nothing works:
```bash
gradlew.bat clean
gradlew.bat --stop
del .gradle /s /q
del build /s /q
gradlew.bat build
```

---

## FINAL CHECK

After successful build, you should see:
```
BUILD SUCCESSFUL in XXs
X actionable tasks: X executed
```

Then you can:
```
Run → Run 'app'
```

---

## HELP RESOURCES

Files created for your help:
- FINAL_FIX_REPORT.md → Detailed fixes applied
- QUICK_FIX_GUIDE.md → Quick reference
- FIX_CHECKLIST.md → Verification checklist
- CHANGELOG.md → Detailed change log
- compile.bat → Simple build script
- debug_build.bat → Detailed debug script

---

**If you still have errors, message me with the exact error text!**

