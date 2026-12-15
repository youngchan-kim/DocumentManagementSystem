const form = document.getElementById("documentForm");
const submitButton = document.getElementById("submitButton");
const message = document.getElementById("message");

const csrfToken =
    document.querySelector('meta[name="_csrf"]').content;

const csrfHeader =
    document.querySelector('meta[name="_csrf_header"]').content;

const detailUrl = form.dataset.detailUrl;

form.addEventListener("submit", async (event) => {

    event.preventDefault();

    message.hidden = true;

    const request = {
        title: document.getElementById("title").value.trim(),
        content: document.getElementById("content").value
    };

    if (!request.title) {
        message.textContent = "제목을 입력해주세요.";
        message.hidden = false;
        return;
    }

    submitButton.disabled = true;
    submitButton.textContent = "저장 중...";

    try {

        const response = await fetch(form.action, {
            method: "POST",

            headers: {
                "Content-Type": "application/json",
                "Accept": "application/json",
                [csrfHeader]: csrfToken
            },

            body: JSON.stringify(request)
        });

        if (response.status === 201) {

            const document = await response.json();

            window.location.href =
                `${detailUrl}/${encodeURIComponent(document.documentId)}`;

            return;
        }

        let errorMessage = "문서 저장에 실패했습니다.";

        const contentType =
            response.headers.get("content-type") ?? "";

        if (contentType.includes("application/json")) {

            const error = await response.json();

            errorMessage = error.message ?? errorMessage;

        } else if (contentType.includes("text/plain")) {

            errorMessage =
                await response.text() || errorMessage;
        }

        message.textContent = errorMessage;
        message.hidden = false;

    } catch (error) {

        message.textContent =
            "문서 저장 결과를 확인하지 못했습니다. 문서 목록을 확인해주세요.";

        message.hidden = false;

    } finally {

        submitButton.disabled = false;
        submitButton.textContent = "문서 저장";
    }
});