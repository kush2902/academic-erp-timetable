package in.ac.iiitb.erp.entity;

import jakarta.persistence.*;

@Entity
public class Employee {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "first_name")
    private String firstName;
    @Column(name = "last_name")
    private String lastName;
    private String email;
    private String title;

    protected Employee() {}

    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
}
