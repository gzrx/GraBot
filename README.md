# GraBot - Ride-Hailing App

GraBot is an Android application built with **Kotlin** and **Jetpack Compose**. It provides an ecosystem for ride-hailing service, featuring dedicated workflows for **Passengers**, **Drivers**, and **Administrators**.

This is an academic project built to demonstrate modern Android development practices, including reactive UI, background processing, and real-time data synchronization.

## 🌟 Key Features

### 📱 Passenger Experience
*   **Smart Booking**: Real-time location search and autocomplete integration for seamless trip planning.
*   **Live Trip Tracking**: Real-time visualization of driver location and estimated arrival times.
*   **Dynamic Fare Calculation**: Instant pricing based on distance and route complexity.
*   **Ride History**: Comprehensive logs of past trips with status tracking and receipts.
*   **Profile Management**: Secure user profiles with support for custom avatar uploads.

### 🚕 Driver Tools
*   **Active Dispatch System**: Real-time notification and management of incoming ride requests.
*   **Background Location Tracking**: Robust foreground service for persistent GPS updates even when the app is backgrounded.
*   **Analytics Dashboard**: Visualized income tracking with daily/total breakdowns and performance metrics.
*   **Lifecycle Management**: Intuitive trip flow from acceptance to pickup and successful drop-off.

### 🛠️ Administrative Control
*   **Universal Oversight**: Management tools for user accounts (Passengers/Drivers) and system-wide bookings.
*   **Business Intelligence**: High-level dashboard for platform activity, revenue, and usage stats.
*   **Reporting**: Automated report generation and export capabilities for business analysis.

## 🚀 Technical Highlights

*   **UI/UX**: Built entirely with **Jetpack Compose** using **Material 3** guidelines for a modern, fluid user experience.
*   **Real-time Communication**: Implemented **WebSockets** (via OkHttp) for instant server-to-client notifications.
*   **Mapping & Geolocation**: Integrated **OpenStreetMap (osmdroid)** for interactive maps, custom markers, and route visualization.
*   **Background Processing**: Utilizes **Android Foreground Services** for reliable location tracking and persistence across device reboots.
*   **Networking**: **Retrofit 2** with Coroutines and custom OkHttp interceptors for efficient API communication.
*   **Architecture**: Follows **MVVM (Model-View-ViewModel)** pattern to ensure a clean separation of concerns and testability.
*   **Image Handling**: Implementation of specialized image picking and multipart upload utilities.

## 🛠️ Tech Stack

*   **Language**: Kotlin
*   **UI**: Jetpack Compose, Material 3, Coil (Image Loading)
*   **Asynchronous**: Coroutines, Flow, LiveData
*   **Networking**: Retrofit, OkHttp, WebSockets
*   **Maps**: osmdroid (OpenStreetMap)
*   **Architecture**: MVVM, Clean Architecture principles
*   **Tools**: Android Studio, Gradle (Kotlin DSL)

## 📂 Project Structure

```text
com.example.grabot
├── api/            # Network layer: Retrofit interfaces, API instances, & response models
├── model/          # Data layer: Domain models and POJOs
├── service/        # Background layer: Location tracking, WebSocket listeners, & Boot receivers
├── ui/
│   ├── composables/ # Atomic UI components and reusable widgets
│   ├── imageUpload/ # Image processing and multipart networking logic
│   ├── screen/      # Feature modules (Auth, Admin, Driver, Passenger)
│   └── theme/       # Design system: Typography, Colors, and Shapes
└── utils/          # Core utilities: Date/Time formatters, Permissions, and Extensions
```

## ⚙️ Setup & Installation

1.  **Clone the repository**:
    ```bash
    git clone https://github.com/gzrx/grabot-android.git
    ```
2.  **Open in Android Studio** (Ladybug or newer recommended).
3.  **API Configuration**:
    Update the `BASE_URL` in `api/RetrofitInstance.kt` to point to your backend service.
4.  **Permissions**:
    The app requires Location (Fine/Coarse), Internet, and Notification permissions for full functionality.
5.  **Build**:
    Sync Gradle and run the `:app` module.

## 🛡️ License

This project is licensed under the GNU GPLv3/ - see the [LICENSE](LICENSE) file for details.
