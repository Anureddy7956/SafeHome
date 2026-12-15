/* SafeHome front-end helpers (plain JavaScript, no libraries) */
(function () {
  "use strict";

  // ---- Dark / light mode toggle (choice is remembered in localStorage)
  document.querySelectorAll(".theme-toggle").forEach(function (btn) {
    btn.addEventListener("click", function () {
      var root = document.documentElement;
      var next = root.getAttribute("data-theme") === "dark" ? "light" : "dark";
      root.setAttribute("data-theme", next);
      try { localStorage.setItem("sh-theme", next); } catch (e) { /* storage blocked */ }
    });
  });

  // ---- Scroll reveal: cards fade up as they come into view
  var revealTargets = document.querySelectorAll(".card, .service-card, .stat, .step, .feature, .device, .room h3");
  if ("IntersectionObserver" in window) {
    var io = new IntersectionObserver(function (entries) {
      entries.forEach(function (en) {
        if (en.isIntersecting) { en.target.classList.add("in"); io.unobserve(en.target); }
      });
    }, { threshold: 0.08 });
    revealTargets.forEach(function (el, i) {
      el.classList.add("reveal");
      el.style.transitionDelay = Math.min(i % 6, 5) * 60 + "ms";
      io.observe(el);
    });
  }

  // ---- Mobile menu
  var toggle = document.querySelector(".nav-toggle");
  if (toggle) {
    toggle.addEventListener("click", function () {
      document.querySelector(".nav-links").classList.toggle("open");
    });
  }

  // ---- Close / auto-hide flash messages
  document.querySelectorAll(".alert .close").forEach(function (btn) {
    btn.addEventListener("click", function () { btn.parentElement.remove(); });
  });
  document.querySelectorAll(".alert[data-auto]").forEach(function (a) {
    setTimeout(function () { a.style.transition = "opacity .4s"; a.style.opacity = "0"; setTimeout(function () { a.remove(); }, 400); }, 6000);
  });

  // ---- Confirm dangerous actions: <form data-confirm="Are you sure?">
  document.querySelectorAll("form[data-confirm]").forEach(function (f) {
    f.addEventListener("submit", function (e) {
      if (!window.confirm(f.getAttribute("data-confirm"))) e.preventDefault();
    });
  });

  // ---- Small toast for AJAX results
  function toast(msg, ok) {
    var t = document.createElement("div");
    t.className = "alert toast " + (ok === false ? "alert-error" : "alert-success");
    t.textContent = msg;
    document.body.appendChild(t);
    setTimeout(function () { t.style.transition = "opacity .4s"; t.style.opacity = "0"; setTimeout(function () { t.remove(); }, 400); }, 2600);
  }

  // ---- Device control via AJAX (falls back to normal form POST when JS is off)
  function postDevice(form, extra) {
    var data = new URLSearchParams(new FormData(form));
    if (extra) Object.keys(extra).forEach(function (k) { data.set(k, extra[k]); });
    return fetch(form.action, {
      method: "POST",
      headers: { "X-Requested-With": "fetch", "Content-Type": "application/x-www-form-urlencoded" },
      body: data.toString(),
      credentials: "same-origin"
    }).then(function (r) {
      if (r.redirected || !r.ok) { window.location.reload(); throw new Error("reload"); }
      return r.json();
    });
  }

  function paintDevice(card, d) {
    if (!card || !d) return;
    card.classList.toggle("on", d.on);
    var sw = card.querySelector(".switch");
    if (sw) { sw.classList.toggle("on", d.on); sw.setAttribute("aria-pressed", d.on); }
    var st = card.querySelector(".device-state");
    if (st) st.textContent = d.state;
    var val = card.querySelector(".lv-value");
    if (val) val.textContent = d.level;
    var range = card.querySelector("input[type=range]");
    if (range) range.value = d.level;
  }

  function updateCounter(n) {
    document.querySelectorAll("[data-devices-on]").forEach(function (el) { el.textContent = n; });
  }

  document.querySelectorAll("form.device-toggle").forEach(function (form) {
    form.addEventListener("submit", function (e) {
      e.preventDefault();
      var card = form.closest("[data-device]");
      postDevice(form).then(function (res) {
        paintDevice(card, res.device);
        updateCounter(res.devicesOn);
        toast(res.message, res.ok);
      }).catch(function () {});
    });
  });

  document.querySelectorAll("input.level-range").forEach(function (range) {
    var card = range.closest("[data-device]");
    var out = card.querySelector(".lv-value");
    range.addEventListener("input", function () { if (out) out.textContent = range.value; });
    range.addEventListener("change", function () {
      var form = card.querySelector("form.device-toggle");
      postDevice(form, { action: "level", level: range.value }).then(function (res) {
        paintDevice(card, res.device);
        updateCounter(res.devicesOn);
        toast(res.message, res.ok);
      }).catch(function () {});
    });
  });

  // ---- Booking form: live cost estimate
  var bookForm = document.getElementById("bookForm");
  if (bookForm) {
    var out = document.getElementById("estimate");
    var calc = function () {
      var s = bookForm.querySelector("input[name=serviceType]:checked");
      var p = bookForm.querySelector("input[name=priority]:checked");
      if (!s) { out.textContent = "₹ 0"; return; }
      var cost = Math.round(parseFloat(s.dataset.price) * (p ? parseFloat(p.dataset.mult) : 1));
      out.textContent = "₹ " + cost.toLocaleString("en-IN");
    };
    bookForm.addEventListener("change", calc);
    calc();
  }

  // ---- Admin charts from the JSON API
  var charts = document.getElementById("adminCharts");
  if (charts) {
    var colors = { "Pending": "#d97706", "Assigned": "#2563eb", "In Progress": "#7c3aed", "Completed": "#16a34a", "Cancelled": "#94a3b8" };
    fetch(charts.dataset.api, { credentials: "same-origin" })
      .then(function (r) { return r.json(); })
      .then(function (data) {
        drawBars(document.getElementById("chartStatus"), data.byStatus, colors);
        drawBars(document.getElementById("chartService"), data.byService, null);
        var online = document.getElementById("onlineCount");
        if (online) online.textContent = data.activeSessions;
      })
      .catch(function () {
        charts.querySelectorAll(".bars").forEach(function (el) { el.innerHTML = "<p class='muted'>Could not load chart data.</p>"; });
      });
  }

  function drawBars(el, obj, colors) {
    if (!el) return;
    var keys = Object.keys(obj);
    var max = 1;
    keys.forEach(function (k) { max = Math.max(max, obj[k]); });
    el.innerHTML = "";
    if (keys.length === 0) { el.innerHTML = "<p class='muted'>No data yet.</p>"; return; }
    keys.forEach(function (k) {
      var row = document.createElement("div");
      row.className = "bar-row";
      var label = document.createElement("span"); label.textContent = k;
      var track = document.createElement("div"); track.className = "bar-track";
      var fill = document.createElement("div"); fill.className = "bar-fill";
      if (colors && colors[k]) fill.style.background = colors[k];
      track.appendChild(fill);
      var n = document.createElement("b"); n.textContent = obj[k];
      row.appendChild(label); row.appendChild(track); row.appendChild(n);
      el.appendChild(row);
      requestAnimationFrame(function () { fill.style.width = (obj[k] / max * 100) + "%"; });
    });
  }
})();
