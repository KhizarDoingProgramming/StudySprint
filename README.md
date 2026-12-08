# StudySprint - Student Productivity App

**StudySprint** is a modern, polished Android application designed to help students organize their academic life, track study sessions, manage tasks, and optimize learning productivity.

---

## 📱 Features & Screens

1. **Splash Screen (`SplashActivity`)**
   - Clean brand presentation with logo, app title, and tagline.
   - Automatically navigates to **Login** (or **Dashboard** if session is active).

2. **Login Screen (`LoginActivity`)**
   - Accepts email/username and password.
   - Real-time validation for empty fields and valid email formats.
   - Local authentication using `SharedPreferences`.
   - Links to **Registration** and **Forgot Password** screens.

3. **Registration Screen (`RegisterActivity`)**
   - Captures Full Name, Email, Password, and Confirm Password.
   - Validates email format, password minimum length (6+ chars), and password matching.
   - Saves user profile locally and redirects to Login.

4. **Forgot Password Screen (`ForgotPasswordActivity`)**
   - Validates email input and verifies registered account existence locally.
   - Navigates to **Reset Password** screen upon email verification.

5. **Reset Password Screen (`ResetPasswordActivity`)**
   - Allows users to enter and confirm a new password.
   - Updates stored credentials in `SharedPreferences` and redirects to Login.

6. **Home / Dashboard (`MainActivity`)**
   - Personalized welcome header displaying the logged-in student's name.
   - 2-column **GridLayout** displaying StudySprint modules:
     - ⏱️ **Sprint Timer** (Pomodoro timer)
     - 📋 **Task Planner** (Assignment management)
     - 📝 **Study Notes** (Quick revision notes)
     - 📊 **Analytics** (Study streak & progress)
     - 📚 **Resource Hub** (Course books & materials)
     - 👤 **Profile & Settings**
   - Quick header action for Profile access.

7. **Profile Screen (`ProfileActivity`)**
   - Displays user avatar, full name, email, and member status.
   - Confirmation dialog before user logout (`AlertDialog`).
   - Clears active user session upon logout and returns to Login.

---

## 🛠️ Technical Implementation & Architecture

- **Language:** 100% Java
- **UI Layouts:** Android XML Layouts
- **Layout Managers Demonstrated:**
  - `LinearLayout` (Splash, Forgot Password, Reset Password, Profile)
  - `GridLayout` (`androidx.gridlayout.widget.GridLayout` for Dashboard module cards)
  - `ConstraintLayout` (Login, Register, Dashboard structure)
- **Input Types:** `textEmailAddress`, `textPassword`, `textPersonName`
- **Navigation:** Explicit `Intent`s with clear task flags
- **Local Persistence:** `SharedPreferences` via `UserManager`
- **Theme & Styling:** Material Components Day/Night Support (`values/colors.xml` & `values-night/colors.xml`)
- **Strings:** All text resources externalized in `res/values/strings.xml`

---

## 🚀 How to Run

1. Open the project in **Android Studio**.
2. Sync the project with Gradle files (`File -> Sync Project with Gradle Files`).
3. Select an Android Virtual Device (Emulator) or physical Android device (API 24+).
4. Click **Run** (`Shift + F10`) to build and launch **StudySprint**.
