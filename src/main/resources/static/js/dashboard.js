document.addEventListener('DOMContentLoaded', () => {

    const token = localStorage.getItem('jwt_token');
    if (!token) {
        window.location.href = 'index.html';
        return;
    }

    try {
        const payload = JSON.parse(atob(token.split('.')[1]));
        if (payload.role !== 'CUSTOMER') {
            alert('Access Denied. You are not a Customer.');
            window.location.href = 'index.html';
            return;
        }
        document.getElementById('userGreeting').textContent = `Welcome, ${payload.sub}`;
    } catch (e) {
        document.getElementById('userGreeting').textContent = 'Welcome!';
        window.location.href = 'index.html';
        return;
    }

    loadComplaints();

    document.getElementById('logoutBtn').addEventListener('click', () => {
        localStorage.removeItem('jwt_token');
        window.location.href = 'index.html';
    });
});

async function loadComplaints() {
    const tableBody = document.getElementById('complaintsTableBody');

    try {
        const response = await fetchWithAuth('/complaints/my');

        if (response && response.ok) {
            const complaints = await response.json();
            tableBody.innerHTML = '';

            if (complaints.content.length === 0) {
                tableBody.innerHTML = '<tr><td colspan="6" class="text-center">No complaints found.</td></tr>';
                return;
            }

            complaints.content.forEach(complaint => {
                const row = document.createElement('tr');
                const date = new Date(complaint.createdAt).toLocaleDateString();

                row.innerHTML = `
                    <td>#${complaint.id}</td>
                    <td>${complaint.title}</td>
                    <td><span class="badge priority-${complaint.priority.toLowerCase()}">${complaint.priority}</span></td>
                    <td><span class="badge status-${complaint.status.toLowerCase()}">${complaint.status}</span></td>
                    <td>${date}</td>
                    <td>
                        <button class="btn btn-small" onclick="viewComplaint(${complaint.id})">View</button>
                    </td>
                `;
                tableBody.appendChild(row);
            });
        } else if (response && response.status === 403) {
            tableBody.innerHTML = '<tr><td colspan="6" class="text-center error-text">Access Denied: You do not have permission to view this queue.</td></tr>';
        } else {
            tableBody.innerHTML = '<tr><td colspan="6" class="text-center error-text">Failed to load complaints.</td></tr>';
        }
    } catch (error) {
        tableBody.innerHTML = '<tr><td colspan="6" class="text-center error-text">Failed to load complaints.</td></tr>';
        console.error("Error loading complaints:", error);
    }
}

function viewComplaint(id) {
    window.location.href = `complaint-details.html?id=${id}`;
}

const modal = document.getElementById('complaintModal');
const newComplaintBtn = document.getElementById('newComplaintBtn');
const closeModalBtn = document.getElementById('closeModalBtn');
const createComplaintForm = document.getElementById('createComplaintForm');
const modalError = document.getElementById('modalError');

newComplaintBtn.addEventListener('click', () => {
    modal.style.display = 'flex';
});

closeModalBtn.addEventListener('click', () => {
    modal.style.display = 'none';
    createComplaintForm.reset();
    modalError.textContent = '';
});

window.addEventListener('click', (event) => {
    if (event.target === modal) {
        modal.style.display = 'none';
    }
});

createComplaintForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    modalError.textContent = '';

    const title = document.getElementById('title').value;
    const description = document.getElementById('description').value;
    const priority = document.getElementById('priority').value;
    const fileInput = document.getElementById('attachment');

    const requestDto = { title, description, priority };

    try {
        const response = await fetchWithAuth('/complaints', {
            method: 'POST',
            body: JSON.stringify(requestDto)
        });

        if (response && response.ok) {
            const newComplaint = await response.json();

            if (fileInput.files.length > 0) {
                const formData = new FormData();
                formData.append('file', fileInput.files[0]);

                const token = localStorage.getItem('jwt_token');
                await fetch(`${BASE_URL}/complaints/${newComplaint.id}/attachments`, {
                    method: 'POST',
                    headers: {
                        'Authorization': `Bearer ${token}`
                    },
                    body: formData
                });
            }

            modal.style.display = 'none';
            createComplaintForm.reset();
            loadComplaints();
        } else {
            modalError.textContent = 'Failed to create complaint. Please check your inputs.';
        }
    } catch (error) {
        console.error("Submission error:", error);
        modalError.textContent = 'Server connection error.';
    }
});