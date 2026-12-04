package in.ac.iiitb.erp.entity;

import jakarta.persistence.*;

@Entity
public class Specialisation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String code;
    private String name;
    private String description;

    protected Specialisation() {}

    public String getName() { return name; }
}
