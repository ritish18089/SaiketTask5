# FocusFlow - ⏳ Every second counts.
A brief description of what this project does and who it's for.

## 🌟 Overview
FocusFlow is a modern Android productivity application developed to help users manage their time efficiently through smart countdown timers, stopwatch functionality, and daily activity planning. The application enables users to create personalized activities with custom durations, start focus sessions, track completed tasks, and analyze their productivity using statistics and history.Designed with Material Design 3, FocusFlow offers an intuitive and distraction-free interface suitable for students, professionals, and anyone looking to improve time management and build productive habits.

## 🚀 Features
### ⏱ Timer Module
- Smart Countdown Timer (HH:MM:SS)
- Start Timer
- Stop Timer
- Reset Timer
- Custom Timer Duration
- Circular Progress Indicator
- Countdown Updates Every Second

### ⏲ Stopwatch Module
- Start Stopwatch
- Stop Stopwatch
- Reset Stopwatch
- Lap Recording
- Accurate Time Tracking

### 📅 Daily Planner
- Add Daily Activities
- Edit Activities
- Delete Activities
- Activity Categories
- Custom Duration (Hours, Minutes, Seconds)
- Search Activities
- Start Focus from Planner
- Load Activity into Home Timer

### 📜 History
- View Completed Activities
- View Stopped Activities
- Search History
- Clear History
- Activity Date & Time Records

### 📊 Statistics
- Total Activities
- Completed Activities
- Pending Activities
- Focus Time Summary
- Daily Productivity Statistics

### 🔔 Notification System
- Timer Completion Notification
- Foreground Notification During Active Timer
- Notification Sound
- Vibration Support

### ⚙ Settings
- Dark Mode
- Notification Toggle
- Alert Sound Toggle
- Vibration Toggle
- About App
- Help Center
- Send Feedback
- Privacy Policy
- Terms & Conditions

### 🎨 User Experience
- Material Design 3
- Responsive Layout
- Smooth Navigation
- Rounded UI Components
- Modern Interface

## 🛠 Technology Stack
- **Programming Language:** Java
- **Development Environment (IDE):** Android Studio
- **User Interface:** XML with Material Design 3 Components
- **Application Architecture:** MVVM-inspired Architecture
- **Local Data Storage:** SharedPreferences
- **Timer Implementation:** CountDownTimer API
- **Stopwatch Implementation:** Handler and SystemClock
- **Navigation:** Bottom Navigation View
- **List Management:** RecyclerView
- **Background Processing:** Foreground Service
- **Notifications:** NotificationManager & Notification Channels
- **Layouts:** ConstraintLayout and LinearLayout
- **Icons:** Material Icons
- **Build System:** Gradle
- **Version Control:** Git
- **Repository Hosting:** GitHub
- **Supported Android Version:** Android 10 (API 29) and above

## 📂 Architecture
The architecture of FocusFlow follows a modular design, where each module is responsible for a specific functionality. This approach improves maintainability, scalability, and code organization.
- **Splash Screen:** The Splash Screen is the entry point of the application. It displays the app logo and name for a few seconds while initializing the application before navigating to the Home Screen.
- **Home Screen:** The Home Screen serves as the central dashboard of the application. From here, users can access the Countdown Timer, Stopwatch, Daily Planner, and Statistics modules. It acts as the main navigation hub and displays the currently selected focus activity.
- **Timer Module:** The Timer Module provides a countdown timer for focus sessions. Users can set custom durations, start, stop, and reset the timer. A circular progress indicator visually represents the remaining time, and the timer updates every second until completion.
- **Stopwatch Module:** The Stopwatch Module is designed to measure elapsed time. It supports start, stop, reset, and lap recording, making it useful for tracking activities that do not require a predefined duration.
- **Planner Module:** The Planner Module allows users to create, edit, delete, and manage daily activities. Users can assign custom durations to each activity and start a focus session, which loads the selected activity into the Home Screen timer.
- **Statistics Module:** The Statistics Module provides productivity insights by displaying total activities, completed activities, pending activities, daily focus time, and overall productivity summaries. This helps users monitor and improve their daily performance.
- **Local Data Storage (SharedPreferences):** The application uses SharedPreferences as local storage to save user preferences and application data, such as planner activities, timer state, history, statistics, and settings. This ensures that important information is retained even after the app is closed and reopened.
- **History Screen:** The History Screen stores records of completed and stopped activities. Users can search previous sessions, view activity details, and clear history whenever needed.
- **Settings Screen:** The Settings Screen enables users to customize the application by managing dark mode, notifications, alert sounds, vibration, and accessing the About App, Help Center, Privacy Policy, and Terms & Conditions pages.
- **Notification System:** The Notification System manages foreground notifications during active focus sessions and alerts users when a timer is completed. It also supports notification sounds and vibration based on user preferences, ensuring users remain informed even when the app is running in the background.
<img src="https://github.com/ritish18089/SaiketTask5/blob/main/focusa.png"  height="1000px" width="1000px" >

## 🎯  Application Work Flow
<img src="https://github.com/ritish18089/SaiketTask3/blob/main/sawer.png" height="1000px" width="1000px" >

## 🧪 Testing Strategy
### Functional Testing
- Contact retrieval
- Add/Edit/Delete contacts
- Search functionality
- Favorites management
- Call history retrieval
- Block/Unblock contacts
- Theme switching
- Language switching
- Share contacts
- Dial pad functionality

### UI Testing
- Responsive layouts
- Navigation testing
- Material Design consistency
- Dark/Light theme validation

### Permission Testing
- READ_CONTACTS
- WRITE_CONTACTS
- CALL_PHONE
- READ_CALL_LOG
- WRITE_CALL_LOG
- CAMERA
- READ_MEDIA_IMAGES

### Compatibility Testing
- Android 8.0+
- Multiple screen sizes
- Portrait orientation

### Performance Testing
- Contact loading speed
- Search response
- Smooth scrolling
- Memory usage
- App startup time

## 📸 Screenshots
### Splash Screen
<p align="center"><img src="https://github.com/ritish18089/SaiketTask3/blob/main/1.jpeg"  height="500px"></p>

### Home Screen (Contacts)
<p align="center"><img src="https://github.com/ritish18089/SaiketTask3/blob/main/2.jpeg"  height="500px"></p>

### Favorites Screen
<p align="center"><img src="https://github.com/ritish18089/SaiketTask3/blob/main/3.jpeg"  height="500px"></p>

### Call History Screen
<p align="center"><img src="https://github.com/ritish18089/SaiketTask3/blob/main/4.jpeg"  height="500px"></p>

### Dial Pad
<p align="center"><img src="https://github.com/ritish18089/SaiketTask3/blob/main/5.jpeg"  height="500px"></p>

### Contact Details
<p align="center"><img src="https://github.com/ritish18089/SaiketTask3/blob/main/6.jpeg"  height="500px"></p>

### Edit Contact
<p align="center"><img src="https://github.com/ritish18089/SaiketTask3/blob/main/7.jpeg"  height="500px"></p>

### Add Contact
<p align="center"><img src="https://github.com/ritish18089/SaiketTask3/blob/main/8.jpeg"  height="500px"></p>

### Settings
<p align="center"><img src="https://github.com/ritish18089/SaiketTask3/blob/main/9.jpeg"  height="500px"></p>

### Blocked Numbers
<p align="center"><img src="https://github.com/ritish18089/SaiketTask3/blob/main/10.jpeg"  height="500px"></p>

### AI Spam Detection
<p align="center"><img src="https://github.com/ritish18089/SaiketTask3/blob/main/11.jpeg"  height="500px"></p>

### Theme Selection
<p align="center"><img src="https://github.com/ritish18089/SaiketTask3/blob/main/12.jpeg"  height="500px"></p>

### App Language Selection
<p align="center"><img src="https://github.com/ritish18089/SaiketTask3/blob/main/13.jpeg"  height="500px"></p>

### About App
<p align="center"><img src="https://github.com/ritish18089/SaiketTask3/blob/main/14.jpeg"  height="500px"></p>

### Help & Feedback
<p align="center"><img src="https://github.com/ritish18089/SaiketTask3/blob/main/15.jpeg"  height="500px"></p>


## ⚙ Installation
### Prerequisites
- Android Studio Hedgehog or newer
- Android SDK 24+
- JDK 17 or higher
- Android Device or Emulator

### Steps
- **Clone the repository:** git clone https://github.com/ritish18089/SaiketTask3.git
- Open the project in Android Studio.
- Sync Gradle dependencies.
- Connect an Android device or start an emulator.
- **Build the project:** Build > Make Project
- **Run the application:** Run > Run 'app'
- **Grant the required permissions:** Contacts,Phone,Call Logs,Camera (for profile photo),Photos/Gallery
- Start using Smart Contacts to manage contacts, calls, favorites, and settings efficiently.

## 📱Download APK
Click below to download the latest version of SmartContacts
[APK File](https://github.com/ritish18089/SaiketTask3/releases/download/v1.0.0/SmartContacts.apk)
