package com.example.trainee_assignment.entRepo;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity,Integer> {

     Optional<UserEntity> findByUserName(String userName);

     Boolean existsByUserName(String userName );

     Boolean existsByPassword(String password);

     Boolean existsByPhoneNumber(String phoneNumber);

     Optional<UserEntity>  findUserEntitiesById(Integer id);
     @Transactional
     @Modifying
     @Query("UPDATE UserEntity u SET u.enabled =:isEnable WHERE u.id = :id")
     void updateStatus(Integer id, boolean isEnable);


}
