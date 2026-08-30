# Implementation Plan - Fix Build and Code Warnings

The project has several configuration issues in its Gradle build files and a deprecation warning in `MainActivity.kt`.

## User Review Required

> [!NOTE]
> I am adding the `kotlin-android` plugin to both the root and `app` build files. This is essential for a Kotlin-based Android project, even if it was somehow building before. I am also updating the deprecated `Icons.Default.List` usage in `MainActivity.kt`.

## Proposed Changes

### Build Configuration

#### [MODIFY] [root build.gradle.kts](file:///C:/Users/MR%20KAY/Desktop/MWACHI/PETERMWACHIYABA20245544LAB2/build.gradle.kts)
- Add `alias(libs.plugins.kotlin.android) apply false` to the `plugins` block.

#### [MODIFY] [app/build.gradle.kts](file:///C:/Users/MR%20KAY/Desktop/MWACHI/PETERMWACHIYABA20245544LAB2/app/build.gradle.kts)
- Add `alias(libs.plugins.kotlin.android)` to the `plugins` block.
- Replace the string-based `material-icons-extended` dependency with the Version Catalog alias `libs.compose.icons.extended`.

### App Source

#### [MODIFY] [MainActivity.kt](file:///C:/Users/MR%20KAY/Desktop/MWACHI/PETERMWACHIYABA20245544LAB2/app/src/main/java/com/example/peter_mwachiyaba_20245544_lab2/MainActivity.kt)
- Update `Icons.Default.List` to `Icons.AutoMirrored.Filled.List`.
- Add the necessary import for the AutoMirrored icon.

## Verification Plan

### Automated Tests
- Run `./gradlew :app:assembleDebug` to ensure the project still builds correctly after the plugin and dependency changes.
- Run `analyze_file` again to verify the warnings are gone.
