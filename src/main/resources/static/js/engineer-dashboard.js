let allComplaintsData = [];
let currentStatusFilter = 'ALL';
let currentSortOrder = 'DESC';

document.addEventListener('DOMContentLoaded', () => {

    const token = localStorage.getItem('jwt_token');
    if (!token) {
        window.location.href = 'index.html';
        return;
    }

    try {
        const payload = JSON.parse(atob(token.split('.')[1]));
        if (payload.role !== 'ENGINEER') {
            alert('Access Denied. You are not an Engineer.');
            window.location.href = 'index.html';
            return;
        }
    } catch (e) {
        window.location.href = 'index.html';
        return;
    }

    try {
        const payload = JSON.parse(atob(token.split('.')[1]));
        document.getElementById('staffGreeting').textContent = `Engineer: ${payload.sub}`;
    } catch (e) {
        document.getElementById('staffGreeting').textContent = 'Staff Portal';
    }

    loadAnalytics();
    loadAllComplaints();

    document.getElementById('logoutBtn').addEventListener('click', () => {
        localStorage.removeItem('jwt_token');
        window.location.href = 'index.html';
    });

    const searchInput = document.getElementById('searchInput');
    if (searchInput) {
        searchInput.addEventListener('input', applyFilters);
    }
});

function filterByStatus(status) {
    currentStatusFilter = status;
    applyFilters();
}

function toggleSort() {
    currentSortOrder = currentSortOrder === 'DESC' ? 'ASC' : 'DESC';
    applyFilters();
}

function applyFilters() {
    const searchInput = document.getElementById('searchInput');
    const prioritySelect = document.getElementById('priorityFilter');

    const searchTerm = searchInput ? searchInput.value.toLowerCase() : '';
    const priorityTerm = prioritySelect ? prioritySelect.value : 'ALL';

    let filteredComplaints = allComplaintsData.filter(complaint => {
        const emailMatch = complaint.customerEmail && complaint.customerEmail.toLowerCase().includes(searchTerm);
        const titleMatch = complaint.title && complaint.title.toLowerCase().includes(searchTerm);
        const idMatch = complaint.id && complaint.id.toString().includes(searchTerm);

        const searchMatch = emailMatch || titleMatch || idMatch;
        const statusMatch = currentStatusFilter === 'ALL' || complaint.status === currentStatusFilter;
        const priorityMatch = priorityTerm === 'ALL' || complaint.priority === priorityTerm;

        return searchMatch && statusMatch && priorityMatch;
    });

    filteredComplaints.sort((a, b) => {
        if (currentSortOrder === 'DESC') {
            return b.id - a.id;
        } else {
            return a.id - b.id;
        }
    });

    renderTable(filteredComplaints);
}

async function loadAllComplaints() {
    const tableBody = document.getElementById('adminTableBody');

    try {
        const response = await fetchWithAuth('/complaints/assigned');

        if (response && response.ok) {
            const responseData = await response.json();
            allComplaintsData = responseData.content || responseData;
            applyFilters();
        } else if (response && response.status === 403) {
            tableBody.innerHTML = '<tr><td colspan="6" class="text-center error-text">Access Denied: You do not have permission to view this queue.</td></tr>';
        } else {
            tableBody.innerHTML = '<tr><td colspan="6" class="text-center error-text">Failed to load the queue.</td></tr>';
        }
    } catch (error) {
        console.error(error);
        tableBody.innerHTML = '<tr><td colspan="6" class="text-center error-text">Failed to load the queue.</td></tr>';
    }
}

function renderTable(complaints) {
    const tableBody = document.getElementById('adminTableBody');
    tableBody.innerHTML = '';

    if (complaints.length === 0) {
        tableBody.innerHTML = '<tr><td colspan="6" class="text-center">No complaints match your criteria.</td></tr>';
        return;
    }

    complaints.forEach(complaint => {
        const row = document.createElement('tr');

        let actionHtml = '';
        if (complaint.status === 'OPEN') {
            actionHtml = `<button class="btn btn-small" onclick="updateStatus(${complaint.id}, 'IN_PROGRESS')">Start Working</button>`;
        } else if (complaint.status === 'IN_PROGRESS') {
            actionHtml = `<button class="btn btn-small btn-success" onclick="updateStatus(${complaint.id}, 'RESOLVED')">Mark as Resolved</button>`;
        } else if (complaint.status === 'RESOLVED') {
            actionHtml = `<span>Waiting for Customer</span>`;
        } else if (complaint.status === 'CLOSED') {
            actionHtml = `<span>Closed</span>`;
        } else {
            actionHtml = `<span>${complaint.status}</span>`;
        }

        row.innerHTML = `
            <td>#${complaint.id}</td>
            <td>${complaint.customerEmail || 'Unknown'}</td>
            <td>${complaint.title}</td>
            <td><span class="badge priority-${complaint.priority.toLowerCase()}">${complaint.priority}</span></td>
            <td>
                ${actionHtml}
            </td>
            <td>
                <button class="btn btn-small" onclick="window.location.href='complaint-details.html?id=${complaint.id}'">View & Chat</button>
            </td>
        `;
        tableBody.appendChild(row);
    });
}

async function loadAnalytics() {
    try {
        const response = await fetchWithAuth('/complaints/analytics');
        if (response && response.ok) {
            const data = await response.json();

            document.getElementById('kpiTotal').textContent = data.totalComplaints;
            document.getElementById('kpiOpen').textContent = data.openComplaints;
            document.getElementById('kpiProgress').textContent = data.inProgressComplaints;
            document.getElementById('kpiResolved').textContent = data.resolvedComplaints;
        }
    } catch (error) {
        console.error("Failed to load analytics", error);
    }
}

async function updateStatus(complaintId, newStatus) {
    try {
        const response = await fetchWithAuth(`/complaints/${complaintId}/status`, {
            method: 'PATCH',
            body: JSON.stringify({ status: newStatus })
        });

        if (response && response.ok) {
            loadAllComplaints();
            loadAnalytics();
        } else {
            const errData = await response.json().catch(() => null);
            if (errData && errData.message) {
                alert(`Error: ${errData.message}`);
            } else {
                alert('Failed to update status. Check permissions or invalid transition.');
            }
            loadAllComplaints();
        }
    } catch (error) {
        console.error("Error updating status:", error);
        alert('A network error occurred while updating status.');
    }
}