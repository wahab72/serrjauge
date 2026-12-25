/**
 * SerrJauge — liquid gauge custom element for Vaadin.
 * <serr-jauge value="42" max="100" symbol="%" wave-dir="1" decimals="0"
 *              wave-ms="3000" wave-count="2" wave-height="4.5"
 *              bubbles back-wave logo-url="https://…/logo.png"></serr-jauge>
 *
 * Engine: native SVG + requestAnimationFrame. ZERO JavaScript dependency.
 * Self-contained: shadow DOM with its own stylesheet — nothing expected from
 * the host page, but the host can recolor everything via CSS custom
 * properties (they inherit through the shadow boundary):
 *
 *   --sj-water-top / --sj-water-mid / --sj-water-bottom  (gradient, default teal)
 *   --sj-back        back wave (default #4C8FA8)
 *   --sj-bg          inner background (default #EAF2F5)
 *   --sj-ring        outer ring (default #0B3D4E)
 *   --sj-halo        100 % celebration halo (default #FF7900)
 *   --sj-text        counter, dry part (default #0B3D4E)
 *   --sj-text-on-water  counter, underwater part (default #FFFFFF)
 *   --sj-bubble      bubbles (default #FFFFFF)
 *   --sj-size        host width (default min(280px, 70vw))
 *   --sj-font        counter font (default: inherited)
 *
 * Attributes (all optional): value, max, symbol, wave-dir (1 | -1, -1 = RTL),
 *   wave-ms (>= 300), wave-count, wave-height, bubbles, back-wave (on | off —
 *   ON by default, "off" disables, removal restores the default), decimals
 *   (0-3), logo-url (watermark image, none by default).
 *
 * Event: "sj-full" — CustomEvent(detail: {value}) dispatched ONCE each time
 *   the value reaches max, re-armed when it falls back under 95 %.
 *
 * i18n: the component is silent — symbol and wave direction are injected.
 * prefers-reduced-motion: waves frozen, no bubbles, instant level, static halo.
 *
 * Copyright 2026 Wahab (SERRWORKS)
 * SPDX-License-Identifier: Apache-2.0
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy
 * of the License at http://www.apache.org/licenses/LICENSE-2.0
 */
class SerrJaugeElement extends HTMLElement {

  static get observedAttributes() {
    return ['value', 'max', 'symbol', 'wave-dir', 'wave-ms', 'wave-count',
      'wave-height', 'bubbles', 'back-wave', 'decimals', 'logo-url'];
  }

  constructor() {
    super();
    // attachShadow ne peut être appelé qu'une fois : racine créée ici.
    this._root = this.attachShadow({ mode: 'open' });
    const style = document.createElement('style');
    style.textContent = SerrJaugeElement._style;
    this._root.appendChild(style);
    this._gauge = null;
    this._svg = null;
  }

  connectedCallback() {
    if (this._gauge) return;
    this._svg = document.createElementNS(SJ.NS, 'svg');
    this._svg.setAttribute('viewBox', '0 0 ' + SJ.VB_W + ' ' + SJ.VB_H);
    this._svg.setAttribute('role', 'img');
    this._root.appendChild(this._svg);
    this._gauge = new SJ.Gauge(this._svg, this._readCfg());
    this._gauge.onFull((v) => this.dispatchEvent(
      new CustomEvent('sj-full', { detail: { value: v } })));
    this._gauge.start();
  }

  disconnectedCallback() {
    if (!this._gauge) return;
    this._gauge.destroy();
    this._gauge = null;
    if (this._svg) { this._svg.remove(); this._svg = null; }
  }

  attributeChangedCallback(name, oldValue, newValue) {
    if (!this._gauge || oldValue === newValue) return;
    this._apply(name);
  }

  // ---- Propriétés refléchies sur les attributs (API JS/Hilla/React + Flow setProperty) ----
  /** Valeur cible (clampée par max côté moteur). el.value = 42. */
  get value() {
    return this._gauge ? this._gauge.target : this._num('value', 0);
  }
  set value(v) { this.setAttribute('value', v); }

  get max() { return this._num('max', 100); }
  set max(v) { this.setAttribute('max', v); }

  get symbol() { return this.getAttribute('symbol') ?? '%'; }
  set symbol(v) { this.setAttribute('symbol', v ?? '%'); }

  get waveDir() { return this._num('wave-dir', 1) < 0 ? -1 : 1; }
  set waveDir(v) { this.setAttribute('wave-dir', Number(v) < 0 ? -1 : 1); }

  get waveMs() { return this._num('wave-ms', 3000); }
  set waveMs(v) { this.setAttribute('wave-ms', v); }

  get waveCount() { return this._num('wave-count', 2); }
  set waveCount(v) { this.setAttribute('wave-count', v); }

  get waveHeight() { return this._num('wave-height', 4.5); }
  set waveHeight(v) { this.setAttribute('wave-height', v); }

  get decimals() { return this._num('decimals', 0); }
  set decimals(v) { this.setAttribute('decimals', v); }

  get logoUrl() { return this.getAttribute('logo-url'); }
  set logoUrl(v) { v == null ? this.removeAttribute('logo-url') : this.setAttribute('logo-url', v); }

  get bubbles() { return this._attrOn('bubbles', true); }
  set bubbles(on) { on ? this.removeAttribute('bubbles') : this.setAttribute('bubbles', 'off'); }

  get backWave() { return this._attrOn('back-wave', true); }
  set backWave(on) { on ? this.removeAttribute('back-wave') : this.setAttribute('back-wave', 'off'); }

  // ---------------------------------------------------------------- private

  _num(name, dflt) {
    const n = parseFloat(this.getAttribute(name));
    return Number.isFinite(n) ? n : dflt;
  }

  _flag(name, dflt) {
    return this.hasAttribute(name) ? true : dflt;
  }

  /** Attribut enumere on|off : absence = defaut, "off" = coupe, le reste = on. */
  _attrOn(name, dflt) {
    const v = this.getAttribute(name);
    if (v == null) return dflt;
    return String(v).toLowerCase() !== 'off';
  }

  _readCfg() {
    return {
      value: this._num('value', 0),
      maxValue: this._num('max', 100),
      symbol: this.getAttribute('symbol') ?? '%',
      waveDir: this._num('wave-dir', 1) < 0 ? -1 : 1,
      waveMs: this._num('wave-ms', 3000),
      waveCount: Math.max(1, this._num('wave-count', 2)),
      waveHeight: this._num('wave-height', 4.5),
      bubbleCount: 14,
      bubbles: this._attrOn('bubbles', true),
      backWave: this._attrOn('back-wave', true),
      decimals: Math.max(0, Math.min(3, this._num('decimals', 0) | 0)),
      logoUrl: this.getAttribute('logo-url')
    };
  }

  _apply(name) {
    const g = this._gauge;
    if (!g) return;
    switch (name) {
      case 'value': g.update(this._num('value', 0)); break;
      case 'max': g.maxValue = Math.max(0.000001, this._num('max', 100)); g.update(g.target); break;
      case 'symbol': g.symbol = this.getAttribute('symbol') ?? '%'; g.render(0); break;
      case 'wave-dir': g.waveDir = this._num('wave-dir', 1) < 0 ? -1 : 1; break;
      case 'wave-ms': g.setSpeed(this._num('wave-ms', 3000)); break;
      case 'wave-count':
        g.waveCount = Math.max(1, this._num('wave-count', 2));
        g.waveLen = (2 * g.rEau) / g.waveCount;
        g.render(0);
        break;
      case 'wave-height': g.waveHeight = this._num('wave-height', 4.5); break;
      case 'bubbles': g.setBubbles(this._attrOn('bubbles', true)); break;
      case 'back-wave': g.setBackWave(this._attrOn('back-wave', true)); break;
      case 'decimals':
        g.decimals = Math.max(0, Math.min(3, this._num('decimals', 0) | 0));
        g.render(0);
        break;
      case 'logo-url': g.setLogo(this.getAttribute('logo-url')); break;
    }
  }
}

/** Feuille auto-portée : rien n'est attendu de la page hôte. */
SerrJaugeElement._style = `
  :host { display: inline-block; width: var(--sj-size, min(280px, 70vw)); }
  svg { display: block; width: 100%; height: auto; }
  .sj-text { font-family: var(--sj-font, inherit); }
  .sj-stop-a { stop-color: var(--sj-water-top, #1A6E86); }
  .sj-stop-b { stop-color: var(--sj-water-mid, #0B3D4E); }
  .sj-stop-c { stop-color: var(--sj-water-bottom, #072A38); }
  .sj-bg { fill: var(--sj-bg, #EAF2F5); }
  .sj-ring { stroke: var(--sj-ring, #0B3D4E); }
  .sj-back { fill: var(--sj-back, #4C8FA8); }
  .sj-bubble { fill: var(--sj-bubble, #FFFFFF); }
  .sj-text-full { fill: var(--sj-text, #0B3D4E); }
  .sj-text-wave { fill: var(--sj-text-on-water, #FFFFFF); }
  .sj-pulse { stroke: var(--sj-halo, #FF7900); opacity: 0; }
  svg.sj-full .sj-pulse { animation: sj-pulse 1.6s ease-out infinite; }
  @keyframes sj-pulse {
    0% { opacity: 0; stroke-width: 2; }
    35% { opacity: .85; }
    100% { opacity: 0; stroke-width: 5; }
  }
  @media (prefers-reduced-motion: reduce) {
    svg.sj-full .sj-pulse { animation: none; opacity: .55; }
  }
`;

/** Moteur (transcription du composant prouvé en production — voir README). */
const SJ = (function () {
  "use strict";
  const NS = "http://www.w3.org/2000/svg";
  // 200 = 2*cx. 212 = cy + R + halo + marge basse (parité visuelle du lab).
  const VB_W = 200, VB_H = 212;
  let uid = 0;

  function el(tag, attrs, parent) {
    const n = document.createElementNS(NS, tag);
    for (const k in attrs) n.setAttribute(k, attrs[k]);
    if (parent) parent.appendChild(n);
    return n;
  }

  /** Chemin d'eau : sinusoïde en tête, fermé sous la jauge. */
  function waterPath(ySurf, h, phase, x0, x1, waveLen, yBottom) {
    const N = 56;
    let d = "";
    for (let i = 0; i <= N; i++) {
      const x = x0 + ((x1 - x0) * i) / N;
      const y = ySurf + Math.sin(phase + (x / waveLen) * 2 * Math.PI) * h;
      d += (i === 0 ? "M" : "L") + x.toFixed(1) + " " + y.toFixed(1) + " ";
    }
    return d + "L" + x1 + " " + yBottom + " L" + x0 + " " + yBottom + " Z";
  }

  class Gauge {
    constructor(svg, cfg) {
      const c = cfg || {};
      this.svg = typeof svg === "string" ? document.getElementById(svg) : svg;
      if (!this.svg) throw new Error("SerrJauge : SVG hôte introuvable");

      // ---- Configuration (identité teal/or par défaut, recolorable --sj-*) ----
      this.maxValue = c.maxValue ?? 100;
      this.symbol = c.symbol ?? "%";
      this.waveDir = c.waveDir ?? 1;
      this.waveMs = c.waveMs ?? 3000;          // durée d'une période de vague
      this.waveCount = c.waveCount ?? 2;       // vagues simultanées sur le diamètre
      this.waveHeight = c.waveHeight ?? 4.5;   // amplitude (unités viewBox)
      this.bubbleCount = c.bubbleCount ?? 14;
      this.decimals = c.decimals ?? 0;
      this.reduced = window.matchMedia
        && window.matchMedia("(prefers-reduced-motion: reduce)").matches;
      // Le flag suit les changements système en direct (graceful degradation).
      if (window.matchMedia && window.matchMedia.addEventListener) {
        this._mq = window.matchMedia("(prefers-reduced-motion: reduce)");
        this._onMq = (e) => { this.reduced = e.matches; };
        this._mq.addEventListener("change", this._onMq);
      }

      this.target = 0; this.cur = 0;
      this.phase = Math.PI / 5;
      this.running = false; this.raf = 0; this.last = 0;
      this._fullCb = null; this._fired = false;

      this._build(c);
      if (c.value != null) this.update(c.value); else this.render(0);
    }

    _build(c) {
      const s = this.svg, id = ++uid;
      const cx = 100, cy = 100, R = 88, rEau = 77;
      this.cx = cx; this.cy = cy; this.rEau = rEau;
      this.x0 = cx - rEau - 7; this.x1 = cx + rEau + 7;
      this.waveLen = (2 * rEau) / this.waveCount;

      s.innerHTML = "";
      const defs = el("defs", {}, s);
      const grad = el("linearGradient", { id: "sj-w" + id, x1: 0, y1: 0, x2: 0, y2: 1 }, defs);
      el("stop", { offset: "0%", class: "sj-stop-a" }, grad);
      el("stop", { offset: "55%", class: "sj-stop-b" }, grad);
      el("stop", { offset: "100%", class: "sj-stop-c" }, grad);
      this.clipA = el("path", {}, el("clipPath", { id: "sj-ca" + id }, defs));
      this.clipB = el("path", {}, el("clipPath", { id: "sj-cb" + id }, defs));

      // Fond interne + anneau
      el("circle", { cx: cx, cy: cy, r: rEau + 3.5, class: "sj-bg" }, s);
      el("circle", { cx: cx, cy: cy, r: R, fill: "none", "stroke-width": 5, class: "sj-ring" }, s);
      // Halo de célébration (activé à 100 % par la classe sj-full)
      this.pulse = el("circle", { cx: cx, cy: cy, r: R + 5, fill: "none",
        "stroke-width": 2.5, class: "sj-pulse" }, s);

      // Vague arrière (claire, décalée — profondeur). CERCLE, pas rect :
      // l'eau ne doit JAMAIS déborder du conteneur rond (leçon lab 7 nov).
      this.gBack = el("g", { "clip-path": "url(#sj-cb" + id + ")" }, s);
      el("circle", { cx: cx, cy: cy, r: rEau, opacity: 0.85, class: "sj-back" }, this.gBack);

      // Texte hors eau (recouvert par l'eau montante)
      this.tFull = el("text", { x: cx, y: cy + 13, "text-anchor": "middle",
        "font-size": 38, "font-weight": 800, class: "sj-text sj-text-full" }, s);

      // Eau principale (clippée) : dégradé + logo + bulles + texte dans l'eau.
      // CERCLE rempli : intersection vague ∩ rond = l'eau reste DANS la jauge.
      this.gFront = el("g", { "clip-path": "url(#sj-ca" + id + ")" }, s);
      el("circle", { cx: cx, cy: cy, r: rEau, fill: "url(#sj-w" + id + ")" }, this.gFront);
      this.gLogo = el("g", {}, this.gFront);
      this.gBub = el("g", {}, this.gFront);
      this.tWave = el("text", { x: cx, y: cy + 13, "text-anchor": "middle",
        "font-size": 38, "font-weight": 800, class: "sj-text sj-text-wave" }, this.gFront);

      this.setLogo(c.logoUrl ?? null);
      this._seedBubbles();
      if (c.bubbles === false) this.setBubbles(false);
      if (c.backWave === false) this.setBackWave(false);
    }

    _seedBubbles() {
      this.bubbles = [];
      this.gBub.innerHTML = "";
      if (this.reduced) return;
      for (let i = 0; i < this.bubbleCount; i++) {
        const b = { x: 0, y: 0, r: 0, vy: 0, wob: 0, a: 0, el: null };
        b.el = el("circle", { class: "sj-bubble" }, this.gBub);
        this.bubbles.push(b);
        this._respawn(b, true);
      }
    }

    _respawn(b, anywhere) {
      const r = this.rEau;
      b.x = this.cx + (Math.random() * 2 - 1) * r * 0.82;
      b.y = anywhere ? this.cy + (Math.random() * 2 - 0.6) * r * 0.7
                     : this.cy + r - 3;
      b.r = 0.9 + Math.random() * 1.8;
      b.vy = 7 + Math.random() * 13;
      b.wob = 0.6 + Math.random() * 1.6;
      b.a = Math.random() * Math.PI * 2;
      b.el.setAttribute("r", b.r.toFixed(2));
      b.el.setAttribute("opacity", (0.25 + Math.random() * 0.4).toFixed(2));
    }

    /** Watermark : image optionnelle — AUCUN logo par défaut (l'add-on est neutre). */
    setLogo(url) {
      this.gLogo.innerHTML = "";
      if (!url) return;
      el("image", { x: 74, y: 74, width: 52, height: 52, href: url,
        preserveAspectRatio: "xMidYMid meet", opacity: String(0.16) }, this.gLogo);
    }

    update(v) {
      this.target = Math.max(0, Math.min(this.maxValue, Number(v) || 0));
      // Hors animation (stop) : la jauge suit quand même la cible —
      // un pas de lissage par événement (slider) donne le glissement naturel.
      if (!this.running) this.render(this.reduced ? 0 : 0.2);
    }

    setBubbles(on) {
      this.gBub.style.display = on ? "" : "none";
    }

    setBackWave(on) {
      this.gBack.style.display = on ? "" : "none";
    }

    setSpeed(ms) {
      this.waveMs = Math.max(300, ms | 0);
    }

    onFull(cb) { this._fullCb = cb; }

    start() {
      if (this.running) return;
      this.running = true;
      this.last = performance.now();
      const tick = (now) => {
        if (!this.running) return;
        this.render(Math.min(64, now - this.last) / 1000);
        this.last = now;
        this.raf = requestAnimationFrame(tick);
      };
      this.raf = requestAnimationFrame(tick);
    }

    stop() {
      this.running = false;
      cancelAnimationFrame(this.raf);
    }

    destroy() {
      this.stop();
      if (this._mq && this._onMq) this._mq.removeEventListener("change", this._onMq);
      this.svg.innerHTML = "";
      this.svg.classList.remove("sj-full");
    }

    /** Un rendu : niveau lissé, vagues, bulles, compteurs. dt en secondes. */
    render(dt) {
      const frac = this.target / this.maxValue;
      // Lissage exponentiel (τ = 140 ms) ; snap en reduced-motion
      this.cur += (frac - this.cur) * (this.reduced ? 1 : 1 - Math.exp(-dt / 0.14));
      if (Math.abs(frac - this.cur) < 0.0005) this.cur = frac;

      const cur = this.cur;
      const ySurf = this.cy + this.rEau - 2 * this.rEau * cur;
      // Hauteur de vague réduite près de 0 % et 100 % (jamais "plein/vide faux")
      const h = this.reduced ? 0 : this.waveHeight * Math.sin(Math.PI * Math.max(0.02, Math.min(0.98, cur)));

      this.clipA.setAttribute("d",
        waterPath(ySurf, h, this.phase, this.x0, this.x1, this.waveLen, VB_H));
      // Vague arrière : décalée vers le haut proportionnellement au niveau
      // (lift nul à 0 % et 100 %) — sinon une bande d'eau subsiste à 0 %.
      const lift = this.reduced ? 0 : 3.5 * Math.sin(Math.PI * Math.max(0, Math.min(1, cur)));
      this.clipB.setAttribute("d",
        waterPath(ySurf - lift, h * 1.25, this.phase * 0.85 + 2.4,
          this.x0, this.x1, this.waveLen * 0.9, VB_H));
      if (!this.reduced) this.phase += ((2 * Math.PI) / this.waveMs) * 1000 * dt * this.waveDir;

      // Compteur aligné sur le niveau affiché (cohérence eau/compteur)
      const shown = this.decimals > 0
        ? (this.maxValue * cur).toFixed(this.decimals)
        : String(Math.round(this.maxValue * cur));
      const txt = shown + this.symbol;
      if (this.tFull.textContent !== txt) {
        this.tFull.textContent = txt;
        this.tWave.textContent = txt;
        this.svg.setAttribute("aria-label", txt);
      }

      // Bulles : montent, wobble, réapparaissent en bas
      if (this.running && !this.reduced) {
        for (const b of this.bubbles) {
          b.y -= b.vy * dt;
          b.x += Math.sin(this.phase * b.wob + b.a) * 0.06;
          if (b.y < ySurf + 2.5) this._respawn(b, false);
          b.el.setAttribute("cx", b.x.toFixed(1));
          b.el.setAttribute("cy", b.y.toFixed(1));
        }
      }

      // État "plein" : halo (pulsé, statique en reduced-motion via CSS) + événement unique
      const full = frac >= 0.999;
      this.svg.classList.toggle("sj-full", full);
      if (full && !this._fired) {
        this._fired = true;
        if (this._fullCb) this._fullCb(this.target);
      }
      if (!full && frac < 0.95) this._fired = false;
    }
  }

  return { Gauge, el, NS, VB_W, VB_H, waterPath };
})();

customElements.define('serr-jauge', SerrJaugeElement);
