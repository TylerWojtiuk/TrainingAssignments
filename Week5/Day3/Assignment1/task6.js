// Task 6: Reverse a String
function reverseString(str) {
  return str.split("").reverse().join("");
}

const inputStr = "goodbye";
console.log("Reversed string:", reverseString(inputStr));