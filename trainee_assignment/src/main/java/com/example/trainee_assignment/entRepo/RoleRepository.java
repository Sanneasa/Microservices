package com.example.trainee_assignment.entRepo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;



public interface RoleRepository extends JpaRepository<RoleEntity,Integer> {

    @Query("""
    SELECT r FROM RoleEntity AS r
    WHERE r.name = "USER"
    """)
     RoleEntity findRoleUser();

    @Query(
            """
    SELECT r FROM RoleEntity AS r
    WHERE r.name = "ADMIN"
    """
    )
    RoleEntity findRoleAdmin();

}
