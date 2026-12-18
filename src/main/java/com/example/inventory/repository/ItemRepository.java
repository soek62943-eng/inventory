package com.example.inventory.repository;

import com.example.inventory.model.Item;
import com.example.inventory.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Long> {
    List<Item> findByUserOrderByIdDesc(User user);
}