const documentList = document.getElementById("documentList");
const tableBody = document.getElementById("documentTableBody");
const documentCount = document.getElementById("documentCount");
const message = document.getElementById("message");

const apiUrl = documentList.dataset.apiUrl;
const detailUrl = documentList.dataset.detailUrl;

const statusLabels = {
    DRAFT: "작성 중",
    PENDING: "결재 대기",
    APPROVED: "승인",
    REJECTED: "반려"
};

//서버에 문서 목록 요청
async function loadDocuments() {
    try {
        //서버의 응답을 기다린 다음 응답 데이터를 js 객체로 변환하는 방식
        const response = await fetch(apiUrl, {
            method: "GET",
            headers: {
                "Accept": "application/json"
            }
        });

        if (!response.ok) {
            throw new Error("문서 목록 조회에 실패했습니다.");
        }

        const documents = await response.json();

        renderDocuments(documents);

    } catch (error) {
        message.textContent = error.message;
        message.hidden = false;

        documentCount.textContent = "문서 조회 실패";
    }
}

//조회한 문서를 HTML에 출력
function renderDocuments(documents) {
    tableBody.replaceChildren();

    documentCount.textContent = `전체 문서 ${documents.length}건`;

    if (documents.length === 0) {
        const row = document.createElement("tr");
        const cell = document.createElement("td");

        cell.colSpan = 5;
        cell.className = "empty-message";
        cell.textContent = "작성한 문서가 없습니다.";

        row.appendChild(cell);
        tableBody.appendChild(row);

        return;
    }

    const fragment = document.createDocumentFragment();

    documents.forEach(doc => {
        const row = document.createElement("tr");

        row.appendChild(createCell(doc.documentId));

        // 문서 제목 및 상세 페이지 이동
        const titleCell = document.createElement("td");
        const link = document.createElement("a");

        link.href = `${detailUrl}/${encodeURIComponent(doc.documentId)}`;
        //textContent를 사용하면  사용자가 문서 제목에 HTML이나 js코드를 입력하더라도 해당 내용을 일반 문자열로 출력할수 있다.
        //XSS 공격을 방지하기위한 방식
        link.textContent = doc.title;
        link.className = "document-link";

        titleCell.appendChild(link);
        row.appendChild(titleCell);

        // 문서 상태
        const statusCell = document.createElement("td");
        const status = document.createElement("span");

        status.className = "document-status";

        if (Object.hasOwn(statusLabels, doc.status)) {
            status.classList.add(`status-${doc.status.toLowerCase()}`);
        }

        status.textContent = statusLabels[doc.status] ?? doc.status;

        statusCell.appendChild(status);
        row.appendChild(statusCell);

        // 작성일 및 수정일
        row.appendChild(createCell(formatDate(doc.createdAt)));
        row.appendChild(createCell(formatDate(doc.updatedAt)));

        fragment.appendChild(row);
    });

    tableBody.appendChild(fragment);
}

//테이블 셀 생성 및 중복 코드 제거
function createCell(value) {
    const cell = document.createElement("td");

    cell.textContent = value ?? "-";

    return cell;
}

//날짜 출력 형식 변환
function formatDate(value) {
    if (!value) {
        return "-";
    }

    return value.replace("T", " ").substring(0, 16);
}

loadDocuments();