package com.example.weatherapp.service;

import com.example.weatherapp.model.SearchHistory;
import com.example.weatherapp.repository.SearchHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class HistoryService {

    private final SearchHistoryRepository repo;

    public HistoryService(SearchHistoryRepository repo) {
        this.repo = repo;
    }

    public SearchHistory save(String city, double temperature) {
        SearchHistory h = new SearchHistory(city, new Date(), temperature);
        return repo.save(h);
    }

    public SearchHistory saveExtended(String city, String query, double temperature, Double lat, Double lon, String rawJson) {
        SearchHistory h = new SearchHistory(city, query, new Date(), temperature, lat, lon, rawJson);
        return repo.save(h);
    }

    public List<SearchHistory> findAllDesc() {
        return repo.findAllByOrderBySearchedAtDesc();
    }
}
