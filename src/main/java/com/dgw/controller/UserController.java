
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
