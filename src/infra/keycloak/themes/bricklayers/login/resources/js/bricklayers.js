const root = document.documentElement;
const reducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)");
const finePointer = window.matchMedia("(hover: hover) and (pointer: fine)");

const BRICK_W = 220;
const BRICK_H = 64;
const GAP = 14;
const STEP_X = BRICK_W + GAP;
const STEP_Y = BRICK_H + GAP;
const OFFSET_X = -40;
const OFFSET_Y = -18;
const PAD = 24;

const wall = document.querySelector(".bk-wall");

const buildWall = (intro) => {
    if (!wall) {
        return;
    }
    const width = window.innerWidth + PAD * 2;
    const height = window.innerHeight + PAD * 2;
    const rows = Math.ceil((height - OFFSET_Y) / STEP_Y) + 1;
    const fragment = document.createDocumentFragment();
    for (let row = 0; row < rows; row++) {
        const shift = row % 2 === 0 ? 0 : -STEP_X / 2;
        const cols = Math.ceil((width - shift - OFFSET_X) / STEP_X) + 1;
        for (let col = 0; col < cols; col++) {
            const brick = document.createElement("span");
            brick.className = col % 2 === 0 ? "bk-brick" : "bk-brick bk-brick-alt";
            brick.style.left = OFFSET_X + shift + col * STEP_X + "px";
            brick.style.top = OFFSET_Y + row * STEP_Y + "px";
            if (intro) {
                const delay = (rows - 1 - row) * 55 + Math.random() * 140;
                brick.style.setProperty("--bk-delay", Math.round(delay) + "ms");
            }
            fragment.appendChild(brick);
        }
    }
    wall.replaceChildren(fragment);
    root.classList.add("bk-wall-ready");
};

buildWall(root.classList.contains("bk-intro") && !reducedMotion.matches);

let resizeTimer;
window.addEventListener("resize", () => {
    clearTimeout(resizeTimer);
    resizeTimer = setTimeout(() => buildWall(false), 150);
});

const glint = () => {
    if (!wall || reducedMotion.matches || document.hidden) {
        return;
    }
    const bricks = wall.children;
    if (!bricks.length) {
        return;
    }
    const brick = bricks[Math.floor(Math.random() * bricks.length)];
    const rect = brick.getBoundingClientRect();
    if (rect.bottom < 0 || rect.top > window.innerHeight || rect.right < 0 || rect.left > window.innerWidth) {
        return;
    }
    brick.classList.add("is-glint");
    brick.addEventListener("animationend", () => brick.classList.remove("is-glint"), { once: true });
};

setTimeout(() => setInterval(glint, 1400), 1800);

if (wall && finePointer.matches && !reducedMotion.matches) {
    let targetX = 0;
    let targetY = 0;
    let currentX = 0;
    let currentY = 0;
    let frame = 0;
    const tick = () => {
        currentX += (targetX - currentX) * 0.06;
        currentY += (targetY - currentY) * 0.06;
        root.style.setProperty("--bk-px", currentX.toFixed(2) + "px");
        root.style.setProperty("--bk-py", currentY.toFixed(2) + "px");
        if (Math.abs(targetX - currentX) > 0.05 || Math.abs(targetY - currentY) > 0.05) {
            frame = requestAnimationFrame(tick);
        } else {
            frame = 0;
        }
    };
    window.addEventListener("pointermove", (event) => {
        targetX = (event.clientX / window.innerWidth - 0.5) * -16;
        targetY = (event.clientY / window.innerHeight - 0.5) * -12;
        if (!frame) {
            frame = requestAnimationFrame(tick);
        }
    });
}

const currentTheme = () => {
    const explicit = root.getAttribute("data-theme");
    if (explicit === "light" || explicit === "dark") {
        return explicit;
    }
    return window.matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light";
};

const syncToggle = () => {
    document.querySelectorAll("[data-theme-toggle]").forEach((button) => {
        button.setAttribute("aria-pressed", String(currentTheme() === "dark"));
    });
};

const applyTheme = (next) => {
    root.setAttribute("data-theme", next);
    try {
        localStorage.setItem("bk-theme", next);
    } catch (e) {
    }
    syncToggle();
};

document.querySelectorAll("[data-theme-toggle]").forEach((button) => {
    button.addEventListener("click", () => {
        const next = currentTheme() === "dark" ? "light" : "dark";
        if (!document.startViewTransition || reducedMotion.matches) {
            applyTheme(next);
            return;
        }
        const rect = button.getBoundingClientRect();
        const x = rect.left + rect.width / 2;
        const y = rect.top + rect.height / 2;
        const radius = Math.hypot(Math.max(x, window.innerWidth - x), Math.max(y, window.innerHeight - y));
        root.classList.add("bk-theming");
        const transition = document.startViewTransition(() => applyTheme(next));
        transition.ready.then(() => {
            root.animate(
                { clipPath: [`circle(0px at ${x}px ${y}px)`, `circle(${radius}px at ${x}px ${y}px)`] },
                { duration: 560, easing: "cubic-bezier(.65,0,.35,1)", pseudoElement: "::view-transition-new(root)" }
            );
        });
        transition.finished.finally(() => root.classList.remove("bk-theming"));
    });
});

syncToggle();

document.querySelectorAll("form.bk-form").forEach((form) => {
    form.addEventListener("submit", () => {
        const button = form.querySelector(".bk-btn-primary[type='submit']");
        if (button) {
            button.classList.add("is-loading");
            button.setAttribute("aria-busy", "true");
        }
    });
});

const score = (value) => {
    if (!value) {
        return 0;
    }
    if (value.length < 8) {
        return 1;
    }
    let points = 1;
    if (value.length >= 12) points++;
    if (/[a-z]/.test(value) && /[A-Z]/.test(value)) points++;
    if (/\d/.test(value)) points++;
    if (/[^A-Za-z0-9]/.test(value)) points++;
    return Math.max(1, Math.min(4, points - 1));
};

document.querySelectorAll("[data-strength-source]").forEach((input) => {
    const meter = input.closest(".bk-field")?.querySelector("[data-strength]");
    if (!meter) {
        return;
    }
    const label = meter.querySelector(".bk-strength-label");
    const update = () => {
        const level = score(input.value);
        meter.dataset.level = String(level);
        label.textContent = meter.getAttribute("data-label-" + level);
    };
    input.addEventListener("input", update);
    update();
});
