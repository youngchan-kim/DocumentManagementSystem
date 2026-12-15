const approvalList = document.getElementById("approvalList");
const tbody = document.getElementById("approvalTableBody");
const message = document.getElementById("message");

const apiUrl = approvalList.dataset.apiUrl;
const detailUrl = approvalList.dataset.detailUrl;

async function loadApprovals() {

    try {

        const response = await fetch(apiUrl, {
            headers: {
                "Accept": "application/json"
            }
        });

        if (response.redirected) {
            window.location.href = response.url;
            return;
        }

        if (!response.ok) {
            throw new Error("결재 목록 조회에 실패했습니다.");
        }

        const approvals = await response.json();

        renderApprovals(approvals);

    } catch (error) {

        message.textContent = error.message;
        message.hidden = false;
    }
}

function renderApprovals(approvals) {

    tbody.replaceChildren();

    document.getElementById("approvalCount").textContent =
        `총 ${approvals.length}건`;

    if (approvals.length === 0) {

        const row = document.createElement("tr");
        const cell = document.createElement("td");

        cell.colSpan = 5;
        cell.className = "empty-message";
        cell.textContent = "대기 중인 결재가 없습니다.";

        row.appendChild(cell);
        tbody.appendChild(row);

        return;
    }

    const fragment = document.createDocumentFragment();

    approvals.forEach(approval => {

        const row = document.createElement("tr");

        appendCell(row, approval.approvalId);

        const titleCell = document.createElement("td");
        const link = document.createElement("a");

        link.href =
            `${detailUrl}/${encodeURIComponent(approval.approvalId)}`;

        link.textContent = approval.documentTitle;
        link.className = "document-link";

        titleCell.appendChild(link);
        row.appendChild(titleCell);

        appendCell(row, approval.authorName);

        const statusCell = document.createElement("td");
        const status = document.createElement("span");

        status.className = "document-status status-pending";
        status.textContent = "결재 대기";

        statusCell.appendChild(status);
        row.appendChild(statusCell);

        appendCell(row, formatDate(approval.createdAt));

        fragment.appendChild(row);
    });

    tbody.appendChild(fragment);
}

function appendCell(row, value) {

    const cell = document.createElement("td");

    cell.textContent = value ?? "-";

    row.appendChild(cell);
}

function formatDate(value) {

    return value
        ? value.replace("T", " ").substring(0, 16)
        : "-";
}

loadApprovals();