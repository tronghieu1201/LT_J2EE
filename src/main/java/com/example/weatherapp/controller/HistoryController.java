package com.example.weatherapp.controller;

import com.example.weatherapp.service.HistoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HistoryController {

    private final HistoryService historyService;

    public HistoryController(HistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping("/history")
    public String history(Model model) {
        model.addAttribute("historyList", historyService.findAllDesc());
        return "history";
    }
}
