package org.example.uberclone.entity;






import jakarta.persistence.*;
import lombok.Data;
import org.example.uberclone.enums.Role;

@Entity
@Data
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true,nullable = false)
    private String email;


    @Column(unique = true, nullable = false, length = 10)
    private String mobile;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;


}
