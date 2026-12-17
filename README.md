# Student Counter (MAD Assignment 04)

Danyal Amin, 70150522, Section 7W
CS02310 Mobile Application Development, Fall 2026

## Objective

An Android app that saves student records in Firebase Cloud Firestore. Every saved student gets a sequential document ID (Student-01, Student-02, Student-03 ...) and the saved records can be viewed in a list.

## Features

- Input screen with Student Name and Section fields and a Save Student button
- Validation: nothing is saved if a field is empty, a message is shown instead
- Documents are saved in the `students` collection with the ID `Student-NN` and the fields `name` and `section`
- The counter is kept in Firestore (`counters/students`, field `count`) so it does not reset when the app is closed
- The counter is only increased after the student document is written successfully
- View Students screen that lists the document ID, name and section of every student
- Messages for an empty collection and for read or write failures

## How the counter works

When Save Student is pressed the app reads `counters/students`. If it does not exist the count is 0. The new ID is count + 1 formatted as `Student-%02d`. The student document is written first and only when that write succeeds the counter document is updated to the new count. Because the counter is stored in Firestore and not in a variable, closing and reopening the app continues from the last number.

## Tools and technologies

- Android Studio, Java, XML layouts
- Firebase Cloud Firestore (Firebase BoM 35.3.0)
- minSdk 24, targetSdk 37

## Setup

1. Clone the repository and open it in Android Studio.
2. Create a Firebase project and add an Android app with the package name `com.example.assignment4`.
3. Download your own `google-services.json` and place it in the `app/` folder (`app/google-services.json`). This file is in `.gitignore` and is not part of the repository.
4. In the Firebase console enable Cloud Firestore. Test mode rules were used for development only, they are not suitable for a production app.
5. Sync Gradle and run the app on an emulator or device with internet.

## Screenshots

| Input screen | Validation | After closing and reopening | Students list |
|---|---|---|---|
| ![Input](screenshots/input.png) | ![Validation](screenshots/validation.png) | ![Restart](screenshots/after_restart.png) | ![List](screenshots/list.png) |

Firestore console with the `students` collection:

![Firestore](screenshots/firestore.jpg)
