package com.mislbd.sprint.repository;


import com.mislbd.sprint.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> , JpaSpecificationExecutor<UserEntity> {

    Optional<UserEntity> findByUserName(String userName);

    boolean existsByUserName(String userName);


}