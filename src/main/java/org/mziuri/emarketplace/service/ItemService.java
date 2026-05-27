package org.mziuri.service;

import org.mziuri.dto.ItemRequestDto;
import org.mziuri.entity.Item;
import org.mziuri.repository.ItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;

@Service
public class ItemService {

    @Autowired
    private ItemRepository itemRepository;

    private final String UPLOAD_DIR = "uploads/";

    public Page<Item> getItems(int page, int size) {
        return itemRepository.findAllByOrderBySubmittionTimeDesc(PageRequest.of(page, size));
    }

    public Item getItemById(Long id) {
        return itemRepository.findById(id).orElse(null);
    }

    public void saveItem(ItemRequestDto dto) throws IOException {
        Item item = new Item();
        item.setName(dto.getName());
        item.setPrice(dto.getPrice());
        item.setDescription(dto.getDescription());
        item.setSubmittionTime(LocalDateTime.now());

        MultipartFile file = dto.getPhoto();
        if (file != null && !file.isEmpty()) {
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path path = Paths.get(UPLOAD_DIR + fileName);
            Files.createDirectories(path.getParent());
            Files.write(path, file.getBytes());
            item.setPhotoUrl("/uploads/" + fileName);
        } else {
            item.setPhotoUrl("/uploads/default.jpg");
        }

        itemRepository.save(item);
    }
}