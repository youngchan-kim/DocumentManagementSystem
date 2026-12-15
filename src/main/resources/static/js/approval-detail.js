const detail = document.getElementById("approvalDetail");
const message = document.getElementById("message");

const approveButton = document.getElementById("approveButton");
const rejectButton = document.getElementById("rejectButton");
const commentText = document.getElementById("commentText");

const apiUrl = detail.dataset.apiUrl;
const candidatesUrl = detail.dataset.candidatesUrl;
const loginId = detail.dataset.loginId;

const csrfToken =
    document.querySelector('meta[name="_csrf"]').content;

const csrfHeader =
    document.querySelector('meta[name="_csrf_header"]').content;

const statusLabels = {
    PENDING: "결재 대기",
    APPROVED: "승인",
    REJECTED: "반려"
};

let processing = false;

async function loadApproval() {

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

        if (response.status === 403) {
            throw new Error("결재 조회 권한이 없습니다.");
        }

        if (response.status === 404) {
            throw new Error("결재 정보가 존재하지 않습니다.");
        }

        if (!response.ok) {
            throw new Error("결재 조회에 실패했습니다.");
        }

        const approval = await response.json();

        renderApproval(approval);

        if (approval.status === "PENDING") {
            await checkDecisionPermission(approval);
        }

    } catch (error) {

        showMessage(error.message);
    }
}

function renderApproval(approval) {

    setText("approvalId", approval.approvalId);
    setText("documentId", approval.documentId);
    setText("documentTitle", approval.documentTitle);
    setText("documentContent", approval.documentContent ?? "");
    setText("authorName", approval.authorName);
    setText("approverName", approval.approverName);
    setText("createdAt", formatDate(approval.createdAt));
    setText("updatedAt", formatDate(approval.updatedAt));

    const status = document.getElementById("status");

    status.className = "document-status";
    status.textContent =
        statusLabels[approval.status] ?? approval.status;

    if (Object.hasOwn(statusLabels, approval.status)) {

        status.classList.add(
            `status-${approval.status.toLowerCase()}`
        );
    }

    document.getElementById("approvalData").hidden = false;

    document.getElementById("decisionSection").hidden = true;

    document.getElementById("decisionResult").hidden =
        approval.status === "PENDING";

    setText(
        "savedComment",
        approval.commentText || "작성된 결재 의견이 없습니다."
    );
}

function checkDecisionPermission(approval) {

    document.getElementById("decisionSection").hidden =
        approval.status !== "PENDING"
        || approval.approverLoginId !== loginId;
}

approveButton.addEventListener("click", () => {
    processDecision("approve");
});

rejectButton.addEventListener("click", () => {
    processDecision("reject");
});

async function processDecision(action) {

    if (processing) {
        return;
    }

    const comment = commentText.value.trim();

    if (action === "reject" && !comment) {
        showMessage("반려 사유를 입력해주세요.");
        return;
    }

    if (comment.length > 1000) {
        showMessage("결재 의견은 1000자 이하여야 합니다.");
        return;
    }

    const actionLabel =
        action === "approve" ? "승인" : "반려";

    if (!window.confirm(`${actionLabel} 처리하시겠습니까?`)) {
        return;
    }

    processing = true;

    approveButton.disabled = true;
    rejectButton.disabled = true;
    message.hidden = true;

    try {

        const response = await fetch(`${apiUrl}/${action}`, {

            method: "PATCH",

            headers: {
                "Content-Type": "application/json",
                "Accept": "application/json",
                [csrfHeader]: csrfToken
            },

            body: JSON.stringify({
                commentText: comment
            })
        });

        if (response.redirected) {
            window.location.href = response.url;
            return;
        }

        if (response.status === 403) {
            throw new Error("결재 처리 권한이 없습니다.");
        }

        if (!response.ok) {
            throw new Error(`${actionLabel} 처리에 실패했습니다.`);
        }

        const approval = await response.json();

        renderApproval(approval);

        showMessage(`${actionLabel} 처리가 완료되었습니다.`);

    } catch (error) {

        showMessage(error.message);

    } finally {

        processing = false;

        approveButton.disabled = false;
        rejectButton.disabled = false;
    }
}

function setText(id, value) {

    document.getElementById(id).textContent = value ?? "-";
}

function formatDate(value) {

    return value
        ? value.replace("T", " ").substring(0, 16)
        : "-";
}

function showMessage(value) {

    message.textContent = value;
    message.hidden = false;
}

loadApproval();