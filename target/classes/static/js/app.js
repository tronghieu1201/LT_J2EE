// Client JS for geolocation, search and Leaflet map layers
document.addEventListener('DOMContentLoaded', function () {
    // --- Index page: geolocation and featured cities ---
    const searchForm = document.querySelector('.search-form');
    if (searchForm) {
        // Use current position button
        const btnLoc = document.getElementById('btn-use-loc');
        if (btnLoc && navigator.geolocation) {
            btnLoc.addEventListener('click', function () {
                navigator.geolocation.getCurrentPosition(function (pos) {
                    const lat = pos.coords.latitude, lon = pos.coords.longitude;
                    fetch(`/weather/current?lat=${lat}&lon=${lon}`)
                        .then(r => r.json())
                        .then(data => showWeather(data))
                        .catch(err => console.error(err));
                }, function (err) { console.log('Geolocation denied', err); });
        }); }

        // Load featured cities
        const cityListEl = document.getElementById('city-list');
        if (cityListEl) {
            fetch('/weather/cities')
                .then(r => r.json())
                .then(list => renderCityList(list, cityListEl))
                .catch(e => console.error(e));
        }

        // history/map buttons
        const btnHistory = document.getElementById('btn-history'); if (btnHistory) btnHistory.addEventListener('click', ()=> window.location.href='/history');
        const btnMap = document.getElementById('btn-map'); if (btnMap) btnMap.addEventListener('click', ()=> window.location.href='/map');

        // intercept search form to show inline result
        searchForm.addEventListener('submit', function(evt){
            evt.preventDefault();
            const q = document.getElementById('search-input').value;
            if (!q) return;
            fetch(`/weather/search?q=${encodeURIComponent(q)}`)
                .then(r=>r.json())
                .then(data=> showWeather(data))
                .catch(e=> console.error(e));
        });
    }

    // --- Map page ---
    const mapEl = document.getElementById('map');
    if (mapEl) {
        const map = L.map('map', {zoomControl:true, minZoom:2, maxZoom:18}).setView([20, 105], 4);
        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {maxZoom: 19, minZoom:2, attribution: '© OpenStreetMap'}).addTo(map);

        // OpenWeather tiles (className used to style tiles)
        const tileBase = `https://tile.openweathermap.org/map`;
        const layers = {
            clouds: L.tileLayer(`${tileBase}/clouds_new/{z}/{x}/{y}.png?appid=${OWM_API_KEY}`, {opacity:0.95, className:'owm-clouds', maxZoom:18, minZoom:2}),
            precip: L.tileLayer(`${tileBase}/precipitation_new/{z}/{x}/{y}.png?appid=${OWM_API_KEY}`, {opacity:0.8, maxZoom:18, minZoom:2}),
            temp: L.tileLayer(`${tileBase}/temp_new/{z}/{x}/{y}.png?appid=${OWM_API_KEY}`, {opacity:0.7, maxZoom:18, minZoom:2}),
            wind: L.tileLayer(`${tileBase}/wind_new/{z}/{x}/{y}.png?appid=${OWM_API_KEY}`, {opacity:0.9, className:'owm-wind', maxZoom:18, minZoom:2})
        };

        // add default clouds
        layers.clouds.addTo(map);

        // overlay tint element to enhance appearance (used for clouds/wind highlighting)
        const overlayTint = document.getElementById('overlay-tint');

        // Active layers state
        const active = new Set(['clouds']);
        const activePanel = document.getElementById('active-panel');
        const activeListEl = document.getElementById('active-list');
        function updateActivePanel(){
            const arr = Array.from(active).map(s => capitalize(s));
            if (arr.length === 0){ activePanel.classList.add('hidden'); }
            else { activePanel.classList.remove('hidden'); activeListEl.innerHTML = arr.map(a=>`<li>${a}</li>`).join(''); }
        }

        // layer markers for wind arrows
        let windMarkers = L.layerGroup().addTo(map);

        // Layer button toggles
        document.querySelectorAll('.layer-btn').forEach(btn => {
            btn.addEventListener('click', function(){
                const layer = btn.getAttribute('data-layer');
                if (active.has(layer)){
                    active.delete(layer); btn.classList.remove('active'); if (map.hasLayer(layers[layer])) map.removeLayer(layers[layer]);
                } else {
                    active.add(layer); btn.classList.add('active'); layers[layer].addTo(map);
                }
                // visual treatments
                if (active.has('clouds')){ overlayTint.style.opacity = '0.18'; }
                else overlayTint.style.opacity = '0';

                if (active.has('wind')){
                    // draw sample wind arrows
                    drawWindArrows();
                } else {
                    windMarkers.clearLayers();
                }

                updateActivePanel();
            });
        });

        // Add marker & circle for current position if available
        let userMarker = null, userCircle = null;
        function setUserPosition(lat, lon){
            if (userMarker) { map.removeLayer(userMarker); map.removeLayer(userCircle); }
            userMarker = L.circleMarker([lat, lon], {radius:7, color:'#0077ff', fillColor:'#0077ff', fillOpacity:1}).addTo(map);
            userCircle = L.circle([lat, lon], {radius:400, color:'#0077ff', opacity:0.18, fill:false}).addTo(map);
            userMarker.bindTooltip('You are here',{permanent:false}).openTooltip();
        }

        // locate button
        document.getElementById('btn-locate').addEventListener('click', function(){
            if (navigator.geolocation) navigator.geolocation.getCurrentPosition(function(p){ map.setView([p.coords.latitude,p.coords.longitude],12); setUserPosition(p.coords.latitude,p.coords.longitude); });
        });

        // back button
        const btnBack = document.getElementById('btn-back'); if (btnBack) btnBack.addEventListener('click', ()=> window.location.href = '/');

        // click -> OneCall tooltip
        map.on('click', function(e){
            const lat = e.latlng.lat, lon = e.latlng.lng;
            fetch(`/weather/onecall?lat=${lat}&lon=${lon}`)
                .then(r => r.json())
                .then(json => {
                    const popup = L.popup().setLatLng(e.latlng).setContent(formatOneCall(json, lat, lon)).openOn(map);
                }).catch(err => console.error(err));
        });

        // regenerate wind arrows on moveend if wind layer active
        map.on('moveend', function(){ if (active.has('wind')) drawWindArrows(); });

        updateActivePanel();

        // drawWindArrows: sample grid points across viewport and call onecall for each sample
        function drawWindArrows(){
            windMarkers.clearLayers();
            const bounds = map.getBounds();
            const south = bounds.getSouth(), north = bounds.getNorth();
            const west = bounds.getWest(), east = bounds.getEast();
            const rows = 3, cols = 5; // sample grid
            const promises = [];
            for (let r=0;r<rows;r++){
                for (let c=0;c<cols;c++){
                    const lat = south + (r/(rows-1))*(north-south);
                    const lon = west + (c/(cols-1))*(east-west);
                    promises.push(fetch(`/weather/onecall?lat=${lat}&lon=${lon}`).then(res=>res.json()).then(json=>({lat,lon,json})).catch(()=>null));
                }
            }
            Promise.all(promises).then(results=>{
                results.forEach(item=>{
                    if (!item || !item.json || !item.json.current) return;
                    const deg = item.json.current.wind_deg || 0;
                    const speed = item.json.current.wind_speed || 0;
                    // create marker with divIcon containing svg arrow rotated
                    const html = `<div class="wind-arrow"><svg viewBox="0 0 24 24" style="transform:rotate(${deg}deg);"><path d="M12 2 L12 18 M12 2 L8 6 M12 2 L16 6"/></svg></div>`;
                    const icon = L.divIcon({className:'wind-divicon', html:html, iconSize:[28,28]});
                    const m = L.marker([item.lat,item.lon], {icon:icon, interactive:false});
                    windMarkers.addLayer(m);
                });
                windMarkers.addTo(map);
            });
        }
    }

    // --- Helpers / UI renderers ---
    function showWeather(data) {
        try {
            const container = document.getElementById('results');
            if (!container) return;
            const html = `
                <div class="card">
                    <h2 class="city">${data.city || data.name || ''}</h2>
                    <div class="row">
                        <div class="col"><div class="big">Nhiệt độ</div><div class="value">${(data.temperature || data.main?.temp)?.toFixed(1)} °C</div></div>
                        <div class="col"><div class="big">Mô tả</div><div class="value">${data.description || data.weather?.[0]?.description || ''}</div></div>
                    </div>
                    <div class="grid">
                        <div class="item"><span class="label">Độ ẩm:</span> ${data.humidity || data.main?.humidity} %</div>
                        <div class="item"><span class="label">Gió:</span> ${data.windSpeed || data.wind?.speed} m/s</div>
                        <div class="item"><span class="label">Áp suất:</span> ${data.pressure || data.main?.pressure} hPa</div>
                    </div>
                </div>`;
            container.innerHTML = html;
        } catch (e) { console.error(e); }
    }

    function renderCityList(list, container){
        const html = list.map(w => `
            <div class="city-card card">
                <div class="city-row"><div class="city-name">${w.city || w.name || ''}</div><div class="city-temp">${(w.temperature||w.main?.temp)?.toFixed(1)} °C</div></div>
                <div class="city-desc">${w.description || w.weather?.[0]?.description || ''}</div>
                <div style="margin-top:8px"><button class="city-button" data-city="${w.city || w.name}">Xem</button></div>
            </div>
        `).join('');
        container.innerHTML = html;
        // add handlers
        container.querySelectorAll('.city-button').forEach(b=>{
            b.addEventListener('click', ()=>{
                const q = b.getAttribute('data-city');
                fetch(`/weather/search?q=${encodeURIComponent(q)}`)
                    .then(r=>r.json())
                    .then(data=> showWeather(data))
                    .catch(e=> console.error(e));
            });
        });
    }

    function formatOneCall(json, lat, lon){
        try { const cur = json.current || {}; return `<div style="min-width:160px"><strong>Nhiệt độ:</strong> ${cur.temp} °C<br/><strong>Độ ẩm:</strong> ${cur.humidity} %<br/><strong>Gió:</strong> ${cur.wind_speed} m/s</div>`; } catch(e){ return 'No data'; }
    }

    function capitalize(s){ return s.charAt(0).toUpperCase() + s.slice(1); }

});
