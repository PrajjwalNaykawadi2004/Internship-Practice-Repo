document.addEventListener("DOMContentLoaded", function () {

    const token = localStorage.getItem("token");
    const username = localStorage.getItem("username");

    if (!token || !username) {
        alert("Please Login First");
        window.location.href = "Login.html";
        return;
    }

    loadProfile();

    document.getElementById("profilePhotoFile")
        .addEventListener("change", function () {

            const fileName = document.getElementById("fileName");

            if (this.files.length > 0) {
                fileName.innerText = this.files[0].name;
            } else {
                fileName.innerText = "";
            }
        });
});


async function loadProfile() {

    const token = localStorage.getItem("token");
    const username = localStorage.getItem("username");

    try {

        const response = await fetch(
            "http://localhost:8082/auth/users",
            {
                method: "GET",
                headers: {
                    "Authorization": "Bearer " + token
                }
            }
        );

        if (!response.ok) {
            throw new Error("Unable to load users");
        }

        const users = await response.json();

        const userData = users.find(
            user => user.username === username
        );

        if (!userData) {
            alert("User Profile Not Found");
            return;
        }

        // Basic information
        document.getElementById("username").innerText =
            "Welcome " + userData.username;

        document.getElementById("profileUsername").innerText =
            userData.username || "";

        document.getElementById("profileEmail").innerText =
            userData.email || "";

        document.getElementById("profileContact").innerText =
            userData.contact || "";

        document.getElementById("profileAddress").innerText =
            userData.address || "";

        document.getElementById("profileRole").innerText =
            userData.role
                ? userData.role.roleName
                : "";

        document.getElementById("profileStatus").innerText =
            userData.status || "";

        document.getElementById("profileCreatedDate").innerText =
            userData.createdDate
                ? userData.createdDate.split("T")[0]
                : "";

        // Profile photo
        const profileImage =
            document.getElementById("profileImage");

        if (userData.profilePhoto) {

            profileImage.src =
                "http://localhost:8082/uploads/" +
                userData.profilePhoto;

        } else {

            profileImage.src =
                "images/default-user.png";
        }

    } catch (error) {

        console.error("Profile Error:", error);

        alert("Something went wrong while loading profile.");

    }
}


// ===============================
// UPDATE PROFILE
// ===============================

function openUpdateProfile() {

    document.getElementById("updateEmail").value =
        document.getElementById("profileEmail").innerText;

    document.getElementById("updateContact").value =
        document.getElementById("profileContact").innerText;

    document.getElementById("updateAddress").value =
        document.getElementById("profileAddress").innerText;

    document.getElementById("updateProfileModal")
        .style.display = "flex";
}


function closeUpdateProfile() {

    document.getElementById("updateProfileModal")
        .style.display = "none";
}


async function saveProfile() {

    const username = localStorage.getItem("username");
    const token = localStorage.getItem("token");

    const email = document.getElementById("updateEmail").value.trim();
    const contact = document.getElementById("updateContact").value.trim();
    const address = document.getElementById("updateAddress").value.trim();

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

        console.log("Update Status:", response.status);
        console.log("Update Response:", result);

        if (response.ok) {

            alert("Profile Updated Successfully");

            closeUpdateProfile();

            await loadProfile();

        } else {

            alert("Update Failed: " + result);

        }

    } catch (error) {

        console.error("Update Profile Error:", error);

        alert("Something went wrong. Check console.");

    }
}

// ===============================
// UPLOAD PROFILE PHOTO
// ===============================

async function uploadProfilePhoto() {

    const fileInput = document.getElementById("profilePhotoFile");

    if (fileInput.files.length === 0) {
        alert("Please Select Photo");
        return;
    }

    const username = localStorage.getItem("username");
    const token = localStorage.getItem("token");

    try {

        // Get current user
        const response = await fetch(
            "http://localhost:8082/auth/users",
            {
                method: "GET",
                headers: {
                    "Authorization": "Bearer " + token
                }
            }
        );

        if (!response.ok) {
            alert("Session Expired. Please Login Again.");
            return;
        }

        const users = await response.json();

        const currentUser = users.find(
            user => user.username === username
        );

        if (!currentUser) {
            alert("User Not Found");
            return;
        }

        const formData = new FormData();

        formData.append("file", fileInput.files[0]);

        const uploadResponse = await fetch(
            "http://localhost:8082/auth/uploadPhoto/" + currentUser.id,
            {
                method: "POST",
                headers: {
                    "Authorization": "Bearer " + token
                },
                body: formData
            }
        );

        const result = await uploadResponse.text();

        if (uploadResponse.ok) {

            alert("Profile Photo Uploaded Successfully");

            fileInput.value = "";
            document.getElementById("fileName").innerText = "";

            loadProfile();

        } else {

            alert(result || "Photo Upload Failed");

        }

    } catch (error) {

        console.error("Photo Upload Error:", error);

        alert("Something went wrong while uploading photo.");

    }
}

// ===============================
// LOGOUT
// ===============================

function logout() {

    localStorage.removeItem("token");
    localStorage.removeItem("refreshToken");
    localStorage.removeItem("role");
    localStorage.removeItem("username");

    window.location.href = "Login.html";
}