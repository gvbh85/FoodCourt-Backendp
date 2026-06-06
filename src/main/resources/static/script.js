// ==================== HELPER: Decode JWT ====================
function parseJwt(token) {
  try {
    return JSON.parse(atob(token.split(".")[1]));
  } catch (e) {
    return null;
  }
}

// ==================== USER REGISTER ====================
const userRegisterForm = document.getElementById("userRegisterForm");

if (userRegisterForm) {

  const regUsername = document.getElementById("regUsername");
  const regEmail = document.getElementById("email");
  const regPassword = document.getElementById("regPassword");

  userRegisterForm.addEventListener("submit", async (e) => {

    e.preventDefault();

    const data = {
      username: regUsername.value,
      email: regEmail.value,
      password: regPassword.value
    };

    const res = await fetch("/api/auth/register", {

      method: "POST",

      headers: {
        "Content-Type": "application/json"
      },

      body: JSON.stringify(data)

    });

    if (res.ok) {

      alert("User registered successfully!");

      window.location.href = "user-login.html";

    } else {

      alert("Registration failed!");

    }

  });

}

// ==================== USER LOGIN ====================
const userLoginForm = document.getElementById("userLoginForm");
if (userLoginForm) {
  userLoginForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    const data = {
      username: username.value,
      password: password.value,
    };
    const res = await fetch("/api/auth/login", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(data),
    });
    const result = await res.json();
    if (res.ok && result.token) {
      const payload = parseJwt(result.token);
      if (payload.role === "USER") {
        localStorage.setItem("token", result.token);
        window.location.href = "user-dashboard.html";
      } else {
        alert("Access denied! This login is for users only.");
      }
    } else {
      alert("Invalid credentials!");
    }
  });
}

// ==================== ADMIN LOGIN ====================
const adminLoginForm = document.getElementById("adminLoginForm");

if (adminLoginForm) {

  adminLoginForm.addEventListener("submit", async (e) => {

    e.preventDefault();

    const data = {
      username: document.getElementById("adminUsername").value,
      password: document.getElementById("adminPassword").value
    };

    try {

      const res = await fetch("/api/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data)
      });

      if (res.ok) {

        const result = await res.json();
        const payload = parseJwt(result.token);

        if (payload.role === "ADMIN") {

          localStorage.setItem("token", result.token);
          window.location.href = "admin-dashboard.html";

        } else {

          alert("Access denied! Admin only!");

        }

      } else {

        const msg = await res.text();
        alert(msg);

      }

    } catch (error) {

      console.error("Login error:", error);
      alert("Server error!");

    }

  });

}
// ==================== COMMON DASHBOARD LOGIC ====================
const token = localStorage.getItem("token");
if (document.getElementById("logoutBtn")) {
  document.getElementById("logoutBtn").addEventListener("click", () => {
    localStorage.removeItem("token");
    localStorage.removeItem("cart");
    window.location.href = "user-login.html";
  });
}

// ==================== LOAD MENU ITEMS ====================
async function loadMenu() {
  const list = document.getElementById("menuList");

  if (!list) return;

  try {
    const res = await fetch("/api/items");

    const items = await res.json();

    console.log("Loaded items:", items); // DEBUG

    list.innerHTML = "";

    if (items.length === 0) {
      list.innerHTML = "<p>No items available</p>";
      return;
    }

    const token = localStorage.getItem("token");
    const payload = token ? parseJwt(token) : null;
    const isAdmin = payload && payload.role === "ADMIN";

    items.forEach((item) => {
      const div = document.createElement("div");
      div.classList.add("item-card");

      div.innerHTML = `
        <img src="${item.photo || "https://via.placeholder.com/200"}">
        <h4>${item.name}</h4>
        <p>${item.description || ""}</p>
        <strong>₹${item.price}</strong>
        ${
			isAdmin
			  ? `
			    <button class="updateBtn" data-id="${item.id}">Update</button>
			    <button class="deleteBtn" data-id="${item.id}">Delete</button>`
            : `<button class="orderBtn" data-id="${item.id}" data-price="${item.price}">Add to Cart</button>`
        }
      `;

      list.appendChild(div);
    });

	if (isAdmin) {
	  setupDeleteButtons();
	  function setupUpdateButtons() {
	    document.querySelectorAll(".updateBtn").forEach((btn) => {
	      btn.addEventListener("click", () => {

	        const card = btn.closest(".item-card");

	        const id = btn.dataset.id;
	        const name = card.querySelector("h4").textContent;
	        const price = card.querySelector("strong").textContent.replace("₹", "").trim();
	        const description = card.querySelector("p").textContent;
	        const photo = card.querySelector("img").getAttribute("src");

	        // ✅ Fill form fields
	        document.getElementById("itemName").value = name;
	        document.getElementById("itemPrice").value = price;
	        document.getElementById("itemDescription").value = description;
	        document.getElementById("itemPhoto").value = photo;

	        // ✅ Store ID for update
	        addItemForm.dataset.editId = id;

	        // ✅ Change button text (optional UI)
	        const submitBtn = addItemForm.querySelector("button");
	        if (submitBtn) submitBtn.textContent = "Update Item";

	        alert("✏️ Edit details and click Update Item");

	        window.scrollTo({ top: 0, behavior: "smooth" });
	      });
	    });
	  }
	  setupUpdateButtons();   // ✅ ADD THIS
	} else {
      setupAddToCartButtons();
    }

  } catch (error) {
    console.error("Error loading menu:", error);
  }
}

// ==================== ADMIN ADD ITEM ====================
const addItemForm = document.getElementById("addItemForm");

if (addItemForm) {
  addItemForm.addEventListener("submit", async (e) => {
    e.preventDefault();

    const item = {
      name: document.getElementById("itemName").value,
      price: parseFloat(document.getElementById("itemPrice").value), // ✅ FIX (important)
      description: document.getElementById("itemDescription").value,
      photo: document.getElementById("itemPhoto").value,
    };

    const token = localStorage.getItem("token");

    const editId = addItemForm.dataset.editId;

    const url = editId
      ? `/api/items/update/${editId}`
      : "/api/items/add";

    const method = editId ? "PUT" : "POST";

    console.log("Sending item:", item);
    console.log("Mode:", editId ? "UPDATE" : "ADD");

    try {
      const res = await fetch(url, {
        method: method,
        headers: {
          "Content-Type": "application/json",
          Authorization: "Bearer " + token,
        },
        body: JSON.stringify(item),
      });

      console.log("Response status:", res.status);

      if (res.ok) {
        alert(editId ? "✅ Item updated successfully!" : "✅ Item added successfully!");

        addItemForm.reset();

        // ✅ Clear edit mode
        delete addItemForm.dataset.editId;

        // ✅ Reset button text
        const btn = addItemForm.querySelector("button");
        if (btn) btn.textContent = "Add Item";

        loadMenu();

      } else {
        const msg = await res.text();
        console.error("Error:", msg);
        alert("❌ Failed: " + msg);
      }

    } catch (err) {
      console.error("Fetch error:", err);
      alert("❌ Something went wrong!");
    }
  });
}
// ==================== ADMIN DELETE ITEM ====================
function setupDeleteButtons() {
  document.querySelectorAll(".deleteBtn").forEach((btn) => {
    btn.addEventListener("click", async () => {
      const id = btn.dataset.id;
      const res = await fetch(`/api/items/delete/${id}`, {
        method: "DELETE",
        headers: { Authorization: "Bearer " + token },
      });
      if (res.ok) {
        alert("Item deleted!");
        loadMenu();
      } else {
        alert("Failed to delete!");
      }
    });
  });
}

// ==================== USER CART FUNCTIONALITY ====================
let cart = JSON.parse(localStorage.getItem("cart")) || [];

function updateCartCount() {
  const el = document.getElementById("cartCount");

  const total = cart.reduce((sum, item) => sum + item.quantity, 0);

  if (el) el.textContent = total;
}
function setupAddToCartButtons() {
  document.querySelectorAll(".orderBtn").forEach((btn) => {
    btn.addEventListener("click", (e) => {
      const itemId = e.target.dataset.id;
      const price = parseFloat(e.target.dataset.price);
      const name = e.target.closest(".item-card").querySelector("h4").textContent;

      const existing = cart.find((i) => i.id == itemId);
      if (existing) existing.quantity += 1;
      else cart.push({ id: Number(itemId), name, price, quantity: 1 });

      localStorage.setItem("cart", JSON.stringify(cart));
      updateCartCount();
      alert(`${name} added to cart!`);
    });
  });
}

// ==================== PLACE ORDER & REDIRECT ====================
const placeOrderBtn = document.getElementById("placeOrderBtn");
if (placeOrderBtn) {
  placeOrderBtn.addEventListener("click", async () => {
    if (!token) { alert("Please log in first!"); return; }
    if (cart.length === 0) { alert("Your cart is empty!"); return; }

    const payload = parseJwt(token);
    const orderMap = {};
    cart.forEach(item => orderMap[item.id] = item.quantity);

    try {
      const res = await fetch(`/api/orders/place/${payload.id}`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: "Bearer " + token,
        },
        body: JSON.stringify(orderMap),
      });

      if (res.ok) {
        const result = await res.json();
		// save ordered items
		const orderedItems = [...cart];

		localStorage.setItem("orderedItems", JSON.stringify(orderedItems));

		localStorage.setItem("lastOrder", JSON.stringify(result));

		localStorage.removeItem("cart");
		cart = [];
        updateCartCount();
        window.location.href = "order-success.html";
      } else {
        const msg = await res.text();
        alert("Failed to place order: " + msg);
      }
    } catch (err) {
      console.error("Order error:", err);
      alert("Something went wrong while placing the order!");
    }
  });
}

// ==================== DISPLAY ORDER SUCCESS ====================
document.addEventListener("DOMContentLoaded", () => {

  updateCartCount();
  loadMenu();

  const successBox = document.querySelector(".success-box");

  if (successBox) {

    const order = JSON.parse(localStorage.getItem("lastOrder"));
    const items = JSON.parse(localStorage.getItem("orderedItems")) || [];

    if (!order) return;

    const meta = document.createElement("div");

    meta.innerHTML = `
      <p>Order ID: <strong>${order.orderId}</strong></p>
      <p>Total: <strong>₹${order.totalAmount}</strong></p>
      <p>Date: <strong>${new Date(order.orderDate).toLocaleString()}</strong></p>
    `;

    successBox.appendChild(meta);

    const tableBody = document.querySelector("#itemsTable tbody");

	if (items.length === 0) {
	  const row = document.createElement("tr");
	  row.innerHTML = `<td colspan="3">No items found</td>`;
	  tableBody.appendChild(row);
  } else {

    items.forEach(item => {

      const row = document.createElement("tr");

      row.innerHTML = `
        <td>${item.name}</td>
        <td>${item.quantity}</td>
        <td>₹${item.price}</td>
      `;

      tableBody.appendChild(row);

    });

  }

    }   // <-- MISSING BRACKET (add this)

  });