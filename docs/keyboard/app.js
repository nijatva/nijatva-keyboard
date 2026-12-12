// ---------------------------------------------------------------------------
// Roman → Devanagari. Ported from Transliterator.java, same tables and rules.
// ---------------------------------------------------------------------------
const VOWELS = [
  ["ai", "ऐ", "ै"], ["au", "औ", "ौ"], ["aa", "आ", "ा"], ["ee", "ई", "ी"],
  ["ii", "ई", "ी"], ["oo", "ऊ", "ू"], ["uu", "ऊ", "ू"], ["RRi", "ऋ", "ृ"],
  ["Ri", "ऋ", "ृ"], ["A", "आ", "ा"], ["I", "ई", "ी"], ["U", "ऊ", "ू"],
  ["a", "अ", ""], ["i", "इ", "ि"], ["u", "उ", "ु"], ["e", "ए", "े"], ["o", "ओ", "ो"],
];
const CONSONANTS = [
  ["chh", "छ"], ["C", "छ"], ["ksh", "क्ष"], ["jny", "ज्ञ"], ["shr", "श्र"],
  ["Rh", "ढ़"], ["Th", "ठ"], ["Dh", "ढ"], ["kh", "ख"], ["gh", "घ"], ["ch", "च"],
  ["jh", "झ"], ["th", "थ"], ["dh", "ध"], ["ph", "फ"], ["bh", "भ"], ["sh", "श"],
  ["Sh", "ष"], ["tr", "त्र"], ["ng", "ङ"], ["k", "क"], ["K", "ख़"], ["g", "ग"],
  ["G", "ग़"], ["c", "च"], ["j", "ज"], ["T", "ट"], ["D", "ड"], ["N", "ण"],
  ["t", "त"], ["d", "द"], ["n", "न"], ["p", "प"], ["b", "ब"], ["m", "म"],
  ["y", "य"], ["r", "र"], ["l", "ल"], ["L", "ळ"], ["v", "व"], ["w", "व"],
  ["S", "ष"], ["s", "स"], ["h", "ह"], ["q", "क़"], ["f", "फ़"], ["z", "ज़"],
  ["R", "ड़"], ["x", "क्स"],
];
const SIGNS = [["M", "ं"], ["H", "ः"], ["~", "ँ"]];
const MAX_KEY = 3;
const KEEP_AFTER_NASAL = ["y", "r", "l", "v", "w", "h", "n", "m", "N", "M"];

const lookup = (table, key) => table.find((entry) => entry[0] === key) || null;

function nasalisesBefore(roman, index) {
  if (index >= roman.length) return false;
  const rest = roman.slice(index);
  if (KEEP_AFTER_NASAL.some((k) => rest.startsWith(k))) return false;
  const max = Math.min(MAX_KEY, rest.length);
  for (let length = max; length >= 1; length--) {
    if (lookup(CONSONANTS, rest.slice(0, length))) return true;
  }
  return false;
}

function convert(roman, assimilate = true) {
  if (!roman) return "";
  let out = "";
  let i = 0;
  let afterConsonant = false;
  while (i < roman.length) {
    let matched = false;
    const max = Math.min(MAX_KEY, roman.length - i);
    for (let length = max; length >= 1 && !matched; length--) {
      const slice = roman.slice(i, i + length);

      const consonant = lookup(CONSONANTS, slice);
      if (consonant) {
        const letter = consonant[1];
        if (assimilate && (letter === "न" || letter === "म") && nasalisesBefore(roman, i + length)) {
          if (afterConsonant) out += "्";
          out += "ं";
          afterConsonant = false;
        } else {
          if (afterConsonant) out += "्";
          out += letter;
          afterConsonant = true;
        }
        i += length;
        matched = true;
        continue;
      }

      const vowel = lookup(VOWELS, slice);
      if (vowel) {
        out += afterConsonant ? vowel[2] : vowel[1];
        afterConsonant = false;
        i += length;
        matched = true;
        continue;
      }

      const sign = lookup(SIGNS, slice);
      if (sign) {
        out += sign[1];
        afterConsonant = false;
        i += length;
        matched = true;
      }
    }
    if (!matched) {
      out += roman[i];
      afterConsonant = false;
      i++;
    }
  }
  return out;
}

function candidates(roman) {
  if (!roman) return [];
  const list = [convert(roman, true)];
  const add = (value) => {
    if (list.length < 3 && !list.includes(value)) list.push(value);
  };
  if (roman.endsWith("a")) add(convert(roman + "a", true));
  if (roman.endsWith("n") || roman.endsWith("m")) add(convert(roman.slice(0, -1), true) + "ं");
  add(convert(roman, false));
  add(roman);
  return list;
}

// ---------------------------------------------------------------------------
// Layouts — the same tables as Layouts.java.
// ---------------------------------------------------------------------------
const Q1 = ["q", "w", "e", "r", "t", "y", "u", "i", "o", "p"];
const Q2 = ["a", "s", "d", "f", "g", "h", "j", "k", "l"];
const Q3 = ["z", "x", "c", "v", "b", "n", "m"];
const DIGITS = ["1", "2", "3", "4", "5", "6", "7", "8", "9", "0"];
const DIGIT_SYMBOLS = ["!", "@", "#", "$", "%", "&", "*", "(", ")", "\""];

const ch = (label, out, hint, popups, weight) => ({
  t: "ch", label, out: out ?? label, hint: hint ?? null, popups: popups ?? null, w: weight ?? 1,
});
const act = (t, label, weight) => ({ t, label, out: null, hint: null, popups: null, w: weight ?? 1.5 });

function latinPopups(letter) {
  const map = {
    a: ["á", "à", "â", "ä", "ã", "å"], e: ["é", "è", "ê", "ë"], i: ["í", "ì", "î", "ï"],
    o: ["ó", "ò", "ô", "ö", "õ"], u: ["ú", "ù", "û", "ü"], n: ["ñ"], c: ["ç"],
    s: ["ś", "š", "ß"], y: ["ý", "ÿ"], z: ["ž"], l: ["ł"],
  };
  return map[letter] || null;
}

function hinglishPopups(letter) {
  const map = {
    a: ["A", "aa"], i: ["I", "ee"], u: ["U", "oo"], e: ["E", "ai"], o: ["O", "au"],
    k: ["K", "kh"], g: ["G", "gh"], c: ["ch", "chh"], j: ["jh", "jny"],
    t: ["T", "th"], d: ["D", "dh"], n: ["N", "ng"], s: ["S", "sh"],
    r: ["R", "Rh", "Ri"], p: ["ph"], b: ["bh"], m: ["M"], h: ["H"],
    v: ["w", "W"], l: ["L"], y: ["Y"], f: ["F"], z: ["Z"], q: ["Q"],
  };
  return map[letter] || null;
}

function letterRow(letters, shifted, hinglish) {
  return letters.map((lower) => {
    const label = shifted ? lower.toUpperCase() : lower;
    const popups = hinglish ? (shifted ? null : hinglishPopups(lower)) : latinPopups(lower);
    return ch(label, label, null, popups);
  });
}

function thirdRow(shifted, hinglish) {
  const keys = [act("shift", shifted ? "⇪" : "⇧")];
  for (const letter of Q3) {
    const label = shifted ? letter.toUpperCase() : letter;
    const popups = hinglish ? (shifted ? null : hinglishPopups(letter)) : latinPopups(letter);
    keys.push(ch(label, label, null, popups));
  }
  keys.push(act("del", "⌫"));
  return keys;
}

function bottomRow(hinglish) {
  return [
    act("sym", "?123"),
    act("lang", hinglish ? "A" : "अ"),
    ch(",", ","),
    act("space", "space", 4.5),
    ch(".", ".", null, ["?", "!"]),
    act("enter", "Enter"),
  ];
}

function english(shifted) {
  return [letterRow(Q1, shifted, false), letterRow(Q2, shifted, false), thirdRow(shifted, false), bottomRow(false)];
}

function hinglish(shifted) {
  return [letterRow(Q1, shifted, true), letterRow(Q2, shifted, true), thirdRow(shifted, true), bottomRow(true)];
}

function hindi() {
  return [
    [
      ch("अ", "अ", null, ["ा"]), ch("आ", "आ", null, ["ा"]), ch("इ", "इ", null, ["ि"]),
      ch("ई", "ई", null, ["ी"]), ch("उ", "उ", null, ["ु"]), ch("ऊ", "ऊ", null, ["ू"]),
      ch("ए", "ए", null, ["े"]), ch("ऐ", "ऐ", null, ["ै"]), ch("ओ", "ओ", null, ["ो"]),
      ch("औ", "औ", null, ["ौ"]),
    ],
    [
      ch("क", "क", null, ["क़", "क्ष"]), ch("ख", "ख", null, ["ख़"]), ch("ग", "ग", null, ["ग़"]),
      ch("घ", "घ"), ch("च", "च"), ch("छ", "छ"), ch("ज", "ज", null, ["ज़", "ज्ञ"]),
      ch("झ", "झ"), ch("ट", "ट"), ch("ठ", "ठ"),
    ],
    [
      ch("ड", "ड", null, ["ड़"]), ch("ढ", "ढ", null, ["ढ़"]), ch("ण", "ण"),
      ch("त", "त", null, ["त्र"]), ch("थ", "थ"), ch("द", "द"), ch("ध", "ध"),
      ch("न", "न", null, ["ङ", "ञ"]), ch("प", "प"), ch("फ", "फ", null, ["फ़"]),
    ],
    [
      ch("्", "्", null, ["ं", "ः", "ँ"]), ch("ब", "ब"), ch("भ", "भ"), ch("म", "म"),
      ch("य", "य"), ch("र", "र"), ch("ल", "ल", null, ["ळ"]), ch("व", "व"),
      ch("श", "श", null, ["श्र"]), ch("ष", "ष"), ch("स", "स"),
    ],
    [
      act("sym", "?123"), act("lang", "A"), ch(",", ","), act("space", "space", 4.5),
      ch("।", "।", null, ["."]), act("enter", "Enter"),
    ],
  ];
}

function symbols(page) {
  const base = () => [
    act("sympage", "=\\<"), ch("*", "*"), ch("\"", "\"", null, ["“"]), ch("'", "'", null, ["‘"]),
    ch(":", ":", null, [";"]), ch("!", "!", null, ["¡"]), ch("?", "?", null, ["¿"]),
    act("del", "⌫"),
  ];
  const bottom = [
    act("alpha", "ABC"), act("lang", "अ"), ch(",", ","), act("space", "space", 4.5),
    ch(".", ".", null, ["…", "।"]), act("enter", "Enter"),
  ];
  if (page === 0) {
    return [
      DIGITS.map((d, i) => ch(d, d, null, [DIGIT_SYMBOLS[i]])),
      [ch("@", "@"), ch("#", "#"), ch("$", "$"), ch("_", "_", null, ["~"]), ch("&", "&"),
        ch("-", "-", null, ["–"]), ch("+", "+", null, ["="]), ch("(", "("), ch(")", ")"),
        ch("/", "/", null, ["\\"])],
      base(),
      bottom,
    ];
  }
  return [
    [ch("~", "~"), ch("`", "`"), ch("|", "|"), ch("•", "•"), ch("√", "√"), ch("π", "π"),
      ch("÷", "÷"), ch("×", "×"), ch("¶", "¶"), ch("∆", "∆")],
    [ch("₹", "₹"), ch("$", "$"), ch("€", "€"), ch("£", "£"), ch("¢", "¢"), ch("^", "^"),
      ch("°", "°"), ch("{", "{"), ch("}", "}"), ch("=", "=")],
    [act("sympage", "=\\<"), ch("[", "["), ch("]", "]"), ch("<", "<"), ch(">", ">"),
      ch("%", "%"), ch("©", "©"), ch("®", "®"), ch("™", "™"), act("del", "⌫")],
    bottom,
  ];
}

// ---------------------------------------------------------------------------
// State
// ---------------------------------------------------------------------------
const DEVANAGARI = /[\u0900-\u097F]/;
const state = {
  mode: "english",
  shift: false,
  caps: false,
  symbols: false,
  page: 0,
  buffer: "",
  wordStart: null,
};

const screen = document.getElementById("screen");
const kbd = document.getElementById("kbd");
const strip = document.getElementById("strip");
const wordNow = document.getElementById("wordNow");
const statNow = document.getElementById("statNow");

function rowsForMode() {
  if (state.symbols) return symbols(state.page);
  if (state.mode === "hinglish") return hinglish(state.shift || state.caps);
  if (state.mode === "hindi") return hindi();
  return english(state.shift || state.caps);
}

function render() {
  kbd.innerHTML = "";
  rowsForMode().forEach((row, rowIndex) => {
    const rowEl = document.createElement("div");
    rowEl.className = "row";
    rowEl.dataset.row = String(rowIndex);
    row.forEach((key, index) => {
      const el = document.createElement("button");
      el.type = "button";
      el.className = "key" + (key.t === "ch" ? "" : " fn");
      el.dataset.index = String(index);
      el.style.flexGrow = String(key.w);
      el.style.flexBasis = "0";
      if (key.label.length > 1) el.classList.add("wide");
      if (DEVANAGARI.test(key.label)) el.dataset.deva = "1";
      if (key.t === "shift" && (state.shift || state.caps)) el.classList.add("on");
      el.textContent = key.label;
      if (key.hint) {
        const hint = document.createElement("span");
        hint.className = "hint";
        hint.textContent = key.hint;
        el.appendChild(hint);
      }
      el.setAttribute("aria-label", ariaFor(key));
      rowEl.appendChild(el);
    });
    kbd.appendChild(rowEl);
  });
  updateStat();
}

function ariaFor(key) {
  if (key.t === "ch") return key.label;
  const names = { shift: "shift", del: "delete", enter: "enter", space: "space",
    lang: "change layout", sym: "symbols", alpha: "letters", sympage: "more symbols" };
  return names[key.t] || key.t;
}

function updateStat() {
  const parts = [state.symbols ? "symbols " + (state.page + 1) : "layout: " + labelOfMode()];
  parts.push("shift: " + (state.caps ? "caps" : state.shift ? "on" : "off"));
  statNow.textContent = parts.join(" · ");
  if (state.buffer) {
    wordNow.innerHTML = 'buffer: <b>' + state.buffer + "</b> → <b class=\"deva\">" +
      convert(state.buffer) + "</b>";
  } else {
    wordNow.textContent = "buffer: empty";
  }
}

function labelOfMode() {
  return state.mode === "hindi" ? "हिन्दी" : state.mode === "hinglish" ? "Hinglish" : "English";
}

function renderStrip() {
  strip.innerHTML = "";
  if (state.mode !== "hinglish" || state.symbols || !state.buffer) {
    const hint = document.createElement("span");
    hint.className = "hintline";
    hint.textContent = state.mode === "hinglish"
      ? "Hinglish · type namaste for नमस्ते"
      : "Switch to Hinglish to see the readings here";
    strip.appendChild(hint);
    return;
  }
  for (const candidate of candidates(state.buffer)) {
    const button = document.createElement("button");
    button.type = "button";
    button.className = "cand";
    button.textContent = candidate;
    if (!DEVANAGARI.test(candidate)) button.dataset.roman = "1";
    button.addEventListener("click", () => commitCandidate(candidate));
    strip.appendChild(button);
  }
}

// ---------------------------------------------------------------------------
// Text insertion
// ---------------------------------------------------------------------------
function setCaret(pos) {
  screen.focus();
  screen.setSelectionRange(pos, pos);
}

function typeRoman(text) {
  if (state.wordStart === null) state.wordStart = screen.selectionStart;
  state.wordStart = Math.min(state.wordStart, screen.value.length);
  state.buffer += text;
  const before = screen.value.slice(0, state.wordStart);
  const after = screen.value.slice(screen.selectionEnd);
  const dev = convert(state.buffer);
  screen.value = before + dev + after;
  setCaret(before.length + dev.length);
  renderStrip();
  updateStat();
}

function insertPlain(text) {
  const start = screen.selectionStart;
  const end = screen.selectionEnd;
  screen.value = screen.value.slice(0, start) + text + screen.value.slice(end);
  setCaret(start + text.length);
}

function closeWord(suffix) {
  state.buffer = "";
  state.wordStart = null;
  if (suffix) insertPlain(suffix);
  renderStrip();
  updateStat();
}

function commitCandidate(candidate) {
  if (state.wordStart === null) return;
  const before = screen.value.slice(0, state.wordStart);
  const after = screen.value.slice(screen.selectionEnd);
  screen.value = before + candidate + after;
  setCaret(before.length + candidate.length);
  state.buffer = "";
  state.wordStart = null;
  renderStrip();
  updateStat();
}

function backspace() {
  if (state.buffer) {
    state.buffer = state.buffer.slice(0, -1);
    const before = screen.value.slice(0, state.wordStart);
    const after = screen.value.slice(screen.selectionEnd);
    const dev = state.buffer ? convert(state.buffer) : "";
    screen.value = before + dev + after;
    setCaret(before.length + dev.length);
    renderStrip();
    updateStat();
    return;
  }
  const start = screen.selectionStart;
  const end = screen.selectionEnd;
  if (start !== end) {
    screen.value = screen.value.slice(0, start) + screen.value.slice(end);
    setCaret(start);
  } else if (start > 0) {
    screen.value = screen.value.slice(0, start - 1) + screen.value.slice(start);
    setCaret(start - 1);
  }
}

// ---------------------------------------------------------------------------
// Key handling
// ---------------------------------------------------------------------------
function pressKey(key) {
  switch (key.t) {
    case "ch":
      if (state.mode === "hinglish" && !state.symbols && /^[a-zA-Z]+$/.test(key.out)) {
        typeRoman(key.out);
      } else {
        if (state.mode === "hinglish" && !state.symbols) closeWord("");
        insertPlain(key.out);
      }
      if (state.shift && !state.caps) {
        state.shift = false;
        render();
      }
      break;
    case "shift":
      if (!state.shift && !state.caps) state.shift = true;
      else if (state.shift) { state.caps = true; state.shift = false; }
      else state.caps = false;
      render();
      break;
    case "del":
      backspace();
      break;
    case "enter":
      closeWord("\n");
      break;
    case "space":
      closeWord(" ");
      break;
    case "lang":
      if (state.mode === "english") state.mode = "hinglish";
      else if (state.mode === "hinglish") state.mode = "hindi";
      else state.mode = "english";
      state.symbols = false;
      state.shift = false;
      state.caps = false;
      closeWord("");
      syncSegmented();
      render();
      renderStrip();
      break;
    case "sym":
      state.symbols = true;
      state.page = 0;
      closeWord("");
      render();
      renderStrip();
      break;
    case "sympage":
      state.page = state.page === 0 ? 1 : 0;
      render();
      break;
    case "alpha":
      state.symbols = false;
      render();
      renderStrip();
      break;
    default:
      break;
  }
}

function keyFromEvent(target) {
  const rowEl = target.closest(".row");
  if (!rowEl) return null;
  const rows = rowsForMode();
  const rowIndex = Number(rowEl.dataset.row);
  const index = Number(target.dataset.index);
  return rows[rowIndex] ? rows[rowIndex][index] : null;
}

// Pointer interaction: press, long-press popups, delete repeat.
let pressedEl = null;
let pressedKey = null;
let pressStart = 0;
let longTimer = null;
let repeatTimer = null;
let popupEl = null;
let popupOptions = [];
let popupSelected = 0;
let pointerActive = false;

function clearPopup() {
  if (popupEl) popupEl.remove();
  popupEl = null;
  popupOptions = [];
  popupSelected = 0;
}

function showPopup(el, key) {
  clearPopup();
  const box = el.getBoundingClientRect();
  const kbdBox = kbd.getBoundingClientRect();
  popupEl = document.createElement("div");
  popupEl.className = "popup";
  popupOptions = key.popups;
  popupSelected = 0;
  key.popups.forEach((label, i) => {
    const cell = document.createElement("div");
    cell.className = "cell" + (i === 0 ? " sel" : "");
    cell.textContent = label;
    if (DEVANAGARI.test(label)) cell.dataset.deva = "1";
    popupEl.appendChild(cell);
  });
  popupEl.style.height = "46px";
  kbd.appendChild(popupEl);

  const width = popupEl.getBoundingClientRect().width;
  let left = box.left - kbdBox.left + box.width / 2 - width / 2;
  left = Math.max(4, Math.min(left, kbdBox.width - width - 4));
  let top = box.top - kbdBox.top - 52;
  if (top < 0) top = box.bottom - kbdBox.top + 6;
  popupEl.style.left = left + "px";
  popupEl.style.top = top + "px";
  popupEl.style.width = width + "px";
}

function selectPopupAt(clientX) {
  if (!popupEl) return;
  const rect = popupEl.getBoundingClientRect();
  const cellWidth = rect.width / popupOptions.length;
  const index = Math.floor((clientX - rect.left) / cellWidth);
  popupSelected = Math.max(0, Math.min(index, popupOptions.length - 1));
  Array.from(popupEl.children).forEach((cell, i) => {
    cell.classList.toggle("sel", i === popupSelected);
  });
}

kbd.addEventListener("pointerdown", (event) => {
  const target = event.target.closest(".key");
  if (!target) return;
  event.preventDefault();
  pointerActive = true;
  pressedEl = target;
  pressedKey = keyFromEvent(target);
  pressStart = performance.now();
  target.classList.add("pressed");
  clearTimeout(longTimer);
  clearTimeout(repeatTimer);

  if (pressedKey && pressedKey.popups) {
    longTimer = setTimeout(() => {
      showPopup(target, pressedKey);
    }, 380);
  }
  if (pressedKey && pressedKey.t === "del") {
    longTimer = setTimeout(() => {
      repeatTimer = setInterval(() => backspace(), 60);
    }, 380);
  }
});

kbd.addEventListener("pointermove", (event) => {
  if (!pointerActive) return;
  if (popupEl) selectPopupAt(event.clientX);
});

function endPress(commit) {
  if (!pointerActive) return;
  pointerActive = false;
  clearTimeout(longTimer);
  clearInterval(repeatTimer);
  if (pressedEl) pressedEl.classList.remove("pressed");

  if (popupEl) {
    if (commit) {
      const value = popupOptions[popupSelected];
      if (value != null) {
        if (state.mode === "hinglish" && !state.symbols && /^[a-zA-Z]+$/.test(value)) {
          typeRoman(value);
        } else {
          if (state.mode === "hinglish" && !state.symbols) closeWord("");
          insertPlain(value);
        }
        if (state.shift && !state.caps) { state.shift = false; render(); }
      }
    }
    clearPopup();
  } else if (commit && pressedKey) {
    pressKey(pressedKey);
  }
  pressedEl = null;
  pressedKey = null;
}

kbd.addEventListener("pointerup", (event) => {
  // A long delete already repeated; a plain tap deletes once.
  if (pressedKey && pressedKey.t === "del" && popupEl === null) {
    const held = performance.now() - pressStart;
    if (held < 380) {
      clearTimeout(longTimer);
      clearInterval(repeatTimer);
      pressedEl && pressedEl.classList.remove("pressed");
      pointerActive = false;
      backspace();
      pressedEl = null;
      pressedKey = null;
      return;
    }
    pressedEl && pressedEl.classList.remove("pressed");
    pointerActive = false;
    pressedEl = null;
    pressedKey = null;
    return;
  }
  endPress(true);
});

kbd.addEventListener("pointercancel", () => endPress(false));
kbd.addEventListener("contextmenu", (event) => event.preventDefault());

// ---------------------------------------------------------------------------
// Physical keyboard
// ---------------------------------------------------------------------------
screen.addEventListener("keydown", (event) => {
  const hinglish = state.mode === "hinglish" && !state.symbols;
  if (!hinglish) return;
  if (/^[a-zA-Z]$/.test(event.key) && !event.metaKey && !event.ctrlKey && !event.altKey) {
    event.preventDefault();
    typeRoman(event.key);
    return;
  }
  if (event.key === "Backspace" && state.buffer) {
    event.preventDefault();
    backspace();
    return;
  }
  if (event.key === "Enter" || event.key === " " || event.key.length === 1) {
    // Let the browser insert it; the word is finished at that point.
    setTimeout(() => closeWord(""), 0);
  }
});

screen.addEventListener("click", () => {
  if (state.buffer && screen.selectionStart !== screen.selectionEnd) closeWord("");
});

// Anything that edits the field without going through this script (paste, autofill,
// a programmatic value change) ends the current word — the roman buffer is no longer
// anchored to the text.
screen.addEventListener("input", () => {
  if (state.buffer) closeWord("");
});

// ---------------------------------------------------------------------------
// Chrome: segmented control, tools
// ---------------------------------------------------------------------------
function syncSegmented() {
  document.querySelectorAll(".segmented button").forEach((button) => {
    button.setAttribute("aria-pressed", String(button.dataset.mode === state.mode));
  });
}

document.querySelectorAll(".segmented button").forEach((button) => {
  button.addEventListener("click", () => {
    state.mode = button.dataset.mode;
    state.symbols = false;
    state.shift = false;
    state.caps = false;
    closeWord("");
    syncSegmented();
    render();
    renderStrip();
  });
});

document.getElementById("clearBtn").addEventListener("click", () => {
  closeWord("");
  screen.value = "";
  setCaret(0);
});

document.getElementById("copyBtn").addEventListener("click", async (event) => {
  const button = event.currentTarget;
  try {
    await navigator.clipboard.writeText(screen.value);
    button.textContent = "Copied";
  } catch (error) {
    screen.select();
    document.execCommand("copy");
    button.textContent = "Copied";
  }
  setTimeout(() => { button.textContent = "Copy"; }, 1400);
});

render();
renderStrip();
updateStat();

// ---------------------------------------------------------------------------
// Offline shell
// ---------------------------------------------------------------------------
// A service worker is only allowed over https, so opening this page from file://
// simply skips it — everything else works the same.
if ("serviceWorker" in navigator && location.protocol === "https:") {
  window.addEventListener("load", () => {
    navigator.serviceWorker.register("sw.js").catch(() => {});
  });
}
