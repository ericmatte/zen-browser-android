// A pinned tab stays on its page: a link that leads elsewhere opens in a temporary tab. Only real links
// do: a form keeps its data, and a web app that handles its own links moves around in place.
(() => {
  if (window !== window.top) return;

  const page = (address) => address.split("#")[0];
  let pin = "";
  const ask = async () => {
    const answer = await browser.runtime.sendNativeMessage("zen", { type: "pinnedAddress" }).catch(() => "");
    pin = typeof answer === "string" ? answer : "";
  };
  ask();
  // The tab may have been pinned or unpinned since; the answer is back before the finger lifts.
  window.addEventListener("pointerdown", ask, { capture: true, passive: true });

  // Last in line, so the page has already had its say.
  window.addEventListener("click", (event) => {
    if (!pin || event.defaultPrevented || !event.isTrusted || event.button !== 0) return;
    const link = event.composedPath().find((node) => node.localName === "a" || node.localName === "area");
    if (!link || typeof link.href !== "string" || !/^https?:/.test(link.href) || link.hasAttribute("download")) return;
    if (!["", "_self", "_top", "_parent"].includes(link.target.toLowerCase())) return;
    if ([page(pin), page(location.href)].includes(page(link.href))) return;
    const target = link.getAttribute("target");
    link.target = "_blank";
    setTimeout(() => (target === null ? link.removeAttribute("target") : link.setAttribute("target", target)));
  });
})();
