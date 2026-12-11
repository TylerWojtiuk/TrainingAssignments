const stock = { pen: 10, book: 3, bag: 0 };

function checkStock(item, qty) {
  return new Promise((resolve, reject) => {
    // Simulate a 1-second asynchronous stock lookup
    setTimeout(() => {
      const available = stock[item] ?? 0;
      if (available >= qty) {
        resolve(`${qty} ${item}(s) available`);
      } else {
        reject(new Error(`Out of stock: ${item}`));
      }
    }, 1000);
  });
}

console.log("Checking stock...");

checkStock("pen", 4)
  .then((msg) => console.log("Success:", msg))
  .catch((err) => console.error("Failure:", err.message))
  .finally(() => console.log("Stock check complete"));

checkStock("book", 5)
  .then((msg) => console.log("Success:", msg))
  .catch((err) => console.error("Failure:", err.message))
  .finally(() => console.log("Stock check complete"));

checkStock("bag", 1)
  .then((msg) => console.log("Success:", msg))
  .catch((err) => console.error("Failure:", err.message))
  .finally(() => console.log("Stock check complete"));

/*
Why messages appear in this order:
"Checking stock..." runs synchronously first on the main call stack. Each checkStock()
call schedules a 1-second timer via setTimeout (Web/Node timer API) and returns a pending
Promise immediately. After ~1 second, the timer callbacks fire in registration order,
resolving or rejecting their Promises and running .then()/.catch() followed by .finally().
*/