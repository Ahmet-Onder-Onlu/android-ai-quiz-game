# Bilgi Arenası

An Android quiz game that generates questions with Google Gemini. Players answer multiple-choice questions by category, compete on a leaderboard and can request new AI-generated questions. The interface and questions are in Turkish.

## Features

- Email sign-up and login with Firebase Authentication
- Quiz categories including mathematics, science, history and general knowledge
- Question generation with Gemini, with a review screen for generated questions
- Results, player profile and leaderboard stored in Cloud Firestore
- Admin screens for managing questions

## Technology

Kotlin, Android Views with ViewBinding, Navigation Component, Firebase (Authentication, Firestore, Analytics) and the Google Generative AI SDK. Minimum Android version: 7.0 (API 24).

## Setup

1. Create a Firebase project, register an Android app with the package name `com.example.bilgiarenasi` and enable Authentication and Firestore.
2. Download `google-services.json` into the `app/` folder. It is not included in this repository.
3. Add your own Gemini API key to `local.properties` in the project root. Git ignores this file:

   ```properties
   GEMINI_API_KEY=your_api_key
   ```

4. Open the project in Android Studio with JDK 17 and run the `app` configuration.

## Project structure

```
app/src/main/java/com/example/bilgiarenasi/
  data/model/         data classes
  data/remote/        Firebase and Gemini access
  data/repository/    authentication and game data
  ui/                 screens: auth, home, category, quiz, result, leaderboard, profile, admin
  utils/              Firestore sample data
```

This is a prototype. In a production app, Gemini requests should go through a backend so that the API key is not shipped with the app.
