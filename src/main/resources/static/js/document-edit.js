const form = document.getElementById("documentForm");
const submitButton = document.getElementById("submitButton");
const message = document.getElementById("message");

const titleInput = document.getElementById("title");
const contentInput = document.getElementById("content");

const apiUrl = form.dataset.apiUrl;
const detailUrl = form.dataset.detailUrl;

const csrfToken =
    document.querySelector('meta[name="_csrf"]').content;

const csrfHeader =
    document.querySelector('meta[name="_csrf_header"]').content;


// 기존 문서 조회
async function loadDocument() {

    try {

        const response = await fetch(apiUrl, {
            method: "GET",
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

        if (doc.status !== "DRAFT") {
            throw new Error(
                "작성 중인 문서만 수정할 수 있습니다."
            );
        }

        //기존 데이터를 입력 창에 넣는 방법
        titleInput.value = doc.title;
        contentInput.value = doc.content ?? "";

        form.hidden = false;

    } catch (error) {

        showMessage(error.message);
    }
}


// 문서 수정 요청
form.addEventListener("submit", async (event) => {

    event.preventDefault();

    message.hidden = true;

    const request = {
        title: titleInput.value.trim(),
        content: contentInput.value
    };

    if (!request.title) {
        showMessage("제목을 입력해주세요.");
        return;
    }

    submitButton.disabled = true;
    submitButton.textContent = "수정 중...";

    try {

        const response = await fetch(apiUrl, {
            method: "PUT",

            headers: {
                "Content-Type": "application/json",
                "Accept": "application/json",
                [csrfHeader]: csrfToken
            },

            body: JSON.stringify(request)
        });

        if (response.status === 200) {

            window.location.href = detailUrl;
            return;
        }

        let errorMessage = "문서 수정에 실패했습니다.";

        const contentType =
            response.headers.get("content-type") ?? "";

        if (contentType.includes("application/json")) {

            const error = await response.json();

            errorMessage = error.message ?? errorMessage;

        } else if (contentType.includes("text/plain")) {

            errorMessage =
                await response.text() || errorMessage;
        }

        showMessage(errorMessage);

    } catch (error) {

        showMessage(
            "문서 수정 결과를 확인하지 못했습니다. 상세 화면에서 확인해주세요."
        );

    } finally {

        submitButton.disabled = false;
        submitButton.textContent = "수정 완료";
    }
});


function showMessage(value) {

    message.textContent = value;
    message.hidden = false;
}


loadDocument();