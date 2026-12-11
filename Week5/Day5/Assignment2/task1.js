// Create a product object with properties, a Date, undefined, and a method
const product = {
  id: 101,
  name: "Wireless Mouse",
  price: 799,
  inStock: true,
  tags: ["electronics", "accessories", "wireless"],
  createdOn: new Date("2026-03-01T10:00:00.000Z"),
  discount: undefined,
  getLabel() {
    return `${this.name} (₹${this.price})`;
  }
};

// Convert the object to a JSON string and print it
const jsonString = JSON.stringify(product);
console.log("Stringified JSON:", jsonString);

// Parse the JSON string back into a plain object and print it
const parsedProduct = JSON.parse(jsonString);
console.log("Parsed object:", parsedProduct);

/*
What happened to getLabel(), discount, and createdOn — and why:
1. getLabel(): Omitted during JSON.stringify() because JSON only supports data values,
   not functions/methods.
2. discount: Omitted during JSON.stringify() because object properties with a value of
   undefined are skipped in JSON objects (unlike in arrays, where undefined becomes null).
3. createdOn: Converted to an ISO 8601 string during JSON.stringify() because Date
   objects have a .toJSON() method that returns an ISO string; when JSON.parse() runs,
   it stays a string rather than automatically reviving into a Date instance.
*/