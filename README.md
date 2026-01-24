# Github Profile Viewer

This Android application is built with modern, best-practice Android development standards. It allows users to search for a GitHub user by their user Id, view their public repositories details such as title, description, stars, forks, etc

## Architecture: MVVM (Model-View-ViewModel)

This project follows a clean, UI decoupled MVVM architecture with Jetpack Compose, which is the standard for building robust and maintainable Android applications.

*   **Model:** The data layer of the application.
    *   `GithubApiService`: A Retrofit interface that defines the endpoints for the GitHub API.
    *   `GithubRepository`: Responsible for fetching data from the API and handling data-source-specific logic, such as translating network exceptions into specific, application-level exceptions.
    *   `Data Classes`: Kotlin `data class`es (`UserInfo`, `RepoDetails`) are used to model the application's data.

*   **View:** The UI layer, built entirely with Jetpack Compose with Navigation.
    *   The UI is composed of **stateless Composables** (`GithubInfoScreen`, `RepoDetailScreen`). These components are simple, reusable, and easy to test because they only receive data to display and lambda functions to report user events. They have no knowledge of the ViewModel or business logic as they are stateless. The stateless mechanism helps to build strong UI Test cases.


*   **ViewModel:** The `GithubViewModel` acts as the bridge between the Model and the View.
    *   It holds and exposes the UI state (`GithubUiState`) as a single source of truth (path) for the UI.
    *   It contains all the business logic, such as validating user input and handling user events.
    *   It is lifecycle-aware, meaning it survives configuration changes like screen rotations, preserving the application state.
    *   It uses a `ViewModelFactory` to allow for clean dependency injection of the `GithubRepository`.

## Testing Strategy

The project has a comprehensive suite of automated tests to ensure reliability and maintainability.

### Unit Tests

Unit tests are fast, reliable, and cover the core business logic of the application.

*   **`GithubViewModelTest`**: This class thoroughly tests the `GithubViewModel`.
    *   It uses a **mocked `GithubRepository`** to simulate API responses, allowing the ViewModel to be tested in complete isolation.
    *   It verifies the "happy path," ensuring the UI state is correctly updated on a successful search.
    *   It verifies failure paths, ensuring that specific API exceptions (like "User Not Found") are correctly caught and result in the appropriate user-facing error message.
*   **`MappersTest`**: This class tests helper functions, such as data formatting logic, ensuring that data transformations are correct.

### UI / Instrumentation Tests

UI tests run on an Android device or emulator and verify the correct behavior of the UI components.

*   **`GithubInfoScreenTest`** and **`RepoDetailScreenTest`**: These classes test the application's Composable screens.
    *   The tests work on **stateless versions** of the screens, passing in fake data and state. This makes the UI tests fast, stable, and independent of the ViewModel or network.
    *   They verify that the UI correctly displays various states (success, error, and loading).
    *   They test user interactions, such as typing into a text field, and verify that the UI reacts correctly (e.g., a button becomes enabled).
    *   They verify visual properties, such as the color of a UI element based on conditional logic.

## Key Features & Best Practices Implemented

*   **Modern UI:** Built entirely with Jetpack Compose.
*   **Dependency Injection:** Using a `ViewModelFactory` for clean dependency management.
*   **Asynchronous Operations:** Using Kotlin Coroutines (`viewModelScope`, `async`, `await`) for efficient, non-blocking background operations. The application also correctly runs independent network calls concurrently for better performance.
*   **Robust Error Handling:**
    *   Using a custom `sealed class` (`ApiException`) to represent specific network errors.
    *   Using `try-catch` blocks with `coroutineScope` to correctly handle exceptions from parallel coroutines.
*   **Stateless UI Components:** Decoupling the UI from business logic for enhanced testability and reusability.
*   **Resource Management:** All user-facing strings are externalized into `strings.xml` for maintainability and localization.
*   **Global Crash Handling:** An application-wide `UncaughtExceptionHandler` is implemented to easily handle and log unexpected crashes.
*   **Clean Code:** Following Kotlin best practices, including the use of `companion object`s for constants and `CompositionLocalProvider` for consistent styling.

## Screenshots of the application
![image_alt](https://github.com/caddyvas/Github-Profile-Viewer/blob/c80bc8194155a41e146802c9855f7645c7293080/Screenshot_20260123_200024.png)

![image_alt](https://github.com/caddyvas/Github-Profile-Viewer/blob/c80bc8194155a41e146802c9855f7645c7293080/Screenshot_20260123_200139.png)

![image_alt](https://github.com/caddyvas/Github-Profile-Viewer/blob/c80bc8194155a41e146802c9855f7645c7293080/Screenshot_20260123_200155.png)
