package com.example.demo.controller;

import com.example.demo.dto.UserReq;
import com.example.demo.dto.UserRes;
import com.example.demo.exception.GlobalExceptionHandler;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import(GlobalExceptionHandler.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void createUser_returns201AndLocation() throws Exception {
        when(userService.create(any(UserReq.class)))
                .thenReturn(new UserRes(1L, "Kareem", "kareem@zsc.com"));

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Kareem","email":"kareem@zsc.com"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("kareem@zsc.com"));
    }

    @Test
    void listUsers_passesNameFilter() throws Exception {
        when(userService.findAll("Kareem"))
                .thenReturn(List.of(new UserRes(1L, "Kareem", "kareem@zsc.com")));

        mockMvc.perform(get("/api/users").param("name", "Kareem"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Kareem"));
    }

    @Test
    void getUserById_foundReturns200() throws Exception {
        when(userService.findById(1L))
                .thenReturn(new UserRes(1L, "Kareem", "kareem@zsc.com"));

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void updateUser_returns200() throws Exception {
        when(userService.update(eq(1L), any(UserReq.class)))
                .thenReturn(new UserRes(1L, "Kareem Updated", "kareem@zsc.com"));

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Kareem Updated","email":"kareem@zsc.com"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Kareem Updated"));
    }

    @Test
    void deleteUser_returns204() throws Exception {
        doNothing().when(userService).delete(1L);

        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getUserById_missingReturnsProblemDetail404() throws Exception {
        when(userService.findById(99L)).thenThrow(new UserNotFoundException(99L));

        mockMvc.perform(get("/api/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("User Not Found"))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void getUserById_invalidIdReturns400() throws Exception {
        mockMvc.perform(get("/api/users/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void createUser_duplicateEmailReturns409() throws Exception {
        when(userService.create(any(UserReq.class)))
                .thenThrow(new DataIntegrityViolationException(
                        "Unique index or primary key violation on email",
                        new RuntimeException("email already exists")
                ));

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Kareem","email":"kareem@zsc.com"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflict"))
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void deleteUser_missingReturns404() throws Exception {
        doThrow(new UserNotFoundException(99L)).when(userService).delete(99L);

        mockMvc.perform(delete("/api/users/99"))
                .andExpect(status().isNotFound());
    }
}