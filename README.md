# Panchkarma - Ayurvedic Therapy Booking App

A comprehensive Android mobile application for booking and managing Ayurvedic Panchkarma therapies with real-time tracking, user authentication, and push notifications.

## 📋 Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Prerequisites](#prerequisites)
- [Installation & Build](#installation--build)
- [Project Structure](#project-structure)
- [Configuration](#configuration)
- [Running the App](#running-the-app)
- [Architecture](#architecture)
- [Contributing](#contributing)
- [License](#license)

## ✨ Features

### User Authentication & Management
- Phone number and OTP-based authentication via Firebase
- Post-authentication user registration
- Support for enrolled and non-enrolled users
- Separate home screens based on enrollment status
- User profile management and preferences

### Therapy Management
- Browse available Panchkarma therapies (Detox, Holistic, Immunity, Stress Relief, etc.)
- Real-time therapy booking and scheduling
- Track therapy status (Upcoming, Ongoing, Completed)
- View current and scheduled therapies
- Therapist assignment and therapy notes
- Configurable therapy duration

### User Interface
- Bottom navigation with 4 main sections:
  - **Home**: Display current therapies and available treatments
  - **Orders**: Manage therapy bookings
  - **Tracking**: Monitor therapy progress
  - **Profile**: User account and preferences
- Material Design components
- Smooth fragment-based navigation
- Animated transitions

### Notifications & Reminders
- Push notification support
- Therapy reminder system
- Scheduled notifications for upcoming therapies

### Data Persistence
- Local Room database for offline access
- Firebase Realtime Database for backend storage
- Real-time data synchronization

## 🛠️ Tech Stack

### Languages & Frameworks
- **Language**: Kotlin
- **Minimum SDK**: API 24 (Android 7.0)
- **Target SDK**: API 36 (Android 16)
- **Compile SDK**: API 36

### Architecture & Patterns
- **Architecture**: MVVM (Model-View-ViewModel)
- **State Management**: LiveData, StateFlow
- **Async Programming**: Kotlin Coroutines

### Libraries & Dependencies
- **AndroidX Core**: Activity, Fragment, AppCompat
- **UI Components**: RecyclerView, CardView, ConstraintLayout, Material Design
- **Database**: Room 2.6.1 with Kotlin extensions
- **Lifecycle**: ViewModel, LiveData, Runtime
- **Firebase**: 
  - Firebase Authentication
  - Firebase Realtime Database
- **Image Loading**: Glide 4.16.0
- **Date/Time**: kotlinx-datetime 0.5.0

### Build Tools
- Gradle (Kotlin DSL)
- Kotlin Plugin (Latest)
- Google Services Plugin

## 📋 Prerequisites

Before you begin, ensure you have the following installed:

- **Android Studio** (Latest version)
- **Java Development Kit (JDK)** 11 or higher
- **Android SDK** (API 36)
- **Git** for version control
- **Gradle** (bundled with Android Studio)

## 🚀 Installation & Build

### Clone the Repository

```bash
git clone https://github.com/xyz-sundram/panchkarma.git
cd panchkarma
```

### Open in Android Studio

1. Launch Android Studio
2. Click **File → Open**
3. Navigate to the cloned `panchkarma` directory
4. Click **OK** to open the project

### Build the Project

```bash
# Using Gradle wrapper
./gradlew build

# Or using Android Studio
# Build → Make Project (Ctrl+F9)
```

### Generate APK

```bash
# Debug APK
./gradlew assembleDebug

# Release APK (requires keystore configuration)
./gradlew assembleRelease
```

## 📁 Project Structure

```
panchkarma/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/dreamweavers/panchkarma/
│   │   │   │   ├── adapter/              # RecyclerView adapters
│   │   │   │   ├── core/                 # Core utilities and navigation
│   │   │   │   ├── database/             # Room database setup
│   │   │   │   ├── fragments/            # UI fragments (Home, Orders, Tracking, Profile)
│   │   │   │   ├── model/                # Data models (Therapy, Testimonial, etc.)
│   │   │   │   ├── notifications/        # Notification handling
│   │   │   │   ├── ui/                   # UI-related utilities
│   │   │   │   ├── HomeActivity.kt       # Home screen activity
│   │   │   │   ├── MainActivity.kt       # Main activity with navigation
│   │   │   │   ├── OtpActivity.kt        # OTP authentication
│   │   │   │   ├── ProfileActivity.kt    # User profile screen
│   │   │   │   ├── OrdersActivity.kt     # Orders management
│   │   │   │   ├── WelcomeActivity.kt    # Welcome/splash screen
│   │   │   │   └── TherapyRepository.kt  # Data repository
│   │   │   ├── res/
│   │   │   │   ├── layout/               # XML layout files
│   │   │   │   ├── drawable/             # Icons and drawables
│   │   │   │   ├── values/               # Colors, strings, styles
│   │   │   │   ├── anim/                 # Animation resources
│   │   │   │   └── menu/                 # Menu resources
│   │   │   └── AndroidManifest.xml
│   │   └── test/                         # Unit tests
│   ├── build.gradle.kts                  # App-level build config
│   ├── google-services.json              # Firebase configuration
│   └── proguard-rules.pro                # ProGuard rules
├── gradle/
│   ├── libs.versions.toml                # Dependency versions
│   └── wrapper/
├── build.gradle.kts                      # Root build config
├── settings.gradle.kts                   # Project settings
└── README.md
```

## ⚙️ Configuration

### Firebase Setup

1. **Create Firebase Project**:
   - Go to [Firebase Console](https://console.firebase.google.com/)
   - Create a new project named "panchkarma"

2. **Add Android App**:
   - Register your Android app with package name: `com.dreamweavers.panchkarma`
   - Download `google-services.json`
   - Place it in `app/` directory

3. **Configure Firebase Services**:
   - Enable Firebase Authentication (Phone number sign-in)
   - Enable Realtime Database
   - Set up security rules for database access

### Android Manifest Configuration

The app requires the following permissions:

```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
<uses-permission android:name="android.permission.SCHEDULE_EXACT_ALARM" />
```

## ▶️ Running the App

### Using Android Studio

1. Connect an Android device or open an emulator
2. Click **Run → Run 'app'** (Shift+F10)
3. Select target device
4. App will build and launch

### Using Gradle Command

```bash
./gradlew installDebug

# Then run on connected device
adb shell am start -n com.dreamweavers.panchkarma/.WelcomeActivity
```

## 🏗️ Architecture

### MVVM Pattern
- **Model**: Data classes (Therapy, User, etc.) and Repository
- **View**: Activities and Fragments with View Binding
- **ViewModel**: Manages UI-related data and business logic

### Database
- **Room Database**: Local cache for therapies and user data
- **Firebase Realtime Database**: Cloud storage and real-time synchronization

### Navigation
- **Fragment-based**: Bottom navigation with ViewPager2
- **Activity-based**: Separate activities for authentication flow

## 📝 Key Classes

| Class | Purpose |
|-------|---------|
| `MainActivity` | Main navigation hub with bottom navigation |
| `HomeActivity` | Home screen displaying current therapies |
| `OtpActivity` | Phone authentication and OTP verification |
| `TherapyRepository` | Data access layer |
| `HomeViewModel` | Home screen logic and state |
| `TherapyAdapter` | RecyclerView adapter for therapies |
| `AppDatabase` | Room database configuration |
| `NotificationHelper` | Reminder and notification management |

## 🧪 Testing

Run unit tests:

```bash
./gradlew test
```

Run instrumented tests:

```bash
./gradlew connectedAndroidTest
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is owned by [xyz-sundram](https://github.com/xyz-sundram)

## 👨‍💻 Developer

**Developed by**: DreamWeavers Team

## 📞 Support

For issues, suggestions, or feedback, please open an issue on the [GitHub repository](https://github.com/xyz-sundram/panchkarma/issues)

---

**Happy Healing! 🧘‍♀️**
