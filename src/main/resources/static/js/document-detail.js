const detail = document.getElementById("documentDetail");
const message = document.getElementById("message");
const deleteButton = document.getElementById("deleteButton");

const apiUrl = detail.dataset.apiUrl;
const listUrl = detail.dataset.listUrl;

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

loadDocument();