// Task 9: Student Object
const student = {
  name: "Alex",
  rollNo: 101,
  marks: [85, 90, 78],
  getAverage() {
    const total = this.marks.reduce((sum, mark) => sum + mark, 0);
    return total / this.marks.length;
  }
};

console.log("Name:", student.name);
console.log("Roll No:", student.rollNo);
console.log("Marks:", student.marks);
console.log("Average:", student.getAverage());