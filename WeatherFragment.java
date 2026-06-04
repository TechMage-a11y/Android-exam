package com.example.weatherinformer.ui;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.view.*;
import android.view.animation.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.weatherinformer.*;
import com.example.weatherinformer.network.WeatherService;
import com.google.android.gms.location.LocationServices;
import java.text.SimpleDateFormat;
import java.util.*;

public class WeatherFragment extends Fragment {
    private WeatherViewModel vm;
    private CustomViews.Background bg;
    private CustomViews.Wind wind;
    private TextView tvCity, tvTemp;
    private ImageView ivCur;
    private RecyclerView rv;

    @Override public View onCreateView(@NonNull LayoutInflater inf, ViewGroup c, Bundle b) {
        View v = inf.inflate(R.layout.fragment_weather, c, false);
        bg = v.findViewById(R.id.weatherBackground); wind = v.findViewById(R.id.windIndicator);
        tvCity = v.findViewById(R.id.tvCityName); tvTemp = v.findViewById(R.id.tvTemperature);
        ivCur = v.findViewById(R.id.ivCurrentWeatherIcon); rv = v.findViewById(R.id.rvForecast);
        return v;
    }

    @Override public void onViewCreated(@NonNull View v, Bundle b) {
        vm = new ViewModelProvider(requireActivity()).get(WeatherViewModel.class);
        vm.getCurrent().observe(getViewLifecycleOwner(), w -> {
            tvCity.setText(w.name);
            tvTemp.setText(String.format(Locale.getDefault(), getString(R.string.current_temp_format), w.main.temp));
            wind.set(w.wind.speed, w.wind.deg);
            if (w.weather != null && !w.weather.isEmpty()) {
                Glide.with(this).load("https://openweathermap.org/img/wn/" + w.weather.get(0).icon + "@4x.png").into(ivCur);
                updateBg(w.weather.get(0).main);
            }
        });
        vm.getForecast().observe(getViewLifecycleOwner(), f -> { if (f.list != null) rv.setAdapter(new Adapter(process(f.list))); });
        vm.getError().observe(getViewLifecycleOwner(), e -> Toast.makeText(getContext(), e, Toast.LENGTH_SHORT).show());
        if (vm.getCurrent().getValue() == null) { updateBg("clear"); checkLoc(); }
    }

    private void updateBg(String cond) {
        CustomViews.Background.Type t = CustomViews.Background.Type.CLEAR;
        switch(cond.toLowerCase()) {
            case "clouds": t = CustomViews.Background.Type.CLOUDY; break;
            case "rain": case "drizzle": case "thunderstorm": t = CustomViews.Background.Type.RAINY; break;
            case "snow": t = CustomViews.Background.Type.SNOWY; break;
        }
        bg.setType(t);
        if (getActivity() instanceof MainActivity) ((MainActivity) getActivity()).updateSystemBarsColor(bg.getColor());
    }

    public void refresh(ImageView icon) {
        RotateAnimation r = new RotateAnimation(0, 360, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        r.setDuration(1000); icon.startAnimation(r); fetchLoc();
    }

    public void searchByCity(String city) { vm.search(city); }

    private void checkLoc() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1001);
        else fetchLoc();
    }

    private void fetchLoc() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            LocationServices.getFusedLocationProviderClient(requireContext()).getLastLocation().addOnSuccessListener(l -> {
                if (l != null) vm.load(l.getLatitude(), l.getLongitude());
                else Toast.makeText(getContext(), R.string.error_location, Toast.LENGTH_SHORT).show();
            });
        }
    }

    @Override public void onRequestPermissionsResult(int rc, @NonNull String[] p, @NonNull int[] g) {
        if (rc == 1001 && g.length > 0 && g[0] == PackageManager.PERMISSION_GRANTED) fetchLoc();
    }

    private ArrayList<WeatherService.WeatherResponse> process(List<WeatherService.WeatherResponse> list) {
        Map<String, WeatherService.WeatherResponse> data = new TreeMap<>();
        Map<String, Float> mins = new HashMap<>(), maxs = new HashMap<>();
        for (WeatherService.WeatherResponse i : list) {
            Calendar c = Calendar.getInstance(); c.setTimeInMillis(i.dt * 1000);
            String k = c.get(Calendar.YEAR) + "-" + c.get(Calendar.DAY_OF_YEAR);
            if (!data.containsKey(k)) { data.put(k, i); mins.put(k, i.main.temp); maxs.put(k, i.main.temp); }
            else {
                Float curMin = mins.get(k), curMax = maxs.get(k);
                if (curMin != null) mins.put(k, Math.min(curMin, i.main.temp));
                if (curMax != null) maxs.put(k, Math.max(curMax, i.main.temp));
            }
        }
        ArrayList<WeatherService.WeatherResponse> res = new ArrayList<>();
        int count = 0;
        for (String k : data.keySet()) {
            if (count++ >= 5) break;
            WeatherService.WeatherResponse d = data.get(k);
            if (d != null) {
                Float min = mins.get(k), max = maxs.get(k);
                d.main.tempMin = min != null ? min : d.main.temp;
                d.main.tempMax = max != null ? max : d.main.temp;
                res.add(d);
            }
        }
        return res;
    }

    static class Adapter extends RecyclerView.Adapter<Adapter.VH> {
        private final List<WeatherService.WeatherResponse> list;
        Adapter(List<WeatherService.WeatherResponse> l) { list = l; }
        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
            return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_forecast, p, false));
        }
        @Override public void onBindViewHolder(@NonNull VH h, int p) {
            WeatherService.WeatherResponse i = list.get(p);
            String d = new SimpleDateFormat("EEE", new Locale("ru")).format(new Date(i.dt * 1000)).toUpperCase();
            h.tDay.setText(d.length() > 3 ? d.substring(0, 3) : d);
            h.tTmp.setText(String.format(Locale.getDefault(), h.itemView.getContext().getString(R.string.temp_range_format), i.main.tempMax, i.main.tempMin));
            if (i.weather != null && !i.weather.isEmpty()) Glide.with(h.itemView).load("https://openweathermap.org/img/wn/" + i.weather.get(0).icon + "@2x.png").into(h.iv);
        }
        @Override public int getItemCount() { return list.size(); }
        static class VH extends RecyclerView.ViewHolder {
            TextView tDay, tTmp; ImageView iv;
            VH(View v) { super(v); tDay = v.findViewById(R.id.tvDay); tTmp = v.findViewById(R.id.tvTempRange); iv = v.findViewById(R.id.ivWeatherIcon); }
        }
    }
}
