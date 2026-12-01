// Folio website. Sprig's shapes and moods mirror app/.../ui/components/sprig/Sprig.kt.
(function () {
  "use strict";
  var doc = document, root = doc.documentElement;
  var still = matchMedia("(prefers-reduced-motion: reduce)").matches;
  // The list, not /latest: with no release yet it's an empty list instead of a 404 in the console.
  var API = "https://api.github.com/repos/hoodiecoder24/Folio/releases?per_page=10";

  /* ---------- Theme toggle ---------- */
  var themeBtn = doc.getElementById("theme");
  function labelTheme() {
    themeBtn.setAttribute("aria-label", root.dataset.theme === "dark" ? "Switch to light theme" : "Switch to dark theme");
  }
  labelTheme();
  themeBtn.addEventListener("click", function () {
    var next = root.dataset.theme === "dark" ? "light" : "dark";
    root.dataset.theme = next;
    try { localStorage.setItem("folio-theme", next); } catch (e) {}
    labelTheme();
  });
  matchMedia("(prefers-color-scheme: dark)").addEventListener("change", function (e) {
    var saved = null;
    try { saved = localStorage.getItem("folio-theme"); } catch (err) {}
    if (!saved) { root.dataset.theme = e.matches ? "dark" : "light"; labelTheme(); }
  });

  var header = doc.querySelector("header.top");
  addEventListener("scroll", function () { header.classList.toggle("scrolled", scrollY > 8); }, { passive: true });

  /* ---------- Sprig (docs/site/sprig.js) ---------- */
  var sprigSVG = window.FolioSprig.svg, setMood = window.FolioSprig.setMood;

  var sprigs = [].slice.call(doc.querySelectorAll(".sprig"));
  sprigs.forEach(function (el) { el.innerHTML = sprigSVG(); setMood(el, el.dataset.mood || "calm"); });

  // Blink now and then, each on its own clock.
  if (!still) sprigs.forEach(function (el) {
    (function next() {
      setTimeout(function () {
        if (el.dataset.mood !== "sleepy" && el.dataset.mood !== "celebrating") {
          el.classList.add("blink");
          setTimeout(function () { el.classList.remove("blink"); }, 140);
        }
        next();
      }, 2200 + Math.random() * 3200);
    })();
  });

  // Look toward the pointer or finger; drift back to the mood's own gaze when idle.
  var pending = null, idle;
  function look(x, y) {
    sprigs.forEach(function (el) {
      if (el.dataset.mood === "sleepy" || el.dataset.look) return;
      var r = el.getBoundingClientRect();
      if (r.bottom < 0 || r.top > innerHeight) return;
      var dx = x - (r.left + r.width / 2), dy = y - (r.top + r.height * 0.58);
      var d = Math.max(1, Math.hypot(dx, dy)), k = Math.min(1, d / 160);
      el._tracking = true;
      el.style.setProperty("--lx", (dx / d * k).toFixed(2));
      el.style.setProperty("--ly", (dy / d * k).toFixed(2));
    });
    clearTimeout(idle);
    idle = setTimeout(function () {
      sprigs.forEach(function (el) {
        el._tracking = false;
        el.style.setProperty("--lx", el._look[0]); el.style.setProperty("--ly", el._look[1]);
      });
    }, 2500);
  }
  addEventListener("pointermove", function (e) {
    if (!pending) requestAnimationFrame(function () { look(pending.x, pending.y); pending = null; });
    pending = { x: e.clientX, y: e.clientY };
  }, { passive: true });
  addEventListener("pointerdown", function (e) { look(e.clientX, e.clientY); }, { passive: true });

  // Tap: a giggle and a friendly line.
  var LINES = ["Hi, I'm Sprig.", "Looking good!", "Every text, sorted.", "Your data stays right here.", "Tomorrow's a fresh start.", "Tee-hee!", "No typing needed."];
  var heroSay = doc.getElementById("hero-say"), lineIx = 0;
  function giggle(el) {
    el.classList.remove("giggle"); void el.offsetWidth; el.classList.add("giggle");
    if (heroSay && el.closest(".hero")) {
      lineIx = (lineIx + 1) % LINES.length;
      heroSay.textContent = LINES[lineIx];
      heroSay.classList.remove("pop"); void heroSay.offsetWidth; heroSay.classList.add("pop");
    }
  }
  sprigs.forEach(function (el) { el.addEventListener("click", function () { giggle(el); }); });

  // Morning visitors get the stretch, like the app before 9 AM.
  var hero = doc.querySelector(".hero .sprig");
  if (!still && new Date().getHours() < 9) { hero.classList.add("stretch"); heroSay.textContent = "Good morning."; }

  /* ---------- Story: Sprig and Bilal ---------- */
  var ms = doc.getElementById("maker-sprig"), mSay = doc.getElementById("maker-say");
  if (ms) {
    var M_LINES = ["Bilal made me!", "We match. Same glasses.", "Bilal knows where the salary goes now.", "No more bank statements!", "Free for you too!"], mi = 0;
    var push = function () { ms.classList.remove("push"); void ms.offsetWidth; ms.classList.add("push"); };
    var talk = function () {
      mi = (mi + 1) % M_LINES.length;
      mSay.textContent = M_LINES[mi];
      mSay.classList.remove("pop"); void mSay.offsetWidth; mSay.classList.add("pop");
      setMood(ms, "happy"); push();
      clearTimeout(ms._calm); ms._calm = setTimeout(function () { setMood(ms, "calm"); }, 1600);
    };
    ms.addEventListener("click", talk);
    doc.querySelector(".maker-photo").addEventListener("click", talk);
    if (!still) (function next() { setTimeout(function () { push(); next(); }, 3500 + Math.random() * 3000); })();
  }

  /* ---------- Reveal on scroll, section moods, count-ups ---------- */
  function countUp(el) {
    var to = +el.dataset.count, from = 0, suf = el.dataset.suffix || "";
    if (still) { el.textContent = to + suf; return; }
    var t0 = performance.now(), dur = 1000;
    (function tick(t) {
      var p = Math.min(1, (t - t0) / dur), e = 1 - Math.pow(1 - p, 3);
      el.textContent = Math.round(from + (to - from) * e) + suf;
      if (p < 1) requestAnimationFrame(tick);
    })(t0);
  }
  if ("IntersectionObserver" in window) {
    var io = new IntersectionObserver(function (entries) {
      entries.forEach(function (en) {
        if (!en.isIntersecting) return;
        var el = en.target;
        el.classList.add("in");
        el.querySelectorAll("[data-count]").forEach(countUp);
        var s = el.querySelector("[data-enter]");
        if (s) setTimeout(function () { setMood(s, s.dataset.enter); }, still ? 0 : 450);
        io.unobserve(el);
      });
    }, { threshold: 0.18, rootMargin: "0px 0px -6% 0px" });
    doc.querySelectorAll(".reveal").forEach(function (el) { io.observe(el); });
  } else {
    doc.querySelectorAll(".reveal").forEach(function (el) { el.classList.add("in"); });
  }

  // Hero: the bank text lands, then becomes a clean row.
  var floats = doc.querySelectorAll(".float");
  if (floats.length) {
    setTimeout(function () { floats[0].classList.add("go"); }, 500);
    setTimeout(function () { floats[1].classList.add("go"); setMood(hero, "happy"); }, 1300);
    setTimeout(function () { setMood(hero, "calm"); }, 4200);
  }

  /* ---------- Try-it demo (HomeHero.kt sprigMoodFor) ---------- */
  var range = doc.getElementById("demo-range");
  if (range) {
    var PER_DAY = 3000, ds = doc.getElementById("demo-sprig"), ring = doc.querySelector(".ring"),
      fill = ring.querySelector(".fill"), spentEl = doc.getElementById("demo-spent"),
      leftEl = doc.getElementById("demo-left"), sayEl = doc.getElementById("demo-say");
    var rs = function (n) { return "Rs " + Math.round(n).toLocaleString("en-US"); };
    var update = function () {
      var spent = +range.value, pct = spent / PER_DAY, mood, say;
      if (spent === 0) { mood = "calm"; say = "Nothing spent yet today."; }
      else if (pct < 0.5) { mood = "happy"; say = "Looking good!"; }
      else if (pct < 0.9) { mood = "relaxed"; say = "You're doing fine."; }
      else if (pct <= 1) { mood = "nervous"; say = "Careful, almost at today's amount."; }
      else if (pct > 1.5) { mood = "verysad"; say = "Oops! We'll get it back tomorrow."; }
      else { mood = "sad"; say = "A bit over today. Tomorrow's a fresh start."; }
      if (ds.dataset.mood !== mood) setMood(ds, mood);
      sayEl.textContent = say;
      spentEl.textContent = rs(spent);
      var over = spent > PER_DAY;
      leftEl.textContent = over ? rs(spent - PER_DAY) + " over today" : rs(PER_DAY - spent) + " left for today";
      leftEl.classList.toggle("over", over);
      fill.style.strokeDashoffset = 100 - Math.min(1, pct) * 100;
      ring.classList.toggle("warn", pct >= 0.9);
      range.setAttribute("aria-valuetext", rs(spent) + " spent. " + say);
    };
    range.addEventListener("input", update);
    update();
  }

  /* ---------- Download ---------- */
  var ua = navigator.userAgent;
  var isAndroid = /Android/i.test(ua), isIOS = /iPhone|iPad|iPod/i.test(ua) || (/Mac/.test(ua) && navigator.maxTouchPoints > 1);
  if (isIOS) root.classList.add("ios");
  else if (!isAndroid && matchMedia("(pointer: fine)").matches) root.classList.add("desktop");

  var blocks = doc.querySelectorAll("[data-dl]");
  function mb(bytes) { return (bytes / 1048576).toFixed(1) + " MB"; }
  function noRelease() {
    blocks.forEach(function (b) {
      var btn = b.querySelector("[data-dl-btn]");
      btn.href = "https://github.com/hoodiecoder24/Folio";
      btn.setAttribute("aria-disabled", "true");
      btn.dataset.soon = "1";
      b.querySelector("[data-dl-label]").textContent = "Coming soon";
      b.querySelector("[data-dl-meta]").textContent = "The first public build is on its way. Follow along on GitHub.";
      var qr = b.querySelector(".qr"); if (qr) qr.remove();
    });
  }
  fetch(API, { headers: { Accept: "application/vnd.github+json" } })
    .then(function (r) { return r.ok ? r.json() : null; })
    .then(function (list) {
      // What releases/latest/download serves: the newest full (non-draft, non-pre) release.
      var rel = (list || []).filter(function (r) { return !r.draft && !r.prerelease; })[0];
      var asset = rel && (rel.assets || []).filter(function (a) { return a.name === "Folio.apk"; })[0];
      if (!asset) return noRelease();
      var sha = (asset.digest || "").replace(/^sha256:/, "");
      if (!sha) { var m = /SHA-256[:\s`]*([a-f0-9]{64})/i.exec(rel.body || ""); sha = m ? m[1] : ""; }
      blocks.forEach(function (b) {
        b.querySelector("[data-dl-meta]").textContent = rel.tag_name.replace(/^(folio-)?v/, "Version ") + " · " + mb(asset.size) + " · Android 8 or newer";
        if (sha) { b.querySelector("[data-sha]").hidden = false; b.querySelector("[data-sha-val]").textContent = sha; }
      });
    })
    .catch(function () { /* Offline or rate-limited: the plain link still works. */ });

  doc.querySelectorAll("[data-copy]").forEach(function (btn) {
    btn.addEventListener("click", function () {
      var v = btn.parentNode.querySelector("code").textContent;
      (navigator.clipboard ? navigator.clipboard.writeText(v) : Promise.reject()).then(function () {
        btn.textContent = "Copied"; setTimeout(function () { btn.textContent = "Copy"; }, 1600);
      }, function () {});
    });
  });

  var getSprig = doc.getElementById("get-sprig");
  doc.querySelectorAll("[data-dl-btn]").forEach(function (btn) {
    btn.addEventListener("click", function () {
      if (btn.dataset.soon) return;
      var r = btn.getBoundingClientRect();
      coins(r.left + r.width / 2, r.top + r.height / 2);
      var near = btn.closest(".hero") ? hero : getSprig;
      setMood(near, "celebrating");
      if (near === hero) { heroSay.textContent = "Yay! See you on your phone."; heroSay.classList.remove("pop"); void heroSay.offsetWidth; heroSay.classList.add("pop"); }
      setTimeout(function () { setMood(near, "happy"); }, 2400);
      setTimeout(function () {
        doc.getElementById("install").scrollIntoView({ behavior: still ? "auto" : "smooth" });
        var first = doc.querySelector(".steps li");
        first.classList.add("hl");
      }, still ? 0 : 1100);
    });
  });

  // A short burst of green coins and notes from the button (design spec §7).
  function coins(x, y) {
    if (still || !Element.prototype.animate) return;
    var layer = doc.createElement("div");
    layer.className = "coin-layer";
    doc.body.appendChild(layer);
    for (var i = 0; i < 22; i++) {
      var p = doc.createElement("span");
      p.className = i % 4 === 0 ? "note" : "coin";
      layer.appendChild(p);
      var ang = -Math.PI / 2 + (Math.random() - 0.5) * 2.2, v = 180 + Math.random() * 200;
      var vx = Math.cos(ang) * v, vy = Math.sin(ang) * v, rot = (Math.random() - 0.5) * 720, frames = [];
      for (var k = 0; k <= 6; k++) {
        var t = k / 6 * 1.1;
        frames.push({
          transform: "translate(" + (x - 9 + vx * t) + "px," + (y - 9 + vy * t + 520 * t * t) + "px) rotate(" + rot * t + "deg) rotateY(" + (rot * 2 * t) + "deg)",
          opacity: k === 6 ? 0 : 1
        });
      }
      p.animate(frames, { duration: 1100 + Math.random() * 300, easing: "linear", fill: "forwards" });
    }
    setTimeout(function () { layer.remove(); }, 1600);
  }
})();
