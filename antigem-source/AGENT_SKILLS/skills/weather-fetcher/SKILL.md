---
name: weather-fetcher
description: Fetch current weather for a user-requested location using the free Open-Meteo API. Use for weather, temperature or forecast requests.
---
# Weather fetcher
1. Resolve the exact city or coordinates requested by the user. Never assume a default location.
2. Use Open-Meteo geocoding to resolve a city when coordinates are not supplied:
   `https://geocoding-api.open-meteo.com/v1/search?name=<URL-ENCODED-CITY>&count=1`
3. Fetch current conditions from `https://api.open-meteo.com/v1/forecast?latitude=<LAT>&longitude=<LON>&current=temperature_2m,relative_humidity_2m,apparent_temperature,precipitation,weather_code,wind_speed_10m&timezone=auto`.
4. Read returned JSON fields and state the location, observation time, values and units. Do not invent missing fields.
5. Open-Meteo is a no-key public service; use only the host's approved web/network tools. A skill does not itself provide network access.
