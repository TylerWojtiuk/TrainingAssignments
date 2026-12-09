// Task 10: Employee and PermanentEmployee – Implement Inheritance
class Employee {
  constructor(name, id, salary) {
    this.name = name;
    this.id = id;
    this.salary = salary;
  }

  displayDetails() {
    console.log(`ID: ${this.id} | Name: ${this.name} | Salary: ${this.salary}`);
  }
}

class PermanentEmployee extends Employee {
  constructor(name, id, salary, bonus) {
    super(name, id, salary);
    this.bonus = bonus;
  }

  displayDetails() {
    const totalSalary = this.salary + this.bonus;
    console.log(
      `ID: ${this.id} | Name: ${this.name} | Salary: ${this.salary} | Bonus: ${this.bonus} | Total Salary: ${totalSalary}`
    );
  }
}

const emp1 = new Employee("Sam", 1, 40000);
const emp2 = new PermanentEmployee("Priya", 2, 55000, 10000);

emp1.displayDetails();
emp2.displayDetails();