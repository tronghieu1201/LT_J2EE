package com.example.weatherapp.service;

import com.example.weatherapp.model.WeatherInfo;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Service
public class WeatherService {

    @Value("${weather.api.key}")
    private String apiKey;

    private final RestTemplate rest = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();

    public WeatherInfo getWeatherByCity(String city) throws Exception {
        if (StringUtils.isBlank(city)) {
            throw new IllegalArgumentException("City must not be empty");
        }

        // Use geocoding to find coordinates, then get weather by coords
        double[] coords = geocode(city);
        return getWeatherByCoords(coords[0], coords[1]);
    }

    public double[] geocode(String query) throws Exception {
        String url = String.format("http://api.openweathermap.org/geo/1.0/direct?q=%s&limit=1&appid=%s",
                query, apiKey);
        String resp = rest.getForObject(url, String.class);
        JsonNode arr = mapper.readTree(resp);
        if (arr.isArray() && arr.size() > 0) {
            JsonNode first = arr.get(0);
            double lat = first.path("lat").asDouble(0.0);
            double lon = first.path("lon").asDouble(0.0);
            return new double[]{lat, lon};
        }
        throw new IllegalArgumentException("Không tìm thấy vị trí: " + query);
    }

    public WeatherInfo getWeatherByCoords(double lat, double lon) throws Exception {
        String url = String.format("https://api.openweathermap.org/data/2.5/weather?lat=%s&lon=%s&units=metric&appid=%s",
                lat, lon, apiKey);
        String resp = rest.getForObject(url, String.class);
        JsonNode root = mapper.readTree(resp);

        WeatherInfo w = new WeatherInfo();
        w.setRawJson(resp);
        w.setCity(root.path("name").asText(""));
        JsonNode main = root.path("main");
        w.setTemperature(main.path("temp").asDouble(0.0));
        w.setHumidity(main.path("humidity").asInt(0));
        w.setTempMin(main.path("temp_min").asDouble(0.0));
        w.setTempMax(main.path("temp_max").asDouble(0.0));
        w.setPressure(main.path("pressure").asInt(0));

        JsonNode weatherArr = root.path("weather");
        if (weatherArr.isArray() && weatherArr.size() > 0) {
            w.setDescription(weatherArr.get(0).path("description").asText(""));
        } else {
            w.setDescription("Unknown");
        }

        w.setWindSpeed(root.path("wind").path("speed").asDouble(0.0));
        w.setClouds(root.path("clouds").path("all").asInt(0));
        w.setLatitude(root.path("coord").path("lat").asDouble(lat));
        w.setLongitude(root.path("coord").path("lon").asDouble(lon));

        long sunrise = root.path("sys").path("sunrise").asLong(0L);
        long sunset = root.path("sys").path("sunset").asLong(0L);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.systemDefault());
        if (sunrise > 0) w.setSunrise(fmt.format(Instant.ofEpochSecond(sunrise)));
        if (sunset > 0) w.setSunset(fmt.format(Instant.ofEpochSecond(sunset)));

        return w;
    }

    public JsonNode getOneCall(double lat, double lon) throws Exception {
        String url = String.format("https://api.openweathermap.org/data/3.0/onecall?lat=%s&lon=%s&exclude=minutely,hourly,alerts&units=metric&appid=%s",
                lat, lon, apiKey);
        String resp = rest.getForObject(url, String.class);
        return mapper.readTree(resp);
    }
}
