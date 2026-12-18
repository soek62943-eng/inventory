package com.example.inventory.controller;

import com.example.inventory.model.Item;
import com.example.inventory.model.User;
import com.example.inventory.repository.ItemRepository;
import com.example.inventory.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
public class InventoryController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ItemRepository itemRepository;

    @GetMapping("/")
    public String home(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", currentUser);
        model.addAttribute("items", itemRepository.findByUserOrderByIdDesc(currentUser));
        model.addAttribute("newItem", new Item());
        return "index";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
                        HttpSession session, Model model) {
        Optional<User> userOpt = userRepository.findByEmail(email.trim().toLowerCase());
        if (userOpt.isPresent() && userOpt.get().getPassword().equals(password)) {
            session.setAttribute("user", userOpt.get());
            return "redirect:/";
        }
        model.addAttribute("error", "Invalid email or password.");
        return "login";
    }

    @PostMapping("/register")
    public String register(@RequestParam String email, @RequestParam String password,
                           HttpSession session, Model model) {
        String cleanEmail = email.trim().toLowerCase();
        if (userRepository.findByEmail(cleanEmail).isPresent()) {
            model.addAttribute("error", "Email is already registered. Please login.");
            return "login";
        }
        User newUser = new User(cleanEmail, password);
        userRepository.save(newUser);
        session.setAttribute("user", newUser);
        return "redirect:/";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    @PostMapping("/items/add")
    public String addItem(@ModelAttribute Item item, HttpSession session) {
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return "redirect:/login";
        }
        item.setUser(currentUser);
        itemRepository.save(item);
        return "redirect:/";
    }

    @PostMapping("/items/delete/{id}")
    public String deleteItem(@PathVariable Long id, HttpSession session) {
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return "redirect:/login";
        }
        Optional<Item> itemOpt = itemRepository.findById(id);
        if (itemOpt.isPresent() && itemOpt.get().getUser().getId().equals(currentUser.getId())) {
            itemRepository.deleteById(id);
        }
        return "redirect:/";
    }
}