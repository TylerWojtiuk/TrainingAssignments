function delay(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}

function login(username) {
  return delay(500).then(() => {
    if (!username || !username.trim()) {
      return Promise.reject(new Error("Login failed: username is required."));
    }
    console.log("Step 1 complete: Logged in");
    return { id: 1, name: username.trim() };
  });
}

function getCart(user) {
  return delay(500).then(() => {
    console.log(`Step 2 complete: Loaded cart for ${user.name}`);
    return [
      { name: "Notebook", price: 120, qty: 2 },
      { name: "Marker", price: 45, qty: 1 }
    ];
  });
}

function placeOrder(cart) {
  return delay(500).then(() => {
    const itemCount = cart.reduce((sum, item) => sum + item.qty, 0);
    const total = cart.reduce((sum, item) => sum + item.price * item.qty, 0);
    console.log("Step 3 complete: Order placed");
    return `Receipt: ${itemCount} items, Total = ₹${total}`;
  });
}

function runCheckout(username) {
  console.log(`\n--- Starting checkout for "${username}" ---`);
  return login(username)
    .then((user) => getCart(user))
    .then((cart) => placeOrder(cart))
    .then((receipt) => {
      console.log(receipt);
    })
    .catch((err) => {
      // Skips getCart() and placeOrder() whenever login() rejects
      console.error("Checkout stopped:", err.message);
    });
}

// Run with a valid username, then with an empty string
runCheckout("Asha")
  .then(() => runCheckout(""));