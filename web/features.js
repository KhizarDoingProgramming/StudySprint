/* StudySprint 4.0 web features. Data: SS_DATA from data.js (generated from the
   verified Android catalogues). State: localStorage. No fabricated links. */
(function () {
  "use strict";
  const D = window.SS_DATA || { subjects: [], teachers: [], resources: [], questions: [], roadmaps: [], universities: [], verifiedAt: "" };
  const $ = (id) => document.getElementById(id);
  const esc = (s) => String(s == null ? "" : s).replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
  const store = {
    get(k, fb) { try { const v = localStorage.getItem("SS4:" + k); return v ? JSON.parse(v) : fb; } catch (e) { return fb; } },
    set(k, v) { try { localStorage.setItem("SS4:" + k, JSON.stringify(v)); } catch (e) {} }
  };
  const profile = () => store.get("profile", null);
  const bookmarks = () => store.get("bookmarks", []);
  const isBookmarked = (key) => bookmarks().includes(key);
  function toggleBookmark(key) {
    let b = bookmarks();
    b = b.includes(key) ? b.filter((x) => x !== key) : [key, ...b];
    store.set("bookmarks", b);
    return b.includes(key);
  }
  function logActivity() {
    const days = store.get("activityDays", []);
    const today = new Date().toISOString().slice(0, 10);
    if (!days.includes(today)) { days.push(today); store.set("activityDays", days); }
  }
  function streak() {
    const days = new Set(store.get("activityDays", []));
    let n = 0; const d = new Date();
    if (!days.has(d.toISOString().slice(0, 10))) d.setDate(d.getDate() - 1);
    while (days.has(d.toISOString().slice(0, 10))) { n++; d.setDate(d.getDate() - 1); }
    return n;
  }

  /* ---------- navigation ---------- */
  let navStack = [];
  let currentView = null;
  function openFeature(title, subtitle, render, push) {
    if (push !== false && currentView) navStack.push(currentView);
    currentView = { title, subtitle, render };
    $("feature-title").textContent = title;
    $("feature-subtitle").textContent = subtitle || "";
    const body = $("feature-body");
    body.innerHTML = "";
    render(body);
    showScreen("screen-feature");
    window.scrollTo(0, 0);
  }
  function goBack() {
    stopTimerTick();
    const prev = navStack.pop();
    if (prev) { currentView = null; openFeature(prev.title, prev.subtitle, prev.render, false); }
    else { currentView = null; showScreen("screen-dashboard"); }
  }
  document.querySelectorAll("[data-back]").forEach((b) => b.addEventListener("click", goBack));

  const chipRow = (items, active, attr) =>
    `<div class="chip-row">${items.map((i) => `<button type="button" class="chip ${i === active ? "on" : ""}" data-${attr}="${esc(i)}">${esc(i)}</button>`).join("")}</div>`;
  const empty = (emoji, msg) => `<div class="empty"><span class="big">${emoji}</span>${esc(msg)}</div>`;

  function youtubeEmbed(url) {
    if (!url) return null;
    let m = url.match(/[?&]list=([\w-]+)/);
    if (m && /youtube\.com/.test(url)) return "https://www.youtube-nocookie.com/embed/videoseries?list=" + m[1];
    m = url.match(/[?&]v=([\w-]{6,})/) || url.match(/youtu\.be\/([\w-]{6,})/);
    if (m) return "https://www.youtube-nocookie.com/embed/" + m[1];
    return null;
  }
  function costTag(cost) {
    const c = (cost || "").toLowerCase();
    const cls = c.startsWith("free") && !c.includes("paid") ? "free" : (c.includes("paid") ? "paid" : "");
    return cost ? `<span class="tag ${cls}">${esc(cost)}</span>` : "";
  }
  function resourceCard(r) {
    const embed = youtubeEmbed(r.url);
    return `<article class="list-card">
      <h3>${esc(r.title)}</h3>
      <p>${esc(r.description)}</p>
      <div class="meta-row"><span class="tag">${esc(r.type)}</span><span class="tag">${esc(r.provider)}</span>
      ${r.subject ? `<span class="tag">${esc(r.subject)}</span>` : ""}${r.difficulty ? `<span class="tag">${esc(r.difficulty)}</span>` : ""}
      ${r.language ? `<span class="tag">${esc(r.language)}</span>` : ""}${costTag(r.costStatus)}</div>
      <div class="row-gap">
        ${embed ? `<button type="button" class="btn-soft solid" data-watch="${esc(r.key)}">▶ Watch here</button>` : ""}
        <a class="btn-soft" style="text-decoration:none" href="${esc(r.url)}" target="_blank" rel="noopener">Open ↗</a>
        <button type="button" class="btn-soft pink" data-bookmark="${esc(r.key)}">${isBookmarked(r.key) ? "🔖 Saved" : "🤍 Save"}</button>
      </div></article>`;
  }
  function teacherCard(t) {
    return `<article class="list-card"><h3>${esc(t.name)}</h3>
      <p>${esc(t.topics || t.subjects || "")}</p>
      <div class="meta-row"><span class="tag">${esc(t.degree)}</span><span class="tag">${esc(t.provider)}</span>
      ${t.subjects ? `<span class="tag">${esc(t.subjects)}</span>` : ""}${t.language ? `<span class="tag">${esc(t.language)}</span>` : ""}
      ${t.level ? `<span class="tag">${esc(t.level)}</span>` : ""}${t.style ? `<span class="tag">${esc(t.style)}</span>` : ""}</div>
      <div class="row-gap"><a class="btn-soft solid" style="text-decoration:none" href="${esc(t.url)}" target="_blank" rel="noopener">Open channel ↗</a>
      <button type="button" class="btn-soft" data-teacher-resources="${esc(t.name)}">Their resources</button></div></article>`;
  }
  function bindResourceActions(root, rerender) {
    root.querySelectorAll("[data-bookmark]").forEach((b) => b.addEventListener("click", () => {
      const on = toggleBookmark(b.dataset.bookmark);
      b.textContent = on ? "🔖 Saved" : "🤍 Save";
      showToast(on ? "Bookmarked 🔖" : "Bookmark removed");
      if (rerender) rerender();
    }));
    root.querySelectorAll("[data-watch]").forEach((b) => b.addEventListener("click", () => {
      const r = D.resources.find((x) => x.key === b.dataset.watch);
      if (r) openVideo(r);
    }));
    root.querySelectorAll("[data-teacher-resources]").forEach((b) => b.addEventListener("click", () => {
      const name = b.dataset.teacherResources;
      const list = D.resources.filter((r) => (r.teacher || "").includes(name) || (r.provider || "").includes(name));
      openFeature(name, list.length + " verified resources", (body) => {
        body.innerHTML = list.length ? list.map(resourceCard).join("") : empty("🌱", "No catalogue resources tagged for this teacher yet — open their channel instead.");
        bindResourceActions(body);
      });
    }));
  }
  function openVideo(r) {
    const embed = youtubeEmbed(r.url);
    if (!embed) { window.open(r.url, "_blank", "noopener"); return; }
    let hist = store.get("history", []).filter((k) => k !== r.key);
    hist.unshift(r.key); store.set("history", hist.slice(0, 30)); logActivity();
    $("video-title").textContent = r.title;
    $("video-subtitle").textContent = (r.provider || "") + (r.subject ? " · " + r.subject : "");
    $("video-frame").src = embed + (embed.includes("?") ? "&" : "?") + "rel=0";
    $("video-actions").innerHTML =
      `<a class="btn-soft solid" style="text-decoration:none" href="${esc(r.url)}" target="_blank" rel="noopener">Open in YouTube ↗</a>
       <button type="button" class="btn-soft pink" id="video-bookmark">${isBookmarked(r.key) ? "🔖 Saved" : "🤍 Save"}</button>
       <button type="button" class="btn-soft amber" id="video-task">✅ Add study task</button>
       <button type="button" class="btn-soft" id="video-flash">🃏 Make flashcard</button>`;
    $("video-bookmark").addEventListener("click", (e) => { e.target.textContent = toggleBookmark(r.key) ? "🔖 Saved" : "🤍 Save"; });
    $("video-task").addEventListener("click", () => { addTask("Watch: " + r.title, r.subject || ""); showToast("Task added ✅"); });
    $("video-flash").addEventListener("click", () => { addFlashcard("Key ideas from: " + r.title, "", r.subject || ""); showToast("Flashcard created — add the answer in Flashcards 🃏"); });
    const related = D.resources.filter((x) => x.key !== r.key && x.subject === r.subject && youtubeEmbed(x.url)).slice(0, 5);
    $("video-related").innerHTML = related.length ? `<h2 class="section-heading" style="margin-top:16px">Related videos</h2>` + related.map(resourceCard).join("") : "";
    bindResourceActions($("video-related"));
    showScreen("screen-video");
    window.scrollTo(0, 0);
  }

  /* ---------- tasks / notes / flashcards stores ---------- */
  function addTask(title, subject) {
    const tasks = store.get("tasks", []);
    tasks.unshift({ id: Date.now(), title, subject: subject || "", done: false });
    store.set("tasks", tasks);
  }
  function addFlashcard(front, back, subject) {
    const cards = store.get("flashcards", []);
    cards.unshift({ id: Date.now(), front, back, subject: subject || "", ease: 2.5, reps: 0, interval: 0, due: Date.now() });
    store.set("flashcards", cards);
  }

  /* ---------- Academic Profile ---------- */
  function viewAcademic(body) {
    const p = profile() || { degree: "CS", university: "", semester: 1, year: "", goals: "", subjects: [], custom: [] };
    let degree = p.degree, semester = p.semester;
    const selected = new Set(p.subjects || []);
    const custom = (p.custom || []).slice();
    body.innerHTML = `
      <div class="list-card"><h3>Your degree 🎓</h3><p>StudySprint is built for CS + BBA students. Pick yours, then your semester and subjects.</p>
      <div class="row-gap" id="ac-degree">${chipRow(["CS", "BBA"], degree, "deg")}</div>
      <label class="field-label2" style="margin-top:12px">University</label>
      <input class="text-input" id="ac-uni" list="uni-list" placeholder="Start typing…" value="${esc(p.university)}">
      <datalist id="uni-list">${D.universities.map((u) => `<option value="${esc(u)}">`).join("")}</datalist>
      <label class="field-label2" style="margin-top:12px">Semester</label>
      <div id="ac-sem">${chipRow(["1","2","3","4","5","6","7","8"], String(semester), "sem")}</div>
      <label class="field-label2" style="margin-top:12px">Academic year</label>
      <input class="text-input" id="ac-year" placeholder="e.g. 2026-27" value="${esc(p.year)}">
      <label class="field-label2" style="margin-top:12px">Study goals</label>
      <textarea class="text-input" id="ac-goals" placeholder="e.g. 3.5 GPA, internship by semester 6…">${esc(p.goals)}</textarea></div>
      <h2 class="section-heading">Subjects</h2><div id="ac-subjects" style="display:flex;flex-direction:column;gap:9px"></div>
      <div class="list-card"><h3>Add a custom subject ✨</h3>
      <input class="text-input" id="ac-custom-name" placeholder="Subject name" style="margin-top:8px">
      <input class="text-input" id="ac-custom-code" placeholder="Course code (optional)" style="margin-top:8px">
      <div class="row-gap"><button type="button" class="btn-soft amber" id="ac-add-custom">+ Add subject</button></div></div>
      <button type="button" class="btn-primary" id="ac-save">Save academic profile 💾</button>`;
    function renderSubjects() {
      const list = D.subjects.filter((s) => s.degree === degree && s.semester === semester);
      $("ac-subjects").innerHTML =
        list.map((s) => `<label class="subject-row"><input type="checkbox" data-subj="${esc(s.name)}" ${selected.has(s.name) ? "checked" : ""}><span class="grow"><b>${esc(s.name)}</b><small>${degree} · Semester ${semester}</small></span></label>`).join("") +
        custom.filter((c) => c.degree === degree && c.semester === semester).map((c, i) =>
          `<div class="subject-row"><span>✨</span><span class="grow"><b>${esc(c.name)}</b><small>Custom${c.code ? " · " + esc(c.code) : ""}</small></span><button type="button" class="icon-btn" data-del-custom="${esc(c.name)}" aria-label="Remove">🗑️</button></div>`).join("");
      $("ac-subjects").querySelectorAll("[data-subj]").forEach((cb) => cb.addEventListener("change", () => {
        cb.checked ? selected.add(cb.dataset.subj) : selected.delete(cb.dataset.subj);
      }));
      $("ac-subjects").querySelectorAll("[data-del-custom]").forEach((b) => b.addEventListener("click", () => {
        const i = custom.findIndex((c) => c.name === b.dataset.delCustom && c.degree === degree && c.semester === semester);
        if (i >= 0) custom.splice(i, 1); renderSubjects();
      }));
    }
    renderSubjects();
    body.querySelectorAll("[data-deg]").forEach((b) => b.addEventListener("click", () => {
      degree = b.dataset.deg;
      body.querySelectorAll("[data-deg]").forEach((x) => x.classList.toggle("on", x === b)); renderSubjects();
    }));
    body.querySelectorAll("[data-sem]").forEach((b) => b.addEventListener("click", () => {
      semester = parseInt(b.dataset.sem, 10);
      body.querySelectorAll("[data-sem]").forEach((x) => x.classList.toggle("on", x === b)); renderSubjects();
    }));
    $("ac-add-custom").addEventListener("click", () => {
      const name = $("ac-custom-name").value.trim(), code = $("ac-custom-code").value.trim();
      if (!name) return showToast("Give the subject a name first");
      if (custom.some((c) => c.name.toLowerCase() === name.toLowerCase() && c.degree === degree && c.semester === semester))
        return showToast("That custom subject already exists");
      custom.push({ name, code, degree, semester });
      $("ac-custom-name").value = ""; $("ac-custom-code").value = ""; renderSubjects();
    });
    $("ac-save").addEventListener("click", () => {
      store.set("profile", { degree, university: $("ac-uni").value.trim(), semester, year: $("ac-year").value.trim(),
        goals: $("ac-goals").value.trim(), subjects: [...selected], custom });
      logActivity(); showToast("Academic profile saved 🎓"); renderAcademicCard(); goBack();
    });
  }
  function renderAcademicCard() {
    const card = $("academic-card"); if (!card) return;
    const p = profile();
    card.innerHTML = p
      ? `<div class="ac-title">${p.degree === "CS" ? "💻" : "💼"} ${esc(p.degree)} · Semester ${p.semester}</div>
         <div class="ac-desc">${esc(p.university || "Tap to finish your profile")} · ${(p.subjects || []).length + (p.custom || []).length} subjects · tap to edit</div>`
      : `<div class="ac-title">🎓 Set up your academic profile</div>
         <div class="ac-desc">Choose CS or BBA, your semester and subjects so StudySprint can organise your learning. Tap to start →</div>`;
  }

  /* ---------- Library / subject ---------- */
  function subjectResources(name) { return D.resources.filter((r) => r.subject === name); }
  function viewSubject(name) {
    const list = subjectResources(name);
    const qs = D.questions.filter((q) => q.subject === name);
    openFeature(name, list.length + " verified resources · " + qs.length + " practice questions", (body) => {
      body.innerHTML = `
        <div class="row-gap" style="margin:0">
          <button type="button" class="btn-soft amber" id="sj-task">✅ Add study task</button>
          <button type="button" class="btn-soft" id="sj-note">🗒️ New note</button>
          <button type="button" class="btn-soft pink" id="sj-flash">🃏 Flashcard</button>
          ${qs.length ? `<button type="button" class="btn-soft solid" id="sj-quiz">📝 Quiz (${qs.length})</button>` : ""}
        </div>` +
        (list.length ? list.map(resourceCard).join("") : empty("🌱", "No verified resources for this subject yet. Try Global Search or the Teacher Directory."));
      bindResourceActions(body);
      $("sj-task").addEventListener("click", () => { addTask("Study " + name, name); showToast("Task added ✅"); });
      $("sj-note").addEventListener("click", () => openFeature("Study Notes", "Your quick summaries", viewNotes));
      $("sj-flash").addEventListener("click", () => { addFlashcard("Key concepts of " + name + "?", "", name); showToast("Flashcard created 🃏"); });
      const q = $("sj-quiz"); if (q) q.addEventListener("click", () => startQuiz(qs, name + " quiz", false));
    });
  }
  function viewLibrary(body) {
    const p = profile();
    let degree = p ? p.degree : "CS", semester = p ? p.semester : 1;
    body.innerHTML = `<div id="lib-deg">${chipRow(["CS", "BBA"], degree, "ldeg")}</div>
      <div id="lib-sem">${chipRow(["1","2","3","4","5","6","7","8"], String(semester), "lsem")}</div>
      <div id="lib-list" style="display:flex;flex-direction:column;gap:9px"></div>`;
    function render() {
      const mine = new Set([...(p ? p.subjects || [] : []), ...((p && p.custom) || []).filter((c) => c.degree === degree && c.semester === semester).map((c) => c.name)]);
      const list = D.subjects.filter((s) => s.degree === degree && s.semester === semester);
      $("lib-list").innerHTML = list.map((s) => {
        const n = subjectResources(s.name).length;
        return `<button type="button" class="subject-row" data-subject="${esc(s.name)}" style="text-align:left;font:inherit;color:inherit">
          <span>${mine.has(s.name) ? "⭐" : "📘"}</span><span class="grow"><b>${esc(s.name)}</b>
          <small>${n} verified resource${n === 1 ? "" : "s"}${mine.has(s.name) ? " · your subject" : ""}</small></span><span>›</span></button>`;
      }).join("") || empty("🌱", "No subjects in the catalogue for this semester yet.");
      $("lib-list").querySelectorAll("[data-subject]").forEach((b) => b.addEventListener("click", () => viewSubject(b.dataset.subject)));
    }
    render();
    body.querySelectorAll("[data-ldeg]").forEach((b) => b.addEventListener("click", () => { degree = b.dataset.ldeg;
      body.querySelectorAll("[data-ldeg]").forEach((x) => x.classList.toggle("on", x === b)); render(); }));
    body.querySelectorAll("[data-lsem]").forEach((b) => b.addEventListener("click", () => { semester = parseInt(b.dataset.lsem, 10);
      body.querySelectorAll("[data-lsem]").forEach((x) => x.classList.toggle("on", x === b)); render(); }));
  }

  /* ---------- Teachers / Gate Smashers / Videos / Courses / Bookmarks ---------- */
  function viewTeachers(body) {
    let degree = "All";
    body.innerHTML = `<input class="search-input" id="t-search" placeholder="🔍 Search teachers, subjects, topics…">
      <div>${chipRow(["All", "CS", "BBA"], degree, "tdeg")}</div><div id="t-list" style="display:flex;flex-direction:column;gap:12px"></div>
      <p class="dash-foot">Teachers are independent creators — not affiliated with StudySprint. Links verified ${esc(D.verifiedAt)}.</p>`;
    function render() {
      const q = $("t-search").value.trim().toLowerCase();
      const list = D.teachers.filter((t) => (degree === "All" || t.degree === degree || t.degree === "ALL") &&
        (!q || (t.name + t.subjects + t.topics).toLowerCase().includes(q)));
      $("t-list").innerHTML = list.length ? list.map(teacherCard).join("") : empty("🔍", "No teachers match that search.");
      bindResourceActions($("t-list"));
    }
    render();
    $("t-search").addEventListener("input", render);
    body.querySelectorAll("[data-tdeg]").forEach((b) => b.addEventListener("click", () => { degree = b.dataset.tdeg;
      body.querySelectorAll("[data-tdeg]").forEach((x) => x.classList.toggle("on", x === b)); render(); }));
  }
  function resourceListView(filter, emptyMsg) {
    return (body) => {
      body.innerHTML = `<input class="search-input" id="rl-search" placeholder="🔍 Search…"><div id="rl-list" style="display:flex;flex-direction:column;gap:12px"></div>`;
      function render() {
        const q = $("rl-search").value.trim().toLowerCase();
        const list = D.resources.filter(filter).filter((r) => !q ||
          (r.title + r.provider + r.subject + r.topic + r.teacher).toLowerCase().includes(q));
        $("rl-list").innerHTML = list.length ? list.map(resourceCard).join("") : empty("🌱", emptyMsg);
        bindResourceActions($("rl-list"));
      }
      render(); $("rl-search").addEventListener("input", render);
    };
  }
  const viewGate = resourceListView((r) => /gate smashers/i.test(r.provider + r.teacher), "No Gate Smashers resources found.");
  const viewVideos = resourceListView((r) => !!youtubeEmbed(r.url), "No embeddable videos found.");
  function viewCourses(body) {
    const progress = store.get("courseProgress", {});
    const list = D.resources.filter((r) => /course/i.test(r.type));
    body.innerHTML = `<input class="search-input" id="c-search" placeholder="🔍 Search courses, providers…">
      <div id="c-list" style="display:flex;flex-direction:column;gap:12px"></div>
      <p class="dash-foot">Progress is self-reported in StudySprint, not provider-verified. Cost labels show certificate charges honestly.</p>`;
    function render() {
      const q = $("c-search").value.trim().toLowerCase();
      const items = list.filter((r) => !q || (r.title + r.provider + r.subject).toLowerCase().includes(q));
      $("c-list").innerHTML = items.length ? items.map((r) => resourceCard(r).replace("</article>",
        `<div class="row-gap"><span class="tag">Progress: ${progress[r.key] || 0}%</span>
         ${[0, 25, 50, 75, 100].map((v) => `<button type="button" class="btn-soft" data-prog="${esc(r.key)}:${v}">${v}%</button>`).join("")}</div></article>`)).join("")
        : empty("🌱", "No courses match that search.");
      bindResourceActions($("c-list"));
      $("c-list").querySelectorAll("[data-prog]").forEach((b) => b.addEventListener("click", () => {
        const [key, v] = b.dataset.prog.split(":"); progress[key] = parseInt(v, 10);
        store.set("courseProgress", progress); logActivity(); render();
      }));
    }
    render(); $("c-search").addEventListener("input", render);
  }
  function viewBookmarks(body) {
    const saved = bookmarks().map((k) => D.resources.find((r) => r.key === k)).filter(Boolean);
    const hist = store.get("history", []).map((k) => D.resources.find((r) => r.key === k)).filter(Boolean);
    body.innerHTML = `<h2 class="section-heading">🔖 Bookmarks (${saved.length})</h2>` +
      (saved.length ? saved.map(resourceCard).join("") : empty("🤍", "Nothing saved yet — tap Save on any resource.")) +
      `<h2 class="section-heading" style="margin-top:10px">🕘 Recently watched (${hist.length})</h2>` +
      (hist.length ? hist.map(resourceCard).join("") : empty("▶️", "Videos you watch here will show up for quick resume."));
    bindResourceActions(body, () => viewBookmarks(body));
  }

  /* ---------- Global Search ---------- */
  function viewSearch(body) {
    body.innerHTML = `<input class="search-input" id="gs-input" placeholder="Try “normalization” or “break-even”…" autocomplete="off">
      <div id="gs-results" style="display:flex;flex-direction:column;gap:12px"></div>`;
    const input = $("gs-input"); setTimeout(() => input.focus(), 60);
    function render() {
      const q = input.value.trim().toLowerCase(), out = $("gs-results");
      if (q.length < 2) { out.innerHTML = empty("🔍", "Search subjects, resources, teachers, quiz questions and career roadmaps."); return; }
      const subjects = [...new Set(D.subjects.filter((s) => s.name.toLowerCase().includes(q)).map((s) => s.name))];
      const resources = D.resources.filter((r) => (r.title + r.subject + r.topic + r.provider + r.teacher).toLowerCase().includes(q)).slice(0, 12);
      const teachers = D.teachers.filter((t) => (t.name + t.subjects + t.topics).toLowerCase().includes(q));
      const questions = D.questions.filter((x) => (x.question + x.subject + x.topic).toLowerCase().includes(q)).slice(0, 6);
      const roadmaps = D.roadmaps.filter((r) => (r.title + r.skills).toLowerCase().includes(q));
      let html = "";
      if (subjects.length) html += `<h2 class="section-heading">📘 Subjects</h2>` + subjects.map((n) =>
        `<button type="button" class="subject-row" data-subject="${esc(n)}" style="text-align:left;font:inherit;color:inherit"><span>📘</span><span class="grow"><b>${esc(n)}</b><small>${subjectResources(n).length} resources</small></span><span>›</span></button>`).join("");
      if (resources.length) html += `<h2 class="section-heading">📚 Resources</h2>` + resources.map(resourceCard).join("");
      if (teachers.length) html += `<h2 class="section-heading">🧑‍🏫 Teachers</h2>` + teachers.map(teacherCard).join("");
      if (questions.length) html += `<h2 class="section-heading">📝 Practice questions</h2>` + questions.map((x) =>
        `<div class="list-card"><h3>${esc(x.question)}</h3><p>${esc(x.subject)} · ${esc(x.topic)}</p>
         <div class="row-gap"><button type="button" class="btn-soft solid" data-quiz-subject="${esc(x.subject)}">Quiz this subject</button></div></div>`).join("");
      if (roadmaps.length) html += `<h2 class="section-heading">🚀 Career roadmaps</h2>` + roadmaps.map((r) =>
        `<button type="button" class="subject-row" data-roadmap="${esc(r.title)}" style="text-align:left;font:inherit;color:inherit"><span>🚀</span><span class="grow"><b>${esc(r.title)}</b><small>${esc(r.degree)}</small></span><span>›</span></button>`).join("");
      out.innerHTML = html || empty("🌱", "No matches. Try a subject name like DBMS or Accounting.");
      bindResourceActions(out);
      out.querySelectorAll("[data-subject]").forEach((b) => b.addEventListener("click", () => viewSubject(b.dataset.subject)));
      out.querySelectorAll("[data-roadmap]").forEach((b) => b.addEventListener("click", () => viewRoadmap(b.dataset.roadmap)));
      out.querySelectorAll("[data-quiz-subject]").forEach((b) => b.addEventListener("click", () =>
        startQuiz(D.questions.filter((x) => x.subject === b.dataset.quizSubject), b.dataset.quizSubject + " quiz", false)));
    }
    render(); input.addEventListener("input", render);
  }

  /* ---------- Toolkit: calculators (mirrors Android Calculators.java) ---------- */
  const num = (v) => { const n = parseFloat(v); if (!isFinite(n)) throw new Error("Enter a valid number in every field."); return n; };
  const nums = (v) => { const a = String(v).split(/[,\s]+/).filter(Boolean).map(Number);
    if (!a.length || a.some((x) => !isFinite(x))) throw new Error("Enter numbers separated by commas or spaces."); return a; };
  const fmt = (n, d) => Number(n).toLocaleString(undefined, { maximumFractionDigits: d == null ? 2 : d });
  const CALCS = {
    gpa: { title: "🎯 GPA Calculator", fields: [["gp", "Grade points (comma separated)", "3.7, 4.0, 3.3"], ["ch", "Credit hours (comma separated)", "3, 3, 2"]],
      run: (f) => { const g = nums(f.gp), c = nums(f.ch);
        if (g.length !== c.length) throw new Error("Grade points and credit hours must match.");
        let p = 0, h = 0; g.forEach((x, i) => { if (c[i] <= 0) throw new Error("Credit hours must be positive.");
          if (x < 0 || x > 4) throw new Error("Grade points must be 0.0–4.0."); p += x * c[i]; h += c[i]; });
        return `Semester GPA: ${fmt(p / h)} / 4.00\nTotal credit hours: ${fmt(h, 0)}`; } },
    cgpa: { title: "📈 CGPA Calculator", fields: [["pc", "Previous CGPA", "3.40"], ["ph", "Previous credit hours", "60"], ["sg", "This semester GPA", "3.70"], ["sh", "This semester credit hours", "15"]],
      run: (f) => { const pc = num(f.pc), ph = num(f.ph), sg = num(f.sg), sh = num(f.sh);
        if (ph < 0 || sh <= 0) throw new Error("Credits must be positive.");
        if (pc < 0 || pc > 4 || sg < 0 || sg > 4) throw new Error("GPA must be 0.0–4.0.");
        return `New CGPA: ${fmt((pc * ph + sg * sh) / (ph + sh))} / 4.00`; } },
    attendance: { title: "✅ Attendance Calculator", fields: [["a", "Classes attended", "34"], ["t", "Total classes held", "40"], ["target", "Target % (optional)", "85"]],
      run: (f) => { const a = num(f.a), t = num(f.t);
        if (t <= 0 || a < 0 || a > t) throw new Error("Attended must be between 0 and total classes.");
        let out = `Attendance: ${fmt(a / t * 100, 1)}%`;
        if (f.target) { const tg = num(f.target);
          if (tg <= 0 || tg >= 100) throw new Error("Target must be 1–99%.");
          const need = a / t * 100 >= tg ? 0 : Math.ceil((tg / 100 * t - a) / (1 - tg / 100));
          out += need ? `\nAttend the next ${need} class${need === 1 ? "" : "es"} in a row to reach ${tg}%.` : `\nYou're already at or above ${tg}% 🎉`; }
        return out; } },
    percentage: { title: "💯 Percentage Calculator", fields: [["p", "Part", "45"], ["w", "Whole", "60"]],
      run: (f) => { const w = num(f.w); if (!w) throw new Error("Whole cannot be zero.");
        return `${fmt(num(f.p) / w * 100, 1)}%`; } },
    units: { title: "🔁 Unit Converter", fields: [["v", "Value", "5"], ["from", "From (m, km, cm, mm, mi, ft, in, kg, g, lb, MB, GB, KB, TB, C, F)", "km"], ["to", "To", "mi"]],
      run: (f) => { const v = num(f.v), from = f.from.trim(), to = f.to.trim();
        const fac = { m:1, km:1000, cm:.01, mm:.001, mi:1609.344, ft:.3048, in:.0254, kg:1, g:.001, lb:.45359237, MB:1, GB:1024, KB:1/1024, TB:1048576 };
        if (from === "C" && to === "F") return `${fmt(v * 9 / 5 + 32)} °F`;
        if (from === "F" && to === "C") return `${fmt((v - 32) * 5 / 9)} °C`;
        if (!(from in fac) || !(to in fac)) throw new Error("Unsupported unit conversion.");
        return `${fmt(v * fac[from] / fac[to], 4)} ${to}`; } },
    ratios: { title: "📊 Financial Ratios", fields: [["ca", "Current assets", "500000"], ["cl", "Current liabilities", "250000"], ["tl", "Total liabilities", "600000"], ["eq", "Equity", "400000"], ["ni", "Net income", "80000"]],
      run: (f) => { const cl = num(f.cl), eq = num(f.eq);
        if (!cl || !eq) throw new Error("Liabilities and equity cannot be zero.");
        return `Current ratio: ${fmt(num(f.ca) / cl)}\nDebt / equity: ${fmt(num(f.tl) / eq)}\nReturn on equity: ${fmt(num(f.ni) / eq * 100, 1)}%`; } },
    breakeven: { title: "⚖️ Break-even Analysis", fields: [["fc", "Fixed costs", "100000"], ["price", "Price per unit", "500"], ["vc", "Variable cost per unit", "300"]],
      run: (f) => { const fc = num(f.fc), pr = num(f.price), vc = num(f.vc);
        if (pr <= vc) throw new Error("Price must exceed variable cost per unit.");
        if (fc < 0) throw new Error("Fixed costs cannot be negative.");
        const u = fc / (pr - vc);
        return `Break-even: ${fmt(u, 1)} units (≈ ${Math.ceil(u)} units)\nBreak-even revenue: ${fmt(u * pr, 0)}`; } },
    margin: { title: "💰 Profit Margin & Markup", fields: [["rev", "Revenue / selling price", "1000"], ["cost", "Costs", "700"]],
      run: (f) => { const r = num(f.rev), c = num(f.cost);
        if (!r || !c) throw new Error("Revenue and costs cannot be zero.");
        return `Profit: ${fmt(r - c, 0)}\nProfit margin: ${fmt((r - c) / r * 100, 1)}%\nMarkup on cost: ${fmt((r - c) / c * 100, 1)}%`; } },
    interest: { title: "🏦 Interest Calculator", fields: [["p", "Principal", "100000"], ["r", "Annual rate %", "12"], ["y", "Years", "3"], ["n", "Compounds per year", "12"]],
      run: (f) => { const p = num(f.p), r = num(f.r), y = num(f.y), n = num(f.n);
        if (p < 0 || y < 0 || n <= 0) throw new Error("Invalid interest inputs.");
        const si = p * r / 100 * y, amt = p * Math.pow(1 + r / 100 / n, n * y);
        return `Simple interest: ${fmt(si, 0)} (total ${fmt(p + si, 0)})\nCompound amount: ${fmt(amt, 0)} (interest ${fmt(amt - p, 0)})`; } },
    pvfv: { title: "🕰️ Present / Future Value", fields: [["amt", "Amount", "100000"], ["r", "Annual rate %", "10"], ["y", "Years", "5"]],
      run: (f) => { const a = num(f.amt), r = num(f.r), y = num(f.y);
        if (y < 0) throw new Error("Years cannot be negative.");
        return `If ${fmt(a, 0)} is today's value → future value: ${fmt(a * Math.pow(1 + r / 100, y), 0)}\nIf ${fmt(a, 0)} is the future value → present value: ${fmt(a / Math.pow(1 + r / 100, y), 0)}`; } },
    stats: { title: "🧮 Business Statistics", fields: [["vals", "Values (comma separated)", "12, 15, 15, 18, 22"]],
      run: (f) => { const v = nums(f.vals), s = [...v].sort((a, b) => a - b), n = v.length;
        const mean = v.reduce((a, b) => a + b, 0) / n;
        const median = n % 2 ? s[(n - 1) / 2] : (s[n / 2 - 1] + s[n / 2]) / 2;
        const sd = Math.sqrt(v.reduce((a, x) => a + (x - mean) ** 2, 0) / n);
        const ssd = n > 1 ? Math.sqrt(v.reduce((a, x) => a + (x - mean) ** 2, 0) / (n - 1)) : 0;
        return `Count: ${n}\nMean: ${fmt(mean)}\nMedian: ${fmt(median)}\nStd dev (population): ${fmt(sd)}\nStd dev (sample): ${fmt(ssd)}\nMin ${fmt(s[0])} · Max ${fmt(s[n - 1])}`; } },
    kpi: { title: "📣 Marketing KPIs", fields: [["clicks", "Clicks", "450"], ["imp", "Impressions", "20000"], ["spend", "Ad spend", "9000"], ["conv", "Conversions", "36"], ["vis", "Visitors", "1200"], ["gain", "Revenue gained", "27000"]],
      run: (f) => { const c = num(f.clicks), i = num(f.imp), sp = num(f.spend), cv = num(f.conv), v = num(f.vis), g = num(f.gain);
        if (i <= 0 || c <= 0 || v <= 0 || !sp) throw new Error("Impressions, clicks, visitors and spend must be positive.");
        return `CTR: ${fmt(c / i * 100)}%\nCPC: ${fmt(sp / c)}\nConversion rate: ${fmt(cv / v * 100)}%\nROI: ${fmt((g - sp) / sp * 100, 1)}%`; } }
  };
  function viewCalculator(id) {
    const calc = CALCS[id];
    openFeature(calc.title, "Validated maths, same formulas as the Android app", (body) => {
      body.innerHTML = `<div class="list-card">${calc.fields.map(([k, label, ph]) =>
        `<label class="field-label2" ${k !== calc.fields[0][0] ? 'style="margin-top:12px"' : ""}>${esc(label)}</label>
         <input class="text-input" id="calc-${k}" inputmode="decimal" placeholder="${esc(ph)}">`).join("")}
        <div class="row-gap"><button type="button" class="btn-soft solid" id="calc-run">Calculate ✨</button></div>
        <p class="calc-error" id="calc-err"></p></div><div id="calc-out"></div>`;
      $("calc-run").addEventListener("click", () => {
        const f = {}; calc.fields.forEach(([k]) => f[k] = $("calc-" + k).value.trim());
        try { $("calc-err").textContent = ""; $("calc-out").innerHTML = `<div class="calc-result">${esc(calc.run(f))}</div>`; logActivity(); }
        catch (e) { $("calc-out").innerHTML = ""; $("calc-err").textContent = e.message; }
      });
    });
  }
  const CHECKLISTS = {
    dsa: ["Arrays & strings", "Linked lists", "Stacks & queues", "Hashing", "Binary search", "Sorting", "Trees & BST", "Heaps", "Graphs (BFS/DFS)", "Dynamic programming", "Greedy", "Recursion & backtracking"],
    linkedin: ["Clear headline with degree + skills", "Profile photo & banner", "About section with projects", "Experience & education filled", "Skills endorsed", "Featured project links", "Connect with classmates & alumni"],
    portfolio: ["Live demo links that work", "GitHub READMEs with screenshots", "One flagship project", "Skills section matches CV", "Contact email visible", "No broken links"],
    interview: ["Revise core subject concepts", "Practice 20 MCQs", "Prepare project walkthrough", "STAR stories for teamwork", "Questions to ask them", "Test camera/mic for online calls"]
  };
  function viewChecklist(id, title) {
    const items = CHECKLISTS[id] || [];
    const key = "checklist:" + id;
    openFeature(title, "Saved on this device", (body) => {
      function render() {
        const done = new Set(store.get(key, []));
        body.innerHTML = `<div class="progress-track"><div class="progress-fill" style="width:${items.length ? done.size / items.length * 100 : 0}%"></div></div>
          <p style="font-size:13px;color:var(--text-secondary)">${done.size}/${items.length} done</p>` +
          items.map((it) => `<label class="subject-row"><input type="checkbox" data-item="${esc(it)}" ${done.has(it) ? "checked" : ""}>
            <span class="grow"><b style="${done.has(it) ? "text-decoration:line-through;color:var(--text-muted)" : ""}">${esc(it)}</b></span></label>`).join("");
        body.querySelectorAll("[data-item]").forEach((cb) => cb.addEventListener("change", () => {
          const d = new Set(store.get(key, []));
          cb.checked ? d.add(cb.dataset.item) : d.delete(cb.dataset.item);
          store.set(key, [...d]); logActivity(); render();
        }));
      }
      render();
    });
  }
  function viewTemplate(id) {
    const titles = { swot: "🧩 SWOT Analysis", bmc: "🎨 Business Model Canvas", citation: "📝 Citation Generator",
      assignment: "🗓️ Assignment Planner", presentation: "🎤 Presentation Planner", countdown: "⏳ Exam Countdown",
      timetable: "📅 Study Timetable", snippets: "💻 Code Snippet Library", projects: "💡 Project Idea Library", roadmaps: "🗺️ Programming Roadmaps" };
    openFeature(titles[id] || "Template", "Fill it in — saved on this device", (body) => {
      if (id === "swot" || id === "bmc") {
        const fields = id === "swot" ? ["Strengths", "Weaknesses", "Opportunities", "Threats"]
          : ["Key Partners", "Key Activities", "Key Resources", "Value Propositions", "Customer Relationships", "Channels", "Customer Segments", "Cost Structure", "Revenue Streams"];
        const saved = store.get("tpl:" + id, {});
        body.innerHTML = fields.map((f) => `<div class="list-card"><label class="field-label2">${f}</label>
          <textarea class="text-input" data-tpl="${esc(f)}" placeholder="Write here…">${esc(saved[f] || "")}</textarea></div>`).join("") +
          `<button type="button" class="btn-primary" id="tpl-save">Save 💾</button>`;
        $("tpl-save").addEventListener("click", () => {
          const out = {}; body.querySelectorAll("[data-tpl]").forEach((t) => out[t.dataset.tpl] = t.value);
          store.set("tpl:" + id, out); showToast("Saved 💾");
        });
      } else if (id === "citation") {
        body.innerHTML = `<div class="list-card">${[["author", "Author (Last, First)"], ["year", "Year"], ["title", "Title"], ["source", "Journal / Publisher / Website"], ["url", "URL (optional)"]]
          .map(([k, l], i) => `<label class="field-label2" ${i ? 'style="margin-top:12px"' : ""}>${l}</label><input class="text-input" id="cit-${k}">`).join("")}
          <div class="row-gap"><button type="button" class="btn-soft solid" id="cit-gen">Generate APA reference</button></div></div><div id="cit-out"></div>`;
        $("cit-gen").addEventListener("click", () => {
          const g = (k) => $("cit-" + k).value.trim();
          if (!g("author") || !g("year") || !g("title")) return showToast("Author, year and title are required");
          const ref = `${g("author")} (${g("year")}). ${g("title")}. ${g("source")}${g("url") ? " " + g("url") : ""}`;
          $("cit-out").innerHTML = `<div class="calc-result">${esc(ref)}</div>
            <div class="row-gap"><button type="button" class="btn-soft amber" id="cit-copy">Copy</button></div>`;
          $("cit-copy").addEventListener("click", () => { navigator.clipboard && navigator.clipboard.writeText(ref); showToast("Copied 📋"); });
        });
      } else if (id === "countdown" || id === "assignment" || id === "presentation") {
        body.innerHTML = `<div class="list-card"><label class="field-label2">${id === "presentation" ? "Presentation date" : id === "assignment" ? "Deadline" : "Exam date"}</label>
          <input class="text-input" type="date" id="cd-date">
          <label class="field-label2" style="margin-top:12px">Subject / title</label><input class="text-input" id="cd-title" placeholder="e.g. Database Systems final">
          <div class="row-gap"><button type="button" class="btn-soft solid" id="cd-gen">Make my plan ✨</button></div></div><div id="cd-out"></div>`;
        $("cd-gen").addEventListener("click", () => {
          const v = $("cd-date").value; if (!v) return showToast("Pick a date first");
          const days = Math.ceil((new Date(v + "T23:59:59") - new Date()) / 86400000);
          const title = $("cd-title").value.trim() || "Your goal";
          if (days < 0) { $("cd-out").innerHTML = `<div class="calc-result">That date has passed — pick the next one 💪</div>`; return; }
          const steps = id === "presentation"
            ? ["Outline + story arc", "Build slides", "Add visuals & examples", "Rehearse out loud", "Final polish + backup copy"]
            : id === "assignment"
            ? ["Understand requirements + research", "Outline / design", "First draft / build", "Review against rubric", "Final polish + submit early"]
            : ["Cover remaining syllabus topics", "Topic-wise MCQs + weak areas", "Timed mock exam", "Flashcard revision sprint", "Light revision + rest"];
          const per = Math.max(1, Math.floor(days / steps.length));
          $("cd-out").innerHTML = `<div class="calc-result">${esc(title)}: ${days} day${days === 1 ? "" : "s"} left ⏳</div>` +
            steps.map((s, i) => `<div class="list-card"><h3>${i + 1}. ${esc(s)}</h3><p>Days ${i * per + 1}–${i === steps.length - 1 ? days : (i + 1) * per}</p></div>`).join("");
          addTask(title + " (" + v + ")", ""); showToast("Plan made + task added ✅");
        });
      } else if (id === "timetable") {
        const p = profile();
        const subs = p ? [...(p.subjects || []), ...((p.custom || []).map((c) => c.name))] : [];
        body.innerHTML = `<div class="list-card"><label class="field-label2">Subjects (comma separated)</label>
          <textarea class="text-input" id="tt-subs" placeholder="DBMS, OS, Networks…">${esc(subs.join(", "))}</textarea>
          <label class="field-label2" style="margin-top:12px">Study hours per day</label>
          <input class="text-input" id="tt-hours" inputmode="decimal" value="3">
          <div class="row-gap"><button type="button" class="btn-soft solid" id="tt-gen">Generate week 📅</button></div></div><div id="tt-out"></div>`;
        $("tt-gen").addEventListener("click", () => {
          const list = $("tt-subs").value.split(",").map((s) => s.trim()).filter(Boolean);
          const hours = parseFloat($("tt-hours").value);
          if (!list.length || !isFinite(hours) || hours <= 0) return showToast("Add subjects and valid hours");
          const days = ["Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"];
          const perDay = Math.max(1, Math.round(hours));
          $("tt-out").innerHTML = days.map((d, di) => {
            const slots = Array.from({ length: perDay }, (_, i) => list[(di * perDay + i) % list.length]);
            return `<div class="list-card"><h3>${d}</h3><p>${slots.map((s, i) => `Hour ${i + 1}: ${esc(s)}`).join(" · ")}</p></div>`;
          }).join("");
        });
      } else {
        const content = {
          snippets: [["Java: read file lines", "Files.readAllLines(Path.of(\"data.txt\"))"], ["SQL: top 5 by score", "SELECT * FROM students ORDER BY score DESC LIMIT 5;"],
            ["JS: fetch JSON", "const r = await fetch(url); const data = await r.json();"], ["Python: list comprehension", "squares = [x*x for x in range(10)]"],
            ["Git: undo last commit (keep changes)", "git reset --soft HEAD~1"]],
          projects: [["Beginner CS", "To-do app with local storage; weather app using a public API"], ["Intermediate CS", "Chat app with auth; e-commerce catalogue with cart"],
            ["Advanced CS", "AI study assistant; real-time collaboration board"], ["BBA", "Break-even dashboard for a small business; marketing campaign tracker; inventory + sales report generator"]],
          roadmaps: [["Frontend", "HTML → CSS → JavaScript → React → TypeScript → testing"], ["Backend", "One language deeply → SQL → REST APIs → auth → caching → deployment"],
            ["Data", "Excel → SQL → Python/pandas → visualisation → statistics"], ["Finance", "Accounting basics → financial statements → ratios → valuation → modelling"]]
        }[id] || [];
        body.innerHTML = content.map(([t, d]) => `<div class="list-card"><h3>${esc(t)}</h3><p style="white-space:pre-wrap">${esc(d)}</p></div>`).join("");
      }
    });
  }
  function viewToolkit(body) {
    const items = [
      ...Object.entries(CALCS).map(([id, c]) => [c.title, "Calculator", () => viewCalculator(id)]),
      ["⏱️ Pomodoro Sprint Timer", "25-minute focus sessions", () => openFeature("Sprint Timer", "Pomodoro focus sessions", viewTimer)],
      ["🧠 DSA Topic Checklist", "Track DSA topics", () => viewChecklist("dsa", "🧠 DSA Topic Checklist")],
      ["💻 Code Snippet Library", "Everyday snippets", () => viewTemplate("snippets")],
      ["💡 Project Idea Library", "CS + BBA ideas", () => viewTemplate("projects")],
      ["🗺️ Programming Roadmaps", "What to learn, in order", () => viewTemplate("roadmaps")],
      ["🧩 SWOT Analysis", "Fill & save", () => viewTemplate("swot")],
      ["🎨 Business Model Canvas", "Nine blocks, saved", () => viewTemplate("bmc")],
      ["📝 Citation Generator", "APA-style reference", () => viewTemplate("citation")],
      ["🗓️ Assignment Planner", "Plan backwards", () => viewTemplate("assignment")],
      ["🎤 Presentation Planner", "Slides & timing", () => viewTemplate("presentation")],
      ["⏳ Exam Countdown", "Days left + revision split", () => viewTemplate("countdown")],
      ["📅 Study Timetable", "Weekly plan from subjects", () => viewTemplate("timetable")]
    ];
    body.innerHTML = `<input class="search-input" id="tk-search" placeholder="🔍 Search tools…"><div id="tk-list" style="display:flex;flex-direction:column;gap:9px"></div>`;
    function render() {
      const q = $("tk-search").value.trim().toLowerCase();
      const list = items.filter(([t]) => !q || t.toLowerCase().includes(q));
      $("tk-list").innerHTML = list.map(([t, d], i) =>
        `<button type="button" class="subject-row" data-tool="${items.indexOf(list[i])}" style="text-align:left;font:inherit;color:inherit">
         <span class="grow"><b>${esc(t)}</b><small>${esc(d)}</small></span><span>›</span></button>`).join("") || empty("🔍", "No tools match.");
      $("tk-list").querySelectorAll("[data-tool]").forEach((b) => b.addEventListener("click", () => items[+b.dataset.tool][2]()));
    }
    render(); $("tk-search").addEventListener("input", render);
  }

  /* ---------- Exam Prep / Quiz ---------- */
  function allQuestions() { return D.questions.concat(store.get("customQuestions", [])); }
  function viewExam(body) {
    const history = store.get("quizHistory", []);
    const subjects = [...new Set(allQuestions().map((q) => q.subject))].sort();
    const weak = {};
    history.forEach((h) => (h.wrongSubjects || []).forEach((s) => weak[s] = (weak[s] || 0) + 1));
    const weakList = Object.entries(weak).sort((a, b) => b[1] - a[1]).slice(0, 3);
    body.innerHTML = `
      <div class="stat-grid">
        <div class="stat-card"><div class="num">${allQuestions().length}</div><div class="lbl">Questions</div></div>
        <div class="stat-card"><div class="num">${history.length}</div><div class="lbl">Attempts</div></div>
        <div class="stat-card"><div class="num">${history.length ? Math.round(history.reduce((a, h) => a + h.percent, 0) / history.length) + "%" : "—"}</div><div class="lbl">Avg score</div></div>
        <div class="stat-card"><div class="num">${weakList.length ? esc(weakList[0][0].split(" ")[0]) : "—"}</div><div class="lbl">Weakest area</div></div>
      </div>
      ${weakList.length ? `<div class="list-card"><h3>🎯 Focus next</h3><p>${weakList.map(([s, n]) => `${esc(s)} (${n} missed)`).join(" · ")}</p></div>` : ""}
      <div class="row-gap" style="margin:0">
        <button type="button" class="btn-soft solid" id="ex-mixed">🔀 Mixed quiz (10)</button>
        <button type="button" class="btn-soft pink" id="ex-mock">⏱️ Timed mock (10 · 10 min)</button>
        <button type="button" class="btn-soft amber" id="ex-add">➕ Add question</button>
      </div>
      <h2 class="section-heading">Subject quizzes</h2>
      ${subjects.map((s) => `<button type="button" class="subject-row" data-ex-subject="${esc(s)}" style="text-align:left;font:inherit;color:inherit">
        <span>📝</span><span class="grow"><b>${esc(s)}</b><small>${allQuestions().filter((q) => q.subject === s).length} questions</small></span><span>›</span></button>`).join("")}
      ${history.length ? `<h2 class="section-heading">Recent attempts</h2>` + history.slice(0, 5).map((h) =>
        `<div class="list-card"><h3>${esc(h.title)} — ${h.score}/${h.total} (${h.percent}%)</h3><p>${esc(h.date)}</p></div>`).join("") : ""}`;
    const shuffle = (a) => a.map((x) => [Math.random(), x]).sort((x, y) => x[0] - y[0]).map((x) => x[1]);
    $("ex-mixed").addEventListener("click", () => startQuiz(shuffle(allQuestions()).slice(0, 10), "Mixed quiz", false));
    $("ex-mock").addEventListener("click", () => startQuiz(shuffle(allQuestions()).slice(0, 10), "Timed mock exam", true));
    $("ex-add").addEventListener("click", viewAddQuestion);
    body.querySelectorAll("[data-ex-subject]").forEach((b) => b.addEventListener("click", () =>
      startQuiz(allQuestions().filter((q) => q.subject === b.dataset.exSubject), b.dataset.exSubject + " quiz", false)));
  }
  function viewAddQuestion() {
    openFeature("➕ Add your question", "Saved on this device, joins your quizzes", (body) => {
      body.innerHTML = `<div class="list-card">
        ${[["subject", "Subject"], ["topic", "Topic"], ["question", "Question"], ["o0", "Option A"], ["o1", "Option B"], ["o2", "Option C"], ["o3", "Option D"], ["explanation", "Explanation"]]
          .map(([k, l], i) => `<label class="field-label2" ${i ? 'style="margin-top:12px"' : ""}>${l}</label><input class="text-input" id="aq-${k}">`).join("")}
        <label class="field-label2" style="margin-top:12px">Correct option</label>
        <select class="text-input" id="aq-correct"><option value="0">A</option><option value="1">B</option><option value="2">C</option><option value="3">D</option></select>
        <div class="row-gap"><button type="button" class="btn-soft solid" id="aq-save">Save question</button></div></div>`;
      $("aq-save").addEventListener("click", () => {
        const g = (k) => $("aq-" + k).value.trim();
        if (!g("subject") || !g("question") || !g("o0") || !g("o1") || !g("o2") || !g("o3"))
          return showToast("Fill subject, question and all 4 options");
        const custom = store.get("customQuestions", []);
        custom.push({ degree: (profile() || {}).degree || "CS", subject: g("subject"), topic: g("topic") || "Custom",
          question: g("question"), options: [g("o0"), g("o1"), g("o2"), g("o3")],
          correctIndex: parseInt($("aq-correct").value, 10), explanation: g("explanation") || "Your own question." });
        store.set("customQuestions", custom); showToast("Question added 📝"); goBack();
      });
    });
  }
  let quizTimer = null;
  function startQuiz(questions, title, timed) {
    if (!questions.length) return showToast("No questions available");
    let idx = 0, score = 0, answered = false;
    const wrongSubjects = [];
    let secondsLeft = timed ? questions.length * 60 : 0;
    openFeature(title, timed ? "Timed mock — good luck! 🍀" : "Tap an answer to see the explanation", (body) => {
      function render() {
        answered = false;
        const q = questions[idx];
        body.innerHTML = `
          <div class="progress-track"><div class="progress-fill" style="width:${idx / questions.length * 100}%"></div></div>
          <p style="font-size:13px;color:var(--text-secondary);font-weight:700">Question ${idx + 1} of ${questions.length} · ${esc(q.subject)} · ${esc(q.topic)}
          ${timed ? ` · ⏱️ <span id="quiz-clock">${Math.floor(secondsLeft / 60)}:${String(secondsLeft % 60).padStart(2, "0")}</span>` : ""}</p>
          <div class="list-card"><h3 style="font-size:16.5px">${esc(q.question)}</h3></div>
          ${q.options.map((o, i) => `<button type="button" class="opt-btn" data-opt="${i}">${"ABCD"[i]}. ${esc(o)}</button>`).join("")}
          <div id="quiz-feedback"></div>`;
        body.querySelectorAll("[data-opt]").forEach((b) => b.addEventListener("click", () => {
          if (answered) return; answered = true;
          const pick = parseInt(b.dataset.opt, 10), correct = pick === q.correctIndex;
          if (correct) score++; else wrongSubjects.push(q.subject);
          body.querySelectorAll("[data-opt]").forEach((x) => {
            if (+x.dataset.opt === q.correctIndex) x.classList.add("correct");
            else if (+x.dataset.opt === pick) x.classList.add("wrong");
          });
          $("quiz-feedback").innerHTML = `<div class="list-card"><h3>${correct ? "✅ Correct!" : "❌ Not quite"}</h3>
            <p>${esc(q.explanation)}</p>
            <div class="row-gap"><button type="button" class="btn-soft solid" id="quiz-next">${idx + 1 === questions.length ? "See results 🏁" : "Next →"}</button>
            <button type="button" class="btn-soft pink" id="quiz-flash">🃏 Flashcard this</button></div></div>`;
          $("quiz-next").addEventListener("click", () => { idx++; idx < questions.length ? render() : finish(); });
          $("quiz-flash").addEventListener("click", () => { addFlashcard(q.question, q.options[q.correctIndex] + " — " + q.explanation, q.subject); showToast("Flashcard created 🃏"); });
        }));
      }
      function finish() {
        clearInterval(quizTimer); quizTimer = null;
        const percent = Math.round(score / questions.length * 100);
        const history = store.get("quizHistory", []);
        history.unshift({ title, score, total: questions.length, percent, wrongSubjects,
          date: new Date().toLocaleDateString() });
        store.set("quizHistory", history.slice(0, 30)); logActivity();
        const weak = [...new Set(wrongSubjects)];
        body.innerHTML = `<div class="empty"><span class="big">${percent >= 80 ? "🏆" : percent >= 50 ? "💪" : "🌱"}</span>
          <b style="font-size:22px;color:var(--text-primary)">${score}/${questions.length} · ${percent}%</b><br>
          ${weak.length ? "Revise next: " + esc(weak.join(", ")) : "Perfect run — nothing missed! 🎉"}</div>
          <div class="center-row"><button type="button" class="btn-soft solid" id="quiz-again">Try again</button>
          <button type="button" class="btn-soft" id="quiz-home">Exam Prep</button></div>`;
        $("quiz-again").addEventListener("click", () => startQuiz(questions, title, timed));
        $("quiz-home").addEventListener("click", goBack);
      }
      clearInterval(quizTimer);
      if (timed) quizTimer = setInterval(() => {
        secondsLeft--;
        const clock = $("quiz-clock");
        if (clock) clock.textContent = Math.floor(Math.max(0, secondsLeft) / 60) + ":" + String(Math.max(0, secondsLeft) % 60).padStart(2, "0");
        if (secondsLeft <= 0) { showToast("Time's up ⏰"); finish(); }
      }, 1000);
      render();
    });
  }

  /* ---------- Flashcards (SM-2 style, mirrors SpacedRepetition.java) ---------- */
  function sm2(card, quality) {
    let ease = card.ease + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02));
    if (ease < 1.3) ease = 1.3;
    if (quality < 3) return { ease, reps: 0, interval: 1 };
    const reps = card.reps + 1;
    const interval = reps === 1 ? 1 : reps === 2 ? 6 : Math.max(1, Math.round(card.interval * ease));
    return { ease, reps, interval };
  }
  const mastery = (c) => c.reps <= 0 ? 0 : Math.min(100, Math.min(60, c.reps * 12) + Math.min(40, c.interval));
  function viewFlashcards(body) {
    let cards = store.get("flashcards", []);
    const due = cards.filter((c) => c.due <= Date.now());
    let queue = due.slice(), flipped = false;
    body.innerHTML = `
      <div class="stat-grid">
        <div class="stat-card"><div class="num">${cards.length}</div><div class="lbl">Total cards</div></div>
        <div class="stat-card"><div class="num">${due.length}</div><div class="lbl">Due now</div></div>
      </div>
      <div id="fc-stage"></div>
      <div class="list-card"><h3>➕ New flashcard</h3>
        <input class="text-input" id="fc-front" placeholder="Front (question)" style="margin-top:8px">
        <input class="text-input" id="fc-back" placeholder="Back (answer)" style="margin-top:8px">
        <input class="text-input" id="fc-subject" placeholder="Subject (optional)" style="margin-top:8px">
        <div class="row-gap"><button type="button" class="btn-soft solid" id="fc-add">Add card</button></div></div>
      <h2 class="section-heading">All cards</h2><div id="fc-all" style="display:flex;flex-direction:column;gap:9px"></div>`;
    function save() { store.set("flashcards", cards); }
    function renderStage() {
      const stage = $("fc-stage");
      if (!queue.length) {
        stage.innerHTML = empty("🎉", cards.length ? "All caught up! No cards due right now." : "No flashcards yet — create your first one below, or from a subject/video/quiz.");
        return;
      }
      const c = queue[0]; flipped = false;
      stage.innerHTML = `<p style="font-size:13px;color:var(--text-secondary);font-weight:700">${queue.length} due · mastery ${mastery(c)}%${c.subject ? " · " + esc(c.subject) : ""}</p>
        <div class="flash-wrap"><div class="flash-card" id="fc-card">
          <div class="flash-face flash-front"><div class="q">${esc(c.front)}</div><div class="hint">tap to flip ✨</div></div>
          <div class="flash-face flash-back"><div class="q">${esc(c.back || "(no answer yet — edit by deleting & recreating)")}</div><div class="hint">how well did you recall?</div></div>
        </div></div>
        <div class="center-row" id="fc-grade" style="visibility:hidden">
          <button type="button" class="btn-soft pink" data-grade="2">😖 Hard</button>
          <button type="button" class="btn-soft" data-grade="4">🙂 Good</button>
          <button type="button" class="btn-soft amber" data-grade="5">😎 Easy</button>
        </div>`;
      $("fc-card").addEventListener("click", () => {
        flipped = !flipped;
        $("fc-card").classList.toggle("flipped", flipped);
        $("fc-grade").style.visibility = flipped ? "visible" : "hidden";
      });
      stage.querySelectorAll("[data-grade]").forEach((b) => b.addEventListener("click", () => {
        const r = sm2(c, parseInt(b.dataset.grade, 10));
        Object.assign(c, r, { due: Date.now() + r.interval * 86400000 });
        save(); logActivity(); queue.shift(); renderStage(); renderAll();
        showToast("Next review in " + r.interval + " day" + (r.interval === 1 ? "" : "s") + " 🃏");
      }));
    }
    function renderAll() {
      $("fc-all").innerHTML = cards.length ? cards.map((c) =>
        `<div class="subject-row"><span>🃏</span><span class="grow"><b>${esc(c.front)}</b>
         <small>${esc(c.subject || "General")} · mastery ${mastery(c)}% · ${c.due <= Date.now() ? "due now" : "due " + new Date(c.due).toLocaleDateString()}</small></span>
         <button type="button" class="icon-btn" data-del-card="${c.id}" aria-label="Delete">🗑️</button></div>`).join("")
        : empty("🃏", "Your deck is empty.");
      $("fc-all").querySelectorAll("[data-del-card]").forEach((b) => b.addEventListener("click", () => {
        cards = cards.filter((c) => c.id !== +b.dataset.delCard);
        queue = queue.filter((c) => c.id !== +b.dataset.delCard);
        save(); renderStage(); renderAll();
      }));
    }
    renderStage(); renderAll();
    $("fc-add").addEventListener("click", () => {
      const front = $("fc-front").value.trim(), back = $("fc-back").value.trim();
      if (!front) return showToast("Front of the card can't be empty");
      addFlashcard(front, back, $("fc-subject").value.trim());
      cards = store.get("flashcards", []);
      queue = cards.filter((c) => c.due <= Date.now());
      $("fc-front").value = $("fc-back").value = $("fc-subject").value = "";
      renderStage(); renderAll(); showToast("Card added 🃏");
    });
  }

  /* ---------- Career Center ---------- */
  function viewRoadmap(title) {
    const r = D.roadmaps.find((x) => x.title === title);
    if (!r) return;
    const sec = (label, val) => val ? `<div class="roadmap-sec"><b>${label}</b><p>${esc(val)}</p></div>` : "";
    openFeature("🚀 " + r.title, r.degree + " career roadmap — guidance, no job promises", (body) => {
      body.innerHTML = `<div class="list-card">
        ${sec("🛠️ Required skills", r.skills)}${sec("🎓 Recommended courses", r.courses)}
        ${sec("💼 Projects & experience", r.projects)}${sec("🖼️ Portfolio", r.portfolio)}
        ${sec("🎤 Interview prep", r.interview)}${sec("🧰 Tools", r.tools)}${sec("🏁 Milestones", r.milestones)}
        <div class="row-gap"><button type="button" class="btn-soft amber" id="rm-task">✅ Add milestone task</button></div></div>`;
      $("rm-task").addEventListener("click", () => { addTask(r.title + " roadmap: next milestone", "Career"); showToast("Task added ✅"); });
    });
  }
  function viewCareer(body) {
    let degree = (profile() || {}).degree || "CS";
    body.innerHTML = `<div>${chipRow(["CS", "BBA"], degree, "cdeg")}</div>
      <div id="car-list" style="display:flex;flex-direction:column;gap:9px"></div>
      <h2 class="section-heading">Your toolkit</h2>
      <div class="row-gap" style="margin:0">
        <button type="button" class="btn-soft solid" id="car-tracker">📌 Application tracker</button>
        <button type="button" class="btn-soft" id="car-cv">📄 CV builder</button>
        <button type="button" class="btn-soft pink" id="car-li">LinkedIn checklist</button>
        <button type="button" class="btn-soft amber" id="car-pf">Portfolio checklist</button>
        <button type="button" class="btn-soft" id="car-iv">Interview checklist</button>
      </div>`;
    function render() {
      $("car-list").innerHTML = D.roadmaps.filter((r) => r.degree === degree).map((r) =>
        `<button type="button" class="subject-row" data-roadmap="${esc(r.title)}" style="text-align:left;font:inherit;color:inherit">
         <span>🚀</span><span class="grow"><b>${esc(r.title)}</b><small>${esc(r.skills.split(",").slice(0, 3).join(" · "))}…</small></span><span>›</span></button>`).join("");
      $("car-list").querySelectorAll("[data-roadmap]").forEach((b) => b.addEventListener("click", () => viewRoadmap(b.dataset.roadmap)));
    }
    render();
    body.querySelectorAll("[data-cdeg]").forEach((b) => b.addEventListener("click", () => { degree = b.dataset.cdeg;
      body.querySelectorAll("[data-cdeg]").forEach((x) => x.classList.toggle("on", x === b)); render(); }));
    $("car-tracker").addEventListener("click", viewTracker);
    $("car-cv").addEventListener("click", viewCvBuilder);
    $("car-li").addEventListener("click", () => viewChecklist("linkedin", "🔗 LinkedIn Checklist"));
    $("car-pf").addEventListener("click", () => viewChecklist("portfolio", "🖼️ Portfolio Checklist"));
    $("car-iv").addEventListener("click", () => viewChecklist("interview", "🎤 Interview Checklist"));
  }
  function viewTracker() {
    openFeature("📌 Application Tracker", "Internships, jobs & certifications", (body) => {
      let apps = store.get("applications", []);
      body.innerHTML = `<div class="list-card"><h3>➕ Track an application</h3>
        <input class="text-input" id="ap-title" placeholder="Role / programme" style="margin-top:8px">
        <input class="text-input" id="ap-org" placeholder="Organisation" style="margin-top:8px">
        <select class="text-input" id="ap-status" style="margin-top:8px">
          ${["Wishlist", "Applied", "Interview", "Offer", "Rejected"].map((s) => `<option>${s}</option>`).join("")}</select>
        <div class="row-gap"><button type="button" class="btn-soft solid" id="ap-add">Add</button></div></div>
        <div id="ap-list" style="display:flex;flex-direction:column;gap:9px"></div>`;
      function render() {
        $("ap-list").innerHTML = apps.length ? apps.map((a) =>
          `<div class="list-card"><h3>${esc(a.title)}</h3><p>${esc(a.org)} · added ${esc(a.date)}</p>
           <div class="row-gap"><span class="tag">${esc(a.status)}</span>
           <button type="button" class="btn-soft amber" data-advance="${a.id}">Advance →</button>
           <button type="button" class="btn-soft pink" data-del-app="${a.id}">Delete</button></div></div>`).join("")
          : empty("📌", "Nothing tracked yet — add your first internship or job application.");
        $("ap-list").querySelectorAll("[data-advance]").forEach((b) => b.addEventListener("click", () => {
          const order = ["Wishlist", "Applied", "Interview", "Offer"];
          const a = apps.find((x) => x.id === +b.dataset.advance);
          const i = order.indexOf(a.status);
          if (i >= 0 && i < order.length - 1) a.status = order[i + 1];
          store.set("applications", apps); render();
        }));
        $("ap-list").querySelectorAll("[data-del-app]").forEach((b) => b.addEventListener("click", () => {
          apps = apps.filter((x) => x.id !== +b.dataset.delApp); store.set("applications", apps); render();
        }));
      }
      render();
      $("ap-add").addEventListener("click", () => {
        const title = $("ap-title").value.trim();
        if (!title) return showToast("Give it a title first");
        apps.unshift({ id: Date.now(), title, org: $("ap-org").value.trim() || "—",
          status: $("ap-status").value, date: new Date().toLocaleDateString() });
        store.set("applications", apps); $("ap-title").value = $("ap-org").value = ""; render();
      });
    });
  }
  function viewCvBuilder() {
    const p = profile() || {};
    const saved = store.get("cv", {});
    openFeature("📄 CV Builder", "Prefilled from your profile — edit, copy, share", (body) => {
      const fields = [["name", "Full name", UserManager.getLoggedInUserName()], ["email", "Email", UserManager.getLoggedInUserEmail()],
        ["headline", "Headline", p.degree ? p.degree + " student" + (p.university ? " · " + p.university : "") : ""],
        ["education", "Education", p.degree ? `BS ${p.degree === "CS" ? "Computer Science" : "Business Administration"}${p.university ? ", " + p.university : ""} — Semester ${p.semester || ""}` : ""],
        ["skills", "Skills (comma separated)", ""], ["projects", "Projects (one per line)", ""], ["experience", "Experience", ""]];
      body.innerHTML = `<div class="list-card">${fields.map(([k, l, def], i) =>
        `<label class="field-label2" ${i ? 'style="margin-top:12px"' : ""}>${l}</label>
         ${k === "projects" || k === "experience" ? `<textarea class="text-input" id="cv-${k}">${esc(saved[k] != null ? saved[k] : def)}</textarea>`
           : `<input class="text-input" id="cv-${k}" value="${esc(saved[k] != null ? saved[k] : def)}">`}`).join("")}
        <div class="row-gap"><button type="button" class="btn-soft solid" id="cv-gen">Generate CV ✨</button></div></div>
        <div id="cv-out"></div>`;
      $("cv-gen").addEventListener("click", () => {
        const g = {}; fields.forEach(([k]) => g[k] = $("cv-" + k).value.trim());
        store.set("cv", g);
        const text = [g.name, g.headline, g.email, "", "EDUCATION", g.education, "", "SKILLS", g.skills, "",
          "PROJECTS", g.projects, "", "EXPERIENCE", g.experience].filter((x) => x !== undefined).join("\n");
        $("cv-out").innerHTML = `<div class="calc-result" style="white-space:pre-wrap;font-weight:500;font-size:14px">${esc(text)}</div>
          <div class="row-gap"><button type="button" class="btn-soft amber" id="cv-copy">Copy CV 📋</button></div>`;
        $("cv-copy").addEventListener("click", () => { navigator.clipboard && navigator.clipboard.writeText(text); showToast("CV copied 📋"); });
      });
    });
  }

  /* ---------- Sprint Timer ---------- */
  let timerTick = null, timerState = null;
  function stopTimerTick() { if (timerTick) { clearInterval(timerTick); timerTick = null; } }
  function viewTimer(body) {
    const modes = [["Focus 25", 25 * 60], ["Focus 50", 50 * 60], ["Break 5", 5 * 60], ["Break 15", 15 * 60]];
    if (!timerState) timerState = { total: 25 * 60, left: 25 * 60, running: false, label: "Focus 25" };
    body.innerHTML = `
      <div class="chip-row" style="justify-content:center">${modes.map(([l]) =>
        `<button type="button" class="chip ${timerState.label === l ? "on" : ""}" data-mode="${l}">${l}</button>`).join("")}</div>
      <div class="timer-ring">
        <svg width="230" height="230" viewBox="0 0 230 230">
          <circle cx="115" cy="115" r="104" fill="none" stroke="var(--primary-light)" stroke-width="13"/>
          <circle id="timer-arc" cx="115" cy="115" r="104" fill="none" stroke="url(#tgrad)" stroke-width="13" stroke-linecap="round"
            stroke-dasharray="${2 * Math.PI * 104}" stroke-dashoffset="0"/>
          <defs><linearGradient id="tgrad" x1="0" y1="0" x2="1" y2="1">
            <stop offset="0%" stop-color="#241B4D"/><stop offset="100%" stop-color="#FF7A66"/></linearGradient></defs>
        </svg>
        <div class="timer-time"><span id="timer-clock">25:00</span><small id="timer-label">${esc(timerState.label)}</small></div>
      </div>
      <div class="center-row">
        <button type="button" class="btn-soft solid" id="timer-toggle" style="padding:13px 30px;font-size:15px">▶ Start</button>
        <button type="button" class="btn-soft" id="timer-reset" style="padding:13px 22px;font-size:15px">↺ Reset</button>
      </div>
      <p class="dash-foot">Completed focus sessions today: <b id="timer-count">${store.get("timerSessions", {})[new Date().toISOString().slice(0, 10)] || 0}</b></p>`;
    const C = 2 * Math.PI * 104;
    function paint() {
      const m = Math.floor(timerState.left / 60), s = timerState.left % 60;
      $("timer-clock").textContent = m + ":" + String(s).padStart(2, "0");
      $("timer-arc").style.strokeDashoffset = String(C * (1 - timerState.left / timerState.total));
      $("timer-toggle").textContent = timerState.running ? "⏸ Pause" : "▶ Start";
      $("timer-label").textContent = timerState.label;
    }
    function tick() {
      timerState.left--;
      if (timerState.left <= 0) {
        timerState.left = 0; timerState.running = false; stopTimerTick();
        if (timerState.label.startsWith("Focus")) {
          const sessions = store.get("timerSessions", {});
          const today = new Date().toISOString().slice(0, 10);
          sessions[today] = (sessions[today] || 0) + 1; store.set("timerSessions", sessions);
          const el = $("timer-count"); if (el) el.textContent = sessions[today];
        }
        logActivity(); showToast("Sprint complete! 🎉 Take a breather.");
        if (navigator.vibrate) navigator.vibrate([200, 100, 200]);
      }
      paint();
    }
    paint();
    if (timerState.running && !timerTick) timerTick = setInterval(tick, 1000);
    $("timer-toggle").addEventListener("click", () => {
      timerState.running = !timerState.running;
      if (timerState.running) { if (timerState.left <= 0) timerState.left = timerState.total; timerTick = setInterval(tick, 1000); }
      else stopTimerTick();
      paint();
    });
    $("timer-reset").addEventListener("click", () => {
      timerState.running = false; stopTimerTick(); timerState.left = timerState.total; paint();
    });
    body.querySelectorAll("[data-mode]").forEach((b) => b.addEventListener("click", () => {
      const mode = modes.find(([l]) => l === b.dataset.mode);
      timerState = { total: mode[1], left: mode[1], running: false, label: mode[0] };
      stopTimerTick();
      body.querySelectorAll("[data-mode]").forEach((x) => x.classList.toggle("on", x === b));
      paint();
    }));
  }

  /* ---------- Tasks / Notes / Analytics ---------- */
  function viewTasks(body) {
    let tasks = store.get("tasks", []);
    body.innerHTML = `<div class="list-card"><h3>➕ New task</h3>
      <input class="text-input" id="tk-title" placeholder="What needs doing?" style="margin-top:8px">
      <input class="text-input" id="tk-subject" placeholder="Subject (optional)" style="margin-top:8px">
      <div class="row-gap"><button type="button" class="btn-soft solid" id="tk-add">Add task</button></div></div>
      <div id="tk-list" style="display:flex;flex-direction:column;gap:9px"></div>`;
    function render() {
      $("tk-list").innerHTML = tasks.length ? tasks.map((t) =>
        `<div class="subject-row task-row"><input type="checkbox" data-task="${t.id}" ${t.done ? "checked" : ""}>
         <span class="grow"><b class="${t.done ? "done" : ""}">${esc(t.title)}</b>
         ${t.subject ? `<small>${esc(t.subject)}</small>` : ""}</span>
         <button type="button" class="icon-btn" data-del-task="${t.id}" aria-label="Delete">🗑️</button></div>`).join("")
        : empty("✅", "No tasks yet — add one above, or from a subject/video.");
      $("tk-list").querySelectorAll("[data-task]").forEach((cb) => cb.addEventListener("change", () => {
        const t = tasks.find((x) => x.id === +cb.dataset.task);
        t.done = cb.checked; store.set("tasks", tasks); if (cb.checked) logActivity(); render();
      }));
      $("tk-list").querySelectorAll("[data-del-task]").forEach((b) => b.addEventListener("click", () => {
        tasks = tasks.filter((x) => x.id !== +b.dataset.delTask); store.set("tasks", tasks); render();
      }));
    }
    render();
    $("tk-add").addEventListener("click", () => {
      const title = $("tk-title").value.trim();
      if (!title) return showToast("Give the task a title");
      addTask(title, $("tk-subject").value.trim());
      tasks = store.get("tasks", []); $("tk-title").value = $("tk-subject").value = ""; render();
    });
  }
  function viewNotes(body) {
    let notes = store.get("notes", []);
    body.innerHTML = `<div class="list-card"><h3>➕ New note</h3>
      <input class="text-input" id="nt-title" placeholder="Title" style="margin-top:8px">
      <textarea class="text-input" id="nt-body" placeholder="Quick summary, formulas, key points…" style="margin-top:8px"></textarea>
      <div class="row-gap"><button type="button" class="btn-soft solid" id="nt-add">Save note</button></div></div>
      <input class="search-input" id="nt-search" placeholder="🔍 Search notes…">
      <div id="nt-list" style="display:flex;flex-direction:column;gap:12px"></div>`;
    function render() {
      const q = $("nt-search").value.trim().toLowerCase();
      const list = notes.filter((n) => !q || (n.title + n.body).toLowerCase().includes(q));
      $("nt-list").innerHTML = list.length ? list.map((n) =>
        `<div class="list-card"><h3>${esc(n.title)}</h3><p style="white-space:pre-wrap">${esc(n.body)}</p>
         <div class="row-gap"><span class="tag">${esc(n.date)}</span>
         <button type="button" class="btn-soft pink" data-note-flash="${n.id}">🃏 Flashcard</button>
         <button type="button" class="btn-soft" data-del-note="${n.id}">Delete</button></div></div>`).join("")
        : empty("🗒️", "No notes yet — jot your first summary above.");
      $("nt-list").querySelectorAll("[data-del-note]").forEach((b) => b.addEventListener("click", () => {
        notes = notes.filter((n) => n.id !== +b.dataset.delNote); store.set("notes", notes); render();
      }));
      $("nt-list").querySelectorAll("[data-note-flash]").forEach((b) => b.addEventListener("click", () => {
        const n = notes.find((x) => x.id === +b.dataset.noteFlash);
        addFlashcard(n.title + " — key points?", n.body, ""); showToast("Flashcard created from note 🃏");
      }));
    }
    render();
    $("nt-search").addEventListener("input", render);
    $("nt-add").addEventListener("click", () => {
      const title = $("nt-title").value.trim();
      if (!title) return showToast("Give the note a title");
      notes.unshift({ id: Date.now(), title, body: $("nt-body").value.trim(), date: new Date().toLocaleDateString() });
      store.set("notes", notes); logActivity();
      $("nt-title").value = $("nt-body").value = ""; render();
    });
  }
  function viewAnalytics(body) {
    const tasks = store.get("tasks", []), cards = store.get("flashcards", []),
      hist = store.get("quizHistory", []), sessions = store.get("timerSessions", {});
    const today = new Date().toISOString().slice(0, 10);
    const stats = [
      ["🔥 " + streak(), "Day streak"], ["⏱️ " + (sessions[today] || 0), "Focus sessions today"],
      ["✅ " + tasks.filter((t) => t.done).length + "/" + tasks.length, "Tasks done"],
      ["🃏 " + cards.filter((c) => c.due <= Date.now()).length, "Flashcards due"],
      ["📝 " + (hist.length ? Math.round(hist.reduce((a, h) => a + h.percent, 0) / hist.length) + "%" : "—"), "Avg quiz score"],
      ["🔖 " + bookmarks().length, "Bookmarks"]
    ];
    body.innerHTML = `<div class="stat-grid">${stats.map(([n, l]) =>
      `<div class="stat-card"><div class="num">${esc(n)}</div><div class="lbl">${esc(l)}</div></div>`).join("")}</div>
      <div class="list-card"><h3>Keep the sprint going 🚀</h3>
      <p>Streaks grow when you study, quiz, review flashcards or finish a focus session each day.</p>
      <div class="row-gap"><button type="button" class="btn-soft solid" data-go="timer">Start a sprint</button>
      <button type="button" class="btn-soft pink" data-go="flashcards">Review cards</button>
      <button type="button" class="btn-soft amber" data-go="exam">Take a quiz</button></div></div>`;
    body.querySelectorAll("[data-go]").forEach((b) => b.addEventListener("click", () => navigate(b.dataset.go)));
  }

  /* ---------- routing ---------- */
  const ROUTES = {
    academic: ["🎓 Academic Profile", "Degree, semester & subjects", viewAcademic],
    library: ["📚 Academic Library", "Degree → semester → subject → verified resources", viewLibrary],
    gatesmashers: ["💻 Gate Smashers", "Verified CS playlists by subject", viewGate],
    teachers: ["🧑‍🏫 Teacher Directory", "Channels worth following, CS + BBA", viewTeachers],
    videos: ["▶️ Video Learning", "Watch verified playlists inside StudySprint", viewVideos],
    courses: ["🆓 Free Courses", "Verified free learning, honest cost labels", viewCourses],
    bookmarks: ["🔖 Bookmarks", "Saved resources & recently watched", viewBookmarks],
    search: ["🔍 Global Search", "Everything in StudySprint, one search", viewSearch],
    toolkit: ["🧰 Student Toolkit", "Calculators, templates & checklists", viewToolkit],
    exam: ["📝 Exam Preparation", "MCQs, timed mocks & weak-topic tracking", viewExam],
    flashcards: ["🃏 Flashcards", "Spaced repetition revision", viewFlashcards],
    career: ["🚀 Career Center", "Roadmaps, tracker & CV builder", viewCareer],
    timer: ["⏱️ Sprint Timer", "Pomodoro focus sessions", viewTimer],
    tasks: ["✅ Task Planner", "Assignments & to-dos", viewTasks],
    notes: ["🗒️ Study Notes", "Quick summaries & formulas", viewNotes],
    analytics: ["📊 Analytics", "Streaks & progress", viewAnalytics]
  };
  function navigate(nav) {
    if (nav === "profile") { showScreen("screen-profile"); return; }
    const route = ROUTES[nav];
    if (!route) return;
    navStack = []; currentView = null;
    openFeature(route[0], route[1], route[2], false);
  }
  document.querySelectorAll("[data-nav]").forEach((b) =>
    b.addEventListener("click", () => navigate(b.dataset.nav)));
  window.SS_onShow = function (screenId) {
    if (screenId === "screen-dashboard") renderAcademicCard();
    if (screenId !== "screen-video") { const f = $("video-frame"); if (f && f.src) f.src = ""; }
    if (screenId !== "screen-feature") { clearInterval(quizTimer); quizTimer = null; }
  };
  renderAcademicCard();
})();
