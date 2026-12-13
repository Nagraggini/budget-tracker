/* =========================================
   BUDGET TRACKER - JAVASCRIPT
   ========================================= */

(() => {
    "use strict";

    const root = document.documentElement;
    const THEME_KEY = "budget-tracker-theme";

    // 1. THEME MANAGEMENT

    // Betöltjük a korábban kiválasztott témát.
    // Alapértelmezésben a dark theme aktív.
    const savedTheme = localStorage.getItem(THEME_KEY);
    root.dataset.theme = savedTheme === "light" ? "light" : "dark";

    // Témaváltó gombok kezelése.
    document.querySelectorAll("[data-theme-toggle]").forEach((button) => {
        button.setAttribute("aria-label", "Téma váltása");

        button.addEventListener("click", () => {
            const nextTheme = root.dataset.theme === "dark" ? "light" : "dark";
            root.dataset.theme = nextTheme;

            // Elmentjük a választást a böngészőben.
            localStorage.setItem(THEME_KEY, nextTheme);
        });
    });

    // 2. SCROLL ANIMATIONS

    const revealItems = document.querySelectorAll("[data-reveal]");

    if ("IntersectionObserver" in window) {
        const observer = new IntersectionObserver(
            (entries, currentObserver) => {
                entries.forEach((entry) => {
                    if (entry.isIntersecting) {
                        entry.target.classList.add("is-visible");
                        currentObserver.unobserve(entry.target);
                    }
                });
            },
            {
                threshold: 0.12,
            },
        );

        revealItems.forEach((item) => {
            observer.observe(item);
        });
    } else {
        // Régebbi böngészők esetén nincs animáció.
        revealItems.forEach((item) => {
            item.classList.add("is-visible");
        });
    }

    // 3. FORM SUBMISSION

    // A data-loading attribútummal megjelölt
    // formoknál megakadályozzuk a dupla beküldést.
    document.querySelectorAll("form[data-loading]").forEach((form) => {
        form.addEventListener("submit", () => {
            const submitButton = form.querySelector('[type="submit"]');

            if (submitButton) {
                submitButton.disabled = true;
                submitButton.dataset.originalText = submitButton.textContent;
                submitButton.textContent = "Feldolgozás...";
            }
        });
    });

    // 4. MOBILE MENU

    const nav = document.querySelector(".main-nav");
    const burgerBtn = nav?.querySelector(".nav-burger-btn");
    const drawer = nav?.querySelector(".nav-drawer");

    if (burgerBtn && drawer) {
        const isMenuOpen = () =>
            burgerBtn.getAttribute("aria-expanded") === "true";

        const setMenuOpen = (open) => {
            burgerBtn.setAttribute("aria-expanded", String(open));
            burgerBtn.setAttribute(
                "aria-label",
                open ? "Menü bezárása" : "Menü megnyitása",
            );
            drawer.classList.toggle("is-open", open);
        };

        burgerBtn.addEventListener("click", () => {
            setMenuOpen(!isMenuOpen());
        });

        drawer.addEventListener("click", (event) => {
            if (event.target.closest(".nav-link")) {
                setMenuOpen(false);
            }
        });

        document.addEventListener("click", (event) => {
            if (isMenuOpen() && !nav.contains(event.target)) {
                setMenuOpen(false);
            }
        });

        document.addEventListener("keydown", (event) => {
            if (event.key === "Escape" && isMenuOpen()) {
                setMenuOpen(false);
                burgerBtn.focus();
            }
        });
    }
})();
