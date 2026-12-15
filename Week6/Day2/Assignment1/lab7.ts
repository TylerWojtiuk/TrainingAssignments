export {};

interface LibraryItem {
    id: number;
    title: string;
    author: string;
    copies: number;
    isbn?: string | undefined;
}

type NewItem = Omit<LibraryItem, "id">;
type ItemUpdate = Partial<NewItem>;
type ItemSummary = Pick<LibraryItem, "title" | "author">;
type CatalogRecord = Readonly<Required<LibraryItem>>;
type Loan = [itemId: number, borrower: string, days: number];

const inventory: LibraryItem[] = [];
let nextId = 1;

function addItem(item: NewItem): LibraryItem {
    const created: LibraryItem = {
        id: nextId++,
        title: item.title,
        author: item.author,
        copies: item.copies,
        isbn: item.isbn,
    };
    inventory.push(created);
    return created;
}

function updateItem(id: number, changes: ItemUpdate): LibraryItem | undefined {
    const index = inventory.findIndex((i) => i.id === id);
    if (index === -1) return undefined;

    const current = inventory[index];
    if (!current) return undefined;

    const updated: LibraryItem = {
        id: current.id,
        title: changes.title ?? current.title,
        author: changes.author ?? current.author,
        copies: changes.copies ?? current.copies,
        isbn: changes.isbn ?? current.isbn,
    };

    inventory[index] = updated;
    return inventory[index];
}

function toCatalogRecord(item: LibraryItem): CatalogRecord {
    return {
        id: item.id,
        title: item.title,
        author: item.author,
        copies: item.copies,
        isbn: item.isbn ?? "N/A",
    };
}

function getField<K extends keyof LibraryItem>(item: LibraryItem, key: K): LibraryItem[K] {
    return item[key];
}

function toSummary(item: LibraryItem): ItemSummary {
    return { title: item.title, author: item.author };
}

addItem({ title: "Clean Code", author: "Robert C. Martin", copies: 3, isbn: "9780132350884" });
addItem({ title: "Refactoring", author: "Martin Fowler", copies: 2 });

console.log("Inventory:");
for (const item of inventory) {
    const s = toSummary(item);
    console.log(`${item.id}. ${s.title} by ${s.author} (${getField(item, "copies")} copies)`);
}

const updated = updateItem(2, { copies: 5 });
console.log();
console.log(`Updated copies of "${updated?.title}": ${updated?.copies}`);

const loans: Loan[] = [
    [1, "Amit", 14],
    [2, "Priya", 7],
];
console.log();
console.log("Loans:");
for (const [itemId, borrower, days] of loans) {
    const title = inventory.find((i) => i.id === itemId)?.title;
    console.log(`${borrower} borrowed "${title}" for ${days} days`);
}

const secondItem = inventory[1];
if (secondItem) {
    const record = toCatalogRecord(secondItem);
    console.log();
    console.log(`Catalog Record: ${record.id} | ${record.title} | ISBN: ${record.isbn}`);
}
// record.copies = 10;
// Error: Cannot assign to 'copies' because it is a read-only property.