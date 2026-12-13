#!/usr/bin/env python3
"""Generate the 2-page Assignment 2 submission PDF."""
from PIL import Image, ImageDraw, ImageFont
import os

W, H = 1240, 1754  # A4 @ 150dpi
SS = "Submission/screenshots"
FONT = "/usr/share/fonts/truetype/dejavu"
f_title = ImageFont.truetype(f"{FONT}/DejaVuSans-Bold.ttf", 34)
f_h = ImageFont.truetype(f"{FONT}/DejaVuSans-Bold.ttf", 24)
f_body = ImageFont.truetype(f"{FONT}/DejaVuSans.ttf", 17)
f_bold = ImageFont.truetype(f"{FONT}/DejaVuSans-Bold.ttf", 17)
f_small = ImageFont.truetype(f"{FONT}/DejaVuSans.ttf", 15)

GREEN = (22, 66, 60)
TEAL = (34, 120, 106)
DARK = (30, 34, 38)
GRAY = (90, 96, 102)

def fit(path, w=None, h=None):
    im = Image.open(path).convert("RGB")
    if w and not h:
        h = int(im.height * w / im.width)
    if h and not w:
        w = int(im.width * h / im.height)
    return im.resize((w, h), Image.LANCZOS)

def header(draw, page_title, sub):
    draw.rectangle([0, 0, W, 96], fill=GREEN)
    draw.text((40, 18), "Assignment 2 - Android Application Development (Java + XML)", font=f_h, fill="white")
    draw.text((40, 54), page_title, font=f_body, fill=(200, 230, 224))
    draw.text((W - 320, 34), sub, font=f_small, fill=(200, 230, 224))

# ---------------- PAGE 1 ----------------
p1 = Image.new("RGB", (W, H), "white")
d = ImageDraw.Draw(p1)
header(d, "StudySprint - Student Productivity App", "Page 1 of 2")

y = 120
d.text((40, y), "Student Name: ______________________   Roll No: ______________", font=f_body, fill=DARK)
y += 30
d.text((40, y), "Repository: https://github.com/KhizarDoingProgramming/StudySprint", font=f_body, fill=TEAL)
y += 44

d.text((40, y), "Implemented Screens", font=f_h, fill=GREEN)
y += 34
screens = [
    "Splash Screen - logo, app name and tagline, auto-navigates to Login",
    "Login - email and password with validation; links to Register / Forgot Password",
    "Register - name, email, password, confirm password with full validation",
    "Forgot Password - accepts email, simulated recovery (local account check)",
    "Reset Password - new + confirm password with length and match validation",
    "Dashboard - welcome header and 2-column GridLayout of 6 module cards with icons",
    "Profile - user info (name, email, avatar, status) and Logout with confirmation",
]
for s in screens:
    d.text((56, y), "\u2022  " + s, font=f_body, fill=DARK)
    y += 27

y += 14
d.text((40, y), "Mandatory Technical Requirements", font=f_h, fill=GREEN)
y += 34
reqs = [
    "Default + alternative resources: strings.xml, colors.xml and values-night/ (night mode)",
    "Layouts: LinearLayout, GridLayout and ConstraintLayout all demonstrated",
    "Input types: textEmailAddress, textPassword, textPersonName with click handlers and validation",
    "Explicit Intents between all Activities; simulated local authentication (no backend)",
]
for s in reqs:
    d.text((56, y), "\u2022  " + s, font=f_body, fill=DARK)
    y += 27

y += 16
d.text((40, y), "Navigation Flow", font=f_h, fill=GREEN)
y += 34
flow = ("Splash -> Login -> Register\n"
        "Login -> Forgot Password -> Reset Password -> Login\n"
        "Login -> Dashboard (GridLayout modules) -> Profile -> Logout -> Login")
for line in flow.split("\n"):
    d.text((56, y), line, font=f_body, fill=DARK)
    y += 27

y += 18
d.text((40, y), "Main Screen Code (MainActivity.java)", font=f_h, fill=GREEN)
y += 36
code = fit(f"{SS}/08_code_mainactivity.png", w=W - 80)
p1.paste(code, (40, y))
y += code.height + 10
d.text((40, y), "Package com.example.studysprint | Java source: app/src/main/java/com/example/studysprint/", font=f_small, fill=GRAY)

# ---------------- PAGE 2 ----------------
p2 = Image.new("RGB", (W, H), "white")
d = ImageDraw.Draw(p2)
header(d, "Application Output Screens (captured on a real device - Android 12)", "Page 2 of 2")

shots = [
    ("01_splash.png", "1. Splash"),
    ("02_login.png", "2. Login"),
    ("03_register.png", "3. Register"),
    ("04_forgot.png", "4. Forgot Password"),
    ("05_reset.png", "5. Reset Password"),
    ("06_dashboard.png", "6. Dashboard"),
    ("07_profile.png", "7. Profile"),
]

y = 124
row_h = 430
label_h = 26
gap = 16
cell_w = int(row_h * 720 / 1600)
cols = 4
total_w = cols * cell_w + (cols - 1) * gap
x0 = (W - total_w) // 2

for i, (fn, label) in enumerate(shots):
    col = i % cols
    row = i // cols
    x = x0 + col * (cell_w + gap)
    yy = y + row * (row_h + label_h + gap)
    img = fit(f"{SS}/{fn}", h=row_h)
    p2.paste(img, (x, yy))
    d.rectangle([x, yy, x + cell_w, yy + row_h], outline=(200, 200, 200))
    tw = d.textlength(label, font=f_small)
    d.text((x + (cell_w - tw) // 2, yy + row_h + 4), label, font=f_small, fill=DARK)

y = y + 2 * (row_h + label_h + gap) + 10
d.text((40, y), "GitHub Repository", font=f_h, fill=GREEN)
y += 34
gh = fit(f"{SS}/09_github_repo.png", w=1040)
gx = (W - gh.width) // 2
p2.paste(gh, (gx, y))
d.rectangle([gx, y, gx + gh.width, y + gh.height], outline=(200, 200, 200))
y += gh.height + 8
d.text((40, y), "https://github.com/KhizarDoingProgramming/StudySprint  (public repository with all project code)", font=f_small, fill=TEAL)

os.makedirs("Submission", exist_ok=True)
p1.save("Submission/Assignment2_StudySprint.pdf", "PDF", resolution=150)
p1.save("/tmp/opencode/page1.png")
p2.save("/tmp/opencode/page2.png")
# append page 2
p1.save("Submission/Assignment2_StudySprint.pdf", "PDF", resolution=150, save_all=True, append_images=[p2])
print("PDF written:", os.path.getsize("Submission/Assignment2_StudySprint.pdf"), "bytes")
