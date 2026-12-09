// Task 5: Factorial of a Number
function factorial(n){
    let result = 1;
    for(i = 2; i <=n; i++){
        result *= i;
    }
    return result;
}

const number = 5;
console.log(`Factorial of ${number}:`, factorial(number));