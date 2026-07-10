(function () {
    const display = document.getElementById("timerDisplay");
    const minutesInput = document.getElementById("minutesInput");
    const startButton = document.getElementById("startTimer");
    const pauseButton = document.getElementById("pauseTimer");
    const resetButton = document.getElementById("resetTimer");

    if (!display || !minutesInput || !startButton || !pauseButton || !resetButton) {
        return;
    }

    let totalSeconds = 25 * 60;
    let remainingSeconds = totalSeconds;
    let intervalId = null;

    function render() {
        const minutes = Math.floor(remainingSeconds / 60).toString().padStart(2, "0");
        const seconds = (remainingSeconds % 60).toString().padStart(2, "0");
        display.textContent = `${minutes}:${seconds}`;
        minutesInput.value = Math.max(1, Math.ceil((totalSeconds - remainingSeconds) / 60)) || Math.ceil(totalSeconds / 60);
    }

    function start() {
        if (intervalId) {
            return;
        }
        intervalId = window.setInterval(() => {
            remainingSeconds = Math.max(0, remainingSeconds - 1);
            render();
            if (remainingSeconds === 0) {
                pause();
            }
        }, 1000);
    }

    function pause() {
        window.clearInterval(intervalId);
        intervalId = null;
    }

    function reset(minutes) {
        pause();
        totalSeconds = (minutes || 25) * 60;
        remainingSeconds = totalSeconds;
        minutesInput.value = minutes || 25;
        render();
    }

    startButton.addEventListener("click", start);
    pauseButton.addEventListener("click", pause);
    resetButton.addEventListener("click", () => reset(Math.ceil(totalSeconds / 60)));

    document.querySelectorAll("[data-minutes]").forEach((button) => {
        button.addEventListener("click", () => reset(Number(button.dataset.minutes)));
    });

    render();
})();
