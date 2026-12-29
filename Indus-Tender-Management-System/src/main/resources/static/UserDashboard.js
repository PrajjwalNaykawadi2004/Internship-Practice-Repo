async function updateMyProfile() {

    const token = localStorage.getItem("token");
    const username = localStorage.getItem("username");

    if (!token || !username) {
        window.location.href = "Login.html";
        return;
    }

    const email = document.getElementById("editEmail").value.trim();
    const contact = document.getElementById("editContact").value.trim();
    const address = document.getElementById("editAddress").value.trim();

    if (!email || !contact || !address) {
        alert("Please fill all fields");
        return;
    }

    try {

        const response = await fetch(
            "http://localhost:8082/auth/update-profile/" +
            encodeURIComponent(username),
            {
                method: "PUT",

                headers: {
                    "Content-Type": "application/json",
                    "Authorization": "Bearer " + token
                },

                body: JSON.stringify({
                    email: email,
                    contact: contact,
                    address: address
                })
            }
        );

        const result = await response.text();

        console.log("Status:", response.status);
        console.log("Response:", result);

        if (response.ok) {

            alert("Profile Updated Successfully");

            loadUserDashboard();

        } else {

            alert("Update Failed: " + result);

        }

    } catch (error) {

        console.error("Update Error:", error);

        alert("Something went wrong");

    }
}

async function loadUserDashboard() {

    try {

        const token = localStorage.getItem("token");
        const username = localStorage.getItem("username");

        if (!token || !username) {
            window.location.href = "Login.html";
            return;
        }

        const response = await fetch(
            "http://localhost:8082/auth/users",
            {
                method: "GET",
                headers: {
                    "Authorization": "Bearer " + token,
                    "Content-Type": "application/json"
                }
            }
        );

        if (!response.ok) {
            throw new Error("Unable to load user");
        }

        const users = await response.json();

        const user = users.find(
            u => u.username.toLowerCase() === username.toLowerCase()
        );

        if (!user) {
            alert("User details not found");
            return;
        }

        /* TOPBAR */

        document.getElementById("topUsername").textContent =
            user.username || "User";

        document.getElementById("welcomeUsername").textContent =
            user.username || "User";


        /* SUMMARY CARDS */

        document.getElementById("cardUsername").textContent =
            user.username || "-";

        document.getElementById("cardDepartment").textContent =
            user.department || "-";

        document.getElementById("cardCourse").textContent =
            user.course || "-";

        document.getElementById("cardAge").textContent =
            user.age || "-";


        /* INFORMATION */

        document.getElementById("username").textContent =
            user.username || "-";

        document.getElementById("email").textContent =
            user.email || "-";

        document.getElementById("contact").textContent =
            user.contact || "-";

        document.getElementById("department").textContent =
            user.department || "-";

        document.getElementById("course").textContent =
            user.course || "-";

        document.getElementById("age").textContent =
            user.age || "-";

        document.getElementById("address").textContent =
            user.address || "-";


        /* STATUS */

        const statusElement =
            document.getElementById("accountStatus");

        statusElement.textContent =
            user.status || "Inactive";

        if (user.status !== "Active") {

            statusElement.style.color = "#dc2626";

            document.querySelector(".status-circle").style.background =
                "#fee2e2";

            document.querySelector(".status-circle").style.color =
                "#dc2626";
        }

    }
    catch (error) {

        console.error(error);

        alert("Unable to load dashboard.");

    }
}


/* LOGOUT */

function logout() {

    localStorage.removeItem("token");
    localStorage.removeItem("refreshToken");
    localStorage.removeItem("username");
    localStorage.removeItem("role");

    window.location.href = "Login.html";
}


loadUserDashboard();