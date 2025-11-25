package com.llms.controller;
import com.llms.entity.History;
import com.llms.repository.HistoryRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@RestController
@RequestMapping("/api/history")
@CrossOrigin(origins = "http://localhost:5173")
public class HistoryController {

    @Autowired
    private HistoryRepository historyRepo;

    @GetMapping
    public List<History> getUserHistory(@RequestHeader("user-id") Long userId) {
        return historyRepo.findByUserId(userId);
    }

}
