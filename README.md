# WeatherApp (Spring Boot + Thymeleaf + MongoDB)

 The app uses OpenWeatherMap current weather API and map tiles (overlay layers).
  - You must set `weather.api.key` in `src/main/resources/application.properties` to a valid OpenWeather API key.
  - OpenWeather tile overlays (clouds, precipitation, temp, wind) are loaded from OpenWeather tile endpoints and require an API key. Some tile layers may require a paid plan depending on your usage.
 Leaflet is used for the interactive map via CDN; no local tile server is required for base tiles (OpenStreetMap is used). If you prefer to use a local/private tile server, update `src/main/resources/templates/map.html` and `src/main/resources/static/js/app.js`.



chạy run : mvn spring-boot:run