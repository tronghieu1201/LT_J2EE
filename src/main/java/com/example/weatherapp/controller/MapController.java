package com.example.weatherapp.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MapController {

    @Value("${weather.api.key}")
    private String apiKey;

    @GetMapping("/map")
    public String map(Model model) {
        model.addAttribute("owmKey", apiKey);
        return "map";
    }
}
