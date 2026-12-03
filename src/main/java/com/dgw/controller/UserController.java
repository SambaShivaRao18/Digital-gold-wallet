
package com.dgw.controller;

import com.dgw.dto.request.UserRequest;
import com.dgw.dto.response.UserResponse;
import com.dgw.exception.InvalidRequestException;
import com.dgw.exception.ResourceNotFoundException;
import com.dgw.service.UserService;
import com.dgw.util.PaginationUtil;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String listUsers(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model
    ) {

        Pageable pageable = PaginationUtil.createPageable(
                page,
                size,
                "userId"
        );

        Page<UserResponse> users =
                userService.searchUsers(keyword, pageable);

        model.addAttribute("usersPage", users);
        model.addAttribute("keyword", keyword);
        model.addAttribute("pageSize", pageable.getPageSize());

        return "user/users";
    }

    @GetMapping("/{id}")
    public String userDetails(
            @PathVariable Integer id,
            Model model
    ) {

        model.addAttribute("user", userService.getUserById(id));

        return "user/user-details";
    }

    @GetMapping("/new")
    public String newUserForm(Model model) {

        model.addAttribute("userRequest", new UserRequest());
        model.addAttribute("formTitle", "Add User");
        model.addAttribute("formAction", "/users");

        return "user/user-form";
    }

    @PostMapping
    public String createUser(
            @Valid @ModelAttribute("userRequest") UserRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {

        if (bindingResult.hasErrors()) {

            model.addAttribute("formTitle", "Add User");
            model.addAttribute("formAction", "/users");

            return "user/user-form";
        }

        userService.createUser(request);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "User created successfully"
        );

        return "redirect:/users";
    }

    @GetMapping("/{id}/edit")
    public String editUserForm(
            @PathVariable Integer id,
            Model model
    ) {

        UserResponse user = userService.getUserById(id);

        UserRequest request = new UserRequest();

        request.setName(user.getName());
        request.setEmail(user.getEmail());
        request.setStreet(user.getStreet());
        request.setCity(user.getCity());
        request.setState(user.getState());
        request.setPostalCode(user.getPostalCode());
        request.setCountry(user.getCountry());

        model.addAttribute("userRequest", request);
        model.addAttribute("userId", id);
        model.addAttribute("formTitle", "Update User");
        model.addAttribute("formAction", "/users/" + id);

        return "user/user-form";
    }

    @PostMapping("/{id}")
    public String updateUser(
            @PathVariable Integer id,
            @Valid @ModelAttribute("userRequest") UserRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {

        if (bindingResult.hasErrors()) {

            model.addAttribute("userId", id);
            model.addAttribute("formTitle", "Update User");
            model.addAttribute("formAction", "/users/" + id);

            return "user/user-form";
        }

        userService.updateUser(id, request);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "User updated successfully"
        );

        return "redirect:/users";
    }

    @ExceptionHandler({
            ResourceNotFoundException.class,
            InvalidRequestException.class
    })
    public String handleUserPageErrors(
            RuntimeException ex,
            RedirectAttributes redirectAttributes
    ) {

        redirectAttributes.addFlashAttribute(
                "errorMessage",
                ex.getMessage()
        );

        return "redirect:/users";
    }
}
