const loadUsersBtn = document.getElementById("loadUsersBtn");
const resultDiv = document.getElementById("result");

function loadUsers() {
  // Show loading indicator and clear previous content
  resultDiv.textContent = "Loading...";

  fetch("https://jsonplaceholder.typicode.com/users")
    .then((response) => {
      if (!response.ok) {
        throw new Error(`HTTP error: ${response.status}`);
      }
      return response.json();
    })
    .then((users) => {
      resultDiv.textContent = "";
      console.log("Loaded users:", users);

      // Build DOM elements safely using createElement and textContent
      users.forEach((user) => {
        const card = document.createElement("div");
        card.style.border = "1px solid #ccc";
        card.style.padding = "8px";
        card.style.margin = "8px 0";

        const nameEl = document.createElement("p");
        nameEl.textContent = `Name: ${user.name}`;

        const emailEl = document.createElement("p");
        emailEl.textContent = `Email: ${user.email}`;

        const cityEl = document.createElement("p");
        cityEl.textContent = `City: ${user.address.city}`;

        card.append(nameEl, emailEl, cityEl);
        resultDiv.appendChild(card);
      });
    })
    .catch((err) => {
      console.error("Failed to load users:", err);
      resultDiv.textContent = `Error loading users: ${err.message}`;
    });
}

loadUsersBtn.addEventListener("click", loadUsers);