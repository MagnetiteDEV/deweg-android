/* live.js: load after app.js. Visual only; app logic is untouched. */
(function () {
  /* .path-step included so node-plane sway (live.css) also runs
     only while the step is on screen. */
  var TILES = ".lesson-card,.big-card,.row-card,.mini-stat,.path-step";
  var root = document.getElementById("scroll");
  if (!root) return;

  /* animate only the tiles that are on screen */
  var seen = new IntersectionObserver(function (list) {
    list.forEach(function (e) { e.target.classList.toggle("live", e.isIntersecting); });
  });
  var scanTimer = 0;
  function scan() {
    root.querySelectorAll(TILES).forEach(function (el) {
      if (!el._liveSeen) { el._liveSeen = true; seen.observe(el); }
    });
  }
  /* childList fires on every re-render (search typing, lazy words);
     coalesce scans instead of querying the whole scroll each time */
  function scanSoon() {
    if (scanTimer) return;
    scanTimer = setTimeout(function () { scanTimer = 0; scan(); }, 60);
  }

  function enter(page) {
    page.classList.add("enter");
    clearTimeout(page._t);
    page._t = setTimeout(function () { page.classList.remove("enter"); }, 1200);
  }

  /* entrance plays on page change only, not on every re-render */
  new MutationObserver(function (list) {
    list.forEach(function (m) {
      var el = m.target;
      if (m.type === "childList") return scanSoon();
      if (el.classList.contains("tab-page") && el.classList.contains("active") &&
          !/\bactive\b/.test(m.oldValue || "")) enter(el);
    });
  }).observe(root, { subtree: true, childList: true,
    attributes: true, attributeFilter: ["class"], attributeOldValue: true });

  document.addEventListener("visibilitychange", function () {
    document.documentElement.classList.toggle("paused", document.hidden);
  });
  scan();
})();
