let authorization = null;

const message = document.querySelector("#message");
const authForm = document.querySelector("#auth-form");

async function request(url, options = {}) {
    const headers = { "Content-Type": "application/json" };
    if (authorization) {
        headers.Authorization = authorization;
    }
    const response = await fetch(url, { ...options, headers });
    if (!response.ok) {
        throw response.status;
    }
    const text = await response.text();
    return text ? JSON.parse(text) : null;
}

function basic(username, password) {
    const bytes = new TextEncoder().encode(`${username}:${password}`);
    return "Basic " + btoa(String.fromCharCode(...bytes));
}

function element(tag, text = "", className = "") {
    const node = document.createElement(tag);
    node.textContent = text;
    node.className = className;
    return node;
}

function goalsInput(name, label, value) {
    const input = document.createElement("input");
    Object.assign(input, { name, type: "number", min: 0, max: 20, required: true, value: value ?? "" });
    input.setAttribute("aria-label", label);
    return input;
}

function predictionForm(match, prediction) {
    const form = element("form", "", "centre");
    const score = element("div", "", "score");
    const button = element("button", prediction ? "Update" : "Save");
    score.append(
        goalsInput("home", `${match.homeTeam} goals`, prediction?.homeGoals),
        goalsInput("away", `${match.awayTeam} goals`, prediction?.awayGoals)
    );
    form.append(element("time", kickoffTime(match)), score, button);
    form.addEventListener("submit", async event => {
        event.preventDefault();
        try {
            await request(`/api/matches/${match.id}/prediction`, {
                method: "PUT",
                body: JSON.stringify({ homeGoals: Number(form.home.value), awayGoals: Number(form.away.value) })
            });
            message.textContent = `Saved: ${match.homeTeam} ${form.home.value}-${form.away.value} ${match.awayTeam}`;
            button.textContent = "Update";
        } catch (status) {
            message.textContent = status === 409 ? "This match has already started." : "Could not save. Try again.";
        }
    });
    return form;
}

function kickoffTime(match) {
    return new Date(match.kickoff).toLocaleTimeString("en-GB", { hour: "2-digit", minute: "2-digit" });
}

function fixture(match, prediction) {
    const row = element("div", "", "fixture");
    const centre = authorization ? predictionForm(match, prediction) : element("time", kickoffTime(match));
    row.append(
        element("span", match.homeTeam, "team home"),
        centre,
        element("span", match.awayTeam, "team")
    );
    return row;
}

async function showMatches() {
    const matches = await request("/api/matches");
    const mine = authorization ? await request("/api/predictions/me") : [];
    const byMatch = new Map(mine.map(prediction => [prediction.matchId, prediction]));
    const upcoming = matches.filter(match => new Date(match.kickoff) > new Date()).slice(0, 10);

    let currentDay = "";
    const nodes = upcoming.flatMap(match => {
        const day = new Date(match.kickoff).toLocaleDateString("en-GB", { weekday: "long", day: "numeric", month: "long" });
        const row = fixture(match, byMatch.get(match.id));
        if (day === currentDay) {
            return [row];
        }
        currentDay = day;
        return [element("h3", day), row];
    });

    document.querySelector("#matches").replaceChildren(
        ...(nodes.length ? nodes : [element("p", "No upcoming fixtures yet.", "hint")])
    );
}

async function showLeaderboard() {
    const entries = await request("/api/leaderboard");
    const rows = entries.map((entry, index) => {
        const row = document.createElement("tr");
        row.append(element("td", index + 1), element("td", entry.username), element("td", entry.points));
        return row;
    });
    if (!rows.length) {
        const row = document.createElement("tr");
        const cell = element("td", "No points yet. Save a prediction to get started.", "hint");
        cell.colSpan = 3;
        row.append(cell);
        rows.push(row);
    }
    document.querySelector("#leaderboard").replaceChildren(...rows);
}

authForm.addEventListener("submit", async event => {
    event.preventDefault();
    const username = authForm.username.value;
    const password = authForm.password.value;
    const action = event.submitter?.value ?? "login";

    try {
        if (action === "register") {
            await request("/api/users", { method: "POST", body: JSON.stringify({ username, password }) });
        }
        authorization = basic(username, password);
        await showMatches();
        authForm.hidden = true;
        authForm.reset();
        document.querySelector("#current-user").textContent = username;
        message.textContent = "";
    } catch (status) {
        authorization = null;
        const errors = { 400: "Use only letters, digits or _ in the username.", 401: "Wrong username or password.", 409: "That username is taken." };
        message.textContent = errors[status] ?? "Something went wrong. Try again.";
    }
});

showMatches();
showLeaderboard();