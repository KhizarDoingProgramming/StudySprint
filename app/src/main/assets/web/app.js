const STORAGE_PREFIX = "StudySprintPrefs:";
const KEY_IS_LOGGED_IN = `${STORAGE_PREFIX}is_logged_in`;
const KEY_LOGGED_IN_EMAIL = `${STORAGE_PREFIX}logged_in_email`;
const KEY_LOGGED_IN_NAME = `${STORAGE_PREFIX}logged_in_name`;

const DEFAULT_ADMIN_NAME = "Admin";
const DEFAULT_ADMIN_EMAIL = "admin@gmail.com";
const DEFAULT_ADMIN_PASSWORD = "admin123";
const DEFAULT_AVATAR = "preset:cat";

const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

function svgToDataUri(svgMarkup) {
  return `data:image/svg+xml;utf8,${encodeURIComponent(svgMarkup)}`;
}

const PRESET_AVATARS = {
  "preset:cat": svgToDataUri(
    '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 64 64"><circle cx="32" cy="32" r="28" fill="#FBE4D8"/><polygon points="16,28 18,12 29,21" fill="#E08E6D"/><polygon points="48,28 46,12 35,21" fill="#E08E6D"/><polygon points="18.5,25 19.8,15.5 26.5,21" fill="#F5B7B1"/><polygon points="45.5,25 44.2,15.5 37.5,21" fill="#F5B7B1"/><path d="M32,18c11,0 18,7 18,16c0,9.5 -7.5,16 -18,16s-18,-6.5 -18,-16c0,-9 7,-16 18,-16z" fill="#E08E6D"/><circle cx="21" cy="37" r="3" fill="#F4A4A4"/><circle cx="43" cy="37" r="3" fill="#F4A4A4"/><circle cx="25" cy="32" r="2.5" fill="#1F2421"/><circle cx="39" cy="32" r="2.5" fill="#1F2421"/><circle cx="24.2" cy="31.2" r="0.9" fill="#FFF"/><circle cx="38.2" cy="31.2" r="0.9" fill="#FFF"/><polygon points="30,35.5 34,35.5 32,38" fill="#C85A32"/><path d="M28,39.5 Q30,42 32,39.5 Q34,42 36,39.5" fill="none" stroke="#1F2421" stroke-width="1.6" stroke-linecap="round"/></svg>'
  ),
  "preset:bunny": svgToDataUri(
    '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 64 64"><circle cx="32" cy="32" r="28" fill="#E4ECEA"/><path d="M24,6c-3,0 -5,6 -4,16h8c1,-10 -1,-16 -4,-16z" fill="#FFF"/><path d="M40,6c-3,0 -5,6 -4,16h8c1,-10 -1,-16 -4,-16z" fill="#FFF"/><path d="M24,9c-1.5,0 -2.6,4 -2,11h4c0.6,-7 -0.5,-11 -2,-11z" fill="#F5B7B1"/><path d="M40,9c-1.5,0 -2.6,4 -2,11h4c0.6,-7 -0.5,-11 -2,-11z" fill="#F5B7B1"/><path d="M32,19c10.5,0 17,6.5 17,15c0,9 -7,16 -17,16s-17,-7 -17,-16c0,-8.5 6.5,-15 17,-15z" fill="#FFF"/><circle cx="21" cy="37" r="3" fill="#FAD2D2"/><circle cx="43" cy="37" r="3" fill="#FAD2D2"/><circle cx="25" cy="32" r="2.4" fill="#1F2421"/><circle cx="39" cy="32" r="2.4" fill="#1F2421"/><circle cx="24.2" cy="31.2" r="0.8" fill="#FFF"/><circle cx="38.2" cy="31.2" r="0.8" fill="#FFF"/><polygon points="30.5,35.5 33.5,35.5 32,37.5" fill="#E07A5F"/><path d="M28.5,39.5 Q32,42.5 35.5,39.5" fill="none" stroke="#1F2421" stroke-width="1.6" stroke-linecap="round"/></svg>'
  ),
  "preset:bear": svgToDataUri(
    '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 64 64"><circle cx="32" cy="32" r="28" fill="#EFE5D5"/><circle cx="18" cy="21" r="6" fill="#8D6E63"/><circle cx="46" cy="21" r="6" fill="#8D6E63"/><circle cx="18" cy="21" r="3" fill="#D7CCC8"/><circle cx="46" cy="21" r="3" fill="#D7CCC8"/><path d="M32,17c10.5,0 18,7 18,16.5c0,9.5 -7.5,16.5 -18,16.5s-18,-7 -18,-16.5c0,-9.5 7.5,-16.5 18,-16.5z" fill="#8D6E63"/><ellipse cx="32" cy="38" rx="8" ry="6" fill="#EFEBE9"/><circle cx="24.5" cy="31" r="2.3" fill="#1F2421"/><circle cx="39.5" cy="31" r="2.3" fill="#1F2421"/><circle cx="23.8" cy="30.2" r="0.8" fill="#FFF"/><circle cx="38.8" cy="30.2" r="0.8" fill="#FFF"/><ellipse cx="32" cy="35.5" rx="2.5" ry="1.8" fill="#3E2723"/><path d="M29,39.5 Q32,42 35,39.5" fill="none" stroke="#3E2723" stroke-width="1.6" stroke-linecap="round"/></svg>'
  ),
  "preset:frog": svgToDataUri(
    '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 64 64"><circle cx="32" cy="32" r="28" fill="#DCECE1"/><circle cx="22" cy="22" r="7" fill="#52B788"/><circle cx="42" cy="22" r="7" fill="#52B788"/><ellipse cx="32" cy="35" rx="18" ry="14" fill="#52B788"/><circle cx="22" cy="22" r="4.2" fill="#FFF"/><circle cx="42" cy="22" r="4.2" fill="#FFF"/><circle cx="22" cy="22" r="2.2" fill="#1B4332"/><circle cx="42" cy="22" r="2.2" fill="#1B4332"/><circle cx="20" cy="37" r="3" fill="#F4A4A4"/><circle cx="44" cy="37" r="3" fill="#F4A4A4"/><path d="M25,36 Q32,42 39,36" fill="none" stroke="#1B4332" stroke-width="1.8" stroke-linecap="round"/></svg>'
  ),
  "preset:panda": svgToDataUri(
    '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 64 64"><circle cx="32" cy="32" r="28" fill="#E6E1D6"/><circle cx="18" cy="21" r="6" fill="#1E201F"/><circle cx="46" cy="21" r="6" fill="#1E201F"/><path d="M32,18c10.5,0 18,7 18,16c0,9 -7.5,16 -18,16s-18,-7 -18,-16c0,-9 7.5,-16 18,-16z" fill="#FFF"/><ellipse cx="24.5" cy="31" rx="4.5" ry="5.5" fill="#1E201F"/><ellipse cx="39.5" cy="31" rx="4.5" ry="5.5" fill="#1E201F"/><circle cx="24.8" cy="31" r="1.6" fill="#FFF"/><circle cx="39.2" cy="31" r="1.6" fill="#FFF"/><circle cx="19" cy="38" r="2.6" fill="#F4A4A4"/><circle cx="45" cy="38" r="2.6" fill="#F4A4A4"/><polygon points="30,36 34,36 32,38.2" fill="#1E201F"/><path d="M28.5,40 Q32,42.5 35.5,40" fill="none" stroke="#1E201F" stroke-width="1.6" stroke-linecap="round"/></svg>'
  )
};

const UserManager = {
  normalizeEmail(email) {
    return email.trim().toLowerCase();
  },

  ensureDefaultAdmin() {
    const pwKey = `${STORAGE_PREFIX}user_${DEFAULT_ADMIN_EMAIL}_password`;
    if (localStorage.getItem(pwKey) === null) {
      localStorage.setItem(`${STORAGE_PREFIX}user_${DEFAULT_ADMIN_EMAIL}_name`, DEFAULT_ADMIN_NAME);
      localStorage.setItem(pwKey, DEFAULT_ADMIN_PASSWORD);
    }
  },

  emailExists(email) {
    this.ensureDefaultAdmin();
    const normalized = this.normalizeEmail(email);
    return localStorage.getItem(`${STORAGE_PREFIX}user_${normalized}_password`) !== null;
  },

  registerUser(name, email, password) {
    this.ensureDefaultAdmin();
    if (this.emailExists(email)) {
      return false;
    }
    const normalized = this.normalizeEmail(email);
    localStorage.setItem(`${STORAGE_PREFIX}user_${normalized}_name`, name.trim());
    localStorage.setItem(`${STORAGE_PREFIX}user_${normalized}_password`, password);
    return true;
  },

  validateUser(email, password) {
    this.ensureDefaultAdmin();
    const normalized = this.normalizeEmail(email);
    const stored = localStorage.getItem(`${STORAGE_PREFIX}user_${normalized}_password`);
    return stored !== null && stored === password;
  },

  updatePassword(email, newPassword) {
    this.ensureDefaultAdmin();
    const normalized = this.normalizeEmail(email);
    if (!this.emailExists(normalized)) {
      return false;
    }
    localStorage.setItem(`${STORAGE_PREFIX}user_${normalized}_password`, newPassword);
    return true;
  },

  setLoggedInUser(email) {
    this.ensureDefaultAdmin();
    const normalized = this.normalizeEmail(email);
    const name = localStorage.getItem(`${STORAGE_PREFIX}user_${normalized}_name`) || "Student";
    localStorage.setItem(KEY_IS_LOGGED_IN, "true");
    localStorage.setItem(KEY_LOGGED_IN_EMAIL, normalized);
    localStorage.setItem(KEY_LOGGED_IN_NAME, name);
  },

  isLoggedIn() {
    return localStorage.getItem(KEY_IS_LOGGED_IN) === "true";
  },

  getLoggedInUserName() {
    return localStorage.getItem(KEY_LOGGED_IN_NAME) || "Student";
  },

  getLoggedInUserEmail() {
    return localStorage.getItem(KEY_LOGGED_IN_EMAIL) || DEFAULT_ADMIN_EMAIL;
  },

  getUserAvatar(email) {
    this.ensureDefaultAdmin();
    const normalized = this.normalizeEmail(email);
    return localStorage.getItem(`${STORAGE_PREFIX}user_${normalized}_avatar`) || DEFAULT_AVATAR;
  },

  getLoggedInUserAvatar() {
    return this.getUserAvatar(this.getLoggedInUserEmail());
  },

  setUserAvatar(email, avatarValue) {
    const normalized = this.normalizeEmail(email);
    localStorage.setItem(`${STORAGE_PREFIX}user_${normalized}_avatar`, avatarValue);
  },

  logout() {
    localStorage.setItem(KEY_IS_LOGGED_IN, "false");
    localStorage.removeItem(KEY_LOGGED_IN_EMAIL);
    localStorage.removeItem(KEY_LOGGED_IN_NAME);
  }
};

let resetTargetEmail = null;
let toastTimer = null;

function resolveAvatarSrc(avatarValue) {
  if (avatarValue && avatarValue.startsWith("data:image/")) {
    return avatarValue;
  }
  return PRESET_AVATARS[avatarValue] || PRESET_AVATARS[DEFAULT_AVATAR];
}

function refreshAvatarImages() {
  const src = resolveAvatarSrc(UserManager.getLoggedInUserAvatar());
  document.getElementById("img-header-avatar").src = src;
  document.getElementById("img-profile-avatar").src = src;
}

function showScreen(screenId) {
  document.querySelectorAll(".screen").forEach((el) => {
    el.classList.toggle("active", el.id === screenId);
  });

  if (screenId === "screen-dashboard") {
    document.getElementById("tv-welcome-user").textContent =
      `Welcome, ${UserManager.getLoggedInUserName()}`;
    refreshAvatarImages();
  } else if (screenId === "screen-profile") {
    document.getElementById("tv-profile-name").textContent = UserManager.getLoggedInUserName();
    document.getElementById("tv-profile-email").textContent = UserManager.getLoggedInUserEmail();
    refreshAvatarImages();
  }
}

function showToast(message) {
  const toastEl = document.getElementById("toast");
  toastEl.textContent = message;
  toastEl.classList.add("visible");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => {
    toastEl.classList.remove("visible");
  }, 2500);
}

function clearErrors(ids) {
  ids.forEach((id) => {
    const el = document.getElementById(id);
    if (el) el.textContent = "";
  });
}

function setFieldError(errorId, inputId, message) {
  document.getElementById(errorId).textContent = message;
  document.getElementById(inputId).focus();
}

// Password visibility toggles
document.querySelectorAll(".toggle-pw").forEach((btn) => {
  btn.addEventListener("click", () => {
    const input = document.getElementById(btn.dataset.target);
    const showing = input.type === "text";
    input.type = showing ? "password" : "text";
    btn.textContent = showing ? "Show" : "Hide";
  });
});

// Login form
document.getElementById("form-login").addEventListener("submit", (e) => {
  e.preventDefault();
  clearErrors(["err-login-email", "err-login-password"]);

  const email = document.getElementById("login-email").value.trim();
  const password = document.getElementById("login-password").value.trim();

  if (!email) {
    return setFieldError("err-login-email", "login-email", "This field cannot be empty");
  }
  if (!EMAIL_REGEX.test(email)) {
    return setFieldError("err-login-email", "login-email", "Please enter a valid email address");
  }
  if (!password) {
    return setFieldError("err-login-password", "login-password", "This field cannot be empty");
  }

  if (UserManager.validateUser(email, password)) {
    UserManager.setLoggedInUser(email);
    showToast("Welcome to StudySprint!");
    e.target.reset();
    showScreen("screen-dashboard");
  } else {
    showToast("Invalid email or password");
  }
});

// Register form
document.getElementById("form-register").addEventListener("submit", (e) => {
  e.preventDefault();
  clearErrors(["err-reg-name", "err-reg-email", "err-reg-password", "err-reg-confirm"]);

  const name = document.getElementById("reg-name").value.trim();
  const email = document.getElementById("reg-email").value.trim();
  const password = document.getElementById("reg-password").value.trim();
  const confirm = document.getElementById("reg-confirm").value.trim();

  if (!name) {
    return setFieldError("err-reg-name", "reg-name", "This field cannot be empty");
  }
  if (!email) {
    return setFieldError("err-reg-email", "reg-email", "This field cannot be empty");
  }
  if (!EMAIL_REGEX.test(email)) {
    return setFieldError("err-reg-email", "reg-email", "Please enter a valid email address");
  }
  if (!password) {
    return setFieldError("err-reg-password", "reg-password", "This field cannot be empty");
  }
  if (password.length < 6) {
    return setFieldError("err-reg-password", "reg-password", "Password must be at least 6 characters");
  }
  if (password !== confirm) {
    return setFieldError("err-reg-confirm", "reg-confirm", "Passwords do not match");
  }

  if (UserManager.registerUser(name, email, password)) {
    showToast("Registration successful! Please sign in.");
    e.target.reset();
    showScreen("screen-login");
  } else {
    setFieldError("err-reg-email", "reg-email", "Account with this email already exists");
  }
});

// Forgot password form
document.getElementById("form-forgot").addEventListener("submit", (e) => {
  e.preventDefault();
  clearErrors(["err-forgot-email"]);

  const email = document.getElementById("forgot-email").value.trim();

  if (!email) {
    return setFieldError("err-forgot-email", "forgot-email", "This field cannot be empty");
  }
  if (!EMAIL_REGEX.test(email)) {
    return setFieldError("err-forgot-email", "forgot-email", "Please enter a valid email address");
  }

  if (UserManager.emailExists(email)) {
    resetTargetEmail = email;
    showToast("Email verified! Please set your new password.");
    e.target.reset();
    showScreen("screen-reset");
  } else {
    setFieldError("err-forgot-email", "forgot-email", "No account found with this email");
  }
});

// Reset password form
document.getElementById("form-reset").addEventListener("submit", (e) => {
  e.preventDefault();
  clearErrors(["err-reset-password", "err-reset-confirm"]);

  const newPassword = document.getElementById("reset-password").value.trim();
  const confirm = document.getElementById("reset-confirm").value.trim();

  if (!newPassword) {
    return setFieldError("err-reset-password", "reset-password", "This field cannot be empty");
  }
  if (newPassword.length < 6) {
    return setFieldError("err-reset-password", "reset-password", "Password must be at least 6 characters");
  }
  if (newPassword !== confirm) {
    return setFieldError("err-reset-confirm", "reset-confirm", "Passwords do not match");
  }

  if (resetTargetEmail && UserManager.updatePassword(resetTargetEmail, newPassword)) {
    resetTargetEmail = null;
    showToast("Password updated successfully! Please sign in.");
    e.target.reset();
    showScreen("screen-login");
  } else {
    showToast("Failed to update password. Please try again.");
  }
});

// Navigation links
document.getElementById("link-register").addEventListener("click", () => {
  clearErrors(["err-reg-name", "err-reg-email", "err-reg-password", "err-reg-confirm"]);
  showScreen("screen-register");
});
document.getElementById("link-forgot-password").addEventListener("click", () => {
  clearErrors(["err-forgot-email"]);
  showScreen("screen-forgot");
});
document.getElementById("link-login-from-reg").addEventListener("click", () => showScreen("screen-login"));
document.getElementById("link-login-from-forgot").addEventListener("click", () => showScreen("screen-login"));
document.getElementById("link-login-from-reset").addEventListener("click", () => showScreen("screen-login"));

// Dashboard actions
document.querySelectorAll(".module-card[data-toast]").forEach((card) => {
  card.addEventListener("click", () => showToast(card.dataset.toast));
});
document.getElementById("btn-header-profile").addEventListener("click", () => showScreen("screen-profile"));
document.getElementById("card-profile-settings").addEventListener("click", () => showScreen("screen-profile"));
document.getElementById("btn-back-dashboard").addEventListener("click", () => showScreen("screen-dashboard"));

// Avatar picker modal
const avatarModal = document.getElementById("avatar-modal");
const avatarPresetsGrid = document.getElementById("avatar-presets-grid");
const avatarFileInput = document.getElementById("input-avatar-file");

function renderPresetGrid() {
  const current = UserManager.getLoggedInUserAvatar();
  avatarPresetsGrid.innerHTML = "";
  Object.entries(PRESET_AVATARS).forEach(([key, uri]) => {
    const btn = document.createElement("button");
    btn.type = "button";
    btn.className = `preset-option${current === key ? " selected" : ""}`;
    btn.setAttribute("aria-label", key.replace("preset:", "") + " avatar");
    const img = document.createElement("img");
    img.src = uri;
    img.alt = key;
    btn.appendChild(img);
    btn.addEventListener("click", () => {
      UserManager.setUserAvatar(UserManager.getLoggedInUserEmail(), key);
      refreshAvatarImages();
      avatarModal.hidden = true;
      showToast("Profile picture updated.");
    });
    avatarPresetsGrid.appendChild(btn);
  });
}

function openAvatarModal() {
  renderPresetGrid();
  avatarModal.hidden = false;
}

document.getElementById("btn-avatar-trigger").addEventListener("click", openAvatarModal);
document.getElementById("btn-change-avatar").addEventListener("click", openAvatarModal);
document.getElementById("btn-avatar-cancel").addEventListener("click", () => {
  avatarModal.hidden = true;
});
document.getElementById("btn-upload-photo").addEventListener("click", () => {
  avatarFileInput.value = "";
  avatarFileInput.click();
});

avatarFileInput.addEventListener("change", (e) => {
  const file = e.target.files && e.target.files[0];
  if (!file) return;

  const reader = new FileReader();
  reader.onload = () => {
    const img = new Image();
    img.onload = () => {
      const size = 256;
      const canvas = document.createElement("canvas");
      canvas.width = size;
      canvas.height = size;
      const ctx = canvas.getContext("2d");
      const minSide = Math.min(img.width, img.height);
      const sx = (img.width - minSide) / 2;
      const sy = (img.height - minSide) / 2;
      ctx.drawImage(img, sx, sy, minSide, minSide, 0, 0, size, size);
      const dataUrl = canvas.toDataURL("image/jpeg", 0.85);
      UserManager.setUserAvatar(UserManager.getLoggedInUserEmail(), dataUrl);
      refreshAvatarImages();
      avatarModal.hidden = true;
      showToast("Profile picture updated.");
    };
    img.onerror = () => showToast("Could not load selected image.");
    img.src = reader.result;
  };
  reader.readAsDataURL(file);
});

// Change Password modal (requires old password)
const passwordModal = document.getElementById("password-modal");
const changePasswordForm = document.getElementById("form-change-password");

document.getElementById("btn-change-password").addEventListener("click", () => {
  changePasswordForm.reset();
  clearErrors(["err-cp-old", "err-cp-new", "err-cp-confirm"]);
  passwordModal.hidden = false;
});
document.getElementById("btn-cp-cancel").addEventListener("click", () => {
  passwordModal.hidden = true;
});

changePasswordForm.addEventListener("submit", (e) => {
  e.preventDefault();
  clearErrors(["err-cp-old", "err-cp-new", "err-cp-confirm"]);

  const email = UserManager.getLoggedInUserEmail();
  const oldPw = document.getElementById("cp-old").value.trim();
  const newPw = document.getElementById("cp-new").value.trim();
  const confirmPw = document.getElementById("cp-confirm").value.trim();

  if (!oldPw) {
    return setFieldError("err-cp-old", "cp-old", "This field cannot be empty");
  }
  if (!UserManager.validateUser(email, oldPw)) {
    return setFieldError("err-cp-old", "cp-old", "Current password is incorrect");
  }
  if (!newPw) {
    return setFieldError("err-cp-new", "cp-new", "This field cannot be empty");
  }
  if (newPw.length < 6) {
    return setFieldError("err-cp-new", "cp-new", "Password must be at least 6 characters");
  }
  if (newPw !== confirmPw) {
    return setFieldError("err-cp-confirm", "cp-confirm", "Passwords do not match");
  }

  if (UserManager.updatePassword(email, newPw)) {
    passwordModal.hidden = true;
    changePasswordForm.reset();
    showToast("Password changed successfully.");
  }
});

// Logout modal
const logoutModal = document.getElementById("logout-modal");
document.getElementById("btn-logout").addEventListener("click", () => {
  logoutModal.hidden = false;
});
document.getElementById("btn-logout-cancel").addEventListener("click", () => {
  logoutModal.hidden = true;
});
document.getElementById("btn-logout-confirm").addEventListener("click", () => {
  logoutModal.hidden = true;
  UserManager.logout();
  showScreen("screen-login");
});

UserManager.ensureDefaultAdmin();

// Splash delay matching SplashActivity (2 seconds)
setTimeout(() => {
  showScreen(UserManager.isLoggedIn() ? "screen-dashboard" : "screen-login");
}, 2000);

// Register service worker for offline PWA support when served over HTTP/HTTPS
if ("serviceWorker" in navigator) {
  window.addEventListener("load", () => {
    navigator.serviceWorker.register("./sw.js").catch(() => {});
  });
}
