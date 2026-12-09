// Task 7: Array Operations
const numbers = [12, 5, 8, 21, 3];

// Sum of all elements
const sum = numbers.reduce((acc, curr) => acc + curr, 0);

// Largest element
const largest = Math.max(...numbers);

// New array containing only even numbers
const evenNumbers = numbers.filter((num) => num % 2 === 0);

console.log("Array:", numbers);
console.log("Sum:", sum);
console.log("Largest:", largest);
console.log("Even numbers:", evenNumbers);