package com.example.weatherinformer.network;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;
import retrofit2.http.Query;

public class WeatherService {
    private static final String BASE_URL = "https://api.openweathermap.org/data/2.5/";
    private static final String API_KEY = "30dcc33e96f20dee8d7a4c3e21e10f45";
    private final Api api;

    public interface Api {
        @GET("weather")
        Call<WeatherResponse> getCurrentWeather(@Query("lat") double lat, @Query("lon") double lon, @Query("appid") String key, @Query("units") String u);
        @GET("forecast")
        Call<WeatherResponse.Forecast> getForecast(@Query("lat") double lat, @Query("lon") double lon, @Query("appid") String key, @Query("units") String u);
        @GET("weather")
        Call<WeatherResponse> getWeatherByCity(@Query("q") String city, @Query("appid") String key, @Query("units") String u);
        @GET("forecast")
        Call<WeatherResponse.Forecast> getForecastByCity(@Query("q") String city, @Query("appid") String key, @Query("units") String u);
    }

    public static class WeatherResponse {
        public Main main;
        public List<Weather> weather;
        public Wind wind;
        public String name;
        public long dt;

        public static class Main { public float temp, tempMin, tempMax; }
        public static class Weather { public String main, description, icon; }
        public static class Wind { public float speed, deg; }
        public static class Forecast { public List<WeatherResponse> list; }
    }

    public interface Callback<T> {
        void onSuccess(T data);
        void onError(String msg);
    }

    public WeatherService() {
        api = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build().create(Api.class);
    }

    public void fetch(Call<WeatherResponse> call, Callback<WeatherResponse> cb) {
        call.enqueue(new retrofit2.Callback<WeatherResponse>() {
            @Override public void onResponse(Call<WeatherResponse> c, Response<WeatherResponse> r) {
                if (r.isSuccessful() && r.body() != null) cb.onSuccess(r.body());
                else cb.onError("Error: " + r.code());
            }
            @Override public void onFailure(Call<WeatherResponse> c, Throwable t) { cb.onError(t.getMessage()); }
        });
    }

    public void fetchForecast(Call<WeatherResponse.Forecast> call, Callback<WeatherResponse.Forecast> cb) {
        call.enqueue(new retrofit2.Callback<WeatherResponse.Forecast>() {
            @Override public void onResponse(Call<WeatherResponse.Forecast> c, Response<WeatherResponse.Forecast> r) {
                if (r.isSuccessful() && r.body() != null) cb.onSuccess(r.body());
                else cb.onError("Error: " + r.code());
            }
            @Override public void onFailure(Call<WeatherResponse.Forecast> c, Throwable t) { cb.onError(t.getMessage()); }
        });
    }

    public Api api() { return api; }
    public String key() { return API_KEY; }
}
