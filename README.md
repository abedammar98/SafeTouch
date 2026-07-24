# SafeTouch

SafeTouch is a modern Android application designed to help users organize healthy daily habits through reminders, progress tracking, and a simulated smart-bracelet experience.

The project was originally created for my younger brother's school assignment. Although the original requirement was only a visual mockup, the idea was expanded into a functional Android prototype with authentication, cloud storage, reminder management, and notification scheduling infrastructure.

## Features

- Clean and modern dashboard
- Daily progress tracking
- Upcoming and next-reminder display
- Create custom reminders
- Select reminder days and times
- Edit existing reminders
- Enable or disable reminders
- Delete reminders
- Mark reminder occurrences as completed
- Email and password authentication
- Google authentication
- Guest access
- Firebase cloud synchronization
- User profile and session restoration
- Simulated smart-bracelet interface
- Android notification channels
- Alarm-based reminder scheduling support

## Technologies

- Kotlin
- Jetpack Compose
- Material 3
- Firebase Authentication
- Cloud Firestore
- Android AlarmManager
- Android Studio
- Gradle

## Purpose

SafeTouch demonstrates how a mobile application and a smart wearable concept could work together to help users maintain healthy routines, including:

- Drinking water
- Brushing teeth
- Taking medicine
- Following skincare routines
- Completing personal hygiene tasks

## Firebase Setup

The Firebase configuration file is intentionally not included in this public repository.

To run the project with Firebase:

1. Create a Firebase project.
2. Register an Android application using the SafeTouch package name.
3. Download your own `google-services.json` file.
4. Place it inside the `app` directory.
5. Enable the required authentication providers.
6. Create and configure a Cloud Firestore database.

Never upload private Firebase credentials, signing keys, or local configuration files.

## Running the Project

1. Clone the repository:

```bash
git clone https://github.com/abedammar98/SafeTouch.git
