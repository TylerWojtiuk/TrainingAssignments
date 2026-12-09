// Task 1: Calculate Simple Interest
const p = 1000; 
const r = 5;         // R (in %)
const t = 2;         // T (in years)

// Formula: SI = (P * R * T) / 100
const simpleInterest = (p * r * t) / 100;
const totalAmount = p + simpleInterest;

console.log("Simple Interest:", simpleInterest);
console.log("Total Amount:", totalAmount);