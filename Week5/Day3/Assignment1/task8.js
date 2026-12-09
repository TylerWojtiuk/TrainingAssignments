// Task 8: Count Vowels
function countVowels(str) {
  const vowels = "aeiouAEIOU";
  let count = 0;

  for (const char of str) {
    if (vowels.includes(char)) {
      count++;
    }
  }
  return count;
}

const text = "JavaScript Assignment";
console.log("Vowel count:", countVowels(text));