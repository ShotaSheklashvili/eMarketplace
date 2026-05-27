package org.mziuri.controller;

import org.mziuri.entity.Item;
import org.mziuri.repository.ItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/market")
public class MarketController {

    @Autowired
    private ItemRepository itemRepository;

    private static final String UPLOAD_DIR = "uploads/";


    @GetMapping
    public String getIndexPage(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<Item> itemPage = itemRepository.findAllByOrderBySubmittionTimeDesc(PageRequest.of(page, 6));
        model.addAttribute("items", itemPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", itemPage.getTotalPages());
        model.addAttribute("totalItems", itemPage.getTotalElements());
        return "index";
    }


    @GetMapping("/new")
    public String getNewItemPage() {
        return "new-item";
    }


    @PostMapping("/new")
    public String createNewItem(
            @RequestParam("name") String name,
            @RequestParam("price") Double price,
            @RequestParam("description") String description,
            @RequestParam("photo") MultipartFile photo
    ) {
        try {
            Item item = new Item();
            item.setName(name);
            item.setPrice(price);
            item.setDescription(description);
            item.setSubmittionTime(LocalDateTime.now());


            if (!photo.isEmpty()) {

                Path uploadPath = Paths.get(UPLOAD_DIR);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }


                String fileName = System.currentTimeMillis() + "_" + photo.getOriginalFilename();
                Path filePath = uploadPath.resolve(fileName);

                Files.copy(photo.getInputStream(), filePath);


                item.setPhotoUrl("/uploads/" + fileName);
            }


            itemRepository.save(item);

        } catch (IOException e) {
            e.printStackTrace();
        }

        return "redirect:/market";
    }


    @GetMapping("/item/{id}")
    public String getItemPage(@PathVariable Long id, Model model) {
        Item item = itemRepository.findById(id).orElse(null);
        if (item == null) {
            return "redirect:/market";
        }
        model.addAttribute("item", item);
        return "item";
    }
}