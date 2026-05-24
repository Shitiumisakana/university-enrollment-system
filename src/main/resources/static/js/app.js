let allRecords = [];
let classifiedData = {};
let currentFilter = 'all';

document.addEventListener('DOMContentLoaded', () => {
    document.getElementById('importBtn').addEventListener('click', importCsv);
    document.getElementById('loadSampleBtn').addEventListener('click', loadSample);
    document.getElementById('searchBtn').addEventListener('click', searchRecords);
    document.getElementById('searchInput').addEventListener('keydown', (e) => {
        if (e.key === 'Enter') searchRecords();
    });

    document.querySelectorAll('.tab').forEach(tab => {
        tab.addEventListener('click', () => {
            document.querySelectorAll('.tab').forEach(t => t.classList.remove('active'));
            tab.classList.add('active');
            currentFilter = tab.dataset.type;
            renderTable(filterRecords());
        });
    });
});

async function importCsv() {
    const csvData = document.getElementById('csvInput').value.trim();
    if (!csvData) {
        updateStatus('请输入 CSV 数据', 0);
        return;
    }
    try {
        const resp = await fetch('/api/import', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ csvData })
        });
        const data = await resp.json();
        handleResponse(data);
    } catch (err) {
        updateStatus('导入失败：' + err.message, 0);
    }
}

async function loadSample() {
    try {
        const resp = await fetch('/api/sample');
        const data = await resp.json();
        handleResponse(data);
    } catch (err) {
        updateStatus('加载样例失败：' + err.message, 0);
    }
}

async function searchRecords() {
    const keyword = document.getElementById('searchInput').value.trim();
    try {
        const resp = await fetch('/api/search', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ keyword })
        });
        const data = await resp.json();
        handleResponse(data);
    } catch (err) {
        updateStatus('检索失败：' + err.message, 0);
    }
}

function handleResponse(data) {
    allRecords = data.records || [];
    classifiedData = data.classified || {};
    updateStatus(data.message, data.processTimeMs);
    currentFilter = 'all';
    document.querySelectorAll('.tab').forEach(t => {
        t.classList.toggle('active', t.dataset.type === 'all');
    });
    renderTable(allRecords);
}

function filterRecords() {
    if (currentFilter === 'all') return allRecords;
    return classifiedData[currentFilter] || [];
}

function renderTable(records) {
    const tbody = document.getElementById('recordTableBody');
    const emptyHint = document.getElementById('emptyHint');

    if (!records || records.length === 0) {
        tbody.innerHTML = '';
        emptyHint.style.display = 'block';
        return;
    }

    emptyHint.style.display = 'none';
    tbody.innerHTML = records.map((r, i) =>
        `<tr>
            <td>${i + 1}</td>
            <td>${escapeHtml(r.studentId)}</td>
            <td>${escapeHtml(r.courseId)}</td>
            <td>${escapeHtml(r.courseName)}</td>
            <td><span class="tag">${escapeHtml(r.courseType || '选修课')}</span></td>
        </tr>`
    ).join('');
}

function updateStatus(message, timeMs) {
    document.getElementById('statusMessage').textContent = message || '';
    const timeEl = document.getElementById('processTime');
    timeEl.textContent = timeMs > 0 ? `处理耗时：${timeMs} ms` : '';
}

function escapeHtml(str) {
    if (!str) return '';
    const div = document.createElement('div');
    div.textContent = str;
    return div.innerHTML;
}
