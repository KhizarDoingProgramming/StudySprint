#!/usr/bin/env python3
"""Generate the 3-page Assignment 4 submission PDF (with clickable links)."""
from PIL import Image, ImageDraw, ImageFont
import os

W, H = 1240, 1754  # A4 @ 150dpi
REPO_URL = "https://github.com/KhizarDoingProgramming/StudySprint"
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
LIGHT = (200, 230, 224)


def fit(path, w=None, h=None):
    im = Image.open(path).convert("RGB")
    if w and not h:
        h = int(im.height * w / im.width)
    if h and not w:
        w = int(im.width * h / im.height)
    return im.resize((w, h), Image.LANCZOS)


def header(draw, page_title, sub):
    draw.rectangle([0, 0, W, 96], fill=GREEN)
    draw.text((40, 18), "Assignment 4 - Web Services, Cloud Sync and WebView (Java + XML)",
              font=f_h, fill="white")
    draw.text((40, 54), page_title, font=f_body, fill=LIGHT)
    sw = draw.textlength(sub, font=f_small)
    draw.text((W - 40 - sw, 34), sub, font=f_small, fill=LIGHT)


def wrap(draw, text, font, max_w):
    words = text.split()
    lines, cur = [], ""
    for word in words:
        trial = (cur + " " + word).strip()
        if draw.textlength(trial, font=font) <= max_w or not cur:
            cur = trial
        else:
            lines.append(cur)
            cur = word
    if cur:
        lines.append(cur)
    return lines


def bullet_list(draw, x, y, items, font, color, max_w, gap=6):
    for item in items:
        parts = wrap(draw, item, font, max_w - 22)
        for i, part in enumerate(parts):
            prefix = "\u2022  " if i == 0 else "    "
            draw.text((x, y), prefix + part, font=font, fill=color)
            y += 24
        y += gap
    return y


link_rects = []

# ================= PAGE 1 =================
p1 = Image.new("RGB", (W, H), "white")
d = ImageDraw.Draw(p1)
header(d, "StudySprint - Web Services, Cloud Sync and WebView", "Page 1 of 3")

y = 120
d.text((40, y), "Student Name: Ghulam Mustafa Khizar   Roll No.: 24-ARID-911",
       font=f_body, fill=DARK)
y += 30
repo_line = "Repository: " + REPO_URL
d.text((40, y), repo_line, font=f_body, fill=TEAL)
link_rects.append((0, 40, y, 40 + int(f_body.getlength(repo_line)), y + 22))
y += 46

LEFT_X = 40
LEFT_W = 530

d.text((LEFT_X, y), "Newly Implemented Features", font=f_h, fill=GREEN)
y += 36
features = [
    "Web services: ApiClient (HttpURLConnection) with GET/POST/PUT/DELETE "
    "against the public JSONPlaceholder REST API",
    "INTERNET permission in the manifest; network work on ExecutorService, "
    "results posted to the main thread with Handler",
    "Cloud Sync screen: GET imports /todos into SQLite, POST/PUT/DELETE "
    "exercise full CRUD against the cloud endpoint",
    "SharedPreferences last-sync timestamp (cloud_sync_prefs / last_sync_at) "
    "persists across app restarts",
    "WebView mini browser: URL bar + GO for any site, plus a STUDYSPRINT SITE "
    "button that loads the bundled assets/web site",
    "Back button walks WebView history before leaving the browser",
    "Dashboard cards and navigation drawer entries for Cloud Sync and Web Browser",
    "Version bumped to StudySprint v3.0 (versionCode 3, versionName 3.0)",
]
y = bullet_list(d, LEFT_X, y, features, f_body, DARK, LEFT_W, gap=8)

y += 14
d.text((LEFT_X, y), "Navigation Flow", font=f_h, fill=GREEN)
y += 36
flow = [
    "Dashboard / Drawer -> CloudSyncActivity (GET | POST | PUT | DELETE + last-sync)",
    "Dashboard / Drawer -> BrowserActivity (URL bar + GO | STUDYSPRINT SITE)",
    "GET /todos?_limit=5 -> SQLite insertTask -> request log shows HTTP 200",
    "SharedPreferences last_sync_at shown after every successful sync",
    "All Assignment 3 modules (tabs, menus, drawer, SQLite) remain unchanged",
]
y = bullet_list(d, LEFT_X, y, flow, f_body, DARK, LEFT_W, gap=6)

# Right column: Cloud Sync device screenshot
shot = fit(f"{SS}/a4_cloud_sync.png", w=620)
cx, cy = 600, 210
d.text((cx, 172), "Cloud Sync Screen (real device)",
       font=f_bold, fill=GREEN)
p1.paste(shot, (cx, cy))
d.rectangle([cx, cy, cx + shot.width, cy + shot.height], outline=(200, 200, 200))
cap_y = cy + shot.height + 8
d.text((cx, cap_y), "GET imported 5 tasks; last-sync saved in SharedPreferences",
       font=f_small, fill=GRAY)

foot_y = 1710
d.text((40, foot_y),
       "Package com.example.studysprint | Java source: app/src/main/java/com/example/studysprint/",
       font=f_small, fill=GRAY)

# ================= PAGE 2 =================
p2 = Image.new("RGB", (W, H), "white")
d = ImageDraw.Draw(p2)
header(d, "Application Output Screens (captured on a real device - Android 12)",
       "Page 2 of 3")

# Device screens row
dev_shots = [
    ("a4_dashboard.png", "1. Dashboard (new cards)"),
    ("a4_cloud_sync.png", "2. Cloud Sync (GET 200)"),
    ("a4_browser.png", "3. Web Browser (assets)"),
]
y = 120
row_h = 620
label_h = 28
gap = 24
cell_w = int(row_h * 720 / 1600)
cols = 3
total_w = cols * cell_w + (cols - 1) * gap
x0 = (W - total_w) // 2
for i, (fn, label) in enumerate(dev_shots):
    x = x0 + i * (cell_w + gap)
    img = fit(f"{SS}/{fn}", h=row_h)
    p2.paste(img, (x, y))
    d.rectangle([x, y, x + cell_w, y + row_h], outline=(200, 200, 200))
    tw = d.textlength(label, font=f_small)
    d.text((x + (cell_w - tw) // 2, y + row_h + 6), label, font=f_small, fill=DARK)

y = y + row_h + label_h + 36
d.text((40, y), "Postman API Testing Evidence", font=f_h, fill=GREEN)
y += 34

postman = [
    ("crop_a4_postman_get.png", "GET /todos/1 - 200 OK"),
    ("crop_a4_postman_post.png", "POST /todos - 201 Created"),
    ("crop_a4_postman_put.png", "PUT /todos/1 - 200 OK"),
    ("crop_a4_postman_delete.png", "DELETE /todos/5 - 200 OK"),
]
# 2x2 grid of cropped Postman screenshots (request + response panel)
pcell_w = 560
pgap_x = 40
pgap_y = 36
pcols = 2
px0 = (W - (pcols * pcell_w + (pcols - 1) * pgap_x)) // 2
for i, (fn, label) in enumerate(postman):
    col = i % pcols
    row = i // pcols
    x = px0 + col * (pcell_w + pgap_x)
    img = fit(f"{SS}/{fn}", w=pcell_w)
    if img.height > 360:
        img = fit(f"{SS}/{fn}", h=360)
    yy = y + row * (img.height + 28 + pgap_y)
    p2.paste(img, (x, yy))
    d.rectangle([x, yy, x + img.width, yy + img.height], outline=(200, 200, 200))
    tw = d.textlength(label, font=f_small)
    d.text((x + (img.width - tw) // 2, yy + img.height + 6), label, font=f_small, fill=DARK)

note_y = y + 2 * (360 + 28 + pgap_y) + 20
d.text((40, note_y),
       "Device: Android 12 phone | API: https://jsonplaceholder.typicode.com | "
       "Postman desktop screenshots show live HTTP status codes and response bodies.",
       font=f_small, fill=GRAY)
d.text((40, note_y + 28),
       "Cloud Sync GET imports 5 tasks into SQLite; last-sync timestamp persisted in SharedPreferences.",
       font=f_small, fill=GRAY)

# ================= PAGE 3 =================
p3 = Image.new("RGB", (W, H), "white")
d = ImageDraw.Draw(p3)
header(d, "Implementation Highlights and GitHub Repository", "Page 3 of 3")

y = 122
d.text((40, y), "Web Service Client - ApiClient.java (GET / POST / PUT / DELETE)",
       font=f_h, fill=GREEN)
y += 38

# Summary box for ApiClient behaviour
box_h = 200
d.rectangle([40, y, W - 40, y + box_h], fill=(240, 248, 246), outline=TEAL, width=2)
api_lines = [
    "BASE_URL = https://jsonplaceholder.typicode.com",
    "get(path)  -> HttpURLConnection GET  -> parse JSON array/object",
    "post(path, jsonBody) -> sets Content-Type: application/json, write body",
    "put(path, jsonBody)  -> full replace of the remote resource",
    "delete(path)         -> remove the remote resource",
    "All methods hop to ExecutorService, then Handler(Looper.getMainLooper())",
    "Callback onSuccess(String json) / onError(String message)",
]
yy = y + 16
for line in api_lines:
    d.text((60, yy), "\u2022  " + line, font=f_body, fill=DARK)
    yy += 24
y += box_h + 30

d.text((40, y), "Cloud Sync + SharedPreferences", font=f_h, fill=GREEN)
y += 36
cs = [
    "GET /todos?_limit=5 -> JSON array -> StudySprintDbHelper.insertTask per row",
    "POST /todos with sample JSON body -> 201 Created logged in the request log",
    "PUT /todos/1 and DELETE /todos/5 demonstrate full CRUD",
    "SharedPreferences file: cloud_sync_prefs, key: last_sync_at",
    "Last successful sync label refreshes after every successful API call",
]
y = bullet_list(d, 40, y, cs, f_body, DARK, W - 80, gap=6)

y += 14
d.text((40, y), "WebView Browser (BrowserActivity + assets/web)", font=f_h, fill=GREEN)
y += 36
wb = [
    "loadUrl(HOME_URL) where HOME_URL = file:///android_asset/web/index.html",
    "GO button loads the typed URL; STUDYSPRINT SITE reloads the bundled site",
    "onBackPressed: goBack() when WebView.canGoBack(), otherwise finish()",
    "Bundled site: index.html, styles.css, app.js, sw.js, manifest.webmanifest",
]
y = bullet_list(d, 40, y, wb, f_body, DARK, W - 80, gap=6)

y += 20
d.text((40, y), "GitHub Repository", font=f_h, fill=GREEN)
y += 36
footer = REPO_URL + "  (public repository with Assignment 2 + 3 + 4 code)"
d.text((40, y), footer, font=f_small, fill=TEAL)
link_rects.append((2, 40, y, 40 + int(f_small.getlength(REPO_URL)), y + 18))
y += 34
d.text((40, y), "Student: Ghulam Mustafa Khizar   Roll No.: 24-ARID-911",
       font=f_body, fill=DARK)
y += 34
d.text((40, y), "App version: 3.0 (versionCode 3) | 7 commits for Assignment 4",
       font=f_body, fill=DARK)


def add_clickable_links(pdf_path, rects):
    """Overlay URI link annotations on the raster PDF."""
    try:
        from pypdf import PdfReader, PdfWriter
        from pypdf.generic import (
            ArrayObject, DictionaryObject, FloatObject, NameObject, TextStringObject,
        )
    except ImportError:
        print("NOTE: pypdf not installed - skipping clickable links")
        return
    reader = PdfReader(pdf_path)
    writer = PdfWriter(clone_from=pdf_path)
    for page_idx, x1, y1, x2, y2 in rects:
        page = writer.pages[page_idx]
        mb = page.mediabox
        pw, ph = float(mb.width), float(mb.height)
        sx, sy = pw / W, ph / H
        rect = [x1 * sx, ph - y2 * sy, x2 * sx, ph - y1 * sy]
        annot = DictionaryObject({
            NameObject("/Type"): NameObject("/Annot"),
            NameObject("/Subtype"): NameObject("/Link"),
            NameObject("/Rect"): ArrayObject([FloatObject(v) for v in rect]),
            NameObject("/Border"): ArrayObject([FloatObject(0), FloatObject(0), FloatObject(0)]),
            NameObject("/A"): DictionaryObject({
                NameObject("/S"): NameObject("/URI"),
                NameObject("/URI"): TextStringObject(REPO_URL),
            }),
        })
        if NameObject("/Annots") in page:
            page[NameObject("/Annots")].append(annot)
        else:
            page[NameObject("/Annots")] = ArrayObject([annot])
    with open(pdf_path, "wb") as fh:
        writer.write(fh)
    print(f"Added {len(rects)} clickable link(s) to {pdf_path}")


os.makedirs("Submission", exist_ok=True)
pdf_path = "Submission/Assignment4_StudySprint.pdf"
p1.save(pdf_path, "PDF", resolution=150, save_all=True, append_images=[p2, p3])
add_clickable_links(pdf_path, link_rects)
p1.save("/tmp/opencode/a4_page1.png")
p2.save("/tmp/opencode/a4_page2.png")
p3.save("/tmp/opencode/a4_page3.png")
print("PDF written:", os.path.getsize(pdf_path), "bytes")
