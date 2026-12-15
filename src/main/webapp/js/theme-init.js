/*
 * Runs in <head> BEFORE the page is drawn, so there is no white flash in dark mode.
 * Order: saved choice (localStorage) -> operating-system setting -> light.
 */
(function () {
  var theme = null;
  try { theme = localStorage.getItem("sh-theme"); } catch (e) { /* storage blocked */ }
  if (theme !== "dark" && theme !== "light") {
    theme = (window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches) ? "dark" : "light";
  }
  var root = document.documentElement;
  root.setAttribute("data-theme", theme);
  root.className += " js";
})();
