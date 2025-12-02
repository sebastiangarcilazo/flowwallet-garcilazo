Flow Wallet – Digital Wallet App

Flow Wallet is a mobile application developed in Java for Android, designed to function as a simple, intuitive, and fully operational digital wallet.
The system allows users to authenticate, manage their balance, track transactions, edit personal data, and interact with Firebase services in real time.

This application was developed as an academic project, applying clean code principles, modular structure, and good software architecture practices.

App Screenshots
Main Screen
<p align="center"> <img src="https://github.com/user-attachments/assets/29f54ef8-9ae0-47dd-af45-2c892a497901" width="280"> </p>
Register Screen
<p align="center"> <img src="https://github.com/user-attachments/assets/aa67f001-cfc0-40b6-bfda-7bec6f0a459e" width="280"> </p>
Login Screen
<p align="center"> <img src="https://github.com/user-attachments/assets/28fba577-561d-4837-9625-86e4a0765c0b" width="280"> </p>
Home Screen
<p align="center"> <img src="https://github.com/user-attachments/assets/faf632aa-38f0-4582-9f8f-d06de59fb8ee" width="280"> </p>
Profile Screen
<p align="center"> <img src="https://github.com/user-attachments/assets/1762d8b0-b70e-43fb-b3bc-e952c03f4e1e" width="280"> </p>
Transfer Screen
<p align="center"> <img src="https://github.com/user-attachments/assets/4cc00e1e-d873-40ef-abac-3101deaf3d61" width="280"> </p>

Features
1. User Authentication

Login with email and password using Firebase Authentication.

New user registration.

Automatic session handling.

Secure account deletion (Auth + Firestore cleanup).

2. User Profile

Edit user information (name and surname).

View personal data.

Permanently delete account and user data.

3. Balance Management

Initial balance created automatically on user registration.

Add balance with transaction logging.

Send money with automatic balance updates.

Each operation registers:

Amount

Description

Timestamp

Resulting balance

Operation type (LOAD / SEND)

4. Transaction History

Movements stored in a Firestore subcollection:
usuarios/{uid}/movimientos

Sorted by date (descending).

Displayed using a RecyclerView with a custom adapter.

All entries include type, timestamp, amount, and resulting balance.

5. QR Simulation

The app opens the device camera to simulate QR-based payments.

No scanner integration required.

6. Splash Screen

Custom splash animation before reaching the login screen.

Technologies Used
Languages & Frameworks

Java

Android SDK

XML Layouts

Firebase Services

Authentication

Firestore Database

(Optional) Firebase Storage

UI / UX

Material Design guidelines

Custom drawables and rounded buttons

Defined color palette and typography

Modern visual layout and structure

Installation
Requirements

Android Studio Hedgehog or newer

Android SDK 21+

Firebase project with Authentication and Firestore enabled

Setup Steps

Clone this repository:

git clone https://github.com/sebastiangarcilazo/flowwallet-garcilazo.git

Open the project in Android Studio.

Connect Firebase:

Add your google-services.json file inside the /app folder.

Enable Email/Password Authentication.

Enable Cloud Firestore.

Sync the project with Gradle.

Run the application on a physical device or emulator.
