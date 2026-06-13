package com.example.ui

val ARCADE_HTML_STRING = """
<!DOCTYPE html>
<html>
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
    <title>Shadow Mortal Arena Pro</title>
    <style>
        * { box-sizing: border-box; user-select: none; margin: 0; padding: 0; }
        body {
            background-color: #06070a; color: #ffffff;
            font-family: 'Courier New', Courier, monospace, system-ui;
            overflow: hidden; width: 100vw; height: 100vh;
            display: flex; flex-direction: column; align-items: center; padding: 6px;
        }
        
        /* Selection screen */
        #selection-screen {
            position: absolute;
            top: 0; left: 0; width: 100%; height: 100%;
            background: radial-gradient(circle at center, #11071c 0%, #030107 100%);
            z-index: 100;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            padding: 12px;
            text-align: center;
            border-radius: 6px;
            transition: opacity 0.3s ease;
        }
        .selection-title {
            font-size: 26px; font-weight: 900; letter-spacing: 4px;
            color: #ffffff; text-shadow: 0 0 10px #701a75, 0 0 20px #d946ef;
            margin-bottom: 2px;
        }
        .selection-subtitle {
            font-size: 10px; color: #a1a1aa; font-weight: bold; letter-spacing: 2px;
            margin-bottom: 15px; text-transform: uppercase;
        }
        .selection-grid {
            display: grid;
            grid-template-columns: repeat(4, 1fr);
            gap: 10px;
            width: 100%; max-width: 780px;
            margin-bottom: 16px;
        }
        .selection-card {
            background: rgba(8, 6, 14, 0.95);
            border: 2px solid #334155;
            border-radius: 8px;
            padding: 10px;
            cursor: pointer;
            transition: all 0.2s cubic-bezier(0.16, 1, 0.3, 1);
            position: relative;
            display: flex;
            flex-direction: column;
            justify-content: space-between;
        }
        .selection-card:hover {
            border-color: #64748b;
            transform: translateY(-2px);
        }
        .selection-card.selected {
            border-color: #facc15 !important;
            box-shadow: 0 0 15px rgba(250, 204, 21, 0.6);
            background: rgba(24, 18, 36, 0.95);
            transform: translateY(-4px);
        }
        .card-name {
            font-size: 11px; font-weight: 900; letter-spacing: 1.5px; margin-bottom: 8px;
            color: #94a3b8;
            text-align: center;
            transition: all 0.15s ease;
            text-shadow: 0 0 5px rgba(0,0,0,0.8);
        }
        .selection-card.selected .card-name {
            color: #ffffff !important;
            text-shadow: 0 0 8px #facc15, 0 0 15px rgba(250, 204, 21, 0.6);
        }
        .card-icon {
            height: 52px; display: flex; align-items: center; justify-content: center; margin-bottom: 8px;
        }
        .card-icon svg path {
            stroke: #64748b !important;
            fill: none !important;
            transition: stroke 0.15s ease, fill 0.15s ease;
        }
        .card-icon svg circle {
            fill: #64748b !important;
            transition: fill 0.15s ease;
        }
        .card-icon svg path.filled-path {
            fill: #64748b !important;
            stroke: none !important;
        }
        .selection-card.selected .card-icon svg path {
            stroke: #ffffff !important;
            fill: none !important;
        }
        .selection-card.selected .card-icon svg path.filled-path {
            fill: #facc15 !important;
            stroke: none !important;
        }
        .selection-card.selected .card-icon svg circle {
            fill: #facc15 !important;
        }
        .stat-rows {
            display: flex; flex-direction: column; gap: 4px;
        }
        .stat-row {
            display: flex; justify-content: space-between; align-items: center; font-size: 8px;
        }
        .stat-lbl { color: #64748b; font-weight: bold; }
        .selection-card.selected .stat-lbl { color: #cbd5e1; }
        .stat-bg { width: 44px; height: 5px; background: #0f172a; border-radius: 2px; overflow: hidden; }
        .stat-fill {
            height: 100%;
            background: #475569;
            box-shadow: none;
            transition: all 0.15s ease;
        }
        .selection-card.selected .stat-fill {
            background: #facc15;
            box-shadow: 0 0 6px #facc15;
        }
        
        .weapon-tag {
            font-size: 7.5px; color: #a1a1aa; background: rgba(30, 41, 59, 0.4);
            border-radius: 3px; padding: 2px 4px; margin-top: 8px; border: 0.5px solid #334155;
            text-align: center;
            transition: all 0.15s ease;
        }
        .selection-card.selected .weapon-tag {
            color: #ffffff;
            background: rgba(250, 204, 21, 0.15);
            border-color: #facc15;
        }

        .action-button {
            background: linear-gradient(135deg, #3b0764, #701a75);
            color: #ffffff; border: 2.2px solid #d946ef; border-radius: 6px;
            padding: 8px 34px; font-family: inherit; font-weight: 900; font-size: 13px;
            cursor: pointer; letter-spacing: 2px;
            text-shadow: 0 0 5px #000; box-shadow: 0 0 10px rgba(217, 70, 239, 0.45);
            transition: all 0.1s ease;
        }
        .action-button:active { transform: scale(0.95); }

        /* HUD top elements */
        .hud-top {
            width: 100%; max-width: 800px;
            display: flex; justify-content: space-between; gap: 8px; margin-bottom: 4px;
        }
        .hp-container {
            flex: 1; background: rgba(8, 8, 12, 0.95);
            border: 1.5px solid #4a044e; border-radius: 6px; padding: 5px 8px;
            box-shadow: 0 0 8px rgba(0,0,0,0.7);
        }
        .hp-header { display: flex; justify-content: space-between; font-size: 10px; font-weight: 900; margin-bottom: 3px; }
        .name-player { color: var(--p-glow, #00e5ff); }
        .name-enemy { color: var(--e-glow, #ff1744); }
        .bar-outer { width: 100%; height: 9px; background-color: #12131a; border: 1px solid #334155; overflow: hidden; }
        .bar-inner { height: 100%; width: 100%; transition: width 0.1s ease-out; }
        .player-bar { background: linear-gradient(90deg, #00b0ff, var(--p-glow, #00ffd8)); box-shadow: 0 0 6px var(--p-glow, #00ffd8); }
        .enemy-bar { background: linear-gradient(90deg, #d50000, var(--e-glow, #ff1744)); box-shadow: 0 0 6px var(--e-glow, #ff1744); }
        
        .rage-outer { width: 100%; height: 4px; background-color: #0c0d12; border: 1px solid #1c1917; margin-top: 3px; overflow: hidden; }
        .player-rage { background: linear-gradient(90deg, #7c3aed, #d946ef); }
        .enemy-rage { background: linear-gradient(90deg, #ea580c, #f97316); }

        .toolbar { width: 100%; max-width: 800px; display: flex; justify-content: space-between; align-items: center; margin-bottom: 3px; }
        .title { font-size: 11px; font-weight: 900; color: #a1a1aa; }
        .options-deck { display: flex; gap: 5px; }
        .btn-opt {
            background: #0d0e12; color: #94a3b8; border: 1.2px solid #334155;
            font-size: 9px; font-family: inherit; font-weight: bold; padding: 3px 6px; border-radius: 4px;
            cursor: pointer; display: flex; align-items: center; gap: 3px;
        }
        .btn-opt.active { color: #d946ef; border-color: #d946ef; background: #1a0b25; }

        #wrapper {
            position: relative; width: 100%; max-width: 800px;
            border: 2px solid #581c87; border-radius: 6px;
            box-shadow: 0 0 15px rgba(0,0,0,0.9); background: #020204;
            overflow: hidden;
        }
        canvas { display: block; width: 100%; height: auto; aspect-ratio: 2 / 1; }
        
        .combo-meter {
            position: absolute; top: 15px; left: 15px; color: #fecdd3;
            font-size: 13px; font-weight: 900; text-shadow: 0 0 5px #ef4444;
            opacity: 0; transform: scale(0.5); transition: all 0.1s ease; pointer-events: none;
        }
        .combo-meter.hit-active { opacity: 1; transform: scale(1); }

        .announcer {
            position: absolute; left: 50%; top: 35%; transform: translate(-50%, -50%) scale(0.6);
            color: #ff1744; font-size: 24px; font-weight: 900; text-shadow: 0 0 10px #000, 0 0 20px #ff1744;
            opacity: 0; transition: all 0.15s ease; pointer-events: none; z-index: 10;
            text-align: center;
        }
        .announcer.active { opacity: 1; transform: translate(-50%, -50%) scale(1.1); }

        /* Virtual Controllers */
        .controls-deck { width: 100%; max-width: 800px; display: flex; justify-content: space-between; align-items: center; margin-top: 5px; }
        .dpad { display: grid; grid-template-columns: repeat(3, 38px); grid-template-rows: repeat(3, 38px); gap: 3px; background: rgba(5,5,8,0.75); border-radius: 50%; padding: 4px; border: 1px solid #3b0764; }
        .dpad-btn { background: #08090d; border: 1.2px solid #1a1b24; border-radius: 8px; color: #c084fc; display: flex; justify-content: center; align-items: center; font-size: 15px; cursor: pointer; }
        .dpad-btn:active { background: #c084fc; color: #020204; }
        .dpad-btn.empty { background: transparent; border: none; pointer-events: none; }
        
        .actions { display: flex; align-items: center; gap: 6px; }
        .act-col { display: flex; flex-direction: column; align-items: center; gap: 2px; }
        .act-btn {
            width: 44px; height: 44px; border-radius: 50%; color: #ffffff;
            font-family: inherit; font-weight: 900; font-size: 10px;
            display: flex; justify-content: center; align-items: center; cursor: pointer;
            box-shadow: 0 3px 5px rgba(0,0,0,0.5); border: 2.2px solid transparent;
        }
        .act-btn:active { transform: scale(0.9); }
        .btn-slash { background: linear-gradient(135deg, #120320, #701a75); border-color: #d946ef; box-shadow: 0 0 5px #d946ef; }
        .btn-blast { background: linear-gradient(135deg, #1f0303, #b91c1c); border-color: #ef4444; box-shadow: 0 0 5px #ef4444; }
        .btn-dash { background: linear-gradient(135deg, #022329, #0284c7); border-color: #0ea5e9; box-shadow: 0 0 5px #0ea5e9; }
        .btn-rage {
            background: linear-gradient(135deg, #450a0a, #f97316); border-color: #f97316;
            animation: pulse-rage 1.2s infinite alternate; display: none;
        }
        @keyframes pulse-rage { 0% { transform: scale(1); } 100% { transform: scale(1.08); box-shadow: 0 0 12px #ef4444; } }
        .label { font-size: 7.5px; font-weight: 900; }
        .lbl-slash { color: #f5d0fe; } .lbl-blast { color: #fca5a5; } .lbl-dash { color: #bae6fd; } .lbl-rage { color: #fed7aa; }
    </style>
</head>
<body>

    <!-- Selection Screen (Fighter Selection) -->
    <div id="selection-screen">
        <div class="selection-title">SHADOW ARENA: DEVASTATION</div>
        <div class="selection-subtitle">MORTAL SHADOW EDITION // SELECT FIGHTER CLASS</div>
        
        <div class="selection-grid">
            <!-- SHADOW SHINOBI -->
            <div class="selection-card selected" id="card-shinobi" onclick="selectClass('shinobi')">
                <div class="card-name">SHADOW SHINOBI</div>
                <div class="card-icon">
                    <svg viewBox="0 0 64 64" width="46" height="46">
                        <path d="M12,52 L52,12" stroke-width="3" stroke-linecap="round"/>
                        <path d="M52,52 L12,12" stroke-width="1.5" stroke-linecap="round"/>
                        <path d="M16,16 L48,48" stroke-width="1" stroke-dasharray="2,2"/>
                        <circle cx="32" cy="32" r="3"/>
                    </svg>
                </div>
                <div class="stat-rows">
                    <div class="stat-row"><span class="stat-lbl">SPEED</span><div class="stat-bg"><div class="stat-fill" style="width: 85%;"></div></div></div>
                    <div class="stat-row"><span class="stat-lbl">STRENGTH</span><div class="stat-bg"><div class="stat-fill" style="width: 65%;"></div></div></div>
                    <div class="stat-row"><span class="stat-lbl">REACH</span><div class="stat-bg"><div class="stat-fill" style="width: 60%;"></div></div></div>
                </div>
                <div class="weapon-tag">Katana (Balanced)</div>
            </div>

            <!-- VOID REAPER -->
            <div class="selection-card" id="card-reaper" onclick="selectClass('reaper')">
                <div class="card-name">VOID REAPER</div>
                <div class="card-icon">
                    <svg viewBox="0 0 64 64" width="46" height="46">
                        <path d="M22,54 L42,14" stroke-width="3.5" stroke-linecap="round"/>
                        <path d="M42,14 Q58,10 44,28 C36,38 38,24 40,16" stroke-width="3.2" stroke-linecap="round"/>
                        <circle cx="42" cy="14" r="2"/>
                    </svg>
                </div>
                <div class="stat-rows">
                    <div class="stat-row"><span class="stat-lbl">SPEED</span><div class="stat-bg"><div class="stat-fill" style="width: 50%;"></div></div></div>
                    <div class="stat-row"><span class="stat-lbl">STRENGTH</span><div class="stat-bg"><div class="stat-fill" style="width: 95%;"></div></div></div>
                    <div class="stat-row"><span class="stat-lbl">REACH</span><div class="stat-bg"><div class="stat-fill" style="width: 90%;"></div></div></div>
                </div>
                <div class="weapon-tag">Scythe (Heavy Reach)</div>
            </div>

            <!-- LIGHTNING SPECTRE -->
            <div class="selection-card" id="card-spectre" onclick="selectClass('spectre')">
                <div class="card-name">RAIDEN SPECTRE</div>
                <div class="card-icon">
                    <svg viewBox="0 0 64 64" width="46" height="46">
                        <path class="filled-path" d="M36,8 L16,34 L32,34 L24,56 L48,26 L30,26 Z" stroke-width="0"/>
                        <circle cx="36" cy="8" r="2.5"/>
                    </svg>
                </div>
                <div class="stat-rows">
                    <div class="stat-row"><span class="stat-lbl">SPEED</span><div class="stat-bg"><div class="stat-fill" style="width: 100%;"></div></div></div>
                    <div class="stat-row"><span class="stat-lbl">STRENGTH</span><div class="stat-bg"><div class="stat-fill" style="width: 55%;"></div></div></div>
                    <div class="stat-row"><span class="stat-lbl">REACH</span><div class="stat-bg"><div class="stat-fill" style="width: 50%;"></div></div></div>
                </div>
                <div class="weapon-tag">Raiden Claws (Speed)</div>
            </div>

            <!-- BLOOD GUARDIAN -->
            <div class="selection-card" id="card-paladin" onclick="selectClass('paladin')">
                <div class="card-name">BLOOD GUARDIAN</div>
                <div class="card-icon">
                    <svg viewBox="0 0 64 64" width="46" height="46">
                        <path d="M32,6 L32,46" stroke-width="4.5" stroke-linecap="round"/>
                        <path d="M18,40 L46,40" stroke-width="3" stroke-linecap="round"/>
                        <path d="M32,40 L32,58" stroke-width="3.5" stroke-linecap="round"/>
                        <circle cx="32" cy="18" r="3.2"/>
                    </svg>
                </div>
                <div class="stat-rows">
                    <div class="stat-row"><span class="stat-lbl">SPEED</span><div class="stat-bg"><div class="stat-fill" style="width: 70%;"></div></div></div>
                    <div class="stat-row"><span class="stat-lbl">STRENGTH</span><div class="stat-bg"><div class="stat-fill" style="width: 80%;"></div></div></div>
                    <div class="stat-row"><span class="stat-lbl">REACH</span><div class="stat-bg"><div class="stat-fill" style="width: 75%;"></div></div></div>
                </div>
                <div class="weapon-tag">Blood Sword (Power)</div>
            </div>
        </div>

        <button class="action-button" onclick="lockCharacterSelection()">CHOOSE CHAMPION</button>
    </div>

    <!-- Main Game UI -->
    <div class="hud-top">
        <div class="hp-container">
            <div class="hp-header">
                <span class="name-player" id="p-label">SHADOW SHINOBI (YOU)</span>
                <span id="p-state" style="font-size:8px; color:#00e5ff;">IDLE</span>
            </div>
            <div class="bar-outer"><div class="bar-inner player-bar" id="p-health" style="width: 100%;"></div></div>
            <div class="rage-outer"><div class="bar-inner player-rage" id="p-rage" style="width: 0%;"></div></div>
        </div>
        <div class="hp-container">
            <div class="hp-header">
                <span id="e-state" style="font-size:8px; color:#ff1744;">IDLE</span>
                <span class="name-enemy" id="e-label">AI VOID OVERLORD</span>
            </div>
            <div class="bar-outer"><div class="bar-inner enemy-bar" id="e-health" style="width: 100%;"></div></div>
            <div class="rage-outer"><div class="bar-inner enemy-rage" id="e-rage" style="width: 0%;"></div></div>
        </div>
    </div>

    <div class="toolbar">
        <div class="title">// SHADOW_ARENA // ULTIMATE CHAMPIONSHIP</div>
        <div class="options-deck">
            <button class="btn-opt" onclick="triggerNativeRotation()">🔄 ROTATE</button>
            <button class="btn-opt" id="btn-hitbox" onclick="toggleHitboxes()"><span>[ ]</span> HITBOXES</button>
            <button class="btn-opt active" id="btn-audio" onclick="toggleAudio()"><span>🔊</span> SOUND</button>
            <button class="btn-opt" onclick="returnToSelection()">⚔ SELECTOR</button>
            <button class="btn-opt" onclick="resetBattle()">RESTART</button>
        </div>
    </div>

    <div id="wrapper">
        <canvas id="gameCanvas" width="800" height="400"></canvas>
        <div class="combo-meter" id="combo-display"></div>
        <div class="announcer" id="announcer-overlay">ROUND 1... FIGHT!</div>
    </div>

    <div class="controls-deck">
        <div class="dpad">
            <div class="dpad-btn empty"></div>
            <div class="dpad-btn" id="ctrl-up">▲</div>
            <div class="dpad-btn empty"></div>
            <div class="dpad-btn" id="ctrl-left">◀</div>
            <div class="dpad-btn dpad-center"></div>
            <div class="dpad-btn" id="ctrl-right">▶</div>
            <div class="dpad-btn empty"></div>
            <div class="dpad-btn" id="ctrl-down">▼</div>
            <div class="dpad-btn empty"></div>
        </div>

        <div class="actions">
            <div class="act-col" id="col-rage">
                <div class="act-btn btn-rage" id="ctrl-rage">SPECIAL</div>
                <div class="label lbl-rage" id="lbl-special-name">RAGE [R]</div>
            </div>
            <div class="act-col">
                <div class="act-btn btn-slash" id="ctrl-slash">SLASH</div>
                <div class="label lbl-slash">SLASH [J]</div>
            </div>
            <div class="act-col">
                <div class="act-btn btn-blast" id="ctrl-blast">BLAST</div>
                <div class="label lbl-blast">BLAST [K]</div>
            </div>
            <div class="act-col">
                <div class="act-btn btn-dash" id="ctrl-dash">DASH</div>
                <div class="label lbl-dash">DASH [L]</div>
            </div>
        </div>
    </div>

    <script>
        function triggerNativeRotation() {
            if (window.AndroidInterface && window.AndroidInterface.toggleRotation) {
                window.AndroidInterface.toggleRotation();
            }
        }

        // --- Class Specifications (Shinobi, Reaper, Spectre, Paladin) ---
        const CLASS_SPECS = {
            shinobi: {
                id: "shinobi",
                name: "SHADOW SHINOBI",
                glowColor: "#00ffd8",
                speedBase: 5.2,
                jumpPower: -11.5,
                damageMult: 1.0,
                reachVal: 62,
                weaponName: "SHADOW KATANA",
                specialName: "SHADOW STRIKE"
            },
            reaper: {
                id: "reaper",
                name: "VOID REAPER",
                glowColor: "#d946ef",
                speedBase: 3.4,
                jumpPower: -9.8,
                damageMult: 1.6,
                reachVal: 88,
                weaponName: "REAPER SCYTHE",
                specialName: "CHAOS SLAM"
            },
            spectre: {
                id: "spectre",
                name: "RAIDEN SPECTRE",
                glowColor: "#eab308",
                speedBase: 6.4,
                jumpPower: -13.5,
                damageMult: 0.8,
                reachVal: 52,
                weaponName: "RAIDEN CLAWS",
                specialName: "LIGHTNING BLINK"
            },
            paladin: {
                id: "paladin",
                name: "BLOOD GUARDIAN",
                glowColor: "#ef4444",
                speedBase: 4.3,
                jumpPower: -11.0,
                damageMult: 1.25,
                reachVal: 72,
                weaponName: "RUNE BLADE",
                specialName: "HELLFIRE WAVES"
            }
        };

        let selectedClassId = "shinobi";
        let gameActive = false;

        function selectClass(classId) {
            selectedClassId = classId;
            document.querySelectorAll(".selection-card").forEach(card => card.classList.remove("selected"));
            document.getElementById("card-" + classId).classList.add("selected");
            playSynth("block");
        }

        function lockCharacterSelection() {
            document.getElementById("selection-screen").style.opacity = 0;
            setTimeout(() => {
                document.getElementById("selection-screen").style.display = "none";
            }, 300);

            // Setup Custom Player & Random Enemy Classes
            const playerSpec = CLASS_SPECS[selectedClassId];
            player.setClass(selectedClassId);

            document.documentElement.style.setProperty('--p-glow', playerSpec.glowColor);
            document.getElementById("p-label").innerText = playerSpec.name + " (YOU)";
            document.getElementById("lbl-special-name").innerText = playerSpec.specialName + " [R]";

            // Random AI Opponent class selection
            const classes = ["shinobi", "reaper", "spectre", "paladin"];
            const enemyClass = classes[Math.floor(Math.random() * classes.length)];
            enemy.setClass(enemyClass);
            
            const enemySpec = CLASS_SPECS[enemyClass];
            document.documentElement.style.setProperty('--e-glow', enemySpec.glowColor);
            document.getElementById("e-label").innerText = "AI " + enemySpec.name;

            gameActive = true;
            resetBattle();
        }

        function returnToSelection() {
            gameActive = false;
            document.getElementById("selection-screen").style.display = "flex";
            document.getElementById("selection-screen").style.opacity = 1;
        }

        // --- Audio Synth System ---
        let audioCtx = null, audioEnabled = true;
        function initAudio() { if (!audioCtx) audioCtx = new (window.AudioContext || window.webkitAudioContext)(); }
        function playSynth(type) {
            if (!audioEnabled) return; initAudio(); if (!audioCtx) return;
            const now = audioCtx.currentTime;
            try {
                let osc = audioCtx.createOscillator(), g = audioCtx.createGain();
                if (type === 'slash') {
                    osc.type = 'sawtooth'; osc.frequency.setValueAtTime(450, now); osc.frequency.exponentialRampToValueAtTime(100, now + 0.12);
                    g.gain.setValueAtTime(0.12, now); g.gain.linearRampToValueAtTime(0.01, now + 0.12);
                } else if (type === 'sweep') {
                    osc.type = 'sawtooth'; osc.frequency.setValueAtTime(250, now); osc.frequency.exponentialRampToValueAtTime(80, now + 0.16);
                    g.gain.setValueAtTime(0.15, now); g.gain.linearRampToValueAtTime(0.01, now + 0.16);
                } else if (type === 'hit') {
                    osc.type = 'triangle'; osc.frequency.setValueAtTime(110, now); osc.frequency.linearRampToValueAtTime(20, now + 0.15);
                    g.gain.setValueAtTime(0.25, now); g.gain.linearRampToValueAtTime(0.01, now + 0.15);
                } else if (type === 'block') {
                    osc.type = 'sine'; osc.frequency.setValueAtTime(950, now); osc.frequency.linearRampToValueAtTime(800, now + 0.08);
                    g.gain.setValueAtTime(0.1, now); g.gain.linearRampToValueAtTime(0.01, now + 0.08);
                } else if (type === 'blast') {
                    osc.type = 'sawtooth'; osc.frequency.setValueAtTime(180, now); osc.frequency.exponentialRampToValueAtTime(650, now + 0.18);
                    g.gain.setValueAtTime(0.08, now); g.gain.linearRampToValueAtTime(0.01, now + 0.18);
                } else if (type === 'rage') {
                    osc.type = 'square'; osc.frequency.setValueAtTime(80, now); osc.frequency.linearRampToValueAtTime(30, now + 0.5);
                    g.gain.setValueAtTime(0.3, now); g.gain.linearRampToValueAtTime(0.01, now + 0.5);
                } else if (type === 'jump') {
                    osc.type = 'sine'; osc.frequency.setValueAtTime(320, now); osc.frequency.exponentialRampToValueAtTime(550, now + 0.15);
                    g.gain.setValueAtTime(0.08, now); g.gain.linearRampToValueAtTime(0.01, now + 0.15);
                } else {
                    osc.type = 'sine'; osc.frequency.setValueAtTime(200, now); osc.frequency.exponentialRampToValueAtTime(450, now + 0.12);
                    g.gain.setValueAtTime(0.08, now); g.gain.linearRampToValueAtTime(0.01, now + 0.12);
                }
                osc.connect(g); g.connect(audioCtx.destination); osc.start(now); osc.stop(now + 0.5);
            } catch(e){}
        }

        const canvas = document.getElementById("gameCanvas"), ctx = canvas.getContext("2d");
        let showHitboxes = false, battleOver = false, dizzyMode = false, screenShake = 0, slowMoSpeed = 1.0, slowMoTimer = 0;
        let bloodSplatters = [];
        let playerHitRegisteredThisFrame = false;

        const announcerOverlay = document.getElementById("announcer-overlay"), comboDisplay = document.getElementById("combo-display");

        function announcer(text, color = "#ff1744") {
            announcerOverlay.innerText = text; announcerOverlay.style.color = color;
            announcerOverlay.classList.add("active");
            setTimeout(() => announcerOverlay.classList.remove("active"), 1600);
        }

        function toggleHitboxes() {
            showHitboxes = !showHitboxes;
            document.getElementById("btn-hitbox").classList.toggle("active", showHitboxes);
            document.getElementById("btn-hitbox").querySelector("span").innerText = showHitboxes ? "[X]" : "[ ]";
        }
        function toggleAudio() {
            audioEnabled = !audioEnabled;
            document.getElementById("btn-audio").classList.toggle("active", audioEnabled);
            document.getElementById("btn-audio").querySelector("span").innerText = audioEnabled ? "🔊" : "🔇";
        }

        const keys = { left:0, right:0, up:0, down:0, slash:0, blast:0, dash:0, rage:0 };
        window.addEventListener("keydown", e => {
            initAudio();
            if (e.code === "ArrowLeft" || e.code === "KeyA") keys.left = 1;
            if (e.code === "ArrowRight" || e.code === "KeyD") keys.right = 1;
            if (e.code === "ArrowUp" || e.code === "KeyW" || e.code === "Space") keys.up = 1;
            if (e.code === "ArrowDown" || e.code === "KeyS") keys.down = 1;
            if (e.code === "KeyJ" || e.code === "KeyZ") keys.slash = 1;
            if (e.code === "KeyK" || e.code === "KeyX") keys.blast = 1;
            if (e.code === "KeyL" || e.code === "ShiftLeft") keys.dash = 1;
            if (e.code === "KeyR") keys.rage = 1;
        });
        window.addEventListener("keyup", e => {
            if (e.code === "ArrowLeft" || e.code === "KeyA") keys.left = 0;
            if (e.code === "ArrowRight" || e.code === "KeyD") keys.right = 0;
            if (e.code === "ArrowUp" || e.code === "KeyW" || e.code === "Space") keys.up = 0;
            if (e.code === "ArrowDown" || e.code === "KeyS") keys.down = 0;
            if (e.code === "KeyJ" || e.code === "KeyZ") keys.slash = 0;
            if (e.code === "KeyK" || e.code === "KeyX") keys.blast = 0;
            if (e.code === "KeyL" || e.code === "ShiftLeft") keys.dash = 0;
            if (e.code === "KeyR") keys.rage = 0;
        });

        function setupTouch(id, keyName) {
            const btn = document.getElementById(id); if (!btn) return;
            const start = e => { e.preventDefault(); initAudio(); keys[keyName] = 1; };
            const end = e => { e.preventDefault(); keys[keyName] = 0; };
            btn.addEventListener("touchstart", start, {passive:false}); btn.addEventListener("touchend", end, {passive:false});
            btn.addEventListener("mousedown", start); btn.addEventListener("mouseup", end); btn.addEventListener("mouseleave", end);
        }
        setupTouch("ctrl-left", "left"); setupTouch("ctrl-right", "right"); setupTouch("ctrl-up", "up");
        setupTouch("ctrl-down", "down"); setupTouch("ctrl-slash", "slash"); setupTouch("ctrl-blast", "blast");
        setupTouch("ctrl-dash", "dash"); setupTouch("ctrl-rage", "rage");

        class Projectile {
            constructor(x, y, dx, isPlayer, isFireWave = false) {
                this.x = x; this.y = y; this.dx = dx; this.isPlayer = isPlayer; this.isFireWave = isFireWave; this.active = true;
                this.size = isFireWave ? 10 : 6;
            }
            update() {
                this.x += this.dx * slowMoSpeed;
                if (this.x < 0 || this.x > 800) this.active = false;
            }
            draw() {
                ctx.save(); ctx.shadowBlur = this.isFireWave ? 12 : 8;
                let color = this.isPlayer ? player.glowColor : enemy.glowColor;
                ctx.shadowColor = color;
                ctx.fillStyle = this.isFireWave ? "#f97316" : color;
                ctx.beginPath();
                ctx.arc(this.x, this.y, this.size, 0, Math.PI*2);
                ctx.fill();
                ctx.restore();
            }
            getHitbox() { return { x: this.x - this.size, y: this.y - this.size, w: this.size*2, h: this.size*2 }; }
        }

        class Fighter {
            constructor(isPlayer, startX, classId) {
                this.isPlayer = isPlayer;
                this.x = startX;
                this.y = 350;
                this.width = 46;
                this.height = 76;
                this.setClass(classId);
                
                this.vx = 0; this.vy = 0; this.isGrounded = true;
                this.state = "IDLE"; this.stateTimer = 0;
                this.direction = isPlayer ? 1 : -1; this.health = 100; this.rage = 0;
                this.isBlocking = false; this.isCrouching = false;
                this.dashCd = 0; this.blastCd = 0; this.slashCd = 0;
                this.combo = 0; this.comboTimer = 0; this.trails = []; this.animFrame = 0;
                this.doubleJumpUsed = false;
            }
            setClass(classId) {
                this.classId = classId;
                const spec = CLASS_SPECS[classId];
                this.glowColor = spec.glowColor;
                this.speedBase = spec.speedBase;
                this.jumpPower = spec.jumpPower;
                this.damageMult = spec.damageMult;
                this.reachVal = spec.reachVal;
                this.weaponName = spec.weaponName;
                this.specialName = spec.specialName;
            }
            updateState(s) {
                if (this.state === "DEAD") return;
                if (this.state === "DIZZY" && s !== "DEAD" && s !== "HIT") return;
                if (this.state === "HIT" && s !== "DEAD" && this.stateTimer < 14) return;
                if (this.state !== s) { this.state = s; this.stateTimer = 0; }
            }
            getHurtbox() {
                let h = this.height, yOff = 0;
                if (this.isCrouching) {
                    h = this.height * 0.58;
                    yOff = this.height * 0.42;
                } else if (this.isBlocking) {
                    h *= 0.95; yOff = this.height * 0.05;
                } else if (this.state === "DASH") {
                    h *= 0.65; yOff = this.height * 0.35;
                }
                return { x: this.x - this.width/2, y: this.y - h + yOff, w: this.width, h: h };
            }
            getMeleeHitbox() {
                if (this.state !== "ATTACK_MELEE" && this.state !== "RAGE_SPECIAL" && this.state !== "LOW_SWEEP") return null;
                if (this.stateTimer < 5 || this.stateTimer > 18) return null;
                
                let reach = this.reachVal;
                if (this.state === "RAGE_SPECIAL") reach = this.reachVal * 1.5;
                if (this.state === "LOW_SWEEP") reach = this.reachVal * 1.1;

                const rx = this.direction === 1 ? this.x + this.width/2 : this.x - this.width/2 - reach;
                const ry = this.state === "LOW_SWEEP" ? (this.y - 18) : (this.y - this.height * 0.82);
                return { x: rx, y: ry, w: reach, h: this.state === "LOW_SWEEP" ? 18 : 45 };
            }
            getShieldbox() {
                if (!this.isBlocking) return null;
                const sx = this.direction === 1 ? this.x + 8 : this.x - 22;
                return { x: sx, y: this.thisCrouching ? (this.y - this.height*0.55) : (this.y - this.height*0.85), w: 14, h: this.thisCrouching ? (this.height*0.55) : (this.height*0.85) };
            }
            takeDmg(dmg, isMelee = true, isRage = false, isLowSweep = false) {
                if (this.state === "DEAD") return "ignored";
                
                // Standing High Blocks do not protect against low sweeps!
                const blockProtected = this.isBlocking && !isRage && !(isLowSweep && !this.isCrouching);
                if (blockProtected) {
                    playSynth("block"); spawnBlast(this.x + this.direction * 15, this.y - (this.isCrouching ? 20 : 45), this.glowColor, 8);
                    this.rage = Math.min(100, this.rage + 8); return "blocked";
                }
                
                const damageTaken = dmg * (isRage ? 1.0 : 1.0);
                this.health = Math.max(0, this.health - damageTaken);
                this.rage = Math.min(100, this.rage + damageTaken * 0.6 + 5);
                screenShake = isRage ? 18 : (dmg > 12 ? 10 : 6);
                playSynth("hit");
                spawnBlast(this.x, this.y - (this.isCrouching ? 20 : 40), "#ff1744", isRage ? 30 : 15, true);

                if (this.health <= 0) {
                    if (dizzyMode || isRage || this.state === "DIZZY") {
                        this.updateState("DEAD");
                        if (this.isPlayer) {
                            announcer("OBLITERATED", "#ff1744");
                        } else {
                            // Flawless victory checks on player
                            if (player.health >= 100) {
                                announcer("FATALITY!<br><span style='color:#facc15; font-size:14px; text-shadow:0 0 6px #facc15;'>FLAWLESS VICTORY</span>", "#00ffd8");
                            } else {
                                announcer("FATALITY!", "#00ffd8");
                            }
                        }
                        playSynth("rage"); screenShake = 26; slowMoTimer = 85; slowMoSpeed = 0.12;
                        spawnBlast(this.x, this.y - 40, "#ff1744", 45, true);
                        return "dead";
                    } else {
                        this.health = 1; this.updateState("DIZZY"); dizzyMode = true;
                        announcer("FINISH HIM!", "#ff1744"); playSynth("rage"); return "dizzy";
                    }
                } else {
                    this.updateState("HIT");
                    this.vx = isMelee ? (this.direction * -4.8) : (this.direction * -3.2);
                    this.vy = -1.8; return "hit";
                }
            }
            tick(opp) {
                this.stateTimer++; this.animFrame++;
                if (this.dashCd > 0) this.dashCd--;
                if (this.blastCd > 0) this.blastCd--;
                if (this.slashCd > 0) this.slashCd--;
                if (this.comboTimer > 0) {
                    this.comboTimer--;
                    if (this.comboTimer === 0) { this.combo = 0; comboDisplay.classList.remove("hit-active"); }
                }
                if (this.state === "DEAD") { this.vx *= 0.88; this.physics(); return; }
                if (this.state === "DIZZY") {
                    this.vx = 0; this.physics(); this.x += Math.sin(this.stateTimer/4.5)*0.65;
                    if (this.stateTimer > 400) { this.health = 0; this.updateState("DEAD"); announcer("K.O."); }
                    return;
                }
                if (this.state === "ATTACK_MELEE" && this.stateTimer > 22) this.updateState("IDLE");
                if (this.state === "LOW_SWEEP" && this.stateTimer > 20) this.updateState("IDLE");
                if (this.state === "ATTACK_RANGED" && this.stateTimer > 20) this.updateState("IDLE");
                if (this.state === "DASH" && this.stateTimer > 15) this.updateState("IDLE");
                if (this.state === "RAGE_SPECIAL" && this.stateTimer > 40) this.updateState("IDLE");
                if (this.state === "HIT" && this.stateTimer > 18) this.updateState("IDLE");

                if ((this.state === "DASH" || this.state === "RAGE_SPECIAL") && this.stateTimer % 3 === 0) {
                    this.trails.push({ x: this.x, y: this.y, frame: this.animFrame, opacity: 0.6, isCrouch: this.isCrouching });
                }
                for (let i = this.trails.length - 1; i >= 0; i--) {
                    this.trails[i].opacity -= 0.05 * slowMoSpeed;
                    if (this.trails[i].opacity <= 0) this.trails.splice(i, 1);
                }
                if (this.state !== "DASH" && this.state !== "HIT" && this.state !== "RAGE_SPECIAL") {
                    this.direction = (opp.x >= this.x) ? 1 : -1;
                }
                this.physics();
            }
            physics() {
                this.x += this.vx * slowMoSpeed; this.y += this.vy * slowMoSpeed;
                if (this.y >= 350) {
                    this.y = 350; this.vy = 0; this.isGrounded = true; this.doubleJumpUsed = false;
                } else {
                    this.vy += 0.52 * slowMoSpeed; this.isGrounded = false;
                }
                this.vx *= this.state === "DASH" ? 0.92 : 0.82;
                this.x = Math.max(30, Math.min(770, this.x));
            }
            draw() {
                this.trails.forEach(t => {
                    ctx.save(); ctx.globalAlpha = t.opacity;
                    ctx.fillStyle = this.isPlayer ? "rgba(0, 229, 255, 0.2)" : "rgba(255, 23, 68, 0.2)";
                    this.renderSil(t.x, t.y, t.frame, t.isCrouch); ctx.restore();
                });
                ctx.save(); this.renderSil(this.x, this.y, this.animFrame, this.isCrouching); ctx.restore();
            }
            renderSil(cx, cy, frame, incCrouch) {
                const flip = this.direction;
                let squashY = 0, tilt = 0, arm = 0, leg = Math.sin(frame / 3)*0.4;
                
                if (incCrouch) {
                    squashY = 22;
                    leg = 1.1;
                }

                if (this.state === "DEAD") { ctx.translate(cx, cy); ctx.rotate(flip * Math.PI/2); cx = 0; cy = 0; }
                else if (this.state === "DIZZY") {
                    tilt = Math.sin(frame/5)*0.1*flip; squashY = Math.sin(frame/5)*1.8; leg = 0.05;
                    ctx.strokeStyle = "#facc15"; ctx.lineWidth = 1.2; ctx.beginPath();
                    ctx.arc(cx, cy - 82, 8, frame*0.1, frame*0.1+3.1); ctx.stroke();
                } else if (this.state === "RUNNING") { tilt = 0.16 * flip; arm = Math.sin(frame / 3)*0.6; }
                else if (this.state === "IDLE" && !incCrouch) { squashY = Math.sin(frame / 10)*1.5; }
                else if (this.state === "DASH") { tilt = 0.35 * flip; leg = 0.8; }
                else if (this.state === "RAGE_SPECIAL") { tilt = 0.42 * flip; leg = 1.0; }
                else if (this.state === "HIT") { tilt = -0.15 * flip; squashY = -4; }

                ctx.fillStyle = "#0c0d12"; ctx.shadowBlur = 4; ctx.shadowColor = this.glowColor;

                // HEAD & EYES (Shadow Fight Silhouette Style)
                ctx.beginPath();
                const headY = cy - 65 + squashY;
                ctx.arc(cx + 10*tilt, headY, 11, 0, Math.PI*2);
                ctx.fill();
                
                ctx.save(); ctx.shadowBlur = 8; ctx.shadowColor = this.glowColor; ctx.fillStyle = this.glowColor;
                ctx.beginPath(); ctx.arc(cx + 10*tilt + 5*flip, headY - 1, 2.2, 0, Math.PI*2); ctx.fill(); ctx.restore();

                // Spiky Hair / Ninja Horns
                ctx.save(); ctx.fillStyle = "#0c0d12"; ctx.beginPath();
                ctx.moveTo(cx - 10 + 10*tilt, headY - 4); ctx.lineTo(cx - 16 + 10*tilt, headY - 20); ctx.lineTo(cx - 8 + 10*tilt, headY - 14);
                ctx.lineTo(cx - 3 + 10*tilt, headY - 25); ctx.lineTo(cx + 5 + 10*tilt, headY - 15); ctx.lineTo(cx + 11 + 10*tilt, headY - 22);
                ctx.closePath(); ctx.fill(); ctx.restore();

                // BODY
                ctx.beginPath();
                ctx.moveTo(cx, headY + 11);
                ctx.lineTo(cx - 11*flip, cy - 30 + (incCrouch ? 12 : 0));
                ctx.lineTo(cx + 11*flip, cy - 30 + (incCrouch ? 12 : 0));
                ctx.closePath();
                ctx.fill();

                // ARM HANDS & WEAPONS (Dynamic sizes from Reach stat!)
                ctx.save(); ctx.strokeStyle = "#0c0d12"; ctx.lineWidth = 6; ctx.lineCap = "round";
                ctx.beginPath();
                let hx = cx, hy = cy - (incCrouch ? 22 : 35);
                if (this.state === "ATTACK_MELEE" || this.state === "RAGE_SPECIAL" || this.state === "LOW_SWEEP") {
                    const duration = this.state === "RAGE_SPECIAL" ? 40 : 22;
                    const pct = this.stateTimer / duration;
                    const sw = -0.6 + pct*3.2;
                    hx = cx + Math.cos(sw)*(this.reachVal * 0.55)*flip;
                    hy = cy - (incCrouch ? 24 : 40) + Math.sin(sw)*25;
                    ctx.moveTo(cx, cy - (incCrouch ? 28 : 48)); ctx.lineTo(hx, hy);
                } else if (this.isBlocking) {
                    hx = cx + 15*flip; hy = cy - (incCrouch ? 25 : 40);
                    ctx.moveTo(cx, cy - (incCrouch ? 28 : 48)); ctx.lineTo(hx, cy - (incCrouch ? 30 : 50)); ctx.lineTo(hx, hy);
                }
                else {
                    hx = cx + Math.cos(arm - 0.5)*18*flip; hy = cy - (incCrouch ? 20 : 32) + Math.sin(arm)*10;
                    ctx.moveTo(cx, cy - (incCrouch ? 28 : 48)); ctx.lineTo(hx, hy);
                }
                ctx.stroke(); ctx.restore();

                // DRAW THE WEAPONS WITH GLOW - REACH ADAPTIVE!
                ctx.save(); ctx.shadowBlur = 8; ctx.shadowColor = this.glowColor; ctx.lineCap = "round";
                
                let weapColor = "#ffffff";
                if (this.classId === "shinobi") weapColor = "#e6ffff";
                else if (this.classId === "reaper") weapColor = "#fdf4ff";
                else if (this.classId === "spectre") weapColor = "#fef08a";
                else if (this.classId === "paladin") weapColor = "#fecaca";

                ctx.strokeStyle = weapColor;
                ctx.lineWidth = 3.5;

                const actualReach = this.reachVal * (this.state === "RAGE_SPECIAL" ? 0.95 : 0.72);

                if (this.classId === "shinobi" || this.classId === "paladin") { // Slasher / Swords
                    ctx.beginPath();
                    if (this.state === "ATTACK_MELEE" || this.state === "RAGE_SPECIAL" || this.state === "LOW_SWEEP") {
                        const duration = this.state === "RAGE_SPECIAL" ? 40 : 22;
                        const pct = this.stateTimer / duration;
                        const blade = -0.8 + pct*3.2;
                        ctx.moveTo(hx, hy);
                        ctx.lineTo(hx + Math.cos(blade)*actualReach*flip, hy + Math.sin(blade)*(actualReach*0.8));
                    } else if (this.state === "DIZZY") {
                        ctx.moveTo(hx, hy); ctx.lineTo(hx - 5, hy + 26);
                    } else {
                        ctx.moveTo(hx, hy); ctx.lineTo(cx - 24*flip, cy - 64 + squashY);
                    }
                    ctx.stroke();
                } else if (this.classId === "reaper") { // Scythe
                    ctx.lineWidth = 4.2;
                    ctx.beginPath();
                    if (this.state === "ATTACK_MELEE" || this.state === "RAGE_SPECIAL" || this.state === "LOW_SWEEP") {
                        const duration = this.state === "RAGE_SPECIAL" ? 40 : 22;
                        const pct = this.stateTimer / duration;
                        const blade = -0.6 + pct * 3.0;
                        const sx = hx + Math.cos(blade)*actualReach*flip, sy = hy + Math.sin(blade)*(actualReach*0.80);
                        ctx.moveTo(hx, hy); ctx.lineTo(sx, sy); ctx.stroke();
                        
                        ctx.beginPath(); ctx.strokeStyle = this.glowColor; ctx.lineWidth = 5;
                        ctx.moveTo(sx, sy); ctx.quadraticCurveTo(sx + 24*flip, sy - 14, sx + 10*flip, sy - 28); ctx.stroke();
                    } else if (this.state === "DIZZY") {
                        ctx.moveTo(hx, hy); ctx.lineTo(hx + 6, hy + 26); ctx.stroke();
                    } else {
                        ctx.moveTo(hx, hy); ctx.lineTo(cx + 8*flip, cy - 78 + squashY); ctx.stroke();
                        ctx.beginPath(); ctx.strokeStyle = this.glowColor; ctx.lineWidth = 4.5;
                        ctx.moveTo(cx + 8*flip, cy - 78 + squashY); ctx.quadraticCurveTo(cx + 28*flip, cy - 88 + squashY, cx + 5*flip, cy - 98 + squashY); ctx.stroke();
                    }
                } else if (this.classId === "spectre") { // Lightning Electric Claws
                    ctx.lineWidth = 2.8; ctx.strokeStyle = "#ffffff";
                    if (this.state === "ATTACK_MELEE" || this.state === "RAGE_SPECIAL" || this.state === "LOW_SWEEP") {
                        ctx.beginPath();
                        ctx.moveTo(hx, hy);
                        ctx.lineTo(hx + 20*flip + Math.random()*20 - 10, hy + Math.random()*20 - 10);
                        ctx.lineTo(hx + 30*flip + Math.random()*20 - 10, hy + Math.random()*20 - 10);
                        ctx.stroke();
                    } else if (!this.isBlocking) {
                        ctx.beginPath();
                        ctx.moveTo(hx, hy);
                        ctx.lineTo(hx + 8*flip, hy + 5 + Math.random()*4);
                        ctx.stroke();
                    }
                }
                ctx.restore();

                // LEGS (Adjusted for crouching height)
                ctx.strokeStyle = "#0c0d12"; ctx.lineWidth = 7; ctx.beginPath();
                ctx.moveTo(cx - 5*flip, cy - (incCrouch ? 12 : 30)); 
                ctx.lineTo(cx - 8*flip + Math.sin(leg)*10, cy - (incCrouch ? 6 : 15)); 
                ctx.lineTo(cx - 8*flip + Math.sin(leg)*8, cy); ctx.stroke();
                
                ctx.beginPath(); 
                ctx.moveTo(cx + 5*flip, cy - (incCrouch ? 12 : 30)); 
                ctx.lineTo(cx + 8*flip - Math.sin(leg)*10, cy - (incCrouch ? 6 : 15)); 
                ctx.lineTo(cx + 8*flip - Math.sin(leg)*8, cy); ctx.stroke();
            }
        }

        let particles = [];
        function spawnBlast(x, y, color, qty, isBlood = false) {
            for (let i = 0; i < qty; i++) {
                particles.push({
                    x: x, y: y,
                    vx: (Math.random() - 0.5) * 8.5, vy: (Math.random() - 0.5) * 7.5 - (isBlood ? 3.5 : 1),
                    color: color, rad: Math.random()*(isBlood ? 4.2 : 2.5) + 1.2,
                    maxLife: Math.random()*24 + 18, life: 0, isBlood: isBlood
                });
            }
        }

        function updateParticles() {
            for (let i = particles.length - 1; i >= 0; i--) {
                const p = particles[i]; p.x += p.vx * slowMoSpeed; p.y += p.vy * slowMoSpeed;
                p.vy += 0.16 * slowMoSpeed; p.life++;
                if (p.isBlood && p.y >= 350) {
                    bloodSplatters.push({
                        x: p.x, y: 350 + (Math.random()*6-3),
                        w: Math.random()*19 + 6, h: Math.random()*2.8 + 0.8,
                        alpha: Math.random()*0.45 + 0.45
                    });
                    particles.splice(i, 1); continue;
                }
                if (p.life >= p.maxLife) { particles.splice(i, 1); continue; }
                ctx.save(); ctx.globalAlpha = 1 - (p.life / p.maxLife); ctx.fillStyle = p.color;
                ctx.beginPath(); ctx.arc(p.x, p.y, p.rad, 0, Math.PI*2); ctx.fill(); ctx.restore();
            }
        }

        const player = new Fighter(true, 240, "shinobi"), enemy = new Fighter(false, 560, "reaper");
        let projectiles = [];

        function resetBattle() {
            player.health=100; player.rage=0; player.x=240; player.y=350; player.vx=0; player.vy=0; player.updateState("IDLE");
            enemy.health=100; enemy.rage=0; enemy.x=560; enemy.y=350; enemy.vx=0; enemy.vy=0; enemy.updateState("IDLE");
            projectiles=[]; particles=[]; bloodSplatters=[];
            battleOver=false; dizzyMode=false; slowMoTimer=0; slowMoSpeed=1.0;
            
            ctx.clearRect(0, 0, 800, 400);
            announcer("ROUND 1... FIGHT!", "#d946ef");
            playSynth("jump");
        }

        function triggerPlayerRage() {
            if (player.state === "DEAD" || player.state === "HIT" || player.rage < 100) return;
            player.rage = 0;
            
            // Stats-specific specials
            if (player.classId === "shinobi") { // Dash Blitz Strike
                player.updateState("RAGE_SPECIAL"); playSynth("rage"); screenShake = 18;
                player.vx = player.direction * 22; spawnBlast(player.x, player.y - 45, player.glowColor, 25);
                announcer("SHADOW BLITZ!", player.glowColor);
            } 
            else if (player.classId === "reaper") { // ScrenSlam
                player.updateState("RAGE_SPECIAL"); playSynth("rage"); screenShake = 28;
                spawnBlast(player.x, player.y - 10, player.glowColor, 35);
                announcer("VOID QUAKE!", player.glowColor);
                
                // Slam damage to enemy if enemy on ground-level
                if (enemy.y >= 340) {
                    enemy.takeDmg(24, true, true);
                }
            } 
            else if (player.classId === "spectre") { // Blink Teleport behind & lightning bolt
                player.updateState("RAGE_SPECIAL"); playSynth("rage"); screenShake = 20;
                player.x = enemy.x - enemy.direction * 65;
                player.directionMultiplier = enemy.direction;
                spawnBlast(player.x, player.y - 40, player.glowColor, 30);
                announcer("RAIDEN TELEPORT!", player.glowColor);
                enemy.takeDmg(16, true, true);
            } 
            else if (player.classId === "paladin") { // Hellfire blast projectile waves
                player.updateState("RAGE_SPECIAL"); playSynth("rage"); screenShake = 18;
                announcer("HELLFIRE CRUCIBLE!", player.glowColor);
                projectiles.push(new Projectile(player.x + player.direction*30, player.y - 45, player.direction*8, true, true));
                projectiles.push(new Projectile(player.x + player.direction*10, player.y - 15, player.direction*7, true, true));
                spawnBlast(player.x, player.y - 40, "#ef4444", 25);
            }
        }

        function triggerEnemyRage() {
            enemy.rage = 0;
            
            if (enemy.classId === "shinobi") {
                enemy.updateState("RAGE_SPECIAL"); playSynth("rage"); screenShake = 18;
                enemy.vx = enemy.direction * 21; spawnBlast(enemy.x, enemy.y - 45, enemy.glowColor, 25);
                announcer("AI SHADOW BLITZ!", enemy.glowColor);
            } 
            else if (enemy.classId === "reaper") {
                enemy.updateState("RAGE_SPECIAL"); playSynth("rage"); screenShake = 28;
                spawnBlast(enemy.x, enemy.y - 10, enemy.glowColor, 35);
                announcer("AI VOID QUAKE!", enemy.glowColor);
                if (player.y >= 340) {
                    player.takeDmg(22, true, true);
                }
            } 
            else if (enemy.classId === "spectre") {
                enemy.updateState("RAGE_SPECIAL"); playSynth("rage"); screenShake = 20;
                enemy.x = player.x - player.direction * 65;
                spawnBlast(enemy.x, enemy.y - 40, enemy.glowColor, 30);
                announcer("AI RAIDEN TELEPORT!", enemy.glowColor);
                player.takeDmg(15, true, true);
            } 
            else if (enemy.classId === "paladin") {
                enemy.updateState("RAGE_SPECIAL"); playSynth("rage"); screenShake = 18;
                announcer("AI HELLFIRE BURST!", enemy.glowColor);
                projectiles.push(new Projectile(enemy.x + enemy.direction*30, enemy.y - 45, enemy.direction*8, false, true));
                projectiles.push(new Projectile(enemy.x + enemy.direction*10, enemy.y - 15, enemy.direction*7, false, true));
                spawnBlast(enemy.x, enemy.y - 40, "#ef4444", 25);
            }
        }

        function updateEnemyAI() {
            if (enemy.state === "DEAD" || enemy.state === "HIT" || enemy.state === "DIZZY") return;
            if (player.state === "DEAD") { enemy.updateState("IDLE"); return; }
            
            const dist = Math.abs(player.x - enemy.x); enemy.stateTimer++;

            if (enemy.rage >= 100 && Math.random() < 0.05) {
                triggerEnemyRage(); return;
            }
            
            // Standing block response
            if (player.state === "ATTACK_MELEE" && dist < 65 && Math.random() < 0.7) {
                enemy.isBlocking = true;
                enemy.isCrouching = (Math.random() < 0.4);
                enemy.updateState("IDLE"); return;
            }
            // Low sweep block response - must crouch block!
            if (player.state === "LOW_SWEEP" && dist < 65 && Math.random() < 0.8) {
                enemy.isBlocking = true;
                enemy.isCrouching = true;
                enemy.updateState("IDLE"); return;
            }

            enemy.isBlocking = false; enemy.isCrouching = false;
            
            if (dist > 200) {
                if (enemy.blastCd === 0 && Math.random() < 0.03) {
                    enemy.updateState("ATTACK_RANGED"); enemy.blastCd = 90; playSynth("blast");
                    projectiles.push(new Projectile(enemy.x, enemy.y - 45, enemy.direction*7.5, false));
                } else {
                    enemy.updateState("RUNNING");
                    enemy.vx = enemy.direction * enemy.speedBase * 0.65;
                }
            } else if (dist < 65) {
                if (dizzyMode) {
                    enemy.updateState("ATTACK_MELEE"); playSynth("slash");
                }
                else if (enemy.slashCd === 0) {
                    if (Math.random() < 0.3) {
                        enemy.updateState("LOW_SWEEP"); enemy.slashCd = 38; playSynth("sweep");
                    } else if (Math.random() < 0.7) {
                        enemy.updateState("ATTACK_MELEE"); enemy.slashCd = 30; playSynth("slash");
                    }
                }
            } else {
                if (Math.random() < 0.04 && enemy.dashCd === 0) {
                    enemy.updateState("DASH"); enemy.dashCd = 60; enemy.vx = enemy.direction*11.5; playSynth("dash");
                } else {
                    enemy.updateState("RUNNING");
                    enemy.vx = enemy.direction * enemy.speedBase * 0.65;
                }
            }
        }

        function processInputs() {
            if (player.state === "DEAD" || player.state === "HIT") return;
            
            if (keys.rage) { keys.rage = 0; triggerPlayerRage(); return; }
            
            // Crouching / Ducking
            if (keys.down && player.isGrounded) {
                player.isCrouching = true;
                player.isBlocking = true;
                player.vx = 0;
                
                if (keys.slash) {
                    keys.slash = 0;
                    if (player.slashCd === 0) {
                        player.updateState("LOW_SWEEP");
                        player.slashCd = 18;
                        playSynth("sweep");
                    }
                }
                return;
            }
            player.isCrouching = false;
            player.isBlocking = false;

            if (keys.slash) {
                keys.slash = 0;
                if (player.slashCd === 0) {
                    player.updateState("ATTACK_MELEE");
                    player.slashCd = 16;
                    playSynth("slash");
                    return;
                }
            }
            
            if (keys.blast) {
                keys.blast = 0;
                if (player.blastCd === 0) {
                    player.updateState("ATTACK_RANGED");
                    player.blastCd = 42;
                    playSynth("blast");
                    projectiles.push(new Projectile(player.x + player.direction*20, player.y - 45, player.direction*8, true));
                    return;
                }
            }
            
            if (keys.dash) {
                keys.dash = 0;
                if (player.dashCd === 0) {
                    player.updateState("DASH");
                    player.dashCd = 50;
                    player.vx = player.direction * 13.5;
                    playSynth("dash");
                    return;
                }
            }
            
            if (keys.up) {
                keys.up = 0;
                if (player.isGrounded) {
                    player.vy = player.jumpPower;
                    player.isGrounded = false;
                    playSynth("jump");
                    spawnBlast(player.x, player.y, player.glowColor, 8);
                } else if (!player.doubleJumpUsed) { // Double Flip Air Jump!
                    player.vy = player.jumpPower * 0.85;
                    player.doubleJumpUsed = true;
                    playSynth("jump");
                    spawnBlast(player.x, player.y - 30, "#ffffff", 10);
                }
            }
            
            if (keys.left) {
                player.vx = -player.speedBase;
                if (player.isGrounded) player.updateState("RUNNING");
            }
            else if (keys.right) {
                player.vx = player.speedBase;
                if (player.isGrounded) player.updateState("RUNNING");
            }
            else if (player.isGrounded && player.state !== "ATTACK_MELEE" && player.state !== "ATTACK_RANGED" && player.state !== "DASH" && player.state !== "RAGE_SPECIAL" && player.state !== "LOW_SWEEP") {
                player.updateState("IDLE");
            }
        }

        function collisions() {
            function hit(A, B) { return (A.x < B.x + B.w && A.x + A.w > B.x && A.y < B.y + B.h && A.y + A.h > B.y); }
            
            for (let i = projectiles.length - 1; i >= 0; i--) {
                const proj = projectiles[i]; proj.update(); if (!proj.active) { projectiles.splice(i, 1); continue; }
                const b = proj.getHitbox();
                
                if (proj.isPlayer) {
                    const es = enemy.getShieldbox();
                    if (es && hit(b, es)) { proj.active = false; projectiles.splice(i,1); enemy.takeDmg(1, false); continue; }
                    const eh = enemy.getHurtbox();
                    if (hit(b, eh)) {
                        proj.active = false; projectiles.splice(i,1);
                        const out = enemy.takeDmg(8 * player.damageMult, false, proj.isFireWave);
                        if (out !== "ignored" && out !== "blocked") {
                            player.combo++; player.comboTimer=110;
                            comboDisplay.innerText = player.combo + "x COMBO!"; comboDisplay.classList.add("hit-active");
                        }
                    }
                } else {
                    const ps = player.getShieldbox();
                    if (ps && hit(b, ps)) { proj.active = false; projectiles.splice(i,1); player.takeDmg(1, false); continue; }
                    const ph = player.getHurtbox();
                    if (hit(b, ph)) {
                        proj.active = false; projectiles.splice(i,1);
                        player.takeDmg(8 * enemy.damageMult, false, proj.isFireWave);
                    }
                }
            }
            
            // Melee Attacks Collision Check
            const pm = player.getMeleeHitbox();
            if (pm && (player.stateTimer === 8 || (player.state === "RAGE_SPECIAL" && player.stateTimer % 5 === 0))) {
                const es = enemy.getShieldbox();
                const isSweep = player.state === "LOW_SWEEP";
                const standBlockActive = es && !isSweep; // Standard standing shield doesn't stop crouch sweep!
                
                if (standBlockActive && player.state !== "RAGE_SPECIAL") {
                    enemy.takeDmg(0, true, false, isSweep);
                } else {
                    const eh = enemy.getHurtbox();
                    if (hit(pm, eh)) {
                        const isRage = player.state === "RAGE_SPECIAL";
                        const baseDmg = isRage ? 16 : (isSweep ? 10 : 13);
                        const out = enemy.takeDmg(baseDmg * player.damageMult, true, isRage, isSweep);
                        
                        if (out !== "ignored" && out !== "blocked") {
                            player.combo++; player.comboTimer=110;
                            let ratingText = "x COMBO!";
                            if (player.combo >= 5) ratingText = "x BRUTAL!!";
                            if (player.combo >= 8) ratingText = "x UNSTOPPABLE!!!";
                            comboDisplay.innerText = player.combo + ratingText; comboDisplay.classList.add("hit-active");
                        }
                    }
                }
            }
            
            const em = enemy.getMeleeHitbox();
            if (em && (enemy.stateTimer === 8 || (enemy.state === "RAGE_SPECIAL" && enemy.stateTimer % 5 === 0))) {
                const ps = player.getShieldbox();
                const isSweep = enemy.state === "LOW_SWEEP";
                const standBlockActive = ps && !isSweep;
                
                if (standBlockActive && enemy.state !== "RAGE_SPECIAL") {
                    player.takeDmg(0, true, false, isSweep);
                } else {
                    const ph = player.getHurtbox();
                    if (hit(em, ph)) {
                        const isRage = enemy.state === "RAGE_SPECIAL";
                        const baseDmg = isRage ? 15 : (isSweep ? 10 : 13);
                        player.takeDmg(baseDmg * enemy.damageMult, true, isRage, isSweep);
                    }
                }
            }
        }

        function drawScene() {
            ctx.fillStyle = "#090310"; ctx.fillRect(0, 0, 800, 400);

            // Red Blood Moon with pulsing halo (Gothic aesthetic)
            ctx.save(); ctx.shadowBlur = 40; ctx.shadowColor = "rgba(220, 20, 60, 0.42)";
            let gMoon = ctx.createRadialGradient(400, 150, 5, 400, 150, 60);
            gMoon.addColorStop(0, "#ff4d4d"); gMoon.addColorStop(0.7, "#850000"); gMoon.addColorStop(1, "transparent");
            ctx.fillStyle = gMoon; ctx.beginPath(); ctx.arc(400, 140, 60, 0, Math.PI*2); ctx.fill(); ctx.restore();

            // Gothic arches silhouettes
            ctx.fillStyle = "rgba(6, 6, 9, 0.88)";
            ctx.fillRect(40, 120, 22, 230); ctx.fillRect(30, 320, 42, 30);
            ctx.fillRect(738, 120, 22, 230); ctx.fillRect(728, 320, 42, 30);

            // Cauldron fire effect
            const tf = Date.now()/180; ctx.save(); ctx.shadowBlur = 12; ctx.shadowColor = "#f97316";
            ctx.fillStyle = "#ea580c"; ctx.beginPath(); ctx.moveTo(42, 120);
            ctx.quadraticCurveTo(51 + Math.sin(tf)*5, 100 - Math.sin(tf)*8, 51 + Math.sin(tf)*2, 115);
            ctx.quadraticCurveTo(61 + Math.cos(tf)*4, 104 - Math.cos(tf)*10, 61, 120); ctx.closePath(); ctx.fill();

            ctx.beginPath(); ctx.moveTo(739, 120);
            ctx.quadraticCurveTo(748 + Math.cos(tf)*5, 100 - Math.cos(tf)*8, 748 + Math.cos(tf)*2, 115);
            ctx.quadraticCurveTo(758 + Math.sin(tf)*4, 104 - Math.sin(tf)*10, 758, 120); ctx.closePath(); ctx.fill();
            ctx.restore();

            ctx.fillStyle = "#110b29"; ctx.fillRect(40, 120, 22, 4); ctx.fillRect(738, 120, 22, 4);

            ctx.fillStyle = "#040306"; ctx.fillRect(0, 350, 800, 50);

            // Permanent bloody footprints/pools
            bloodSplatters.forEach(s => {
                ctx.save(); ctx.globalAlpha = s.alpha; ctx.fillStyle = "#881337";
                ctx.beginPath(); ctx.ellipse(s.x, s.y, s.w, s.h, 0, 0, Math.PI*2); ctx.fill(); ctx.restore();
            });

            ctx.save(); ctx.shadowBlur = 6; ctx.shadowColor = "rgba(139, 92, 246, 0.8)";
            ctx.fillStyle = "#8a5cf6"; ctx.fillRect(0, 350, 800, 3); ctx.restore();
        }

        function updateHUD() {
            document.getElementById("p-health").style.width = player.health + "%";
            document.getElementById("e-health").style.width = enemy.health + "%";
            document.getElementById("p-rage").style.width = player.rage + "%";
            document.getElementById("e-rage").style.width = enemy.rage + "%";

            const visible = player.rage >= 100;
            document.getElementById("col-rage").style.display = visible ? "flex" : "none";
            document.getElementById("ctrl-rage").style.display = visible ? "flex" : "none";

            document.getElementById("p-state").innerText = player.state;
            document.getElementById("e-state").innerText = enemy.state;
        }

        function handleShake() {
            if (screenShake > 0) {
                ctx.translate((Math.random()-0.5)*screenShake, (Math.random()-0.5)*screenShake);
                screenShake *= 0.88; if (screenShake < 0.4) screenShake = 0;
            }
        }

        function loop() {
            if (!gameActive) {
                requestAnimationFrame(loop);
                return;
            }

            ctx.save(); handleShake(); ctx.clearRect(0, 0, 800, 400);

            if (slowMoTimer > 0) { slowMoTimer--; if (slowMoTimer === 0) slowMoSpeed = 1.0; }

            processInputs(); updateEnemyAI();
            player.tick(enemy); enemy.tick(player);
            collisions(); drawScene();

            projectiles.forEach(p => p.draw()); updateParticles();
            player.draw(); enemy.draw();

            if (showHitboxes) {
                const ph = player.getHurtbox(); ctx.strokeStyle="#10b981"; ctx.strokeRect(ph.x, ph.y, ph.w, ph.h);
                const eh = enemy.getHurtbox(); ctx.strokeRect(eh.x, eh.y, eh.w, eh.h);
                
                const pm = player.getMeleeHitbox(); if (pm) { ctx.strokeStyle="#ef4444"; ctx.strokeRect(pm.x, pm.y, pm.w, pm.h); }
                const em = enemy.getMeleeHitbox(); if (em) { ctx.strokeStyle="#ef4444"; ctx.strokeRect(em.x, em.y, em.w, em.h); }
            }

            updateHUD(); ctx.restore(); requestAnimationFrame(loop);
        }

        // Start requestAnimationFrame
        requestAnimationFrame(loop);
    </script>
</body>
</html>
"""
