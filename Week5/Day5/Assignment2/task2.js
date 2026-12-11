function isValidJSON(text) {
  try {
    JSON.parse(text);
    return true;
  } catch (err) {
    // Print the error message when parsing fails
    console.error("Invalid JSON error:", err.message);
    return false;
  }
}

// Valid JSON object string
console.log('Test 1:', isValidJSON('{"name": "Asha", "age": 25}'));

// Breaks rule: JSON strings and property names must use double quotes ("), not single quotes (')
console.log('Test 2:', isValidJSON("{'name': 'Asha'}"));

// Breaks rule: Trailing commas after the last element/property are not allowed in JSON
console.log('Test 3:', isValidJSON('{"name": "Asha", "age": 25,}'));

// Valid JSON array string
console.log('Test 4:', isValidJSON('[1, 2, 3]'));

// Breaks rule: Property names (keys) in a JSON object must be double-quoted strings
console.log('Test 5:', isValidJSON('{name: "Asha"}'));