# Data Validator & Postal Code Checker

A simple Android application built with Kotlin that demonstrates two key features:

 1. Input Validation: Validating various data types (email, phone, PESEL, etc.) using Regular Expressions.
 2. API Integration: Fetching Polish postal code information from a public REST API using Retrofit and Gson.

## 📸 Screenshots

<div style="display: flex; justify-content: center;">
  <img src="screenshots/main_screen.png" width="250" alt="Main Screen">
  <img src="screenshots/invalid.png" width="250" alt="Invalid result">
  <img src="screenshots/zip-code_validation_result.png" width="250" alt="Postal code validation result">
</div>

## ✨ Features

### 1. Data Validation

The application validates the following data formats, automatically changing the keyboard inputType for a better user experience:

*   **zip-code:** Checks for the DD-DDD format before making an API call.
*   **address:** Simple address format validation.
*   **phone:** Validates Polish and international phone numbers.
*   **email:** Standard email format validation using regex.
*   **PESEL:** Ensures the input is exactly 11 digits. 
*   **idcard:** Validates the Polish ID card format (AAA######).
*   **forename & surname:** Checks for at least two capitalized words.
*   **password:** Enforces a minimum length of 8 characters.
*   **censorship:** Checks for a predefined list of forbidden words.

### 2. Postal Code Lookup (API)
- **Format Validation:** Before sending a request, the app ensures the input matches the DD-DDD postal code format. 
- **API Request:** Makes a GET request to https://kodpocztowy.intami.pl/api/{code}.
- **Dynamic JSON Parsing:** Correctly handles both single JSON objects and JSON arrays in the API response.
- **Results Display:** If the postal code is found, the app displays a list of associated locations (city, street, voivodeship, and powiat).
- **Error Handling:** Provides clear user feedback for network errors or if a postal code is not found.

## 🛠️ Tech Stack & Libraries

*   **Language:** Kotlin
*   **Architecture:** MVVM (Model-View-ViewModel)
*   **UI:** XML with Material Components
*   **Asynchronicity:** Kotlin Coroutines (lifecycleScope)
*   **Networking:** Retrofit 2 for declarative REST API communication.
*   **JSON Parsing:** Gson for serializing and deserializing JSON data.
*   **View Interaction:** View Binding for null-safe and type-safe access to views.

## 🚀 How to Build and Run

1.  Clone this repository: git clone https://github.com/vicky-androidev/android-api-data-validate-app
2.  Open the project in Android Studio.
3.  Let Gradle sync and download the required dependencies.
4.  Run the application on an emulator or a physical Android device.
    