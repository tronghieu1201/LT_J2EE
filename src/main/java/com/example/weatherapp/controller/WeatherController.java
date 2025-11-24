package com.example.weatherapp.controller;

import com.example.weatherapp.model.WeatherInfo;
import com.example.weatherapp.service.HistoryService;
import com.example.weatherapp.service.WeatherService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class WeatherController {

    private final WeatherService weatherService;
    private final HistoryService historyService;

    public WeatherController(WeatherService weatherService, HistoryService historyService) {
        this.weatherService = weatherService;
        this.historyService = historyService;
    }

    @GetMapping({"/", "/index"})
    public String index() {
        return "index";
    }

    @GetMapping("/search")
    public String search(@RequestParam("city") String city, Model model) {
        try {
            WeatherInfo info = weatherService.getWeatherByCity(city.trim());
            historyService.save(info.getCity(), info.getTemperature());
            model.addAttribute("weather", info);
        } catch (Exception e) {
            model.addAttribute("error", "Không tìm thấy hoặc lỗi khi gọi API: " + e.getMessage());
        }
        return "index";
    }
}
