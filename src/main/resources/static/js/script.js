(function () {
    const page = document.body.dataset.page;
    if (page) {
        document.querySelectorAll("[data-nav]").forEach((link) => {
            if (link.dataset.nav === page) {
                link.classList.add("active");
            }
        });
    }

    document.querySelectorAll("form").forEach((form) => {
        form.addEventListener("submit", () => {
            const button = form.querySelector("button[type='submit']");
            if (button && !button.dataset.keepText) {
                button.dataset.originalText = button.textContent;
                button.textContent = "Saving...";
            }
        });
    });
})();
