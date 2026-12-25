package com.example.demo.service;

import com.example.demo.dto.UserReq;
import com.example.demo.dto.UserRes;
import com.example.demo.exception.UserNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("dev")
@Transactional
class UserServiceIntegrationTest {

    @Autowired
    private UserService userService;

    @Test
    void crudLifecycle_andFilterWork() {
        UserRes created = userService.create(new UserReq("  Kareem  ", "  kareem@zsc.com "));
        assertThat(created.id()).isNotNull();
        assertThat(created.name()).isEqualTo("Kareem");
        assertThat(created.email()).isEqualTo("kareem@zsc.com");

        List<UserRes> filtered = userService.findAll("kar");
        assertThat(filtered).hasSize(1);

        UserRes fetched = userService.findById(created.id());
        assertThat(fetched.email()).isEqualTo("kareem@zsc.com");

        UserRes updated = userService.update(created.id(), new UserReq("Kareem Ali", "kareem.ali@zsc.com"));
        assertThat(updated.name()).isEqualTo("Kareem Ali");

        userService.delete(created.id());
        assertThatThrownBy(() -> userService.findById(created.id()))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void duplicateEmail_throwsDataIntegrityViolation() {
        userService.create(new UserReq("Kareem", "dup@zsc.com"));

        assertThatThrownBy(() -> userService.create(new UserReq("Other", "dup@zsc.com")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}