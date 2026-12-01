// Folio's Sprig as SVG, from parts. Shapes and moods mirror
// app/src/main/java/com/pennywiseai/tracker/ui/components/sprig/Sprig.kt.
// Shared by the website (site.js) and the datasheet (docs/datasheet/).
(function () {
  "use strict";
  var LEAF = "M0 0C4-10 14-16 26-14C24-3 13 3 0 0Z";
  function drop(x, y, r) {
    return "M" + x + " " + (y - r * 2.2) + "Q" + (x + r * 1.2) + " " + (y - r * 0.4) + " " + (x + r) + " " + (y + r * 0.2) +
      "Q" + x + " " + (y + r * 1.6) + " " + (x - r) + " " + (y + r * 0.2) + "Q" + (x - r * 1.2) + " " + (y - r * 0.4) + " " + x + " " + (y - r * 2.2) + "Z";
  }
  var uid = 0;
  function eye(x, id) {
    return '<ellipse cx="' + x + '" cy="58" rx="6" ry="7.5" fill="var(--ink)"/>' +
      '<g class="s-look"><circle cx="' + (x + 1.8) + '" cy="55.2" r="2.6" fill="#fff"/><circle cx="' + (x - 2.2) + '" cy="60.4" r="1.2" fill="#fff" fill-opacity=".7"/></g>' +
      '<g clip-path="url(#' + id + ')"><rect class="s-lid' + (x > 50 ? " s-lidR" : "") + '" x="' + (x - 7) + '" y="50" width="14" height="16" fill="var(--sprig)"/></g>' +
      (x > 50 ? '<path class="s-wink" d="M' + (x - 5) + ' 59Q' + x + ' 63.5 ' + (x + 5) + ' 59" fill="none" stroke="var(--ink)" stroke-width="2" stroke-linecap="round"/>' : "") +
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
    thinking: { m: "flat", lx: 0.6, ly: -0.7, ar: 120 },
    // Website and datasheet only (not app moods): a hello wave and a privacy wink.
    waving: { m: "big", ar: 150, al: 15, ll: -6, lr: -6 },
    winking: { m: "smile", lidr: 1, al: 30, ar: 30, ll: -4, lr: -4 }
  };
  function setMood(el, mood) {
    var p = MOODS[mood] || MOODS.calm, s = el.style;
    el.dataset.mood = mood;
    el.dataset.mouth = p.m;
    s.setProperty("--ll", (p.ll || 0) + "deg"); s.setProperty("--lr", (p.lr || 0) + "deg");
    s.setProperty("--al", (p.al == null ? 15 : p.al) + "deg"); s.setProperty("--ar", (p.ar == null ? 15 : p.ar) + "deg");
    s.setProperty("--lid", p.lid || 0); s.setProperty("--cheeks", p.ch || 0.85);
    p.lidr ? s.setProperty("--lidr", p.lidr) : s.removeProperty("--lidr");
    el._look = el.dataset.look ? el.dataset.look.split(",").map(Number) : [p.lx || 0, p.ly || 0];
    if (!el._tracking) { s.setProperty("--lx", el._look[0]); s.setProperty("--ly", el._look[1]); }
    p.tears ? el.dataset.tears = p.tears : delete el.dataset.tears;
    p.sweat ? el.dataset.sweat = "" : delete el.dataset.sweat;
    p.coin ? el.dataset.coin = "" : delete el.dataset.coin;
  }

  window.FolioSprig = { svg: sprigSVG, setMood: setMood, MOODS: MOODS };
})();
