public class Employee extends Person {
    private String designation;
    private double salary;

    public Employee(int id, String name, String designation, double salary, String email, String address) {
        super(id, name, email, address);
        this.designation = designation;
        this.salary = salary;
    }

    // Getters and Setters
    public String getDesignation() {
        return designation;
    }

    public double getSalary() {
        return salary;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    // Method Overloading: Adding an employee without address
    public static Employee createEmployee(int id, String name, String designation, double salary, String email) {
        return new Employee(id, name, designation, salary, email, "N/A");
    }

    // Overriding displayInfo method
    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("Designation: " + designation);
        System.out.println("Salary: " + salary);
    }
}
