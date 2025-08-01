# Women Safety App

A modern Android application designed to provide emergency assistance and safety features for women.

## Features

- **Emergency SOS Button**: Large, prominent red button for quick emergency alerts
- **Quick Access Cards**: 
  - Police (100)
  - Women Helpline (1091)
  - Nearby Help
  - Alert Friends
- **Bottom Navigation**: Home, Location, Chat, Safety, Profile
- **Permission Management**: Handles SMS, phone, location, and contacts permissions
- **SQLite Database**: Stores emergency contacts, user settings, and emergency history

## Project Structure

```
app/
├── src/main/
│   ├── java/com/gaurav/womensafetyapp/
│   │   └── MainActivity.kt
│   ├── res/
│   │   ├── drawable/          # Icons and drawables
│   │   ├── layout/
│   │   │   └── activity_main.xml
│   │   ├── menu/
│   │   │   └── bottom_nav_menu.xml
│   │   ├── values/
│   │   │   ├── colors.xml
│   │   │   ├── strings.xml
│   │   │   └── themes.xml
│   │   └── xml/
│   │       ├── backup_rules.xml
│   │       └── data_extraction_rules.xml
│   └── AndroidManifest.xml
├── build.gradle
└── proguard-rules.pro
```

## Setup Instructions

1. **Open in Android Studio**:
   - Open Android Studio
   - Select "Open an existing Android Studio project"
   - Navigate to this folder and select it

2. **Sync Project**:
   - Android Studio will automatically sync the project
   - Wait for Gradle sync to complete

3. **Run the App**:
   - Connect an Android device or start an emulator
   - Click the "Run" button (green play icon)
   - Select your device and click "OK"

## Permissions

The app requests the following permissions:
- `SEND_SMS`: To send emergency SMS
- `CALL_PHONE`: To make emergency calls
- `ACCESS_FINE_LOCATION`: To share location
- `ACCESS_COARSE_LOCATION`: For location services
- `READ_CONTACTS`: To access emergency contacts

## Current Features

✅ **Implemented**:
- Modern UI with Material Design
- SOS button with visual feedback
- Quick access cards for emergency services
- Bottom navigation structure
- Permission handling
- Emergency call functionality
- SQLite database integration
- Emergency contacts management
- Emergency history logging
- User settings management

🔄 **To Be Implemented**:
- SMS sending to emergency contacts
- Location sharing
- Audio/video recording
- Nearby help integration
- Settings and profile screens
- Contact editing functionality

## Next Steps

1. **Test the current functionality**:
   - Run the app
   - Test the SOS button
   - Test emergency calls (Police: 100, Women Helpline: 1091)

2. **Add more features**:
   - Implement SMS functionality
   - Add location services
   - Create settings screen
   - Add contact management

3. **Enhance UI**:
   - Add animations
   - Improve accessibility
   - Add dark mode support

## Technologies Used

- **Kotlin**: Primary programming language
- **Android Jetpack**: Modern Android development
- **Material Design**: UI components and styling
- **ConstraintLayout**: Flexible layout system
- **Vector Drawables**: Scalable icons
- **SQLite**: Local database for data persistence

## Contributing

This is a safety-focused application. Please ensure all features are thoroughly tested before deployment.

## License

This project is for educational and safety purposes. 