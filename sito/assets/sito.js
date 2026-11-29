/* Sito del corso: avanzamento dei passi, copia dei comandi, ricerca, tema e menu. */
(function () {
  "use strict";

  var base = (document.querySelector('meta[name="sito-base"]') || {}).content || "./";
  var pagina = (document.querySelector('meta[name="sito-pagina"]') || {}).content || "";
  var PREFISSO = "copilot-corso:";

  function leggi(chiave) { try { return localStorage.getItem(PREFISSO + chiave); } catch (e) { return null; } }
  function scrivi(chiave, valore) { try { localStorage.setItem(PREFISSO + chiave, valore); } catch (e) { /* privato */ } }
  function togli(chiave) { try { localStorage.removeItem(PREFISSO + chiave); } catch (e) { /* privato */ } }

  /* ---- Tema chiaro / scuro ---------------------------------------------------------- */
  var bottoneTema = document.querySelector(".cambia-tema");
  if (bottoneTema) {
    bottoneTema.addEventListener("click", function () {
      var scuro = document.documentElement.classList.contains("tema-scuro");
      document.documentElement.className = scuro ? "tema-chiaro" : "tema-scuro";
      scrivi("tema", scuro ? "chiaro" : "scuro");
    });
  }

  /* ---- Menu su schermi piccoli ------------------------------------------------------- */
  var apriMenu = document.querySelector(".apri-menu");
  if (apriMenu) {
    apriMenu.addEventListener("click", function () {
      var aperto = document.body.classList.toggle("menu-aperto");
      apriMenu.setAttribute("aria-expanded", aperto ? "true" : "false");
    });
  }

  /* ---- Passi dei laboratori ------------------------------------------------------------
     Ogni titolo "### N. ..." di una pagina di laboratorio diventa un passo da spuntare.
     Lo stato resta nel browser (localStorage), non viene inviato a nessuno. */
  function passiDellaPagina() {
    if (!document.body.classList.contains("pagina-lab")) { return []; }
    return Array.prototype.filter.call(document.querySelectorAll(".articolo h3"), function (h) {
      return /^\s*\d+[.)]\s/.test(h.textContent);
    });
  }

  function chiavePasso(url, id) { return "passo:" + url + "#" + id; }

  function aggiornaAvanzamento(passi) {
    var box = document.querySelector(".avanzamento");
    if (!box || !passi.length) { return; }
    var fatti = passi.filter(function (h) { return leggi(chiavePasso(pagina, h.id)) === "1"; }).length;
    box.hidden = false;
    box.querySelector("strong").textContent = fatti + " di " + passi.length + " passi";
    box.querySelector(".avanzamento-barra span").style.width = Math.round(100 * fatti / passi.length) + "%";
    scrivi("totale:" + pagina, String(passi.length));
    aggiornaMenu();
  }

  function preparaPassi() {
    var passi = passiDellaPagina();
    passi.forEach(function (h) {
      var titolo = document.createElement("span");
      titolo.className = "titolo-passo";
      while (h.firstChild) { titolo.appendChild(h.firstChild); }
      var etichetta = document.createElement("label");
      etichetta.className = "segna";
      var casella = document.createElement("input");
      casella.type = "checkbox";
      casella.checked = leggi(chiavePasso(pagina, h.id)) === "1";
      etichetta.appendChild(casella);
      etichetta.appendChild(document.createTextNode(" Fatto"));
      h.classList.add("passo");
      h.classList.toggle("fatto", casella.checked);
      h.appendChild(titolo);
      h.appendChild(etichetta);
      casella.addEventListener("change", function () {
        if (casella.checked) { scrivi(chiavePasso(pagina, h.id), "1"); } else { togli(chiavePasso(pagina, h.id)); }
        h.classList.toggle("fatto", casella.checked);
        aggiornaAvanzamento(passi);
      });
    });
    var azzera = document.querySelector(".azzera");
    if (azzera) {
      azzera.addEventListener("click", function () {
        passi.forEach(function (h) {
          togli(chiavePasso(pagina, h.id));
          h.classList.remove("fatto");
          var c = h.querySelector("input"); if (c) { c.checked = false; }
        });
        aggiornaAvanzamento(passi);
      });
    }
    aggiornaAvanzamento(passi);
  }

  function aggiornaMenu() {
    Array.prototype.forEach.call(document.querySelectorAll(".menu a[data-lab]"), function (a) {
      var url = a.getAttribute("data-lab");
      var totale = parseInt(leggi("totale:" + url) || "0", 10);
      var fatti = 0;
      try {
        for (var i = 0; i < localStorage.length; i++) {
          var k = localStorage.key(i);
          if (k && k.indexOf(PREFISSO + "passo:" + url + "#") === 0) { fatti++; }
        }
      } catch (e) { /* privato */ }
      var stato = a.querySelector(".menu-stato");
      if (!stato) { return; }
      if (totale && fatti >= totale) { stato.textContent = "✓"; stato.className = "menu-stato completo"; }
      else if (fatti) { stato.textContent = fatti + "/" + (totale || "?"); stato.className = "menu-stato"; }
      else { stato.textContent = ""; stato.className = "menu-stato"; }
    });
  }

  /* ---- Copia dei comandi -----------------------------------------------------------------
     Toglie i prefissi "PS> " e "$ " dei comandi e il "> " dei prompt da incollare in Copilot. */
  function testoDaCopiare(pre) {
    var righe = pre.innerText.replace(/\n$/, "").split("\n");
    var lingua = pre.getAttribute("data-lingua") || "";
    if (lingua === "text" && /^> /.test(righe[0] || "")) {
      return righe.map(function (r) { return r.replace(/^> /, "").replace(/^ {2}/, ""); }).join("\n");
    }
    if (righe.some(function (r) { return /^(PS> |\$ )/.test(r); })) {
      return righe.filter(function (r) { return /^(PS> |\$ )/.test(r); })
        .map(function (r) { return r.replace(/^(PS> |\$ )/, ""); }).join("\n");
    }
    return righe.join("\n");
  }

  Array.prototype.forEach.call(document.querySelectorAll(".articolo pre"), function (pre) {
    var bottone = document.createElement("button");
    bottone.type = "button";
    bottone.className = "copia";
    bottone.textContent = "Copia";
    bottone.addEventListener("click", function () {
      var testo = testoDaCopiare(pre.querySelector("code") || pre);
      var fatto = function () {
        bottone.textContent = "Copiato"; bottone.classList.add("ok");
        setTimeout(function () { bottone.textContent = "Copia"; bottone.classList.remove("ok"); }, 1500);
      };
      if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(testo).then(fatto, function () { bottone.textContent = "Seleziona e copia"; });
      } else {
        var area = document.createElement("textarea");
        area.value = testo; document.body.appendChild(area); area.select();
        try { document.execCommand("copy"); fatto(); } catch (e) { bottone.textContent = "Seleziona e copia"; }
        document.body.removeChild(area);
      }
    });
    pre.appendChild(bottone);
  });

  /* ---- Indice "In questa pagina" ------------------------------------------------------------ */
  var vociIndice = document.querySelectorAll(".in-pagina a");
  if (vociIndice.length && "IntersectionObserver" in window) {
    var perId = {};
    Array.prototype.forEach.call(vociIndice, function (a) { perId[a.getAttribute("href").slice(1)] = a; });
    var osservatore = new IntersectionObserver(function (voci) {
      voci.forEach(function (v) {
        if (v.isIntersecting && perId[v.target.id]) {
          Array.prototype.forEach.call(vociIndice, function (a) { a.classList.remove("visibile"); });
          perId[v.target.id].classList.add("visibile");
        }
      });
    }, { rootMargin: "-80px 0px -70% 0px" });
    Array.prototype.forEach.call(document.querySelectorAll(".articolo h2[id], .articolo h3[id]"), function (h) { osservatore.observe(h); });
  }

  /* ---- Ricerca ------------------------------------------------------------------------------- */
  var campo = document.getElementById("cerca");
  var risultati = document.getElementById("risultati");
  var indice = window.INDICE_RICERCA || [];

  function normalizza(s) {
    return (s || "").toLowerCase().normalize("NFD").replace(/[\u0300-\u036f]/g, "");
  }
  function escape(s) {
    return s.replace(/[&<>"]/g, function (c) { return { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;" }[c]; });
  }
  var normalizzato = indice.map(function (p) {
    return { p: p, t: normalizza(p.t), h: normalizza(p.h.join(" ")), x: normalizza(p.x) };
  });

  function estratto(p, termine) {
    var pos = normalizza(p.x).indexOf(termine);
    if (pos < 0) { return escape(p.x.slice(0, 140)) + "…"; }
    var inizio = Math.max(0, pos - 60);
    var pezzo = p.x.slice(inizio, inizio + 160);
    var rel = pos - inizio;
    return (inizio ? "…" : "") + escape(pezzo.slice(0, rel)) + "<mark>" + escape(pezzo.slice(rel, rel + termine.length)) +
      "</mark>" + escape(pezzo.slice(rel + termine.length)) + "…";
  }

  function cerca(testo) {
    var termini = normalizza(testo).split(/\s+/).filter(Boolean);
    if (!termini.length) { risultati.hidden = true; return; }
    var trovati = normalizzato.map(function (n) {
      var punti = 0;
      for (var i = 0; i < termini.length; i++) {
        var t = termini[i], p = 0;
        if (n.t.indexOf(t) >= 0) { p += 10; }
        if (n.h.indexOf(t) >= 0) { p += 5; }
        if (n.x.indexOf(t) >= 0) { p += 1 + Math.min(4, n.x.split(t).length - 1); }
        if (!p) { return null; }
        punti += p;
      }
      return { n: n, punti: punti };
    }).filter(Boolean).sort(function (a, b) { return b.punti - a.punti; }).slice(0, 10);
    if (!trovati.length) {
      risultati.innerHTML = '<p style="padding:8px 10px;margin:0;color:var(--testo-tenue)">Nessun risultato</p>';
    } else {
      risultati.innerHTML = trovati.map(function (r) {
        var p = r.n.p;
        return '<a href="' + base + p.u + '"><small>' + escape(p.s) + "</small>" + escape(p.t) +
          '<span class="estratto">' + estratto(p, termini[0]) + "</span></a>";
      }).join("");
    }
    risultati.hidden = false;
  }

  if (campo && risultati) {
    campo.addEventListener("input", function () { cerca(campo.value); });
    campo.addEventListener("keydown", function (e) {
      if (e.key === "Escape") { risultati.hidden = true; campo.blur(); }
      if (e.key === "Enter") { var primo = risultati.querySelector("a"); if (primo) { window.location.href = primo.href; } }
    });
    document.addEventListener("click", function (e) {
      if (!risultati.contains(e.target) && e.target !== campo) { risultati.hidden = true; }
    });
    document.addEventListener("keydown", function (e) {
      if (e.key === "/" && document.activeElement !== campo && !/input|textarea/i.test(document.activeElement.tagName)) {
        e.preventDefault(); campo.focus();
      }
    });
  }

  preparaPassi();
  aggiornaMenu();
})();
