package com.example.demo.controller;

import com.example.demo.api.UsersApi;
import com.example.demo.dto.UserReq;
import com.example.demo.dto.UserRes;
import com.example.demo.model.CreateUserRequest;
import com.example.demo.model.UserResponse;
import com.example.demo.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
public class UserController implements UsersApi {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Override
    public ResponseEntity<UserResponse> createUser(CreateUserRequest createUserRequest) {
        logger.debug("Creating user with email={}", createUserRequest.getEmail());
        UserReq req = new UserReq(createUserRequest.getName(), createUserRequest.getEmail());
        UserRes created = userService.create(req);
        logger.info("Created user id={}", created.id());

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(toUserResponse(created));
    }

    @Override
    public ResponseEntity<List<UserResponse>> listUsers(String name) {
        logger.debug("Listing users with nameFilter={}", name);
        List<UserResponse> body = userService.findAll(name).stream()
                .map(this::toUserResponse)
                .toList();
        return ResponseEntity.ok(body);
    }

    @Override
    public ResponseEntity<UserResponse> getUserById(Long id) {
        logger.debug("Fetching user id={}", id);
        UserRes user = userService.findById(id);
        return ResponseEntity.ok(toUserResponse(user));
    }

    @Override
    public ResponseEntity<UserResponse> updateUser(Long id, CreateUserRequest createUserRequest) {
        logger.debug("Updating user id={} with email={}", id, createUserRequest.getEmail());
        UserReq req = new UserReq(createUserRequest.getName(), createUserRequest.getEmail());
        UserRes updated = userService.update(id, req);
        logger.info("Updated user id={}", updated.id());
        return ResponseEntity.ok(toUserResponse(updated));
    }

    @Override
    public ResponseEntity<Void> deleteUser(Long id) {
        logger.info("Deleting user id={}", id);
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private UserResponse toUserResponse(UserRes res) {
        UserResponse response = new UserResponse();
        response.setId(res.id());
        response.setName(res.name());
        response.setEmail(res.email());
        return response;
    }
}