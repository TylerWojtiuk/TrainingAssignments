// Task 4: Grade Calculator
const marks = 82;
let grade;

if (marks >= 90 && marks <= 100) {
  grade = "A";
} else if (marks >= 75 && marks <= 89) {
  grade = "B";
} else if (marks >= 50 && marks <= 74) {
  grade = "C";
} else {
  grade = "Fail";
}

console.log("Marks:", marks, "| Grade:", grade);