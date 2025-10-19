package com.example.sda.myleaf.myleaf.controller;

import com.example.sda.myleaf.myleaf.entity.User;
import com.example.sda.myleaf.myleaf.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class UserController {
    @Autowired
    private UserService userService;

    // 1. Home page
    //Shko dhe ngarko skedarin index.html nga dosja src/main/resources/templates/
    @GetMapping("/")
    public String home() {
        return "index";
    }

    // 2. List users
    @GetMapping("/users")
    //Parametri Model model përdoret për t’i dërguar të dhëna HTML-it.
    //Model është një objekt që mban të dhënat që
    // duam t’ia dërgojmë faqes HTML (Thymeleaf)
    public String listUsers(Model model) {
        //Me këtë rresht ti po shton një atribut në model që quhet "users".
        model.addAttribute("users", userService.findAll());//userService.findAll() është thirrja që merr të gjithë përdoruesit nga databaza.
        return "users";
        //“Pasi të kem shtuar të dhënat në model, rendero faqen HTML që quhet users.html.”
        //return "users"; → kërkon skedarin src/main/resources/templates/users.html
    }

    // 3. View user details
    @GetMapping("/users/{id}")
    public String viewUser(@PathVariable Long id, Model model) {
        model.addAttribute("user", userService.findById(id));
        return "user-details";
    }

    // 4. Show form for new user
    @GetMapping("/users/new")
    public String showCreateForm(Model model) {
        model.addAttribute("user", new User());
        return "user-form";
    }

    // 5. Save new user
    @PostMapping("/users")
    public String saveUser(@ModelAttribute("user") User user) {
        userService.save(user);
        return "redirect:/users";
    }

    @GetMapping("/users/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        User user = userService.getUserById(id);
        model.addAttribute("user", user);
        return "edit-user"; // faqja edit-user.html
    }

    @PostMapping("/users/update")
    public String updateUser(@ModelAttribute("user") User user) {
        userService.updateUser(user);
        return "redirect:/users";
    }

    // 8. Delete user
    @GetMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        userService.delete(id);
        return "redirect:/users";
    }

    // 9. Search user by name (bonus)
    @GetMapping("/users/search")
    public String searchUser(@RequestParam String name, Model model) {
        List<User> result = userService.findAll().stream()
                .filter(u -> u.getFirstName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
        model.addAttribute("users", result);
        return "users";
    }

    // 10. Static about page
    @GetMapping("/about")
    public String about() {
        return "about";
    }

    // --- Register ---
    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        return "register"; // register.html
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") User user, Model model) {
        try {
            userService.registerUser(user);
            model.addAttribute("message", "Registration successful! Please login.");
            return "login";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }

    // --- Login ---
    @GetMapping("/login")
    public String showLoginForm(Model model) {
        model.addAttribute("user", new User());
        return "login";
    }

    @PostMapping("/login")
    public String loginUser(@ModelAttribute("user") User user, Model model) {
        try {
            User loggedUser = userService.loginUser(user.getEmail(), user.getPassword());
            model.addAttribute("loggedUser", loggedUser);
            return "welcome"; // welcome.html për përdoruesin e loguar
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "login";
        }
    }
}