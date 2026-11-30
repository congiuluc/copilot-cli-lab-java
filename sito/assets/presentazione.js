/* Motore delle presentazioni del corso: navigazione, panoramica, note, vista relatore sincronizzata. Nessuna dipendenza. */
(function () {
  "use strict";

  var doc = document, radice = doc.documentElement, corpo = doc.body;
  var palco = doc.getElementById("palco");
  if (!palco) { return; }
  var slide = Array.prototype.filter.call(palco.children, function (el) { return el.classList.contains("slide"); });
  if (!slide.length) { return; }

  var LARGHEZZA = 1280, ALTEZZA = 720, totale = slide.length;
  var meta = doc.querySelector('meta[name="sito-pagina"]');
  var pagina = meta ? meta.content : location.pathname;
  var CANALE = "copilot-corso:presentazione:" + pagina;
  var vistaRelatore = /(^|[?&])vista=relatore(&|$)/.test(location.search.slice(1));
  var $ = function (sel) { return doc.querySelector(sel); };
  var contatore = $(".comandi .contatore"), barra = $(".progresso span"), annuncio = $(".annuncio");
  var pannelloNote = $(".pannello-note"), noteContenuto = $(".note-contenuto");
  var relatore = $(".relatore"), anteprima = $(".anteprima");
  var panoramica = $(".panoramica"), griglia = $(".panoramica .griglia"), aiuto = $(".aiuto");
  var bottoneNote = $('.comandi [data-azione="note"]');
  var corrente = -1, cifre = "", timerCifre = null, fuocoPrecedente = null;

  palco.classList.add("scalabile");

  /* ---------- scala 1280×720 sullo spazio disponibile ---------- */
  function scala(contenitore, margine) {
    var w = contenitore.clientWidth, h = contenitore.clientHeight;
    if (!w || !h) { return; }
    contenitore.style.setProperty("--scala", (Math.min(w / LARGHEZZA, h / ALTEZZA) * (margine || 1)).toFixed(4));
  }
  function scalaTutto() {
    scala(palco, 0.96);
    if (vistaRelatore) { scala(anteprima, 1); }
    if (!panoramica.hidden) {
      Array.prototype.forEach.call(griglia.querySelectorAll(".scalabile"), function (c) { scala(c, 1); });
    }
  }

  function copia(el) {
    var c = el.cloneNode(true);
    c.removeAttribute("id");
    c.classList.remove("attiva");
    Array.prototype.forEach.call(c.querySelectorAll("[id]"), function (n) { n.removeAttribute("id"); });
    var note = c.querySelector(".note-relatore");
    if (note) { note.parentNode.removeChild(note); }
    c.setAttribute("aria-hidden", "true");
    c.setAttribute("inert", "");
    return c;
  }

  /* ---------- navigazione ---------- */
  function vai(n, remoto) {
    n = Math.max(0, Math.min(totale - 1, n));
    if (n === corrente) { return; }
    corrente = n;
    slide.forEach(function (s, i) {
      var attiva = i === n;
      s.classList.toggle("attiva", attiva);
      if (attiva) { s.removeAttribute("aria-hidden"); s.removeAttribute("inert"); }
      else { s.setAttribute("aria-hidden", "true"); s.setAttribute("inert", ""); }
    });
    var corpoSlide = slide[n].querySelector(".slide-corpo");
    if (corpoSlide) { corpoSlide.scrollTop = 0; }
    contatore.textContent = (n + 1) + " / " + totale;
    barra.style.width = (totale > 1 ? (n / (totale - 1)) * 100 : 100) + "%";
    annuncio.textContent = "Slide " + (n + 1) + " di " + totale + ": " + (slide[n].getAttribute("data-titolo") || "");
    var note = slide[n].querySelector(".note-relatore");
    noteContenuto.innerHTML = note ? note.innerHTML : '<p class="relatore-etichetta">Nessuna nota per questa slide.</p>';
    if (vistaRelatore) {
      anteprima.innerHTML = "";
      if (n + 1 < totale) { anteprima.appendChild(copia(slide[n + 1])); }
      else { anteprima.innerHTML = '<p class="fine">Fine della presentazione</p>'; }
      scala(anteprima, 1);
    }
    try { history.replaceState(null, "", "#" + (n + 1)); } catch (e) { /* file:// in alcuni browser */ }
    if (!remoto) { invia({ slide: n }); }
  }
  function daHash() {
    var n = parseInt(location.hash.slice(1), 10);
    return isNaN(n) ? 0 : n - 1;
  }

  /* ---------- sincronizzazione tra finestre (presentazione ↔ relatore) ---------- */
  var canale = null;
  try { if ("BroadcastChannel" in window) { canale = new BroadcastChannel(CANALE); } } catch (e) { canale = null; }
  function ricevi(dati) {
    if (!dati) { return; }
    if (dati.chiedi) { invia({ slide: corrente }); }
    else if (typeof dati.slide === "number") { vai(dati.slide, true); }
  }
  function invia(dati) {
    if (canale) { canale.postMessage(dati); return; }
    try { dati.t = Date.now(); localStorage.setItem(CANALE, JSON.stringify(dati)); } catch (e) { /* storage non disponibile */ }
  }
  if (canale) { canale.onmessage = function (e) { ricevi(e.data); }; }
  else {
    window.addEventListener("storage", function (e) {
      if (e.key === CANALE && e.newValue) { try { ricevi(JSON.parse(e.newValue)); } catch (err) { /* ignora */ } }
    });
  }

  /* ---------- pannelli ---------- */
  function mostraNote(si) {
    pannelloNote.hidden = !si;
    corpo.classList.toggle("con-note", si && !vistaRelatore);
    if (bottoneNote) { bottoneNote.setAttribute("aria-pressed", si ? "true" : "false"); }
    scalaTutto();
  }

  function costruisciPanoramica() {
    if (griglia.children.length) { return; }
    slide.forEach(function (s, i) {
      var b = doc.createElement("button");
      b.type = "button";
      b.className = "miniatura";
      b.setAttribute("data-indice", i);
      var titolo = (i + 1) + " · " + (s.getAttribute("data-titolo") || "");
      b.setAttribute("aria-label", "Vai alla slide " + titolo);
      var c = doc.createElement("span");
      c.className = "scalabile";
      c.style.display = "block";
      c.appendChild(copia(s));
      var d = doc.createElement("span");
      d.className = "didascalia";
      d.textContent = titolo;
      b.appendChild(c);
      b.appendChild(d);
      griglia.appendChild(b);
    });
  }
  function apriDialogo(dialogo, si) {
    if (si === !dialogo.hidden) { return; }
    if (si) {
      fuocoPrecedente = doc.activeElement;
      dialogo.hidden = false;
    } else {
      dialogo.hidden = true;
      (fuocoPrecedente && fuocoPrecedente.focus ? fuocoPrecedente : palco).focus();
    }
  }
  function panoramicaSi(si) {
    if (si) {
      costruisciPanoramica();
      apriDialogo(panoramica, true);
      Array.prototype.forEach.call(griglia.children, function (b, i) { b.classList.toggle("attuale", i === corrente); });
      scalaTutto();
      var attuale = griglia.children[corrente];
      if (attuale) { attuale.focus(); attuale.scrollIntoView({ block: "nearest" }); }
    } else { apriDialogo(panoramica, false); }
  }
  function aiutoSi(si) {
    apriDialogo(aiuto, si);
    if (si) { aiuto.querySelector("button").focus(); }
  }
  function dialogoAperto() { return !panoramica.hidden ? panoramica : (!aiuto.hidden ? aiuto : null); }

  function schermoIntero() {
    if (doc.fullscreenElement) { doc.exitFullscreen(); }
    else if (radice.requestFullscreen) { radice.requestFullscreen().catch(function () { /* negato */ }); }
  }
  function cambiaTema() {
    var chiaro = radice.classList.contains("tema-chiaro");
    radice.classList.remove(chiaro ? "tema-chiaro" : "tema-scuro");
    radice.classList.add(chiaro ? "tema-scuro" : "tema-chiaro");
    try { localStorage.setItem("copilot-corso:tema", chiaro ? "scuro" : "chiaro"); } catch (e) { /* ignora */ }
  }
  function apriRelatore() {
    var url = location.pathname + "?vista=relatore#" + (corrente + 1);
    var w = window.open(url, "relatore-" + pagina, "width=1280,height=800");
    if (!w) { annuncio.textContent = "Il browser ha bloccato la finestra del relatore: consenti i popup per questo sito."; }
  }

  var azioni = {
    precedente: function () { vai(corrente - 1); },
    successiva: function () { vai(corrente + 1); },
    panoramica: function () { panoramicaSi(panoramica.hidden); },
    note: function () { mostraNote(pannelloNote.hidden); },
    relatore: apriRelatore,
    schermo: schermoIntero,
    tema: cambiaTema,
    stampa: function () { window.print(); },
    aiuto: function () { aiutoSi(aiuto.hidden); },
    "azzera-tempo": function () { inizio = Date.now(); aggiornaTempo(); }
  };
  doc.addEventListener("click", function (e) {
    var b = e.target.closest ? e.target.closest("[data-azione]") : null;
    if (b && azioni[b.getAttribute("data-azione")]) { azioni[b.getAttribute("data-azione")](); return; }
    var m = e.target.closest ? e.target.closest(".miniatura") : null;
    if (m) { panoramicaSi(false); vai(parseInt(m.getAttribute("data-indice"), 10)); palco.focus(); }
  });
  aiuto.addEventListener("click", function (e) { if (e.target === aiuto) { aiutoSi(false); } });

  /* ---------- tastiera ---------- */
  function intrappolaFuoco(e, dialogo) {
    var f = dialogo.querySelectorAll("button, a[href]");
    if (!f.length) { return; }
    var primo = f[0], ultimo = f[f.length - 1];
    if (e.shiftKey && doc.activeElement === primo) { ultimo.focus(); e.preventDefault(); }
    else if (!e.shiftKey && doc.activeElement === ultimo) { primo.focus(); e.preventDefault(); }
  }
  doc.addEventListener("keydown", function (e) {
    if (e.ctrlKey || e.altKey || e.metaKey) { return; }
    var t = e.target, tag = t && t.tagName;
    if (tag === "INPUT" || tag === "TEXTAREA" || tag === "SELECT" || (t && t.isContentEditable)) { return; }
    var k = e.key, aperto = dialogoAperto();
    if (k === "Escape") {
      if (aperto === panoramica) { panoramicaSi(false); } else if (aperto === aiuto) { aiutoSi(false); }
      else if (!pannelloNote.hidden && !vistaRelatore) { mostraNote(false); }
      return;
    }
    if (aperto) {
      if (k === "Tab") { intrappolaFuoco(e, aperto); }
      else if ((k === "o" || k === "O") && aperto === panoramica) { panoramicaSi(false); }
      else if ((k === "?" || k === "h" || k === "H") && aperto === aiuto) { aiutoSi(false); }
      return;
    }
    var suControllo = tag === "BUTTON" || tag === "A";
    if (/^[0-9]$/.test(k)) {
      cifre += k;
      clearTimeout(timerCifre);
      timerCifre = setTimeout(function () { cifre = ""; }, 1500);
      contatore.textContent = "→ " + cifre;
      return;
    }
    if (k === "Enter" && cifre) {
      vai(parseInt(cifre, 10) - 1); cifre = ""; e.preventDefault();
      contatore.textContent = (corrente + 1) + " / " + totale;
      return;
    }
    switch (k) {
      case "ArrowRight": case "ArrowDown": case "PageDown": vai(corrente + 1); break;
      case " ": if (suControllo) { return; } if (e.shiftKey) { vai(corrente - 1); } else { vai(corrente + 1); } break;
      case "ArrowLeft": case "ArrowUp": case "PageUp": case "Backspace": vai(corrente - 1); break;
      case "Home": vai(0); break;
      case "End": vai(totale - 1); break;
      case "f": case "F": schermoIntero(); break;
      case "o": case "O": panoramicaSi(true); break;
      case "n": case "N": mostraNote(pannelloNote.hidden); break;
      case "s": case "S": if (!vistaRelatore) { apriRelatore(); } break;
      case "t": case "T": cambiaTema(); break;
      case "?": case "h": case "H": aiutoSi(true); break;
      default: return;
    }
    e.preventDefault();
  });

  /* ---------- tocco ---------- */
  var tocco = null;
  palco.addEventListener("touchstart", function (e) {
    if (e.touches.length === 1) { tocco = { x: e.touches[0].clientX, y: e.touches[0].clientY }; }
  }, { passive: true });
  palco.addEventListener("touchend", function (e) {
    if (!tocco) { return; }
    var dx = e.changedTouches[0].clientX - tocco.x, dy = e.changedTouches[0].clientY - tocco.y;
    tocco = null;
    if (Math.abs(dx) > 50 && Math.abs(dx) > Math.abs(dy)) { vai(corrente + (dx < 0 ? 1 : -1)); }
  }, { passive: true });

  /* ---------- vista relatore: anteprima, cronometro, orologio ---------- */
  var inizio = Date.now(), trascorso = $(".trascorso"), orologio = $(".orologio");
  function due(n) { return (n < 10 ? "0" : "") + n; }
  function aggiornaTempo() {
    var s = Math.floor((Date.now() - inizio) / 1000), h = Math.floor(s / 3600);
    trascorso.textContent = (h ? h + ":" : "") + due(Math.floor(s / 60) % 60) + ":" + due(s % 60);
    var ora = new Date();
    orologio.textContent = due(ora.getHours()) + ":" + due(ora.getMinutes());
  }
  if (vistaRelatore) {
    corpo.classList.add("vista-relatore");
    relatore.hidden = false;
    anteprima.classList.add("scalabile");
    doc.title = "Relatore · " + doc.title;
    var bottoneRelatore = $('.comandi [data-azione="relatore"]');
    if (bottoneRelatore) { bottoneRelatore.hidden = true; }
    if (bottoneNote) { bottoneNote.hidden = true; }
    mostraNote(true);
    aggiornaTempo();
    setInterval(aggiornaTempo, 1000);
  }

  window.addEventListener("resize", scalaTutto);
  window.addEventListener("hashchange", function () { vai(daHash()); });
  window.addEventListener("beforeprint", function () { slide.forEach(function (s) { s.removeAttribute("inert"); }); });
  window.addEventListener("afterprint", function () { var n = corrente; corrente = -1; vai(n, true); });

  scalaTutto();
  vai(daHash(), true);
  if (vistaRelatore) { invia({ chiedi: true }); }
  palco.focus({ preventScroll: true });
}());
