package in.ac.iiitb.erp.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "app_user")
public class AppUser {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String email;
    @Column(name = "google_sub")
    private String googleSub;
    @Enumerated(EnumType.STRING)
    private Role role;

    protected AppUser() {}

    public void linkGoogle(String sub) { this.googleSub = sub; }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getGoogleSub() { return googleSub; }
    public Role getRole() { return role; }
}
