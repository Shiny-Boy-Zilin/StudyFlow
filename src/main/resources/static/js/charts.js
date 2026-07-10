(function () {
    if (!window.Chart || !window.studyFlowCharts) {
        return;
    }

    function parse(value) {
        if (Array.isArray(value)) {
            return value;
        }
        try {
            return JSON.parse(value || "[]");
        } catch (error) {
            return [];
        }
    }

    const subjectLabels = parse(window.studyFlowCharts.subjectLabels);
    const subjectData = parse(window.studyFlowCharts.subjectData);
    const weeklyLabels = parse(window.studyFlowCharts.weeklyLabels);
    const weeklyData = parse(window.studyFlowCharts.weeklyData);

    const subjectCanvas = document.getElementById("subjectChart");
    if (subjectCanvas) {
        new Chart(subjectCanvas, {
            type: "doughnut",
            data: {
                labels: subjectLabels.length ? subjectLabels : ["No sessions"],
                datasets: [{
                    data: subjectData.length ? subjectData : [1],
                    backgroundColor: ["#0f9f98", "#2563eb", "#f59e0b", "#16a34a", "#dc2626", "#64748b"],
                    borderWidth: 0
                }]
            },
            options: {
                responsive: true,
                plugins: {
                    legend: {
                        position: "bottom"
                    }
                }
            }
        });
    }

    const weeklyCanvas = document.getElementById("weeklyChart");
    if (weeklyCanvas) {
        new Chart(weeklyCanvas, {
            type: "bar",
            data: {
                labels: weeklyLabels,
                datasets: [{
                    label: "Minutes",
                    data: weeklyData,
                    backgroundColor: "#0f9f98",
                    borderRadius: 8
                }]
            },
            options: {
                responsive: true,
                scales: {
                    y: {
                        beginAtZero: true,
                        ticks: {
                            precision: 0
                        }
                    }
                },
                plugins: {
                    legend: {
                        display: false
                    }
                }
            }
        });
    }
})();
