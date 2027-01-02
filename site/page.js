// page.js: bagian halaman yang bisa dipakai pengunjung: HUD, jendela bertumpuk, tombol keyboard, dan tahap
"use strict";

const $ = (id) => document.getElementById(id);

// ---- Judul bergelombang, setiap huruf sedikit terlambat dari huruf sebelumnya (WavyTitle.java) ----
let letterIndex = 0;
document.querySelectorAll(".title > span").forEach((line) => {
  const letters = [...line.textContent].map((letter) => {
    const element = document.createElement("i");
    element.textContent = letter === " " ? "\u00a0" : letter;
    element.style.setProperty("--i", letterIndex++);
    return element;
  });
  line.replaceChildren(...letters);
});

// ---- HUD ----
World.onCoin((taken, total) => {
  $("coin-count").textContent = `${taken} / ${total}`;
  $("score").textContent = (taken * 100) / total;
  document.querySelectorAll(".hud-stat").forEach((element) => {
    element.classList.remove("got");
    void element.offsetWidth; // memaksa browser memulai animasinya dari awal
    element.classList.add("got");
  });
  if (taken === total) finish();
});

function finish() {
  $("finish-title").textContent = "Semua koin terkumpul, nilaimu 100!";
  $("finish-text").textContent = "Itu baru halamannya. Sekarang coba game-nya: gratis, dan tidak perlu dipasang.";
  if (!World.isStill()) dropConfetti();
}

$("pause").addEventListener("click", () => {
  const paused = $("pause").getAttribute("aria-pressed") !== "true";
  $("pause").setAttribute("aria-pressed", paused);
  $("pause").textContent = paused ? "Lanjut" : "Jeda";
  World.setPaused(paused);
});

// ---- Confetti, seperti layar menang di game ----
function dropConfetti() {
  const canvas = document.createElement("canvas");
  canvas.className = "confetti";
  canvas.width = innerWidth;
  canvas.height = innerHeight;
  document.body.append(canvas);
  const g = canvas.getContext("2d");
  const colors = ["#ffd73c", "#e83a48", "#5ab4f0", "#c77df0", "#ffffff", "#78cd5f"];
  const pieces = Array.from({ length: 150 }, (_, i) => ({
    x: Math.random() * canvas.width, y: -Math.random() * canvas.height * 0.9 - 20,
    speed: 190 + Math.random() * 190, sway: Math.random() * 6, color: colors[i % colors.length],
  }));
  const begin = performance.now();
  (function fall(now) {
    const t = Math.max(0, now - begin) / 1000;
    g.clearRect(0, 0, canvas.width, canvas.height);
    for (const p of pieces) {
      g.save();
      g.translate(p.x + Math.sin(t * 3 + p.sway) * 24, p.y + p.speed * t);
      g.rotate(t * 4 + p.sway);
      g.fillStyle = p.color;
      g.fillRect(-6, -3.5, 12, 7);
      g.restore();
    }
    if (t < 7 && !World.isStill()) requestAnimationFrame(fall);
    else canvas.remove();
  })(begin);
}

// ---- Jendela bertumpuk: --k adalah urutannya, 0 = paling depan ----
const windows = [...$("windows").children];
let front = 0;

function arrange() {
  windows.forEach((figure, i) => figure.style.setProperty("--k", (i - front + windows.length) % windows.length));
  $("window-caption").textContent = windows[front].dataset.caption;
}

function bringToFront(index) {
  const leaving = windows[front];
  front = index;
  leaving.classList.add("leaving");
  leaving.addEventListener("animationend", () => leaving.classList.remove("leaving"), { once: true });
  if (World.isStill()) leaving.classList.remove("leaving");
  arrange();
}

windows.forEach((figure, i) => figure.addEventListener("click", () => bringToFront(i === front ? (front + 1) % windows.length : i)));
$("next-window").addEventListener("click", () => bringToFront((front + 1) % windows.length));
arrange();

// ---- Tombol di gambar ikut tertekan saat tombol aslinya ditekan ----
const arrows = { arrowup: "w", arrowleft: "a", arrowdown: "s", arrowright: "d" };
for (const type of ["keydown", "keyup"]) {
  addEventListener(type, (event) => {
    const key = event.key.toLowerCase();
    document.querySelectorAll("kbd[data-key]").forEach((cap) => {
      if (cap.dataset.key === (arrows[key] ?? key)) cap.classList.toggle("down", type === "keydown");
    });
  });
}
addEventListener("blur", () => document.querySelectorAll("kbd.down").forEach((cap) => cap.classList.remove("down")));

// ---- Perjalanan 15 tahap. Isinya sama dengan tabel Peta Materi di README ----
const STAGES = [
  ["Class dan Object", "Jendela dan pemain."],
  ["Variable, Method, Expression", "Posisi dan informasi pemain."],
  ["Control Statement", "Game loop, keyboard, dan peta."],
  ["Function dan Parameter", "Tabrakan dengan pohon."],
  ["Encapsulation", "Koin dan skor."],
  ["Memory Management", "Koin yang dilepas dari memori."],
  ["Inheritance", "Entity dan musuh pertama."],
  ["Polymorphism", "Musuh pengejar."],
  ["Exception Handling", "Peta dari file dan peta cadangan."],
  ["Java Collections Framework", "Inventory, ramuan, dan pencarian jalan."],
  ["Java GUI", "Menu, jeda, hati, layar kalah dan menang."],
  ["Gabungan materi", "Lima peta, musuh baru, dan animasi."],
  ["Gabungan materi", "Level, kamera, pedang, dan nilai."],
  ["Gabungan materi", "Papan nilai, batas waktu, suara, dan minimap."],
  ["Gabungan materi", "Pilihan waktu, tombol ramuan, dan musuh yang kembali."],
];
const range = $("stage-range");
let playing = 0;
const number = (stage) => String(stage).padStart(2, "0");
const source = (stage) => `img/tahap-${number(stage)}.webp`;

function showStage(stage) {
  const [topic, info] = STAGES[stage - 1];
  range.value = stage;
  range.setAttribute("aria-valuetext", `Tahap ${stage}, ${topic}`);
  $("stage-name").textContent = `Tahap ${number(stage)}: ${topic}`;
  $("stage-info").textContent = info;
  $("stage-link").textContent = `Baca penjelasan Tahap ${number(stage)}`;
  $("stage-link").href = `https://github.com/illhammf/java-2d-game/blob/main/docs/tahap-${number(stage)}.md`;

  // Gambar baru ditumpuk di atas yang lama, lalu yang lama dibuang setelah gambar barunya siap
  const image = new Image(952, 871);
  image.alt = `Tampilan game pada Tahap ${number(stage)}`;
  image.src = source(stage);
  image.decode().catch(() => {}).then(() => {
    if (Number(range.value) !== stage) return;
    const old = [...$("stage-screen").children];
    $("stage-screen").append(image);
    setTimeout(() => old.forEach((element) => element.remove()), World.isStill() ? 0 : 300);
  });
  if (stage < STAGES.length) new Image().src = source(stage + 1);
}

function stopPlaying() {
  clearInterval(playing);
  playing = 0;
  $("stage-play").textContent = "Putar";
}

function play() {
  $("stage-play").textContent = "Berhenti";
  showStage(1);
  playing = setInterval(() => {
    showStage(Number(range.value) + 1);
    if (Number(range.value) >= STAGES.length) stopPlaying();
  }, 850);
}

range.addEventListener("input", () => { stopPlaying(); showStage(Number(range.value)); });
$("stage-play").addEventListener("click", () => (playing ? stopPlaying() : play()));

// Diputar sendiri satu kali, saat bagian ini pertama terlihat
const firstLook = new IntersectionObserver((entries) => {
  if (!entries.some((entry) => entry.isIntersecting)) return;
  firstLook.disconnect();
  if (!World.isStill() && !playing && range.value === "1") play();
}, { threshold: 0.6 });
firstLook.observe($("stage-screen"));

// ---- Nomor versi terbaru, ditanyakan ke GitHub saat bagian unduhan pertama terlihat.
// Jika gagal, misalnya karena terlalu banyak permintaan dari satu jaringan kampus, tautan biasanya tetap ada ----
const versionWatch = new IntersectionObserver((entries) => {
  if (!entries.some((entry) => entry.isIntersecting)) return;
  versionWatch.disconnect();
  fetch("https://api.github.com/repos/illhammf/java-2d-game/releases/latest")
    .then((response) => (response.ok ? response.json() : Promise.reject(response.status)))
    .then((release) => {
      const file = release.assets.find((asset) => asset.name.includes("windows"));
      const size = file ? `, ${Math.round(file.size / 1048576)} MB untuk Windows` : "";
      $("version").prepend(`Versi terbaru ${release.tag_name}${size}. `);
    })
    .catch(() => {});
});
versionWatch.observe($("version"));

World.start();
