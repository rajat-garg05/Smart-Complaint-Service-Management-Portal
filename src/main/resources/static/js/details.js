document.addEventListener('DOMContentLoaded', () => {
    const urlParams = new URLSearchParams(window.location.search);
    const complaintId = urlParams.get('id');

    if (!complaintId) {
        alert("Invalid Complaint ID");
        window.location.href = 'dashboard.html';
        return;
    }

    loadComplaintDetails(complaintId);
    loadComments(complaintId);

    document.getElementById('commentForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const text = document.getElementById('commentText').value;

        try {
            const response = await fetchWithAuth(`/complaints/${complaintId}/comments`, {
                method: 'POST',
                body: JSON.stringify({ message: text })
            });

            if (response && response.ok) {
                document.getElementById('commentText').value = '';
                loadComments(complaintId);
            }
        } catch (error) {
            console.error("Failed to post comment", error);
        }
    });
});

async function loadComplaintDetails(id) {
    try {
        const response = await fetchWithAuth(`/complaints/${id}`);
        if (response && response.ok) {
            const complaint = await response.json();

            document.getElementById('detailTitle').textContent = `#${complaint.id} - ${complaint.title}`;
            document.getElementById('detailDescription').textContent = complaint.description;
            document.getElementById('detailDate').textContent = new Date(complaint.createdAt).toLocaleString();

            if (complaint.attachments && complaint.attachments.length > 0) {
                const attachmentSection = document.getElementById('attachmentSection');
                const attachmentList = document.getElementById('attachmentList');

                attachmentSection.style.display = 'block';
                attachmentList.innerHTML = '';

                complaint.attachments.forEach(file => {
                    const li = document.createElement('li');
                    li.style.marginBottom = '0.5rem';

                    li.innerHTML = `
                        <button class="btn btn-small" onclick="downloadAttachment(${file.id}, '${file.fileName}')">
                            ⬇ Download ${file.fileName}
                        </button>
                    `;
                    attachmentList.appendChild(li);
                });
            }

            const statusBadge = document.getElementById('detailStatus');
            statusBadge.textContent = complaint.status;
            statusBadge.className = `badge status-${complaint.status.toLowerCase()}`;

            const priorityBadge = document.getElementById('detailPriority');
            priorityBadge.textContent = complaint.priority;
            priorityBadge.className = `badge priority-${complaint.priority.toLowerCase()}`;

            const token = localStorage.getItem('jwt_token');
            if (token) {
                const payload = JSON.parse(atob(token.split('.')[1]));
                const userRole = payload.role;
                if (userRole === 'CUSTOMER' && complaint.status === 'RESOLVED') {
                    document.getElementById('customerResolutionSection').style.display = 'block';
                    document.getElementById('confirmResolveBtn').onclick = () => updateComplaintStatusCustomer(id, 'CLOSED');
                    document.getElementById('reopenBtn').onclick = () => updateComplaintStatusCustomer(id, 'IN_PROGRESS');
                } else {
                    document.getElementById('customerResolutionSection').style.display = 'none';
                }
            }
        }
    } catch (error) {
        console.error("Error loading details:", error);
    }
}

async function updateComplaintStatusCustomer(id, newStatus) {
    try {
        const response = await fetchWithAuth(`/complaints/${id}/status`, {
            method: 'PATCH',
            body: JSON.stringify({ status: newStatus })
        });

        if (response && response.ok) {
            alert('Complaint status updated successfully.');
            window.location.reload();
        } else {
            const errData = await response.json().catch(() => null);
            if (errData && errData.message) {
                alert(`Error: ${errData.message}`);
            } else {
                alert('Failed to update complaint status.');
            }
        }
    } catch (error) {
        console.error("Error updating status:", error);
        alert("A network error occurred.");
    }
}

async function loadComments(id) {
    const chatHistory = document.getElementById('chatHistory');
    try {
        const response = await fetchWithAuth(`/complaints/${id}/comments`);
        if (response && response.ok) {
            const comments = await response.json();
            chatHistory.innerHTML = '';

            if (comments.length === 0) {
                chatHistory.innerHTML = '<p class="text-center" style="color: #888;">No comments yet. Start the conversation!</p>';
                return;
            }

            const token = localStorage.getItem('jwt_token');
            const currentUserEmail = JSON.parse(atob(token.split('.')[1])).sub;

            comments.forEach(comment => {
                const isMe = comment.authorEmail === currentUserEmail;
                const bubbleClass = isMe ? 'chat-bubble-me' : 'chat-bubble-them';
                const authorName = isMe ? 'You' : comment.authorName;
                const time = new Date(comment.createdAt).toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'});

                const div = document.createElement('div');
                div.className = `chat-message ${bubbleClass}`;
                div.innerHTML = `
                    <div class="chat-author">${authorName} <span class="chat-time">${time}</span></div>
                    <div class="chat-text">${comment.message}</div>
                `;
                chatHistory.appendChild(div);
            });

            chatHistory.scrollTop = chatHistory.scrollHeight;
        }
    } catch (error) {
        console.error("Error loading comments:", error);
    }
}

async function downloadAttachment(attachmentId, fileName) {
    try {
        const response = await fetchWithAuth(`/attachments/${attachmentId}/download`);

        if (response && response.ok) {
            const blob = await response.blob();
            const downloadUrl = window.URL.createObjectURL(blob);
            const link = document.createElement('a');
            link.href = downloadUrl;
            link.download = fileName;
            document.body.appendChild(link);
            link.click();
            document.body.removeChild(link);
            window.URL.revokeObjectURL(downloadUrl);
        } else {
            alert('Failed to download the file. You may not have permission.');
        }
    } catch (error) {
        console.error("Error downloading file:", error);
        alert('An error occurred while attempting to download.');
    }
}