package com.example.weatherinformer.ui;

import androidx.lifecycle.*;
import com.example.weatherinformer.network.WeatherService;

public class WeatherViewModel extends ViewModel {
    private final WeatherService service = new WeatherService();
    private final MutableLiveData<WeatherService.WeatherResponse> current = new MutableLiveData<>();
    private final MutableLiveData<WeatherService.WeatherResponse.Forecast> forecast = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public LiveData<WeatherService.WeatherResponse> getCurrent() { return current; }
    public LiveData<WeatherService.WeatherResponse.Forecast> getForecast() { return forecast; }
    public LiveData<String> getError() { return error; }

    public void load(double lat, double lon) {
        service.fetch(service.api().getCurrentWeather(lat, lon, service.key(), "metric"), wrap(current));
        service.fetchForecast(service.api().getForecast(lat, lon, service.key(), "metric"), wrap(forecast));
    }

    public void search(String city) {
        service.fetch(service.api().getWeatherByCity(city, service.key(), "metric"), wrap(current));
        service.fetchForecast(service.api().getForecastByCity(city, service.key(), "metric"), wrap(forecast));
    }

    private <T> WeatherService.Callback<T> wrap(MutableLiveData<T> live) {
        return new WeatherService.Callback<T>() {
            @Override public void onSuccess(T data) { live.setValue(data); }
            @Override public void onError(String msg) { error.setValue(msg); }
        };
    }
}
