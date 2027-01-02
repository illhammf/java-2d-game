// world.js: halaman ini adalah sebuah peta. Petaknya dibuat dari ukuran halaman, jalannya berkelok di sisi yang
// kosong, dan pemain berjalan mengikuti guliran. Cara menggambarnya mengikuti TileMap.java dan Minimap.java
"use strict";

const World = (() => {
  const GRASS = 0, ROAD = 1, TREE = 2, WATER = 3;
  const COIN_COUNT = 10;
  const RESPAWN = 15;  // detik, sama seperti Enemy.RESPAWN_SECONDS
  const APPEAR = 1.5;  // detik terakhir: sudah terlihat, belum bisa dipukul
  const PLAYER_AT = 0.6; // letak pemain di layar: 0 = tepi atas, 1 = tepi bawah

  const canvas = document.getElementById("world");
  const ctx = canvas.getContext("2d");
  const minimap = document.getElementById("minimap");
  const calm = matchMedia("(prefers-reduced-motion: reduce)");
  const sheet = new Image();

  let size, cols, rows, map, busy;      // petak. busy = petak di bawah isi halaman, tidak diberi hiasan
  let path, pathLength, keyframes;      // jalan
  let coins = [], foes = [], effects = [];
  let taken = 0;                        // jumlah koin yang sudah diambil
  let player = { s: 0, x: 0, y: 0, look: "bawah", walking: false };
  let time = 0, last = 0, paused = false, dirty = true;
  let viewW, viewH, pageH, ratio, miniBase, miniScale;
  const listeners = [];

  const isStill = () => paused || calm.matches;
  const clamp = (v, lo, hi) => Math.max(lo, Math.min(hi, v));
  const tile = (c, r) => (c < 0 || r < 0 || c >= cols || r >= rows ? GRASS : map[r * cols + c]);

  // Angka tetap untuk petak yang sama, supaya petanya tidak berubah setiap kali digambar
  const pattern = (c, r) => (c * 5 + r * 3 + c * r) % 7;
  const noise = (c, r) => {
    let n = (c * 374761393 + r * 668265263) | 0;
    n = Math.imul(n ^ (n >>> 13), 1274126177);
    return ((n ^ (n >>> 16)) >>> 0) % 100;
  };

  // ---- MEMBANGUN PETA dari letak elemen di halaman ----

  function fitCanvas() {
    viewW = document.documentElement.clientWidth;
    viewH = window.innerHeight;
    ratio = Math.min(2, window.devicePixelRatio || 1);
    canvas.width = Math.round(viewW * ratio);
    canvas.height = Math.round(viewH * ratio);
    dirty = true;
  }

  function build() {
    fitCanvas();
    pageH = document.documentElement.scrollHeight;

    // Di layar sempit ukuran petaknya disesuaikan, supaya petak di tepi kanan tidak terpotong
    size = viewW < 900 ? Math.floor((viewW * ratio) / Math.round(viewW / 36)) / ratio : 48;
    cols = Math.ceil(viewW / size);
    rows = Math.ceil(pageH / size);
    map = new Uint8Array(cols * rows);

    const blocks = [...document.querySelectorAll("[data-lane]")].map((element) => {
      const r = element.getBoundingClientRect();
      const right = element.dataset.lane === "right";
      const from = right ? r.right : 0;
      const width = right ? viewW - r.right : r.left;
      // Di layar lebar jalannya dekat dengan isi, supaya tersisa tempat untuk danau dan pohon
      const offset = width > size * 7 ? size * 2.5 : width / 2;
      const lane = clamp(Math.floor((right ? r.right + offset : r.left - offset) / size), 0, Math.floor(viewW / size) - 1);
      return { top: r.top + scrollY, bottom: r.bottom + scrollY, left: r.left, right: r.right, from, width, lane, side: right };
    });

    buildRoad(blocks);
    buildScenery(blocks);
    placeCoins();
    placeFoes(blocks);
    buildMinimap();
    movePlayer(targetS());
  }

  function setRoad(c, r) {
    if (c >= 0 && r >= 0 && c < cols && r < rows) map[r * cols + c] = ROAD;
  }

  // Jalan turun di samping setiap bagian, lalu menyeberang di jarak antara dua bagian
  function buildRoad(blocks) {
    const startRow = Math.round((viewH * PLAYER_AT) / size);
    const endRow = Math.min(rows - 3, Math.round((pageH - viewH * (1 - PLAYER_AT)) / size));
    const corners = [[blocks[0].lane, startRow]];
    const crossing = Math.min(260, viewH * 0.3); // panjang guliran selama pemain menyeberang
    const center = (n) => (n + 0.5) * size;

    for (let i = 0; i + 1 < blocks.length; i++) {
      const row = Math.round((blocks[i].bottom + blocks[i + 1].top) / 2 / size - 0.5);
      corners.push([blocks[i].lane, row], [blocks[i + 1].lane, row]);
    }
    corners.push([blocks[blocks.length - 1].lane, Math.max(endRow, corners[corners.length - 1][1])]);

    path = [];
    pathLength = 0;
    keyframes = [];
    corners.forEach(([c, r], i) => {
      if (i > 0) {
        const [pc, pr] = corners[i - 1];
        for (let x = Math.min(c, pc); x <= Math.max(c, pc); x++) for (let y = Math.min(r, pr); y <= Math.max(r, pr); y++) setRoad(x, y);
        pathLength += (Math.abs(c - pc) + Math.abs(r - pr)) * size;
      }
      path.push({ x: center(c), y: center(r), s: pathLength });
      // Pasangan (letak guliran, letak di jalan). Di penyeberangan, guliran turun tetapi pemain berjalan menyamping
      const first = i === 0 || i === corners.length - 1;
      keyframes.push([center(r) + (first ? 0 : i % 2 ? -crossing / 2 : crossing / 2), pathLength]);
    });

    for (let y = startRow - 1; y <= startRow; y++) setRoad(blocks[0].lane, y);
    const end = corners[corners.length - 1]; // lapangan kecil di ujung jalan
    for (let y = -1; y <= 1; y++) for (let x = -1; x <= 1; x++) setRoad(end[0] + x, end[1] + y);
  }

  function buildScenery(blocks) {
    busy = new Uint8Array(cols * rows);
    const keep = (x1, y1, x2, y2) => {
      for (let r = Math.max(0, Math.floor(y1 / size)); r <= Math.min(rows - 1, Math.floor(y2 / size)); r++)
        for (let c = Math.max(0, Math.floor(x1 / size)); c <= Math.min(cols - 1, Math.floor(x2 / size)); c++) busy[r * cols + c] = 1;
    };
    document.querySelectorAll("[data-clear]").forEach((element) => {
      const r = element.getBoundingClientRect();
      keep(r.left - 6, r.top + scrollY - 6, r.right + 6, r.bottom + scrollY + 6);
    });
    const free = (c, r) => c >= 0 && r >= 0 && c < cols && r < rows && !busy[r * cols + c] && tile(c, r) === GRASS;

    // Danau di sisi luar jalan, dengan satu tonjolan supaya tidak berbentuk kotak biasa
    const pond = (c0, r0, w, h) => {
      for (let r = r0 - 1; r <= r0 + h; r++) for (let c = c0 - 1; c <= c0 + w; c++) if (!free(c, r)) return;
      for (let r = r0; r < r0 + h; r++) for (let c = c0; c < c0 + w; c++) if (r > r0 || c > c0) map[r * cols + c] = WATER;
    };
    blocks.forEach((b, i) => {
      const outer = b.side ? [b.lane + 2, cols - 2] : [1, b.lane - 2];
      const wide = outer[1] - outer[0] + 1;
      if (wide < 4) return;
      const w = Math.min(wide - 1, 4 + (i % 2));
      const c0 = b.side ? outer[1] - w + 1 : outer[0];
      for (let r = Math.floor(b.top / size) + 3 + (i % 3); r + 4 < b.bottom / size; r += 11) pond(c0, r, w, 3);
    });

    for (let r = 0; r < rows; r++) {
      for (let c = 0; c < cols; c++) {
        if (!free(c, r)) continue;
        const nearRoad = tile(c - 1, r) === ROAD || tile(c + 1, r) === ROAD || tile(c, r - 1) === ROAD || tile(c, r + 1) === ROAD;
        const border = viewW >= 900 && (c === 0 || c === cols - 1) && !nearRoad;
        if (border || noise(c, r) < (nearRoad ? 5 : 19)) map[r * cols + c] = TREE;
      }
    }
  }

  function placeCoins() {
    coins = Array.from({ length: COIN_COUNT }, (_, i) => {
      const s = i === COIN_COUNT - 1 ? pathLength - 4 : (pathLength * (i + 0.75)) / COIN_COUNT;
      return { s, ...pointAt(s), taken: i < taken };
    });
  }

  // Setiap musuh bergerak dengan caranya sendiri, di tempat yang tidak tertutup isi halaman
  function placeFoes(blocks) {
    const old = foes;
    foes = [];
    const add = (foe) => foes.push({ hidden: old[foes.length]?.hidden ?? 0, startX: foe.x, startY: foe.y, ...foe });
    blocks.forEach((b, i) => {
      const roomy = b.width > size * 5;
      const next = blocks[i + 1];
      const area = roomy
        ? { x1: b.from + size * 0.4, x2: b.from + b.width - size * 1.4, y1: b.top + size, y2: b.bottom - size }
        : { x1: 4, x2: viewW - size - 4, y1: b.bottom + size * 0.3, y2: (next ? next.top : b.bottom + size * 3) - size * 1.3 };
      const middle = (area.y1 + area.y2) / 2;
      const at = (t) => area.x1 + (area.x2 - area.x1) * t;
      if (i === 0 || i === 3) add({ name: "slime", x: at(0.75), y: roomy ? area.y2 - size * 2 : area.y1, area, move: hop, hopX: 0, hopY: 0 });
      if (i === 1 || i === 4) add({ name: "penjaga", x: at(0.2), y: roomy ? middle : area.y1, area, move: patrol, vx: 62 });
      if (i === 1 || i === 3) add({ name: "kelelawar", x: at(0.6), y: area.y1 + 10, area, move: fly, vx: 84, vy: 58 });
      if (i === 2 || i === 4) add({ name: "hantu", x: at(0.5), y: roomy ? area.y1 + size : area.y2, area, move: haunt, vx: -40 });
    });
    add({ name: "pengejar", x: path[0].x, y: path[0].y, s: 0, move: chase });
    foes.forEach((foe) => { // rute musuh yang berjalan di tanah dibersihkan dari pohon dan air
      if (foe.move !== patrol && foe.move !== haunt) return;
      for (let x = foe.area.x1; x <= foe.area.x2 + size; x += size / 2) {
        for (const y of [foe.y + 4, foe.y + size - 4]) {
          const i = Math.floor(y / size) * cols + Math.floor(x / size);
          if (map[i] === TREE) map[i] = GRASS;
        }
      }
    });
  }

  // ---- GERAK ----

  function pointAt(s) {
    let i = 1;
    while (i < path.length - 1 && path[i].s < s) i++;
    const a = path[i - 1], b = path[i];
    const t = b.s === a.s ? 1 : clamp((s - a.s) / (b.s - a.s), 0, 1);
    return { x: a.x + (b.x - a.x) * t, y: a.y + (b.y - a.y) * t, dx: Math.sign(b.x - a.x), dy: Math.sign(b.y - a.y) };
  }

  // Letak guliran diubah menjadi jarak di sepanjang jalan
  function targetS() {
    const focus = scrollY + viewH * PLAYER_AT;
    if (scrollY + viewH >= pageH - 40) return pathLength; // hampir di dasar halaman sudah dianggap sampai
    let i = 1;
    while (i < keyframes.length - 1 && keyframes[i][0] < focus) i++;
    const [y1, s1] = keyframes[i - 1], [y2, s2] = keyframes[i];
    return s1 + (s2 - s1) * clamp((focus - y1) / Math.max(1, y2 - y1), 0, 1);
  }

  function movePlayer(s) {
    const delta = s - player.s;
    player.s = s;
    const p = pointAt(s);
    player.x = p.x;
    player.y = p.y;
    if (Math.abs(delta) > 0.05) {
      const way = Math.sign(delta);
      if (p.dx) player.look = p.dx * way > 0 ? "kanan" : "kiri";
      else player.look = way > 0 ? "bawah" : "atas";
    }
    for (const coin of coins) {
      if (!coin.taken && s >= coin.s - size * 0.4) collect(coin);
    }
  }

  function collect(coin) {
    coin.taken = true;
    taken++;
    if (!isStill()) {
      effects.push({ text: "+10", color: "#ffd73c", x: coin.x, y: coin.y - size * 0.7, life: 0.9 });
      burst(coin.x, coin.y, "#ffd73c");
    }
    listeners.forEach((listener) => listener(taken, COIN_COUNT));
  }

  function burst(x, y, color) {
    for (let i = 0; i < 10; i++) {
      const angle = (i / 10) * Math.PI * 2;
      effects.push({ color, x, y, vx: Math.cos(angle) * 95, vy: Math.sin(angle) * 95 - 30, life: 0.5 });
    }
  }

  function bounce(foe, axis, speed, lo, hi, dt) {
    foe[axis] += foe[speed] * dt;
    if (foe[axis] < lo) foe[speed] = Math.abs(foe[speed]);
    if (foe[axis] > hi) foe[speed] = -Math.abs(foe[speed]);
    foe[axis] = clamp(foe[axis], lo, hi);
  }

  function patrol(foe, dt) { bounce(foe, "x", "vx", foe.area.x1, foe.area.x2, dt); }

  function fly(foe, dt) {
    bounce(foe, "x", "vx", foe.area.x1, foe.area.x2, dt);
    bounce(foe, "y", "vy", foe.area.y1, foe.area.y2, dt);
  }

  // Hantu: 3 detik tampak, 2 detik memudar
  function haunt(foe, dt) {
    patrol(foe, dt);
    foe.faded = time % 5 > 3;
    foe.alpha = clamp((foe.alpha ?? 1) + (foe.faded ? -1 : 1) * dt * 2.8, 0.24, 1);
  }

  // Slime: gambarnya berisi 45 frame diam lalu 24 frame melompat. Ia hanya berpindah selama melompat
  function hop(foe, dt) {
    const frame = (time * 60) % 69;
    if (frame < 45) {
      foe.ready = true;
      return;
    }
    if (foe.ready) {
      foe.ready = false;
      const ways = [[1, 0], [-1, 0], [0, 1], [0, -1]].filter(([x, y]) => {
        const nx = foe.x + x * size, ny = foe.y + y * size;
        const ground = tile(Math.floor((nx + size / 2) / size), Math.floor((ny + size / 2) / size));
        return nx >= foe.area.x1 && nx <= foe.area.x2 && ny >= foe.area.y1 && ny <= foe.area.y2 && ground !== TREE && ground !== WATER;
      });
      [foe.hopX, foe.hopY] = ways.length ? ways[Math.floor(Math.random() * ways.length)] : [0, 0];
    }
    foe.x = clamp(foe.x + (foe.hopX * size * dt) / 0.4, foe.area.x1, foe.area.x2);
    foe.y = clamp(foe.y + (foe.hopY * size * dt) / 0.4, foe.area.y1, foe.area.y2);
  }

  // Pengejar menyusuri jalan yang sama, tetapi selalu tertinggal sedikit di belakang pemain
  function chase(foe, dt) {
    const goal = clamp(player.s - size * 2.6, 0, pathLength - size * 4);
    foe.s += clamp(goal - foe.s, -150 * dt, 190 * dt);
    if (Math.abs(goal - foe.s) > viewH * 1.5) foe.s = goal - Math.sign(goal - foe.s) * viewH * 1.5;
    const p = pointAt(foe.s);
    foe.x = p.x - size / 2;
    foe.y = p.y - size / 2;
  }

  function update(dt) {
    time += dt;
    const target = targetS();
    const gap = target - player.s;
    const speed = Math.max(260, Math.abs(gap) * 7); // semakin tertinggal, semakin cepat larinya
    player.walking = Math.abs(gap) > 1.5;
    movePlayer(player.walking ? player.s + clamp(gap, -speed * dt, speed * dt) : target);

    for (const foe of foes) {
      if (foe.hidden > 0) {
        foe.hidden = Math.max(0, foe.hidden - dt);
      } else {
        foe.move(foe, dt);
      }
    }
    for (const e of effects) {
      e.life -= dt;
      if (e.vx === undefined) {
        e.y -= 42 * dt;
      } else {
        e.x += e.vx * dt;
        e.y += e.vy * dt;
        e.vy += 260 * dt;
      }
    }
    effects = effects.filter((e) => e.life > 0);
  }

  // ---- MEMUKUL MUSUH dengan klik ----

  function foeAt(clientX, clientY) {
    const x = clientX, y = clientY + scrollY;
    return foes.find((f) => f.hidden === 0 && !f.faded && visible(f) && Math.hypot(f.x + size / 2 - x, f.y + size / 2 - y) < size * 0.75);
  }

  // Pengejar baru muncul setelah pemain meninggalkan titik awal
  const visible = (foe) => foe.move !== chase || player.s > size * 4;

  const onContent = (target) => target.closest?.(".panel, .windows, .caption, .hud, footer, a, button, #minimap");

  document.addEventListener("click", (event) => {
    if (onContent(event.target)) return;
    const foe = foeAt(event.clientX, event.clientY);
    if (!foe) return;
    effects.push({ text: "Kalah!", color: "#ffffff", x: foe.x + size / 2, y: foe.y, life: 0.9 });
    burst(foe.x + size / 2, foe.y + size / 2, "#ffffff");
    foe.hidden = RESPAWN;
    if (foe.move !== chase) {
      foe.x = foe.startX;
      foe.y = foe.startY;
    }
    dirty = true;
  });

  document.addEventListener("pointermove", (event) => {
    if (event.pointerType !== "mouse" || !map) return;
    document.body.style.cursor = !onContent(event.target) && foeAt(event.clientX, event.clientY) ? "crosshair" : "";
  });

  // ---- GAMBAR ----

  // (x, y) = pojok kiri atas petak tempat gambar itu berdiri, sama seperti di game
  function drawSprite(g, name, x, y, tileSize, seconds) {
    const sprite = SPRITES[name];
    const k = tileSize / 48;
    const [sx, sy] = sprite.frames[Math.floor((seconds * 60) / sprite.step) % sprite.frames.length];
    g.drawImage(sheet, sx, sy, sprite.w, sprite.h, x + sprite.ox * k, y + sprite.oy * k, (sprite.w / 2) * k, (sprite.h / 2) * k);
  }

  function drawGround(top, r1, r2) {
    const u = size / 48;
    ctx.fillStyle = "#639b56";
    ctx.fillRect(0, top, viewW, viewH);
    ctx.fillStyle = "#6ca55e";
    for (let r = r1; r <= r2; r++) for (let c = (r + 1) % 2; c < cols; c += 2) ctx.fillRect(c * size, r * size, size, size);

    for (let r = r1; r <= r2; r++) {
      for (let c = 0; c < cols; c++) {
        const x = c * size, y = r * size, kind = tile(c, r), p = pattern(c, r);
        if (kind === ROAD) {
          ctx.fillStyle = "#d6b47a";
          ctx.fillRect(x, y, size, size);
          ctx.fillStyle = "#be9a62";
          dot(x + (11 + p * 3) * u, y + (12 + p) * u, 3 * u, 2 * u);
          dot(x + (34.5 - p * 2) * u, y + (34 - p) * u, 2.5 * u, 2 * u);
          edges(c, r, ROAD, 3 * u);
        } else if (kind === WATER) {
          ctx.fillStyle = "#4691cd";
          ctx.fillRect(x, y, size, size);
          const shift = 6 * Math.cos((time * 60 + c * 20 + r * 9) / 25);
          ctx.fillStyle = "#96cdf0";
          ctx.fillRect(x + (12 + shift) * u, y + 10 * u, 16 * u, 3 * u);
          ctx.fillRect(x + (22 - shift) * u, y + 36 * u, 12 * u, 3 * u);
          ctx.fillStyle = "#e1cd96";
          edges(c, r, WATER, 4 * u);
        } else if (busy[r * cols + c]) {
          continue; // supaya tulisan di atasnya mudah dibaca
        } else if (kind === GRASS && (p === 1 || p === 4)) {
          ctx.fillStyle = "#4a8042";
          for (let i = 0; i < 3; i++) ctx.fillRect(x + (12 + i * 5) * u, y + (30 - (i % 2) * 3) * u, 2 * u, (7 + (i % 2) * 3) * u);
        } else if (kind === GRASS && p === 3) {
          ctx.fillStyle = "#fff";
          for (const [fx, fy] of [[32.5, 14.5], [38.5, 14.5], [35.5, 11.5], [35.5, 17.5]]) dot(x + fx * u, y + fy * u, 2.5 * u, 2.5 * u);
          ctx.fillStyle = "#ffd73c";
          dot(x + 35.5 * u, y + 14.5 * u, 2.5 * u, 2.5 * u);
        }
      }
    }
  }

  function dot(x, y, rx, ry) {
    ctx.beginPath();
    ctx.ellipse(x, y, rx, ry, 0, 0, Math.PI * 2);
    ctx.fill();
  }

  // Garis tepi hanya di sisi yang bersebelahan dengan petak jenis lain
  function edges(c, r, kind, width) {
    const x = c * size, y = r * size;
    if (tile(c, r - 1) !== kind) ctx.fillRect(x, y, size, width);
    if (tile(c, r + 1) !== kind) ctx.fillRect(x, y + size - width, size, width);
    if (tile(c - 1, r) !== kind) ctx.fillRect(x, y, width, size);
    if (tile(c + 1, r) !== kind) ctx.fillRect(x + size - width, y, width, size);
  }

  function draw() {
    const top = scrollY;
    const r1 = Math.max(0, Math.floor(top / size) - 1), r2 = Math.min(rows - 1, Math.ceil((top + viewH) / size) + 1);
    const inView = (y) => y > top - size * 2 && y < top + viewH + size * 2;
    ctx.setTransform(ratio, 0, 0, ratio, 0, Math.round(-top * ratio)); // kamera, seperti translate di GamePanel
    drawGround(top, r1, r2);

    for (const coin of coins) {
      if (!coin.taken && inView(coin.y)) drawSprite(ctx, "koin", coin.x - size / 2, coin.y - size / 2, size, time + coin.s);
    }
    for (let r = r1; r <= r2; r++) {
      for (let c = 0; c < cols; c++) {
        if (tile(c, r) === TREE) drawSprite(ctx, pattern(c, r) === 5 ? "pohon-buah" : "pohon", c * size, r * size, size, time + (c + r) * 0.67);
      }
    }
    for (const foe of foes) if (inView(foe.y) && visible(foe)) drawFoe(foe);
    const pose = player.walking ? player.look : "diam";
    drawSprite(ctx, pose, player.x - size / 2, player.y - size / 2, size, time);
    drawEffects();
  }

  function drawFoe(foe) {
    if (foe.hidden > APPEAR) return;
    ctx.save();
    if (foe.hidden > 0) { // tumbuh dari tanah dan samar, sama seperti di Enemy.draw
      const grow = 1 - foe.hidden / APPEAR;
      ctx.globalAlpha = 0.5;
      ctx.translate(foe.x + size / 2, foe.y + size * 0.92);
      ctx.scale(grow, grow);
      ctx.translate(-foe.x - size / 2, -foe.y - size * 0.92);
    } else if (foe.alpha !== undefined) {
      ctx.globalAlpha = foe.alpha;
    }
    drawSprite(ctx, foe.name, foe.x, foe.y, size, time);
    ctx.restore();
  }

  function drawEffects() {
    ctx.textAlign = "center";
    ctx.font = `800 ${size * 0.5}px "Sour Gummy", sans-serif`;
    ctx.lineJoin = "round";
    for (const e of effects) {
      ctx.globalAlpha = clamp(e.life * 2.5, 0, 1);
      ctx.fillStyle = e.color;
      if (e.text) {
        ctx.strokeStyle = "#3c280a";
        ctx.lineWidth = 6;
        ctx.strokeText(e.text, e.x, e.y);
        ctx.fillText(e.text, e.x, e.y);
      } else {
        dot(e.x, e.y, 4, 4);
      }
    }
    ctx.globalAlpha = 1;
  }

  // ---- MINIMAP: seluruh halaman dalam ukuran kecil. Klik untuk pergi ke sana ----

  function buildMinimap() {
    const height = Math.min(300, viewH * 0.42);
    miniScale = height / pageH;
    const width = Math.max(44, viewW * miniScale);
    minimap.style.width = `${width}px`;
    minimap.style.height = `${height}px`;
    minimap.style.visibility = "visible"; // disembunyikan CSS sampai petanya selesai dibangun
    minimap.width = Math.round(width * ratio);
    minimap.height = Math.round(height * ratio);
    miniBase = document.createElement("canvas");
    miniBase.width = cols;
    miniBase.height = rows;
    const g = miniBase.getContext("2d");
    const colors = { [GRASS]: "#6ca55e", [ROAD]: "#d6b47a", [TREE]: "#22582e", [WATER]: "#4691cd" };
    for (let r = 0; r < rows; r++) for (let c = 0; c < cols; c++) {
      g.fillStyle = colors[tile(c, r)];
      g.fillRect(c, r, 1, 1);
    }
    g.fillStyle = "#182e1e"; // kotak isi halaman
    document.querySelectorAll(".panel, .windows, .caption").forEach((element) => {
      const b = element.getBoundingClientRect();
      g.fillRect(b.left / size, (b.top + scrollY) / size, b.width / size, b.height / size);
    });
  }

  function drawMinimap() {
    if (!minimap.offsetParent && getComputedStyle(minimap).display === "none") return;
    const g = minimap.getContext("2d");
    const sx = minimap.width / viewW, sy = minimap.height / pageH;
    g.imageSmoothingEnabled = false;
    g.drawImage(miniBase, 0, 0, minimap.width, minimap.height);
    const mark = (x, y, radius, color) => {
      g.fillStyle = color;
      g.beginPath();
      g.arc(x * sx, y * sy, radius * ratio, 0, Math.PI * 2);
      g.fill();
    };
    coins.forEach((coin) => coin.taken || mark(coin.x, coin.y, 2, "#ffd73c"));
    foes.forEach((foe) => foe.hidden > 0 || !visible(foe) || mark(foe.x + size / 2, foe.y + size / 2, 1.7, "#e83a48"));
    g.strokeStyle = "rgb(255 255 255 / 0.85)";
    g.lineWidth = ratio;
    g.strokeRect(ratio / 2, scrollY * sy, minimap.width - ratio, viewH * sy);
    mark(player.x, player.y, 4, "#000");
    mark(player.x, player.y, 2.8, "#fff");
  }

  minimap.addEventListener("click", (event) => {
    const y = (event.offsetY / minimap.clientHeight) * pageH;
    scrollTo({ top: y - viewH / 2, behavior: isStill() ? "auto" : "smooth" });
  });

  // ---- GAME LOOP ----

  function loop(now) {
    // Dibatasi 0 sampai 50 ms. Selisihnya besar setelah berpindah tab, dan bisa NEGATIF pada frame pertama,
    // karena now adalah waktu mulainya frame, yang bisa lebih awal daripada saat loop ini dijadwalkan
    const dt = clamp((now - last) / 1000, 0, 0.05);
    last = now;
    if (!isStill()) {
      update(dt);
      draw();
      drawMinimap();
      drawDomSprites(time);
    } else if (dirty) { // diam: hanya digambar ulang jika halamannya digulir
      player.walking = false;
      movePlayer(targetS());
      draw();
      drawMinimap();
      drawDomSprites(0);
      dirty = false;
    }
    requestAnimationFrame(loop);
  }

  // Gambar kecil di dalam isi halaman, misalnya <canvas data-sprite="slime" data-size="84">
  const domSprites = [...document.querySelectorAll("canvas[data-sprite]")].map((element) => {
    const sprite = SPRITES[element.dataset.sprite], tileSize = Number(element.dataset.size), k = tileSize / 48;
    const density = Math.min(2, window.devicePixelRatio || 1);
    element.style.width = `${(sprite.w / 2) * k}px`;
    element.style.height = `${(sprite.h / 2) * k}px`;
    element.width = Math.round((sprite.w / 2) * k * density);
    element.height = Math.round((sprite.h / 2) * k * density);
    return { element, sprite, tileSize, k, density, seen: true, frame: -1 };
  });
  const watcher = new IntersectionObserver((entries) => entries.forEach((entry) => {
    domSprites.find((d) => d.element === entry.target).seen = entry.isIntersecting;
    dirty = true;
  }));
  domSprites.forEach((d) => watcher.observe(d.element));

  function drawDomSprites(seconds) {
    for (const d of domSprites) {
      const frame = Math.floor((seconds * 60) / d.sprite.step) % d.sprite.frames.length;
      if (!d.seen || frame === d.frame) continue;
      d.frame = frame;
      const g = d.element.getContext("2d");
      g.setTransform(d.density, 0, 0, d.density, 0, 0);
      g.clearRect(0, 0, 999, 999);
      drawSprite(g, d.element.dataset.sprite, -d.sprite.ox * d.k, -d.sprite.oy * d.k, d.tileSize, seconds);
    }
  }

  function setPaused(value) {
    paused = value;
    document.documentElement.classList.toggle("still", isStill());
    effects = [];
    dirty = true;
  }

  function start() {
    document.documentElement.classList.toggle("still", isStill());
    calm.addEventListener("change", () => setPaused(paused));
    addEventListener("scroll", () => { dirty = true; }, { passive: true });
    let waiting;
    const rebuild = () => { clearTimeout(waiting); waiting = setTimeout(build, 120); };
    addEventListener("resize", () => {
      if (!map) return;
      // Di HP, tinggi layar berubah setiap kali bilah alamat muncul atau hilang. Petanya tidak perlu dibuat ulang
      const sameWidth = document.documentElement.clientWidth === viewW;
      if (sameWidth && Math.abs(window.innerHeight - viewH) < 160) fitCanvas();
      else rebuild();
    });
    new ResizeObserver(rebuild).observe(document.body); // tinggi halaman berubah, misalnya setelah font dimuat
    sheet.onload = () => {
      build();
      last = performance.now();
      requestAnimationFrame(loop);
    };
    sheet.src = "img/sprites.webp";
  }

  return { start, setPaused, isStill, onCoin: (listener) => listeners.push(listener) };
})();
