// ✅ Decode JWT (Simplified and Reliable)
function parseJwt(token) {
    try {
        return JSON.parse(atob(token.split('.')[1]));
    } catch (e) {
        return null;
    }
}

// ✅ Get token and payload
const token = localStorage.getItem("token");
if (!token) window.location.href = "login.html";

const payload = parseJwt(token);
const userId = payload ? payload.id : null;
const username = payload ? payload.sub : "";
const role = payload ? payload.role : "";

if (!userId) {
    console.error("User ID is undefined!");
}

// ✅ Handle Register
const registerForm = document.getElementById("registerForm");
if (registerForm) {
    registerForm.addEventListener("submit", async (e) => {
        e.preventDefault();
        const data = {
            username: document.getElementById("regUsername").value,
            password: document.getElementById("regPassword").value
        };
        const res = await fetch("/api/auth/register", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(data)
        });
        if (res.ok) {
            alert("Registration successful!");
            window.location.href = "login.html";
        } else {
            const err = await res.text();
            alert("Registration failed: " + err);
        }
    });
}

// ✅ Handle Login
const loginForm = document.getElementById("loginForm");
if (loginForm) {
    loginForm.addEventListener("submit", async (e) => {
        e.preventDefault();
        const data = {
            username: document.getElementById("username").value,
            password: document.getElementById("password").value
        };
        const res = await fetch("/api/auth/login", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(data)
        });
        const result = await res.json();
        if (res.ok && result.token) {
            localStorage.setItem("token", result.token);
            window.location.href = "dashboard.html";
        } else {
            alert("Login failed! Please check your credentials.");
        }
    });
}

// ✅ Dashboard Logic
window.addEventListener("DOMContentLoaded", () => {
    const adminSection = document.getElementById("adminSection");
    const orderSection = document.getElementById("orderSection");
    const userInfo = document.getElementById("userInfo");
    const logoutBtn = document.getElementById("logoutBtn");

    if (userInfo) userInfo.textContent = `${username} (${role})`;

    if (logoutBtn) {
        logoutBtn.addEventListener("click", () => {
            localStorage.removeItem("token");
            window.location.href = "login.html";
        });
    }

    if (role === "ADMIN") {
        adminSection?.classList.remove("hidden");
    } else {
        adminSection?.classList.add("hidden");
        loadOrders();
    }

    loadItems(role, userId);
});

// ✅ Load Menu Items (Admin: Edit/Delete | User: Add to Order)
async function loadItems(role, userId) {
    const list = document.getElementById("menuList");
    try {
        const res = await fetch("/api/items", { headers: { Authorization: "Bearer " + token } });
        if (!res.ok) throw new Error("Failed to fetch items");

        const items = await res.json();
        list.innerHTML = "";

        const isAdmin = role === "ADMIN";
        items.forEach(item => {
            const div = document.createElement("div");
            div.classList.add("item-card");
            div.innerHTML = `
                <img src="${item.photo || 'https://via.placeholder.com/200'}" alt="${item.name}">
                <h4>${item.name}</h4>
                <p>${item.description || 'No description'}</p>
                <strong>₹${item.price}</strong>
                <div class="item-actions">
                    ${isAdmin ? `
                        <button class="editBtn" data-id="${item.id}">Edit</button>
                        <button class="deleteBtn" data-id="${item.id}">Delete</button>
                    ` : `
                        <button class="orderBtn" data-id="${item.id}" data-price="${item.price}">Add to Order</button>
                    `}
                </div>
            `;
            list.appendChild(div);
        });

        if (isAdmin) setupAdminActions();
        else setupUserOrderButtons();
    } catch (err) {
        console.error("Error loading items:", err);
    }
}

// ✅ Admin Actions (Edit/Delete)
function setupAdminActions() {
    document.querySelectorAll(".deleteBtn").forEach(btn => {
        btn.addEventListener("click", async e => {
            const id = e.target.dataset.id;
            if (confirm("Delete this item?")) {
                const res = await fetch(`/api/items/delete/${id}`, {
                    method: "DELETE",
                    headers: { Authorization: "Bearer " + token }
                });
                if (res.ok) loadItems("ADMIN", userId);
                else alert("Failed to delete item.");
            }
        });
    });

    document.querySelectorAll(".editBtn").forEach(btn => {
        btn.addEventListener("click", async e => {
            const id = e.target.dataset.id;
            const card = e.target.closest(".item-card");
            const newName = prompt("Enter name:", card.querySelector("h4").textContent);
            const newPrice = prompt("Enter price:", card.querySelector("strong").textContent.replace("₹",""));
            const newDesc = prompt("Enter description:", card.querySelector("p").textContent);
            const newPhoto = prompt("Enter photo URL:", card.querySelector("img").src);

            if (newName && newPrice) {
                const res = await fetch(`/api/items/update/${id}`, {
                    method: "PUT",
                    headers: { "Content-Type": "application/json", Authorization: "Bearer " + token },
                    body: JSON.stringify({ name: newName, price: newPrice, description: newDesc, photo: newPhoto })
                });
                if (res.ok) loadItems("ADMIN", userId);
                else alert("Failed to update item.");
            }
        });
    });
}

// ✅ User Order Buttons
function setupUserOrderButtons() {
    document.querySelectorAll(".orderBtn").forEach(btn => {
        btn.addEventListener("click", async e => {
            const itemId = e.target.dataset.id;
            const qty = prompt("Enter quantity:", "1");
            if (!qty || isNaN(qty) || qty <= 0) return alert("Invalid quantity!");
            if (!userId) return alert("User not logged in properly!");

            try {
                const res = await fetch(`/api/orders/place/${userId}`, {
                    method: "POST",
                    headers: { "Content-Type": "application/json", Authorization: "Bearer " + token },
                    body: JSON.stringify({ [itemId]: parseInt(qty) })
                });

                const result = await res.json(); // ✅ Parse backend response
                if (res.ok && result && result.id) {
                    alert(`Order #${result.id} placed successfully! Total: ₹${result.totalAmount}`);
                    loadOrders();
                } else {
                    alert("Failed to place order. Please try again.");
                }
            } catch (err) {
                console.error("Error placing order:", err);
                alert("Error placing order. Check console.");
            }
        });
    });
}

// ✅ Load Orders for User
async function loadOrders() {
    if (!userId) return;

    const orderList = document.getElementById("orderList");
    try {
        const res = await fetch(`/api/orders/user/${userId}`, { headers: { Authorization: "Bearer " + token } });
        if (!res.ok) throw new Error("Failed to fetch orders");

        const orders = await res.json();
        orderList.innerHTML = "";

        if (!orders.length) {
            orderList.innerHTML = "<p>No orders yet.</p>";
            return;
        }

        orders.forEach(order => {
            const div = document.createElement("div");
            div.classList.add("order-card");
            div.innerHTML = `
                <h4>Order #${order.id}</h4>
                <p>Date: ${new Date(order.orderDate).toLocaleString()}</p>
                <p>Total: ₹${order.totalAmount}</p>
                <ul>
                    ${order.items.map(i => `<li>${i.item.name} × ${i.quantity} = ₹${i.price}</li>`).join('')}
                </ul>
            `;
            orderList.appendChild(div);
        });
    } catch (err) {
        console.error("Error loading orders:", err);
    }
}

// ✅ Add Item Form (Admin Only)
const addItemForm = document.getElementById("addItemForm");
if (addItemForm) {
    addItemForm.addEventListener("submit", async e => {
        e.preventDefault();
        const data = {
            name: document.getElementById("itemName").value,
            price: document.getElementById("itemPrice").value,
            description: document.getElementById("itemDescription")?.value || "",
            photo: document.getElementById("itemPhoto")?.value || ""
        };
        const res = await fetch("/api/items/add", {
            method: "POST",
            headers: { "Content-Type": "application/json", Authorization: "Bearer " + token },
            body: JSON.stringify(data)
        });

        if (res.status === 403) {
            alert("Access Denied: Only Admins can add items.");
        } else if (res.ok) {
            alert("Item added successfully!");
            addItemForm.reset();
            loadItems("ADMIN", userId);
        } else {
            const err = await res.text();
            alert("Failed to add item: " + err);
        }
    });
}
