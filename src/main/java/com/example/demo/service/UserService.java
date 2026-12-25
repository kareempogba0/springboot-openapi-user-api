package com.example.demo.service;

import com.example.demo.dto.UserReq;
import com.example.demo.dto.UserRes;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.model.User;
import com.example.demo.repo.UserRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepo userRepo;

    public UserService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    @Transactional
    public UserRes create(UserReq request) {
        User saved = userRepo.save(new User(request.name().trim(), request.email().trim()));
        return toResponse(saved);
    }

    public List<UserRes> findAll(String name) {
        List<User> users = (name == null || name.isBlank())
                ? userRepo.findAll()
                : userRepo.findByNameContainingIgnoreCase(name.trim());
        return users.stream().map(this::toResponse).toList();
    }

    public UserRes findById(Long id) {
        return toResponse(getEntity(id));
    }

    @Transactional
    public UserRes update(Long id, UserReq request) {
        User user = getEntity(id);
        user.setName(request.name().trim());
        user.setEmail(request.email().trim());
        User saved = userRepo.save(user);
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        if (!userRepo.existsById(id)) {
            throw new UserNotFoundException(id);
        }
        userRepo.deleteById(id);
    }

    private User getEntity(Long id) {
        return userRepo.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    private UserRes toResponse(User user) {
        return new UserRes(user.getId(), user.getName(), user.getEmail());
    }
}