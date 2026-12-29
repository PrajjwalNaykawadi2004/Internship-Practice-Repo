// ================= AUTH CHECK =================

const token = localStorage.getItem("token");
const role = localStorage.getItem("role");

if (!token) {
    alert("Please Login First");
    window.location.href = "Login.html";
}

if (role !== "ADMIN") {
    alert("Access Denied");
    window.location.href = "UserDashboard.html";
}

// ================= LOAD DASHBOARD =================

async function loadDashboard() {

    const token = localStorage.getItem("token");

    if (!token) {
        alert("Please Login First");
        window.location.href = "Login.html";
        return;
    }

    try {

        const response = await fetch("http://localhost:8082/auth/users", {
            method: "GET",
            headers: {
                "Authorization": "Bearer " + token,
                "Content-Type": "application/json"
            }
        });

        if (!response.ok) {

            alert("Unauthorized! Please login again.");

            localStorage.removeItem("token");

            window.location.href = "Login.html";

            return;
        }

        const users = await response.json();

        // ================= ADMIN PROFILE =================

        const adminUsername = localStorage.getItem("username");

        const admin = users.find(
            user => user.username === adminUsername
        );

        if (admin) {

            document.getElementById("adminName").innerText =
                "Welcome " + admin.username;

            document.getElementById("welcomeText").innerText =
                "Welcome " + admin.username + " 👋";

            if (admin.profilePhoto) {

                document.getElementById("adminProfileImage").src =
                    "http://localhost:8082/uploads/" +
                    admin.profilePhoto;

            } else {

                document.getElementById("adminProfileImage").src =
                    "images/default-user.png";
            }
        }

        // ================= USER COUNTS =================

        const total = users.length;

        const active =
            users.filter(user => user.status === "Active").length;

        const inactive = total - active;

        // ================= CARDS =================

        document.getElementById("totalUsers").innerText = total;

        document.getElementById("activeUsers").innerText = active;

        document.getElementById("inactiveUsers").innerText = inactive;

        // Destroy old charts

        if (window.pieChartInstance) {
            window.pieChartInstance.destroy();
        }

        if (window.barChartInstance) {
            window.barChartInstance.destroy();
        }

        // ================= PIE CHART =================

        window.pieChartInstance = new Chart(
            document.getElementById("pieChart"),
            {
                type: "pie",

                data: {

                    labels: [
                        "Active",
                        "Inactive"
                    ],

                    datasets: [{

                        data: [
                            active,
                            inactive
                        ],

                        backgroundColor: [
                            "#10b981",
                            "#ef4444"
                        ],

                        borderColor: "#ffffff",

                        borderWidth: 2

                    }]
                },

                options: {

                    responsive: true,

                    maintainAspectRatio: false,

                    animation: {

                        animateRotate: true,

                        animateScale: true,

                        duration: 2000,

                        easing: "easeOutQuart"

                    },

                    plugins: {

                        legend: {

                            position: "bottom"

                        }

                    }

                }

            }
        );

        // ================= BAR CHART =================

        window.barChartInstance = new Chart(
            document.getElementById("barChart"),
            {
                type: "bar",

                data: {

                    labels: [
                        "Total",
                        "Active",
                        "Inactive"
                    ],

                    datasets: [{

                        label: "Users",

                        data: [
                            total,
                            active,
                            inactive
                        ],

                        backgroundColor: [
                            "#2563eb",
                            "#10b981",
                            "#f97316"
                        ],

                        borderRadius: 10,

                        borderSkipped: false

                    }]
                },

                options: {

                    responsive: true,

                    animation: {

                        duration: 2200,

                        easing: "easeOutBounce"

                    },

                    plugins: {

                        legend: {

                            display: false

                        }

                    },

                    scales: {

                        y: {

                            beginAtZero: true,

                            ticks: {

                                precision: 0

                            }

                        }

                    }

                }

            }
        );


        // ================= RECENT USERS =================

        let rows = "";

        users.slice(0, 5).forEach(user => {

            const badge =
                user.status === "Active"
                    ? "<span style='color:green;font-weight:bold;'>● Active</span>"
                    : "<span style='color:red;font-weight:bold;'>● Inactive</span>";

            rows += `
                <tr>
                    <td>${user.username}</td>
                    <td>${badge}</td>
                    <td>${
                        user.createdDate
                            ? user.createdDate.split("T")[0]
                            : ""
                    }</td>
                </tr>
            `;
        });

        document.getElementById("recentTable").innerHTML = rows;

        }
        catch (error) {

            console.error("Dashboard loading error:", error);

            // Do NOT show popup
            // Dashboard should remain open

        }
    }

        // ================= LOGOUT =================

        function logout() {

            localStorage.removeItem("token");
            localStorage.removeItem("role");
            localStorage.removeItem("username");

            alert("Logout Successful");

            window.location.href = "Login.html";

        }


        // ================= PAGE LOAD =================

        window.onload = function () {

            loadDashboard();

            loadRecentActivityLogs();

        };

        function showAddStudent() {

            document.getElementById("dashboardContent").style.display = "none";

            document.getElementById("addStudentSection").style.display = "block";
        }

        // Open Add Student automatically from other pages
        window.addEventListener("DOMContentLoaded", function () {

            const params = new URLSearchParams(window.location.search);

            if (params.get("addStudent") === "true") {
                showAddStudent();
            }

        });

        // ================= ADD STUDENT =================

        document.getElementById("studentForm").addEventListener("submit", async function (event) {

            event.preventDefault();

            const token = localStorage.getItem("token");

            if (!token) {
                alert("Please Login First");
                window.location.href = "Login.html";
                return;
            }

            const student = {
                name: document.getElementById("studentName").value,
                email: document.getElementById("studentEmail").value,
                department: document.getElementById("studentDepartment").value,
                city: document.getElementById("studentCity").value,
                course: document.getElementById("studentCourse").value,
                age: parseInt(document.getElementById("studentAge").value),
                contact: document.getElementById("studentContact").value,
                address: document.getElementById("studentAddress").value
            };

            try {

                const response = await fetch("http://localhost:8082/students", {
                    method: "POST",

                    headers: {
                        "Authorization": "Bearer " + token,
                        "Content-Type": "application/json"
                    },

                    body: JSON.stringify(student)
                });

                const result = await response.json();

                if (!response.ok) {

                    console.log("Register Error:", result);

                    document.getElementById("studentMessage").innerText =
                        "❌ Student registration failed";

                    return;
                }

                document.getElementById("studentMessage").innerText =
                    "✅ Student registered successfully!";

                document.getElementById("studentForm").reset();

                // Refresh dashboard users
                await loadDashboard();

            } catch (error) {

                console.error("Error:", error);

                document.getElementById("studentMessage").innerText =
                    "❌ Unable to connect to server";
            }

        });

        // ================= RECENT ACTIVITY LOGS =================

        async function loadRecentActivityLogs() {

            const token = localStorage.getItem("token");

            if (!token) {
                return;
            }

            try {

                const response = await fetch(
                    "http://localhost:8082/activity-logs?page=0&size=5",
                    {
                        method: "GET",
                        headers: {
                            "Authorization": "Bearer " + token,
                            "Content-Type": "application/json"
                        }
                    }
                );

                if (!response.ok) {
                    throw new Error("Failed to load activity logs");
                }

                const data = await response.json();

                const logs = data.content || [];

                const table =
                    document.getElementById("recentActivityTable");

                if (!table) {
                    return;
                }

                if (logs.length === 0) {

                    table.innerHTML = `
                        <tr>
                            <td colspan="5">
                                No recent activity found
                            </td>
                        </tr>
                    `;

                    return;
                }

                let rows = "";

                logs.forEach(log => {

                    rows += `
                        <tr>

                            <td>
                                ${log.username || ""}
                            </td>

                            <td>
                                <span class="status-active">
                                    ${log.action || ""}
                                </span>
                            </td>

                            <td>
                                ${log.entityName || ""}
                            </td>

                            <td>
                                ${log.description || ""}
                            </td>

                            <td>
                                ${
                                    log.timestamp
                                        ? new Date(log.timestamp)
                                            .toLocaleString()
                                        : ""
                                }
                            </td>

                        </tr>
                    `;

                });

                table.innerHTML = rows;

            }
            catch (error) {

                console.error(
                    "Recent Activity Error:",
                    error
                );

                const table =
                    document.getElementById("recentActivityTable");

                if (table) {

                    table.innerHTML = `
                        <tr>
                            <td colspan="5">
                                Unable to load activity logs
                            </td>
                        </tr>
                    `;

                }

            }

        }
