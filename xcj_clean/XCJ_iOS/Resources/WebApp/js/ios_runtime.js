(function () {
  "use strict";

  const ASSET_PACK = {};
  const IMAGE_CACHE = new Map();
  let backCanvas = null;
  let backCtx = null;
  let frontCanvas = null;
  let frontCtx = null;
  let logicalW = 780;
  let logicalH = 360;
  let renderScale = 2;

  let pointerHandler = null;
  let keyHandler = null;
  let hideHandler = null;
  let showHandler = null;
  let safeAreaHandler = null;

  function computeLogicalWidth() {
    const w = Math.max(window.innerWidth || 780, window.innerHeight || 360);
    const h = Math.min(window.innerWidth || 780, window.innerHeight || 360);
    if (!h) return 780;
    let wide = (Math.round((360 * w) / h) + 1) & ~1;
    if (wide < 640) wide = 640;
    return wide;
  }

  function computeMetricsArray() {
    const rw = Math.max(window.innerWidth || 780, window.innerHeight || 360);
    const rh = Math.min(window.innerWidth || 780, window.innerHeight || 360);
    const lw = computeLogicalWidth();
    const scale = rh > 0 ? rh / 360.0 : 1.0;
    const nat = window.__xcjNativeSafeInsets || null;
    const sL = nat ? Math.max(22, Math.ceil(nat.left / scale)) : 22;
    const sT = nat ? Math.max(8, Math.ceil(nat.top / scale)) : 8;
    const sR = nat ? Math.max(22, Math.ceil(nat.right / scale)) : 22;
    const sB = nat ? Math.max(10, Math.ceil(nat.bottom / scale)) : 10;
    const dpr = window.devicePixelRatio || 1;
    return [lw, 360, sL, sT, sR, sB, Math.round(rw * dpr), Math.round(rh * dpr)];
  }

  window.__xcjGetMetrics = computeMetricsArray;

  window.xcjUpdateSafeInsets = function (leftPx, topPx, rightPx, bottomPx) {
    window.__xcjNativeSafeInsets = {
      left: leftPx || 0,
      top: topPx || 0,
      right: rightPx || 0,
      bottom: bottomPx || 0
    };
    const m = computeMetricsArray();
    if (safeAreaHandler) {
      safeAreaHandler(m[0], m[1], m[2], m[3], m[4], m[5]);
    }
  };

  window.__xcjInitBackBuffer = function (lw, lh, rScale) {
    logicalW = lw || 780;
    logicalH = lh || 360;
    renderScale = rScale || 2;

    frontCanvas = document.getElementById("gameCanvas");
    frontCanvas.width = logicalW * renderScale;
    frontCanvas.height = logicalH * renderScale;
    frontCtx = frontCanvas.getContext("2d", { alpha: false });
    frontCtx.imageSmoothingEnabled = true;
    frontCtx.imageSmoothingQuality = "high";

    backCanvas = document.createElement("canvas");
    backCanvas.width = logicalW * renderScale;
    backCanvas.height = logicalH * renderScale;
    backCtx = backCanvas.getContext("2d", { alpha: false });
    backCtx.imageSmoothingEnabled = true;
    backCtx.imageSmoothingQuality = "high";
    backCtx.scale(renderScale, renderScale);
    return backCtx;
  };

  window.__xcjPresentBackBuffer = function () {
    if (!frontCtx || !backCanvas) return;
    frontCtx.drawImage(backCanvas, 0, 0);
  };

  function b64ToUint8(b64) {
    const bin = atob(b64);
    const out = new Uint8Array(bin.length);
    for (let i = 0; i < bin.length; i++) {
      out[i] = bin.charCodeAt(i);
    }
    return out;
  }

  window.__xcjReadAssetBytes = function (path) {
    const norm = path.charAt(0) === "/" ? path.substring(1) : path;
    return ASSET_PACK[norm] || null;
  };

  window.__xcjLoadImage = function (path, cb) {
    const norm = path.charAt(0) === "/" ? path.substring(1) : path;
    if (IMAGE_CACHE.has(norm)) {
      const cached = IMAGE_CACHE.get(norm);
      Promise.resolve().then(function () { cb(cached); });
      return;
    }
    const img = new Image();
    img.onload = function () {
      IMAGE_CACHE.set(norm, img);
      cb(img);
    };
    img.onerror = function () {
      cb(null);
    };
    img.src = "assets/" + norm;
  };

  // Native iOS Swift AVAudioPlayer bridge with WebAudio HTMLAudio fallback for desktop testing
  const hasNativeAudio = !!(window.webkit && window.webkit.messageHandlers && window.webkit.messageHandlers.xcjAudio);
  const webBgmMap = new Map();
  const webSfxMap = new Map();
  let webBgmVol = 0.6;

  function postNativeAudio(payload) {
    window.webkit.messageHandlers.xcjAudio.postMessage(payload);
  }

  window.__xcjAudio = {
    prepareBgm: function (id, path) {
      if (hasNativeAudio) {
        postNativeAudio({ op: "prepareBgm", id: id, path: path });
        return;
      }
      if (!webBgmMap.has(id)) {
        const a = new Audio("assets/" + path);
        a.preload = "auto";
        a.volume = webBgmVol;
        webBgmMap.set(id, a);
      }
    },
    playBgm: function (id, loopCount, fromStart) {
      if (hasNativeAudio) {
        postNativeAudio({ op: "playBgm", id: id, loopCount: loopCount, fromStart: !!fromStart });
        return;
      }
      const a = webBgmMap.get(id);
      if (!a) return;
      a.loop = loopCount === -1 || loopCount > 1;
      a.volume = webBgmVol;
      if (fromStart) {
        try { a.currentTime = 0; } catch (_) {}
      }
      a.play().catch(function () {});
    },
    stopBgm: function (id) {
      if (hasNativeAudio) {
        postNativeAudio({ op: "stopBgm", id: id });
        return;
      }
      const a = webBgmMap.get(id);
      if (a) a.pause();
    },
    closeBgm: function (id) {
      if (hasNativeAudio) {
        postNativeAudio({ op: "closeBgm", id: id });
        return;
      }
      const a = webBgmMap.get(id);
      if (a) {
        a.pause();
        webBgmMap.delete(id);
      }
    },
    setBgmVolume: function (vol01) {
      webBgmVol = Math.max(0, Math.min(1, vol01));
      if (hasNativeAudio) {
        postNativeAudio({ op: "setBgmVolume", vol: webBgmVol });
        return;
      }
      webBgmMap.forEach(function (a) { a.volume = webBgmVol; });
    },
    initSfx: function (sfxId) {
      if (hasNativeAudio) {
        postNativeAudio({ op: "initSfx", id: sfxId });
        return;
      }
      webSfxMap.set(sfxId, "assets/data/effect/" + sfxId + ".mp3");
    },
    playSfx: function (sfxId, vol01) {
      const v = Math.max(0, Math.min(1, vol01));
      if (hasNativeAudio) {
        postNativeAudio({ op: "playSfx", id: sfxId, vol: v });
        return;
      }
      const url = webSfxMap.get(sfxId) || ("assets/data/effect/" + sfxId + ".mp3");
      const a = new Audio(url);
      a.volume = v;
      a.play().catch(function () {});
    },
    releaseSfx: function () {
      if (hasNativeAudio) {
        postNativeAudio({ op: "releaseSfx" });
        return;
      }
      webSfxMap.clear();
    }
  };

  // Persistent RMS save store backed by Swift Documents/xcj_rms + localStorage
  const hasNativeRms = !!(window.webkit && window.webkit.messageHandlers && window.webkit.messageHandlers.xcjRms);
  window.__xcjRmsCache = window.__xcjRmsCache || {};

  window.__xcjRms = {
    loadStoreJson: function (name) {
      if (Object.prototype.hasOwnProperty.call(window.__xcjRmsCache, name)) {
        return window.__xcjRmsCache[name];
      }
      try {
        const val = localStorage.getItem("xcj_rms_" + name);
        if (val !== null) {
          window.__xcjRmsCache[name] = val;
        }
        return val;
      } catch (_) {
        return null;
      }
    },
    saveStoreJson: function (name, val) {
      window.__xcjRmsCache[name] = val;
      try { localStorage.setItem("xcj_rms_" + name, val); } catch (_) {}
      if (hasNativeRms) {
        window.webkit.messageHandlers.xcjRms.postMessage({ op: "save", name: name, value: val });
      }
    },
    deleteStore: function (name) {
      delete window.__xcjRmsCache[name];
      try { localStorage.removeItem("xcj_rms_" + name); } catch (_) {}
      if (hasNativeRms) {
        window.webkit.messageHandlers.xcjRms.postMessage({ op: "delete", name: name });
      }
    }
  };

  function mapClientToLogical(clientX, clientY) {
    if (!frontCanvas) return [0, 0];
    const rect = frontCanvas.getBoundingClientRect();
    const scale = Math.min(rect.width / logicalW, rect.height / logicalH);
    if (scale <= 0) return [0, 0];
    const drawW = logicalW * scale;
    const drawH = logicalH * scale;
    const offX = rect.left + (rect.width - drawW) * 0.5;
    const offY = rect.top + (rect.height - drawH) * 0.5;
    const lx = Math.floor((clientX - offX) / scale);
    const ly = Math.floor((clientY - offY) / scale);
    return [lx, ly];
  }

  function setupEvents() {
    const target = document.getElementById("gameCanvas");
    let mouseDown = false;
    let activeTouchId = null;

    target.addEventListener("touchstart", function (e) {
      e.preventDefault();
      if (!pointerHandler || e.changedTouches.length === 0) return;
      if (activeTouchId !== null && e.touches) {
        for (let i = 0; i < e.touches.length; i++) {
          if (e.touches[i].identifier === activeTouchId) {
            return;
          }
        }
      }
      const t = e.changedTouches[0];
      activeTouchId = t.identifier;
      const p = mapClientToLogical(t.clientX, t.clientY);
      pointerHandler(0, p[0], p[1]);
    }, { passive: false });

    target.addEventListener("touchmove", function (e) {
      e.preventDefault();
      if (!pointerHandler) return;
      for (let i = 0; i < e.changedTouches.length; i++) {
        const t = e.changedTouches[i];
        if (activeTouchId === null || t.identifier === activeTouchId) {
          const p = mapClientToLogical(t.clientX, t.clientY);
          pointerHandler(2, p[0], p[1]);
          break;
        }
      }
    }, { passive: false });

    function onTouchDone(e) {
      e.preventDefault();
      if (!pointerHandler) {
        if (!e.touches || e.touches.length === 0) activeTouchId = null;
        return;
      }
      for (let i = 0; i < e.changedTouches.length; i++) {
        const t = e.changedTouches[i];
        if (activeTouchId === null || t.identifier === activeTouchId) {
          const p = mapClientToLogical(t.clientX, t.clientY);
          pointerHandler(1, p[0], p[1]);
          activeTouchId = null;
          break;
        }
      }
      if (!e.touches || e.touches.length === 0) {
        activeTouchId = null;
      }
    }
    target.addEventListener("touchend", onTouchDone, { passive: false });
    target.addEventListener("touchcancel", onTouchDone, { passive: false });

    target.addEventListener("mousedown", function (e) {
      mouseDown = true;
      if (!pointerHandler) return;
      const p = mapClientToLogical(e.clientX, e.clientY);
      pointerHandler(0, p[0], p[1]);
    });
    window.addEventListener("mousemove", function (e) {
      if (!mouseDown || !pointerHandler) return;
      const p = mapClientToLogical(e.clientX, e.clientY);
      pointerHandler(2, p[0], p[1]);
    });
    window.addEventListener("mouseup", function (e) {
      if (!mouseDown) return;
      mouseDown = false;
      if (!pointerHandler) return;
      const p = mapClientToLogical(e.clientX, e.clientY);
      pointerHandler(1, p[0], p[1]);
    });

    function mapKey(code) {
      switch (code) {
        case "ArrowUp": case "KeyW": return -1;
        case "ArrowDown": case "KeyS": return -2;
        case "ArrowLeft": case "KeyA": return -3;
        case "ArrowRight": case "KeyD": return -4;
        case "Enter": case "Space": return -5;
        case "Escape": case "Backspace": return -7;
        default: return 0;
      }
    }
    window.addEventListener("keydown", function (e) {
      const k = mapKey(e.code);
      if (k !== 0 && keyHandler) {
        e.preventDefault();
        keyHandler(1, k);
      }
    });
    window.addEventListener("keyup", function (e) {
      const k = mapKey(e.code);
      if (k !== 0 && keyHandler) {
        e.preventDefault();
        keyHandler(0, k);
      }
    });

    document.addEventListener("visibilitychange", function () {
      if (document.hidden) {
        if (hideHandler) hideHandler();
      } else {
        if (showHandler) showHandler();
      }
    });
  }

  window.__xcjRegisterHandlers = function (p, k, h, s, sa) {
    pointerHandler = p;
    keyHandler = k;
    hideHandler = h;
    showHandler = s;
    safeAreaHandler = sa;
    setupEvents();
  };

  window.__xcjAppLifecycle = function (active) {
    if (active) {
      if (showHandler) showHandler();
    } else {
      if (hideHandler) hideHandler();
    }
  };

  window.__xcjBoot = async function () {
    try {
      const resp = await fetch("assets/data_pack.json");
      const raw = await resp.json();
      const keys = Object.keys(raw);
      for (let i = 0; i < keys.length; i++) {
        ASSET_PACK[keys[i]] = b64ToUint8(raw[keys[i]]);
      }
      if (typeof main === "function") {
        main([]);
      } else {
        console.error("TeaVM main() not found!");
      }
    } catch (err) {
      console.error("XCJ boot failed:", err);
    }
  };
})();
