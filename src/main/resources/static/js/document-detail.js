const detail = document.getElementById("documentDetail");
const message = document.getElementById("message");
const deleteButton = document.getElementById("deleteButton");

const apiUrl = detail.dataset.apiUrl;
const listUrl = detail.dataset.listUrl;
const candidatesUrl = detail.dataset.candidatesUrl;
const approvalUrl = detail.dataset.approvalUrl;
const historyUrl = detail.dataset.historyUrl;
const approvalDetailUrl = detail.dataset.approvalDetailUrl;

const approvalRequestForm =
    document.getElementById("approvalRequestForm");

const approverSelect =
    document.getElementById("approverSelect");

const approvalRequestButton =
    document.getElementById("approvalRequestButton");

let currentDocumentId = null;
const csrfToken =
    document.querySelector('meta[name="_csrf"]').content;

const csrfHeader =
    document.querySelector('meta[name="_csrf_header"]').content;

const statusLabels = {
    DRAFT: "작성 중",
    PENDING: "결재 대기",
    APPROVED: "승인",
    REJECTED: "반려"
};

async function loadDocument() {

    try {

        const response = await fetch(apiUrl, {
            headers: {
                "Accept": "application/json"
            }
        });

        if (response.status === 403) {
            throw new Error("문서에 접근할 권한이 없습니다.");
        }

        if (response.status === 404) {
            throw new Error("문서가 존재하지 않습니다.");
        }

        if (!response.ok) {
            throw new Error("문서 조회에 실패했습니다.");
        }

        const doc = await response.json();

        renderDocument(doc);

    } catch (error) {

        showMessage(error.message);
    }
}

function renderDocument(doc) {

    setText("documentId", doc.documentId);
    setText("title", doc.title);
    setText("authorName", doc.authorName);
    setText("content", doc.content ?? "");
    setText("createdAt", formatDate(doc.createdAt));
    setText("updatedAt", formatDate(doc.updatedAt));

    const status = document.getElementById("status");

    status.textContent = statusLabels[doc.status] ?? doc.status;

    if (Object.hasOwn(statusLabels, doc.status)) {
        status.classList.add(
            `status-${doc.status.toLowerCase()}`
        );
    }

    document.getElementById("documentData").hidden = false;

    // 작성 중인 문서만 수정 및 삭제 버튼 표시
    // 문서 상태에 따른 버튼 제어 문서가 작성 중일때는 화면에 draftActions영역을 보이지 않는다는것
    document.getElementById("draftActions").hidden =
        doc.status !== "DRAFT";

    currentDocumentId = doc.documentId;

    document.getElementById("approvalRequestSection").hidden =
        doc.status !== "DRAFT";

    if (doc.status === "DRAFT") {
        loadApproverCandidates();
    }

    document.getElementById("approvalHistorySection").hidden = false;

    loadApprovalHistory();

}

deleteButton.addEventListener("click", async () => {

    if (!window.confirm("정말 문서를 삭제하시겠습니까?")) {
        return;
    }

    deleteButton.disabled = true;
    message.hidden = true;

    try {

        const response = await fetch(apiUrl, {
            method: "DELETE",
            headers: {
                [csrfHeader]: csrfToken
            }
        });

        //HTTP 204 No Content
        if (response.status === 204) {
            window.location.href = listUrl;
            return;
        }

        if (response.status === 403) {
            throw new Error("문서를 삭제할 권한이 없습니다.");
        }

        throw new Error("문서를 삭제할 수 없습니다.");

    } catch (error) {

        showMessage(error.message);

    } finally {

        deleteButton.disabled = false;
    }
});

function setText(id, value) {
    document.getElementById(id).textContent = value ?? "-";
}

function formatDate(value) {

    if (!value) {
        return "-";
    }

    return value.replace("T", " ").substring(0, 16);
}

function showMessage(value) {

    message.textContent = value;
    message.hidden = false;
}
async function loadApproverCandidates() {

    try {

        const response = await fetch(candidatesUrl, {
            headers: {
                "Accept": "application/json"
            }
        });

        if (!response.ok) {
            throw new Error("결재자 조회에 실패했습니다.");
        }

        const candidates = await response.json();

        approverSelect.replaceChildren(
            new Option("결재자를 선택하세요.", "")
        );

        candidates.forEach(candidate => {

            const option = new Option(
                `${candidate.userName} (${candidate.loginId})`,
                candidate.userId
            );

            approverSelect.appendChild(option);
        });

        approvalRequestButton.disabled =
            candidates.length === 0;

        if (candidates.length === 0) {
            showMessage("지정할 수 있는 결재자가 없습니다.");
        }

    } catch (error) {

        approvalRequestButton.disabled = true;
        showMessage(error.message);
    }
}

approvalRequestForm.addEventListener("submit", async event => {

    event.preventDefault();

    const approverId = Number(approverSelect.value);

    if (!Number.isSafeInteger(approverId) || approverId <= 0) {
        showMessage("결재자를 선택해주세요.");
        return;
    }

    if (!window.confirm("결재를 요청하시겠습니까?")) {
        return;
    }

    approvalRequestButton.disabled = true;
    message.hidden = true;

    try {

        const response = await fetch(approvalUrl, {

            method: "POST",

            headers: {
                "Content-Type": "application/json",
                "Accept": "application/json",
                [csrfHeader]: csrfToken
            },

            body: JSON.stringify({
                documentId: currentDocumentId,
                approverId: approverId
            })
        });

        if (response.status === 201) {
            window.location.reload();
            return;
        }

        if (response.status === 403) {
            throw new Error("결재 요청 권한이 없습니다.");
        }

        throw new Error("결재 요청에 실패했습니다.");

    } catch (error) {

        showMessage(error.message);

    } finally {

        approvalRequestButton.disabled = false;
    }
});

async function loadApprovalHistory() {

    const tbody =
        document.getElementById("approvalHistoryBody");

    const historyMessage =
        document.getElementById("approvalHistoryMessage");

    try {

        const response = await fetch(historyUrl, {
            headers: {
                "Accept": "application/json"
            }
        });

        if (!response.ok) {
            throw new Error("결재 내역 조회에 실패했습니다.");
        }

        const approvals = await response.json();

        tbody.replaceChildren();

        historyMessage.textContent =
            approvals.length === 0
                ? "결재 내역이 없습니다."
                : `총 ${approvals.length}건`;

        const fragment = document.createDocumentFragment();

        approvals.forEach(approval => {

            const row = document.createElement("tr");

            const idCell = document.createElement("td");
            const link = document.createElement("a");

            link.href =
                `${approvalDetailUrl}/${encodeURIComponent(approval.approvalId)}`;

            link.textContent = approval.approvalId;
            link.className = "document-link";

            idCell.appendChild(link);
            row.appendChild(idCell);

            const values = [
                approval.approverName,
                statusLabels[approval.status] ?? approval.status,
                approval.commentText ?? "-",
                formatDate(approval.createdAt)
            ];

            values.forEach(value => {

                const cell = document.createElement("td");

                cell.textContent = value;

                row.appendChild(cell);
            });

            fragment.appendChild(row);
        });

        tbody.appendChild(fragment);

    } catch (error) {

        historyMessage.textContent = error.message;
    }
}
loadDocument();