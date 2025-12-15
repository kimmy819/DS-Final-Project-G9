
let currentResults = [];

let currentKeyword = "";

async function executeSearch(keyword) {
    currentKeyword = keyword; // Store for export
    const loading = document.getElementById('loading');

    const dashboard = document.getElementById('dashboard');
    const resultsList = document.getElementById('results-list');

    // Reset UI
    loading.innerHTML = '<div class="spinner"></div><div>Analyzing data streams...</div>';
    loading.classList.remove('hidden');
    // Hide dashboard if it was visible
    if (dashboard) dashboard.classList.add('hidden');
    if (resultsList) resultsList.innerHTML = '';

    try {
        const response = await fetch(`/api/search?keyword=${encodeURIComponent(keyword)}&lang=zh-TW`);
        const data = await response.json();

        loading.classList.add('hidden');

        if (data.status === 'SUCCESS') {
            currentResults = data.results;
            if (dashboard) dashboard.classList.remove('hidden');

            // 1. Update KPI Cards
            const kpiTotal = document.getElementById('kpi-total');
            if (kpiTotal) kpiTotal.innerText = data.totalResults;

            const kpiAvg = document.getElementById('kpi-avg');
            if (kpiAvg) kpiAvg.innerText = data.averageScore ? data.averageScore.toFixed(1) : '0.0';

            const kpiSuccess = document.getElementById('kpi-success');
            if (kpiSuccess) kpiSuccess.innerText = data.successCount;

            const kpiMax = document.getElementById('kpi-max');
            if (kpiMax) kpiMax.innerText = data.maxScore ? data.maxScore.toFixed(1) : '0.0';

            // 2. Render Charts
            if (data.scoreDistribution) {
                renderCharts(data.scoreDistribution);
            }

            // 3. Render Summary
            if (data.topSummary) {
                const summaryEl = document.getElementById('ai-summary-content');
                if (summaryEl) summaryEl.innerText = data.topSummary;
            }

            // 4. Render Results List
            if (resultsList) {
                data.results.forEach((result, index) => {
                    const card = document.createElement('div');
                    card.className = 'result-card';
                    card.style.animationDelay = `${index * 0.1}s`;
                    card.innerHTML = `
                        <div class="result-header">
                            <span class="rank">#${result.rank}</span>
                            <div>
                                ${getTagHtml(result.url)}
                                <a href="${result.url}" target="_blank" class="result-title">${highlightText(result.title, keyword)}</a>
                            </div>
                            <div class="score-container" style="text-align: right;">
                                <div class="score-badge">${result.score.toFixed(1)} pts</div>
                                <div style="font-size: 0.75rem; color: #94a3b8; margin-top: 4px;">
                                    Rel: ${result.relevanceScore ? result.relevanceScore.toFixed(1) : '0.0'} | Qual: ${result.qualityScore ? result.qualityScore.toFixed(1) : '0.0'}
                                </div>
                            </div>
                        </div>
                        <div class="result-url">${result.url}</div>
                        ${result.date ? `<div class="result-date" style="color:#94a3b8; font-size:0.8rem; margin-bottom:0.5rem;">📅 ${result.date}</div>` : ''}
                        <p class="result-snippet">${highlightText(result.snippet, keyword)}</p>
                    `;
                    resultsList.appendChild(card);
                });
            }
        } else {
            const container = document.getElementById('results-container');
            if (container) container.innerHTML = `<div class="error">Search failed: ${data.errorMessage}</div>`;
        }
    } catch (e) {
        console.error(e);
        loading.classList.add('hidden');
        const container = document.getElementById('results-container');
        if (container) container.innerHTML = `<div class="error">An error occurred while fetching results.</div>`;
    }
}

function renderCharts(distribution) {
    const ctxBar = document.getElementById('chart-distribution').getContext('2d');

    if (window.myBarChart) window.myBarChart.destroy();

    const labels = Object.keys(distribution);
    const values = Object.values(distribution);

    window.myBarChart = new Chart(ctxBar, {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [{
                label: 'Score Distribution',
                data: values,
                backgroundColor: 'rgba(56, 189, 248, 0.2)',
                borderColor: '#38bdf8',
                borderWidth: 2,
                borderRadius: 4,
                hoverBackgroundColor: 'rgba(56, 189, 248, 0.4)',
                hoverBorderColor: '#7dd3fc'
            }]
        },
        options: {
            scales: {
                y: { beginAtZero: true, grid: { color: 'rgba(255, 255, 255, 0.1)' } },
                x: { grid: { color: 'rgba(255, 255, 255, 0.1)' } }
            },
            plugins: { legend: { display: false } }
        }
    });
}

function exportCSV() {
    if (!currentResults || currentResults.length === 0) return;

    fetch('/api/export/csv', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(currentResults)
    })
        .then(response => response.blob())
        .then(blob => {
            const url = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = `${currentKeyword}_result.csv`;
            document.body.appendChild(a);
            a.click();
            a.remove();
        });
}

function exportJSON() {
    const dataStr = "data:text/json;charset=utf-8," + encodeURIComponent(JSON.stringify(currentResults, null, 2));
    const a = document.createElement('a');
    a.href = dataStr;
    a.download = `${currentKeyword}_result.json`;
    a.click();
    a.remove();
}

function getTagHtml(url) {
    let lowerUrl = url.toLowerCase();
    let text = "WEB";
    let className = "tag-general";

    if (lowerUrl.includes(".gov")) {
        text = "GOV";
        className = "tag-gov";
    } else if (lowerUrl.includes(".edu")) {
        text = "EDU";
        className = "tag-edu";
    } else if (lowerUrl.includes("bbc") || lowerUrl.includes("cnn") || lowerUrl.includes("news") || lowerUrl.includes("ltn") || lowerUrl.includes("udn") || lowerUrl.includes("cna")) {
        text = "NEWS";
        className = "tag-news";
    }

    return `<span class="tag ${className}">${text}</span>`;
}

function highlightText(text, keyword) {
    if (!text) return "";
    if (!keyword) return text;
    // Highlight disabled by user request, returning original text
    return text;
}
