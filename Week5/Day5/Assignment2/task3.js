const orderJSON = '{"orderId": 1042, "customer": {"name": "Ravi", "city": "Pune"},' +
  ' "items": [{"item": "Pen", "price": 20, "qty": 5},' +
  '           {"item": "Book", "price": 350, "qty": 2},' +
  '           {"item": "Bag", "price": 900, "qty": 1}]}';

// Parse incoming JSON string into a JavaScript object
const order = JSON.parse(orderJSON);

// Print customer's name and city
console.log(`Customer: ${order.customer.name}, City: ${order.customer.city}`);

// Format each line item using map() and a template literal
const itemLines = order.items.map(
  (entry) => `${entry.item} × ${entry.qty} = ₹${entry.price * entry.qty}`
);
itemLines.forEach((line) => console.log(line));

// Calculate order total using reduce()
const total = order.items.reduce(
  (sum, entry) => sum + entry.price * entry.qty,
  0
);
console.log(`Order Total: ₹${total}`);

// Add status: "PLACED" and print formatted JSON
order.status = "PLACED";
console.log(JSON.stringify(order, null, 2));