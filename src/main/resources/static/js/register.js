const form = document.getElementById("registerForm");
const message = document.getElementById("message");
const button = document.getElementById("registerButton");

form.addEventListener("submit", async (event) => {

    event.preventDefault();

    if (button.disabled) {
        return;
    }

    button.disabled = true;
    message.hidden = true;

    const data = {
        loginId: document.getElementById("loginId").value,
        password: document.getElementById("password").value,
        userName: document.getElementById("userName").value,
        email: document.getElementById("email").value
    };

    const csrfToken = document
        .querySelector('meta[name="_csrf"]').content;

    const csrfHeader = document
        .querySelector('meta[name="_csrf_header"]').content;

    try {

        const response = await fetch(form.action, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                [csrfHeader]: csrfToken
            },
            body: JSON.stringify(data)
        });

        if (response.status === 201) {
            window.location.href = "./login?registered";
            return;
        }

        const contentType =
            response.headers.get("Content-Type") || "";

        let errorMessage = "회원가입에 실패했습니다.";

        if (contentType.includes("application/json")) {

            const error = await response.json();

            if (typeof error.message === "string") {
                errorMessage = error.message;
            }

        } else if (contentType.includes("text/plain")) {

            errorMessage = await response.text();

        }

        message.textContent = errorMessage;
        message.className = "error-message";
        message.hidden = false;

    } catch (error) {

        message.textContent = "서버 연결에 실패했습니다.";
        message.className = "error-message";
        message.hidden = false;

    } finally {

        button.disabled = false;

    }

});