function addition(a, b) {
  return a + b;
}

function subtraction(a, b) {
  return a - b;
}

function multiplication(a, b) {
  return a * b;
}

function division(a, b) {
  if (b === 0) {
    throw new Error("Cannot divide by zero");
  }
  return a / b;
}

function calculator(a, b, operation) {
  return operation(a, b);
}

console.log(calculator(20, 10, addition));       // 30
console.log(calculator(20, 10, subtraction));    // 10
console.log(calculator(20, 10, multiplication)); // 200
console.log(calculator(20, 10, division));       // 2