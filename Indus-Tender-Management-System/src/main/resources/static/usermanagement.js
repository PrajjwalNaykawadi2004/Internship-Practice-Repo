async function loadUsers() {

    try {

        const response = await fetch("http://localhost:8082/auth/users", {
            method: "GET",
            headers: {
                "Authorization": "Bearer " + localStorage.getItem("token"),
                "Content-Type": "application/json"
            }
        });
        const users = await response.json();

        displayUsers(users);

        document.getElementById("searchUser")
            .addEventListener("keyup", function () {

                const value = this.value.toLowerCase();

                const filtered = users.filter(user =>
                    user.username.toLowerCase().includes(value)
                );

                displayUsers(filtered);

            });

    } catch (error) {

        console.error(error);
        alert("Unable to load users.");

    }

}

function displayUsers(users) {

    let rows = "";

    users.forEach(user => {

        const status =
            user.status === "Active"
                ? "<span class='status-active'>🟢 Active</span>"
                : "<span class='status-inactive'>🔴 Inactive</span>";

        rows += `

        <tr>

            <td>${user.id || ""}</td>

            <td>${user.username || ""}</td>

            <td>********</td>

            <td>${user.email || ""}</td>

            <td>${user.department || ""}</td>

            <td>${user.course || ""}</td>

            <td>${user.age || ""}</td>

            <td>${user.contact || ""}</td>

            <td>${user.address || ""}</td>

            <td>${status}</td>

            <td>
                ${user.createdDate
                    ? user.createdDate.split("T")[0]
                    : ""}
            </td>

            <td>

                <button class="edit-btn"
                        onclick="editUser(${user.id})">

                    <i class="fa-solid fa-pen"></i>

                </button>

                <button class="delete-btn"
                        onclick="deleteUser(${user.id})">

                    <i class="fa-solid fa-trash"></i>

                </button>

            </td>

        </tr>

        `;
    });

    document.getElementById("userTable").innerHTML = rows;
}

async function editUser(id) {

    const username = prompt("Enter New Username");

    const password = prompt("Enter New Password");

    const contact = prompt("Enter Contact Number");

    const address = prompt("Enter Address");

    if (username == null || password == null || contact == null || address == null) {
        return;
    }

    const response = await fetch("http://localhost:8082/auth/update/" + id, {

        method: "PUT",

        headers: {
            "Content-Type": "application/json",
            "Authorization": "Bearer " + localStorage.getItem("token")
        },

        body: JSON.stringify({
            username: username,
            password: password,
            contact: contact,
            address: address
        })

    });

    const result = await response.text();

    alert(result);

    loadUsers();
}

async function deleteUser(id) {

    if (!confirm("Are you sure you want to delete this user?")) {
        return;
    }

    const token = localStorage.getItem("token");

    try {

        const response = await fetch(
            "http://localhost:8082/users/" + id,
            {
                method: "DELETE",

                headers: {
                    "Authorization": "Bearer " + token,
                    "Content-Type": "application/json"
                }
            }
        );

        const result = await response.text();

        if (response.ok) {

            alert(result);

            // Refresh User Management
            await loadUsers();

        } else {

            console.error("Delete Error:", result);

            alert("Failed to delete user");

        }

    } catch (error) {

        console.error("Delete Error:", error);

        alert("Unable to delete user");

    }
}

async function filterUsers() {

    const status = document.getElementById("statusFilter").value;

    let url = "http://localhost:8082/auth/users";

    if (status !== "") {
        url = "http://localhost:8082/auth/filter?status=" + status;
    }

    try {

        const response = await fetch(url, {
            method: "GET",
            headers: {
                "Authorization": "Bearer " + localStorage.getItem("token"),
                "Content-Type": "application/json"
            }
        });

        const users = await response.json();

        displayUsers(users);

    } catch (error) {

        console.log(error);
        alert("Unable to filter users.");

    }

}

function logout(){

    window.location.href="Login.html";

}

loadUsers();

// ================= ADD STUDENT FORM =================

function showAddStudent() {

    // User table hide
    document.getElementById("userManagementContent").style.display = "none";

    // Search / filter hide
    document.getElementById("searchUser").style.display = "none";
    document.getElementById("statusFilter").style.display = "none";

    // Filter button hide
    const filterButton = document.querySelector(".filter-btn");
    if (filterButton) {
        filterButton.style.display = "none";
    }

    // Page title change
    document.getElementById("pageTitle").innerText =
        "Student Registration";

    document.getElementById("pageSubtitle").innerText =
        "Register a new student";

    // Show white form
    document.getElementById("addStudentSection").style.display = "block";
}

// ================= REGISTER STUDENT =================

document.getElementById("studentForm").addEventListener("submit", async function(event) {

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

        const response = await fetch(
            "http://localhost:8082/students",
            {
                method: "POST",

                headers: {
                    "Authorization": "Bearer " + token,
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(student)
            }
        );

        if (!response.ok) {

            const errorText = await response.text();

            console.log("Registration Error:", errorText);

            document.getElementById("studentMessage").innerText =
                "❌ Student Registration Failed";

            return;
        }

        // ================= SUCCESS MESSAGE =================

        document.getElementById("studentMessage").innerText =
            "✓ Student Registered Successfully";

        document.getElementById("studentMessage").style.color =
            "green";

        document.getElementById("studentMessage").style.fontWeight =
            "bold";

        document.getElementById("studentMessage").style.marginTop =
            "15px";

        document.getElementById("studentForm").reset();

        await loadUsers();

        // Clear form
        document.getElementById("studentForm").reset();

        // Hide form
        document.getElementById("addStudentSection").style.display = "none";

        // Show user management table
        document.getElementById("userManagementContent").style.display = "block";

        // Show search/filter again
        document.getElementById("searchUser").style.display = "block";
        document.getElementById("statusFilter").style.display = "block";

        const filterButton = document.querySelector(".filter-btn");

        if (filterButton) {
            filterButton.style.display = "block";
        }

        // Change title back
        document.getElementById("pageTitle").innerText =
            "User Management";

        document.getElementById("pageSubtitle").innerText =
            "Manage registered users";

        // Reload users list
        await loadUsers();

    }
    catch(error) {

        console.error("Registration Error:", error);

        document.getElementById("studentMessage").innerText =
            "❌ Server Error";

    }

});