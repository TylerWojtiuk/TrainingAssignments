export {};

interface Book {
    id: number;
    title: string;
    author: string;
    price: number;
}

// Create Partial utility type
type UpdateBook = Partial<Book>;

// Create original book object
const book: Book = {
    id: 1,
    title: "Coding",
    author: "Bobby Joe",
    price: 500,
};

// Create update object
const priceUpdate: UpdateBook = { price: 600 };

// Display updated details
const updatedBook: Book = { ...book, ...priceUpdate };
