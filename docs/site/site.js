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

  /* ---------- Sprig ---------- */
  var LEAF = "M0 0C4-10 14-16 26-14C24-3 13 3 0 0Z";
  function drop(x, y, r) {
    return "M" + x + " " + (y - r * 2.2) + "Q" + (x + r * 1.2) + " " + (y - r * 0.4) + " " + (x + r) + " " + (y + r * 0.2) +
      "Q" + x + " " + (y + r * 1.6) + " " + (x - r) + " " + (y + r * 0.2) + "Q" + (x - r * 1.2) + " " + (y - r * 0.4) + " " + x + " " + (y - r * 2.2) + "Z";
  }
  var uid = 0;
  function eye(x, id) {
    return '<ellipse cx="' + x + '" cy="58" rx="6" ry="7.5" fill="var(--ink)"/>' +
      '<g class="s-look"><circle cx="' + (x + 1.8) + '" cy="55.2" r="2.6" fill="#fff"/><circle cx="' + (x - 2.2) + '" cy="60.4" r="1.2" fill="#fff" fill-opacity=".7"/></g>' +
      '<g clip-path="url(#' + id + ')"><rect class="s-lid" x="' + (x - 7) + '" y="50" width="14" height="16" fill="var(--sprig)"/></g>' +
      '<path class="s-lash" d="M' + (x - 5) + ' 63.6H' + (x + 5) + '" stroke="var(--ink)" stroke-width="1.6" stroke-linecap="round"/>';
  }
  function sprigSVG() {
    var a = "e" + (++uid), b = "e" + (++uid);
    var arm = function (x) { return '<rect x="' + (x - 4) + '" y="68" width="8" height="17" rx="4" fill="var(--leaf)"/>'; };
    return '<svg viewBox="0 0 100 100" aria-hidden="true" focusable="false"><defs>' +
      '<clipPath id="' + a + '"><ellipse cx="39" cy="58" rx="6.5" ry="8"/></clipPath>' +
      '<clipPath id="' + b + '"><ellipse cx="61" cy="58" rx="6.5" ry="8"/></clipPath></defs>' +
      '<g class="s-lift"><g class="s-squash">' +
        '<path d="M50 36V30" stroke="var(--leaf)" stroke-width="4" stroke-linecap="round"/>' +
        '<g class="s-leafR"><g class="s-swayR"><path d="' + LEAF + '" transform="translate(50 30) scale(1.05)" fill="var(--leaf)"/></g></g>' +
        '<g class="s-leafL"><g class="s-swayL"><path d="' + LEAF + '" transform="translate(50 30) scale(-.85 .85)" fill="var(--leaf)"/></g></g>' +
        '<g class="s-wave"><g class="s-armL">' + arm(21) + '</g><g class="s-armR">' + arm(79) + '</g></g>' +
        '<ellipse cx="50" cy="62" rx="32" ry="29" fill="var(--sprig)"/>' +
        '<ellipse cx="50" cy="83" rx="12" ry="5" fill="#fff" fill-opacity=".1"/>' +
        eye(39, a) + eye(61, b) +
        '<ellipse class="s-cheek" cx="32.5" cy="69.5" rx="4.5" ry="2.5" fill="var(--cheek)"/>' +
        '<ellipse class="s-cheek" cx="67.5" cy="69.5" rx="4.5" ry="2.5" fill="var(--cheek)"/>' +
        '<g fill="none" stroke="var(--ink)" stroke-width="2.2" stroke-linecap="round">' +
          '<path class="m m-smile" d="M45 72Q50 76 55 72"/><path class="m m-flat" d="M46 73H54"/>' +
          '<path class="m m-wobbly" d="M44 74Q46.5 71 49 74Q51.5 77 54 74Q55 73 56 73.5"/><path class="m m-frown" d="M45 75Q50 70.5 55 75"/></g>' +
        '<path class="m m-big" d="M43 71Q50 80 57 71Z" fill="var(--ink)"/>' +
        '<ellipse class="m m-open" cx="50" cy="73.5" rx="4" ry="3.5" fill="var(--ink)"/>' +
        '<circle class="m m-sleepy" cx="50" cy="73" r="2" fill="var(--ink)"/>' +
        '<g class="s-tears2" stroke="var(--water)" stroke-opacity=".85" stroke-width="2.4" stroke-linecap="round"><path d="M37 64V78"/><path d="M63 64V78"/></g>' +
        '<path class="s-tears" d="' + drop(34, 66, 2.6) + '" fill="var(--water)"/>' +
        '<path class="s-sweat" d="' + drop(80, 44, 3.2) + '" fill="var(--water)"/>' +
        '<g class="s-glasses" fill="none" stroke="var(--ink)" stroke-linecap="round">' +
          '<rect x="31" y="50" width="16" height="14" rx="3.5" fill="#fff" fill-opacity=".12" stroke-width="2.2"/>' +
          '<rect x="53" y="50" width="16" height="14" rx="3.5" fill="#fff" fill-opacity=".12" stroke-width="2.2"/>' +
          '<path d="M47 55.5Q50 53.5 53 55.5M31 55L22.5 52.5M69 55L77.5 52.5" stroke-width="2"/></g>' +
      '</g>' +
      '<g class="s-crown"><path d="M40 36L42 26 46 31 50 23 54 31 58 26 60 36Z" fill="var(--gold)"/><circle cx="50" cy="31" r="1.3" fill="var(--gold-edge)"/></g>' +
      '<g class="s-cap"><path d="M23 46C24 24 46 14 66 20C80 24 90 34 92 46Q86 40 78 40L77 46Z" fill="#7C9CBF"/><rect x="21" y="42" width="58" height="7" rx="3.5" fill="#E4E4E7"/><circle cx="92" cy="47" r="4.5" fill="#E4E4E7"/></g>' +
      '</g>' +
      '<g class="s-coin"><circle cx="88" cy="74" r="6" fill="var(--gold)" stroke="var(--gold-edge)" stroke-width="1.2"/><circle cx="88" cy="74" r="3.2" fill="none" stroke="var(--gold-edge)"/></g>' +
      '</svg>';
  }

  // Rest poses (Sprig.kt restPose): mouth, leaves, arms, look, lid, extras.
  var MOODS = {
    calm: { m: "smile" },
    happy: { m: "big", al: 40, ar: 40, ll: -6, lr: -6 },
    relaxed: { m: "smile", lx: 0.8, ly: 0.2, coin: 1 },
    nervous: { m: "wobbly", sweat: 1, ll: -14, lr: -14, lx: -0.3, al: 5, ar: 5 },
    sad: { m: "frown", tears: 1, ll: 28, lr: 28, ly: 0.5, ch: 0.45 },
    verysad: { m: "open", tears: 2, ll: 40, lr: 40, ly: 0.4, ch: 0.45 },
    celebrating: { m: "open", al: 150, ar: 150, ll: -10, lr: -10 },
    sleepy: { m: "sleepy", lid: 0.85, ll: 18, lr: 18, al: 8, ar: 8 },
    thinking: { m: "flat", lx: 0.6, ly: -0.7, ar: 120 }
  };
  function setMood(el, mood) {
    var p = MOODS[mood] || MOODS.calm, s = el.style;
    el.dataset.mood = mood;
    el.dataset.mouth = p.m;
    s.setProperty("--ll", (p.ll || 0) + "deg"); s.setProperty("--lr", (p.lr || 0) + "deg");
    s.setProperty("--al", (p.al == null ? 15 : p.al) + "deg"); s.setProperty("--ar", (p.ar == null ? 15 : p.ar) + "deg");
    s.setProperty("--lid", p.lid || 0); s.setProperty("--cheeks", p.ch || 0.85);
    el._look = el.dataset.look ? el.dataset.look.split(",").map(Number) : [p.lx || 0, p.ly || 0];
    if (!el._tracking) { s.setProperty("--lx", el._look[0]); s.setProperty("--ly", el._look[1]); }
    p.tears ? el.dataset.tears = p.tears : delete el.dataset.tears;
    p.sweat ? el.dataset.sweat = "" : delete el.dataset.sweat;
    p.coin ? el.dataset.coin = "" : delete el.dataset.coin;
  }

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
        b.querySelector("[data-dl-meta]").textContent = rel.tag_name.replace(/^v/, "Version ") + " · " + mb(asset.size) + " · Android 8 or newer";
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
