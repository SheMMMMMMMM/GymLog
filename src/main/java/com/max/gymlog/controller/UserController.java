package com.max.gymlog.controller;

import com.max.gymlog.dto.RegisterRequest;
import com.max.gymlog.dto.user.UpdateUserRequest;
import com.max.gymlog.dto.user.UserResponse;
import com.max.gymlog.entity.User;
import com.max.gymlog.exception.AccessForbiddenException;
import com.max.gymlog.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController // це точка входу HTTP-запитів у backend.
@RequestMapping("/api/users")
@RequiredArgsConstructor // Створює конструктор для всіх final-полів
public class UserController {
    public final UserService userService;

    private Long getCurrentUserId(HttpServletRequest request) {
        Object userId = request.getAttribute("authenticatedUserId");
        if (userId instanceof Long longUserId) {
            return longUserId;
        }
        throw new AccessForbiddenException("Access denied");
    }

    private User getCurrentUser(HttpServletRequest request) {
        return userService.getById(getCurrentUserId(request));
    }

    private void ensureSelf(Long id, HttpServletRequest request) {
        if (!getCurrentUserId(request).equals(id)) {
            throw new AccessForbiddenException("You can access only your profile");
        }
    }

    // GET ALL
    @GetMapping()
    public List<UserResponse> getAllUsers(HttpServletRequest request) {
        User currentUser = getCurrentUser(request);
        List<UserResponse> userResponses = new ArrayList<>();
        userResponses.add(new UserResponse(currentUser.getId(), currentUser.getUsername(), currentUser.getEmail()));
        return userResponses;
    }

    @GetMapping("/me")
    public UserResponse getCurrentUserProfile(HttpServletRequest request) {
        User currentUser = getCurrentUser(request);
        return new UserResponse(currentUser.getId(), currentUser.getUsername(), currentUser.getEmail());
    }

    // CRUD

    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED) // треба показати статус 201 шо це створення
    public UserResponse createUser(@Valid @RequestBody RegisterRequest req) {
        User user = userService.create(req);
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail());
    }

    // get by ID
    @GetMapping("/{id}")
    public UserResponse getUser(@PathVariable Long id, HttpServletRequest request) {
        ensureSelf(id, request);
        User user = userService.getById(id);
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail());
    }
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public UserResponse updateById(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest req, HttpServletRequest request) {
        ensureSelf(id, request);
        User user = userService.updateById(id, req);
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail());
    }

    @PutMapping("/me")
    @ResponseStatus(HttpStatus.OK)
    public UserResponse updateCurrentUser(@Valid @RequestBody UpdateUserRequest req, HttpServletRequest request) {
        User currentUser = getCurrentUser(request);
        User user = userService.updateById(currentUser.getId(), req);
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail());
    }
    // DELETE BY ID
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUserById(@PathVariable Long id, HttpServletRequest request) {
        ensureSelf(id, request);
        userService.deleteById(id);
    }

    @DeleteMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCurrentUser(HttpServletRequest request) {
        User currentUser = getCurrentUser(request);
        userService.deleteById(currentUser.getId());
    }


}
