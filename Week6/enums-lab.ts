export {};

// Task 1
enum Direction {
  Up,
  Down,
  Left,
  Right,
}

console.log("1.", Direction.Up, Direction.Down, Direction.Left, Direction.Right);

// Task 2
enum Priority {
  Low = 1,
  Medium,
  High,
}

enum HttpStatus {
  OK = 200,
  NotFound = 404,
  ServerError = 500,
}

console.log("2.", Priority.Low, Priority.Medium, Priority.High, "|", HttpStatus.NotFound);

// Task 3
console.log("3.", Direction[2]);
console.log("3. Saved value 3 means:", Priority[3]);

// Task 4
function isUrgent(priority: Priority): boolean {
  return priority >= Priority.High;
}

console.log("4.", isUrgent(Priority.Low), isUrgent(Priority.High));
// isUrgent("High"); // Error: Argument of type '"High"' is not assignable to parameter of type 'Priority'.

// Task 5
enum OrderStatus {
  Pending = "PENDING",
  Shipped = "SHIPPED",
  Delivered = "DELIVERED",
}

let status: OrderStatus = OrderStatus.Pending;
status = OrderStatus.Shipped;
console.log("5.", status);
// status = "SHIPPED"; // Error: Type '"SHIPPED"' is not assignable to type 'OrderStatus'.

// Task 6
function getMessage(s: OrderStatus): string {
  switch (s) {
    case OrderStatus.Pending:
      return "Your order is being prepared";
    case OrderStatus.Shipped:
      return "Your order is on the way";
    case OrderStatus.Delivered:
      return "Your order has arrived";
  }
}

console.log("6.", getMessage(OrderStatus.Shipped));

// Task 7
console.log("7.", Object.values(OrderStatus));
console.log("7.", Object.keys(Direction));
console.log("7.", Object.keys(Direction).filter((key) => isNaN(Number(key))));

// Task 8
function toOrderStatus(input: string): OrderStatus | undefined {
  const values = Object.values(OrderStatus);
  return values.includes(input as OrderStatus) ? (input as OrderStatus) : undefined;
}

console.log("8.", toOrderStatus("DELIVERED"), toOrderStatus("LOST"));

/*
Think about it:
Choose a numeric enum when values represent ordered/comparable levels or compact numeric codes
(like Priority or HttpStatus) and you want numeric comparisons or reverse mapping from numbers.
Choose a string enum when readability in logs, JSON/API payloads, and debugging matters most,
because serialized values stay meaningful strings (like "SHIPPED") instead of opaque numbers.
*/