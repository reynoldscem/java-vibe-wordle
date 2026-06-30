const API = "/api/game";

const boardEl = document.getElementById("board");
const messageEl = document.getElementById("message");
const keyboardEl = document.getElementById("keyboard");
const newGameBtn = document.getElementById("newgame");

const KEY_ROWS = ["QWERTYUIOP", "ASDFGHJKL", "↵ZXCVBNM⌫"]; // ↵ ... ⌫
const RANK = { miss: 1, present: 2, hit: 3 };

let state = null;
let flashTimer = null;

async function newGame() {
    const res = await fetch(API, { method: "POST" });
    const data = await res.json();
    state = {
        gameId: data.gameId,
        maxAttempts: data.maxAttempts,
        wordLength: data.wordLength,
        row: 0,
        guess: "",
        over: false,
    };
    buildBoard();
    buildKeyboard();
    setMessage("");
    newGameBtn.hidden = true;
}

function buildBoard() {
    boardEl.innerHTML = "";
    boardEl.style.setProperty("--cols", state.wordLength);
    for (let r = 0; r < state.maxAttempts; r++) {
        const rowEl = document.createElement("div");
        rowEl.className = "row";
        rowEl.dataset.row = r;
        for (let c = 0; c < state.wordLength; c++) {
            rowEl.appendChild(document.createElement("div")).className = "tile";
        }
        boardEl.appendChild(rowEl);
    }
}

function buildKeyboard() {
    keyboardEl.innerHTML = "";
    for (const rowKeys of KEY_ROWS) {
        const rowEl = document.createElement("div");
        rowEl.className = "krow";
        for (const ch of rowKeys) {
            const key = document.createElement("button");
            key.className = "key";
            key.textContent = ch;
            let val = ch;
            if (ch === "↵") { val = "Enter"; key.classList.add("wide"); }
            else if (ch === "⌫") { val = "Backspace"; key.classList.add("wide"); }
            key.dataset.key = val;
            key.addEventListener("click", () => handleKey(val));
            rowEl.appendChild(key);
        }
        keyboardEl.appendChild(rowEl);
    }
}

function currentRow() {
    return boardEl.querySelector(`.row[data-row="${state.row}"]`).children;
}

function renderGuess() {
    const tiles = currentRow();
    for (let i = 0; i < state.wordLength; i++) {
        const ch = state.guess[i];
        tiles[i].textContent = ch ? ch.toUpperCase() : "";
        tiles[i].classList.toggle("filled", !!ch);
    }
}

function handleKey(key) {
    if (!state || state.over) return;
    if (key === "Enter") { submit(); return; }
    if (key === "Backspace") {
        state.guess = state.guess.slice(0, -1);
        renderGuess();
        return;
    }
    if (/^[a-zA-Z]$/.test(key) && state.guess.length < state.wordLength) {
        state.guess += key.toLowerCase();
        renderGuess();
    }
}

async function submit() {
    if (state.guess.length !== state.wordLength) { flash("Not enough letters"); return; }

    let data;
    try {
        const res = await fetch(`${API}/${state.gameId}/guess`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ guess: state.guess }),
        });
        data = await res.json();
    } catch (e) {
        flash("Network error");
        return;
    }

    if (!data.valid) { flash(data.error || "Invalid guess"); return; }

    paintRow(state.row, data.row);
    updateKeyboard(data.row);
    state.row++;
    state.guess = "";

    if (data.over) {
        state.over = true;
        if (data.won) setMessage("🎉 Solved in " + data.attemptsUsed + "!");
        else setMessage("The word was " + (data.answer || "").toUpperCase());
        newGameBtn.hidden = false;
    }
}

function paintRow(rowIndex, row) {
    const tiles = boardEl.querySelector(`.row[data-row="${rowIndex}"]`).children;
    row.forEach((tile, i) => {
        const el = tiles[i];
        el.textContent = tile.letter.toUpperCase();
        setTimeout(() => el.classList.add("revealed", tile.mark.toLowerCase()), i * 220);
    });
}

function updateKeyboard(row) {
    row.forEach((tile) => {
        const mark = tile.mark.toLowerCase();
        const key = keyboardEl.querySelector(`.key[data-key="${tile.letter.toUpperCase()}"]`);
        if (!key) return;
        const cur = key.dataset.mark;
        if (!cur || RANK[mark] > RANK[cur]) {
            key.dataset.mark = mark;
            key.classList.remove("hit", "present", "miss");
            key.classList.add(mark);
        }
    });
}

function flash(msg) {
    setMessage(msg);
    clearTimeout(flashTimer);
    flashTimer = setTimeout(() => { if (!state.over) setMessage(""); }, 1500);
}

function setMessage(msg) {
    messageEl.textContent = msg;
}

document.addEventListener("keydown", (e) => {
    if (e.key === "Enter") handleKey("Enter");
    else if (e.key === "Backspace") handleKey("Backspace");
    else if (/^[a-zA-Z]$/.test(e.key)) handleKey(e.key);
});

newGameBtn.addEventListener("click", newGame);
newGame();
