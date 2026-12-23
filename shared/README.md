# Shared Kotlin module

The Android app consumes `:shared` as a library. Put portable code in `src/commonMain/kotlin` and shared tests in `src/commonTest/kotlin`. Use `androidMain` and `iosMain` for platform implementations. All three iOS targets use `iosMain` through Kotlin's default source set hierarchy.

Run these commands from the repository root with JDK 17 and Android SDK 35.

```sh
./gradlew :app:assembleDebug :shared:testDebugUnitTest
```

On macOS with Xcode, build the iPhone and Apple silicon simulator frameworks and run shared tests on the simulator.

```sh
./gradlew :shared:linkDebugFrameworkIosArm64 :shared:linkDebugFrameworkIosSimulatorArm64
./gradlew :shared:iosSimulatorArm64Test
```

For an Intel simulator, use `:shared:linkDebugFrameworkIosX64`. Each target writes its own `Shared.framework` under `shared/build/bin/<target>/debugFramework/`.
