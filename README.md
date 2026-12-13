# StudySprint - Student Productivity App

**StudySprint** is a modern Android application designed to help students organize their academic life, track study sessions, manage tasks, and optimize learning productivity.

---

## Assignment 2 - Android Application with Common Screens

This project was developed for **Assignment 2 (Android Application Development - Java + XML)**. It implements all required screens, mandatory technical requirements, and submission deliverables.

### Required Screens

1. **Splash Screen (`SplashActivity`)**
   - Displays the app logo, name, and tagline.
   - Automatically navigates to **Login** (or **Dashboard** if a session is active).

2. **Login Screen (`LoginActivity`)**
   - Accepts email/username and password.
   - Validation for empty fields and valid email formats.
   - Local authentication using `SharedPreferences`.
   - Links to **Registration** and **Forgot Password** screens.

3. **Registration Screen (`RegisterActivity`)**
   - Captures Full Name, Email, Password, and Confirm Password.
   - Validates email format, password minimum length (6+ chars), and password matching.
   - Saves the user profile locally and redirects to Login.

4. **Forgot Password Screen (`ForgotPasswordActivity`)**
   - Accepts an email and validates its format.
   - Simulated recovery: verifies the account exists locally, then navigates to **Reset Password** with the email passed via an Intent extra.

5. **Reset Password Screen (`ResetPasswordActivity`)**
   - Accepts a new password and confirmation.
   - Validates length and matching, updates stored credentials, and redirects to Login.

6. **Home / Dashboard (`MainActivity`)**
   - Personalized welcome header with the logged-in student's name.
   - 2-column **GridLayout** of module cards, each with an icon and text:
     - Sprint Timer (Pomodoro timer)
     - Task Planner (Assignment management)
     - Study Notes (Quick revision notes)
     - Analytics (Study streak and progress)
     - Resource Hub (Course books and materials)
     - Profile and Settings
   - Quick header action for Profile access.

7. **Profile Screen (`ProfileActivity`)**
   - Displays user avatar, full name, email, and member status.
   - Confirmation dialog before logout (`AlertDialog`).
   - Clears the session on logout and returns to Login.

### Mandatory Technical Requirements

- **Default and alternative resources:** `res/values/strings.xml`, `res/values/colors.xml`, and night-mode overrides in `res/values-night/colors.xml` and `res/values-night/themes.xml`.
- **Layouts demonstrated:**
  - `LinearLayout` - Splash, Forgot Password, Reset Password, Profile, dialogs
  - `GridLayout` - Dashboard module cards (`androidx.gridlayout.widget.GridLayout`)
  - `ConstraintLayout` - Login, Register, Dashboard structure
- **Input controls:** `textEmailAddress`, `textPassword`, and `textPersonName` input types with `TextInputLayout` fields.
- **Button clicks and validation:** every button/link has a click handler; email format, password length, password matching, and duplicate-email checks are implemented.
- **Explicit Intents:** all navigation between Activities uses explicit `Intent`s (with task flags where needed).
- **Consistent interface:** Material Day/Night theme, shared color palette, rounded cards and buttons, consistent spacing and typography.
- **Simulated authentication:** no backend; credentials and password recovery are handled locally in `SharedPreferences`.

### Navigation Flow

```
SplashActivity
   |  (2 seconds)
   v
LoginActivity -----> RegisterActivity ----> (back to Login)
   |
   +-----> ForgotPasswordActivity --(email via Intent extra)----> ResetPasswordActivity
   |                                                                          |
   +--------------------------------------------------------------------------+
   |  (valid credentials)                                                     |
   v                                                                          |
MainActivity (Dashboard)                                                     |
   |                                                                         |
   +-----> ProfileActivity --(Logout, clears session)----> LoginActivity <----+
```

- Splash -> Login (or Dashboard if already logged in)
- Login -> Register / Forgot Password / Dashboard
- Forgot Password -> Reset Password -> Login
- Dashboard -> Profile -> Logout -> Login

### How to Run

1. Open the project in **Android Studio**.
2. Sync the project with Gradle files (`File -> Sync Project with Gradle Files`).
3. Select an Android Virtual Device (Emulator) or physical Android device (API 24+).
4. Click **Run** (`Shift + F10`) to build and launch **StudySprint**.

### Web Preview (optional)

A browser-based preview of the app is available for quick viewing:

1. Run `./serve-web.sh` from the project root.
2. Open `http://localhost:8080` on this computer, or `http://<your-LAN-IP>:8080` on an iPhone connected to the **same Wi-Fi network**.

Note: on iPhone Safari the server must be running at the same time, the phone must be on the same Wi-Fi (not cellular data), and any previously cached version can be cleared by reloading the page.

### Default Test Account

- Email: `admin@gmail.com`
- Password: `admin123`
