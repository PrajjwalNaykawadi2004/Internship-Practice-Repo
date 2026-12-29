async function login() {

    const username = document.getElementById("username").value.trim();
    const password = document.getElementById("password").value.trim();

    if (username === "" || password === "") {
        alert("Please enter Username and Password");
        return;
    }

    try {

        const response = await fetch(
            "http://localhost:8082/auth/login",
            {
                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({
                    username: username,
                    password: password
                })
            }
        );

        /* Response text first */
        const text = await response.text();

        console.log("Login Status:", response.status);
        console.log("Login Response:", text);

        let result;

        try {
            result = JSON.parse(text);
        }
        catch (e) {
            result = null;
        }


        /* LOGIN SUCCESS */

        if (response.ok) {

            if (!result) {
                alert("Invalid response from server");
                return;
            }

            console.log("FULL LOGIN RESPONSE:", result);
            console.log("Token:", result.token);
            console.log("Role:", result.role);


            if (!result.token) {
                alert("Token not received from server");
                return;
            }


            /* SAVE LOGIN DATA */

            localStorage.setItem(
                "token",
                result.token
            );

            localStorage.setItem(
                "refreshToken",
                result.refreshToken || ""
            );

            localStorage.setItem(
                "role",
                result.role || "USER"
            );

            localStorage.setItem(
                "username",
                username
            );


            alert("Login Successful");


            /* ROLE REDIRECT */

            if (
                result.role &&
                result.role.toUpperCase() === "ADMIN"
            ) {

                window.location.href =
                    "AdminDashboard.html";

            }
            else {

                window.location.href =
                    "UserDashboard.html";

            }

        }

        /* LOGIN FAILED */

        else {

            console.log(
                "Login failed:",
                response.status,
                text
            );

            if (result && result.message) {

                alert(result.message);

            }
            else if (text) {

                alert(text);

            }
            else {

                alert(
                    "Invalid Username or Password"
                );

            }

        }

    }
    catch (error) {

        console.error(
            "Login Error:",
            error
        );

        alert(
            "Unable to connect to server. Please check whether Spring Boot is running."
        );

    }
}


/* FORM SUBMIT */

document
    .getElementById("loginForm")
    .addEventListener("submit", function (e) {

        e.preventDefault();

        login();

    });

document.getElementById("adminLoginBtn").addEventListener("click", function () {

    document.getElementById("username").focus();

    alert("Please enter Admin Username and Password, then click Login.");
});

const eye = document.getElementById("eye");
const passwordField = document.getElementById("password");

eye.addEventListener("click", function () {

    if (passwordField.type === "password") {
        passwordField.type = "text";
        eye.classList.replace("fa-eye", "fa-eye-slash");
    } else {
        passwordField.type = "password";
        eye.classList.replace("fa-eye-slash", "fa-eye");
    }

});