package com.example.demo.repo;

import com.example.demo.model.User;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepo extends JpaRepository<User, Long> {
    List<User> findByNameContainingIgnoreCase(String name);
    boolean existsById(@NonNull Long id);
    Optional<User> findById(@NonNull Long id);

}
