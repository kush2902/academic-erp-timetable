package in.ac.iiitb.erp.entity;

import jakarta.persistence.*;

@Entity
public class Domain {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String program;
    private int batch;

    protected Domain() {}

    public String getProgram() { return program; }
    public int getBatch() { return batch; }
}
