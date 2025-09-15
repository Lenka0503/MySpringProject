package ru.aston.myspringproject.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.aston.myspringproject.entity.User;


public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);
}
