package com.example.weatherapp.controller;

import com.example.weatherapp.model.WeatherInfo;
import com.example.weatherapp.service.HistoryService;
import com.example.weatherapp.service.WeatherService;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/weather")
public class WeatherRestController {

    private final WeatherService weatherService;
    private final HistoryService historyService;

    public WeatherRestController(WeatherService weatherService, HistoryService historyService) {
        this.weatherService = weatherService;
        this.historyService = historyService;
    }

    @GetMapping("/current")
    public ResponseEntity<?> currentByCoords(@RequestParam("lat") double lat, @RequestParam("lon") double lon) {
        try {
            WeatherInfo w = weatherService.getWeatherByCoords(lat, lon);
            historyService.saveExtended(w.getCity(), null, w.getTemperature(), w.getLatitude(), w.getLongitude(), w.getRawJson());
            return ResponseEntity.ok(w);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchByQuery(@RequestParam("q") String q) {
        try {
            double[] c = weatherService.geocode(q);
            WeatherInfo w = weatherService.getWeatherByCoords(c[0], c[1]);
            historyService.saveExtended(w.getCity(), q, w.getTemperature(), w.getLatitude(), w.getLongitude(), w.getRawJson());
            return ResponseEntity.ok(w);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/onecall")
    public ResponseEntity<?> onecall(@RequestParam("lat") double lat, @RequestParam("lon") double lon) {
        try {
            JsonNode node = weatherService.getOneCall(lat, lon);
            return ResponseEntity.ok(node);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/cities")
    public ResponseEntity<?> cities() {
        String[] cities = new String[]{"Hanoi","Da Nang","Ho Chi Minh","Tokyo","London","New York"};
        List<WeatherInfo> list = new ArrayList<WeatherInfo>();
        for (String c : cities) {
            try {
                WeatherInfo w = weatherService.getWeatherByCity(c);
                list.add(w);
            } catch (Exception ignored) {
            }
        }
        return ResponseEntity.ok(list);
    }
}
