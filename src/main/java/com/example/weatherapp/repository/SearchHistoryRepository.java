package com.example.weatherapp.repository;

import com.example.weatherapp.model.SearchHistory;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SearchHistoryRepository extends MongoRepository<SearchHistory, String> {
    List<SearchHistory> findAllByOrderBySearchedAtDesc();
}
