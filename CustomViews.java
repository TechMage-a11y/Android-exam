package com.example.weatherinformer.ui;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.View;
import com.example.weatherinformer.R;
import java.util.*;

public class CustomViews {
    public static class Background extends View {
        public enum Type { CLEAR, CLOUDY, RAINY, SNOWY }
        private Type type = Type.CLEAR;
        private final Paint paint = new Paint();
        private final List<P> parts = new ArrayList<>();
        private long last;

        public Background(Context c, AttributeSet a) { super(c, a); }
        public void setType(Type t) { if (type != t) { type = t; parts.clear(); invalidate(); } }
        public int getColor() {
            switch(type) {
                case CLOUDY: return 0xFFBDBDBD; case RAINY: return 0xFF455A64;
                case SNOWY: return 0xFFF5F5F5; default: return 0xFF4FC3F7;
            }
        }
        @Override protected void onDraw(Canvas c) {
            int[] clrs;
            switch(type) {
                case CLOUDY: clrs = new int[]{0xFFBDBDBD, 0xFF757575}; break;
                case RAINY: clrs = new int[]{0xFF455A64, 0xFF263238}; break;
                case SNOWY: clrs = new int[]{0xFFF5F5F5, 0xFFE0E0E0}; break;
                default: clrs = new int[]{0xFF4FC3F7, 0xFF01579B};
            }
            paint.setShader(new LinearGradient(0, 0, 0, getHeight(), clrs, null, Shader.TileMode.CLAMP));
            c.drawRect(0, 0, getWidth(), getHeight(), paint);
            paint.setShader(null);
            if (type == Type.RAINY || type == Type.SNOWY) drawParts(c);
            invalidate();
        }
        private void drawParts(Canvas c) {
            boolean rain = type == Type.RAINY;
            if (parts.size() < (rain ? 100 : 50)) for (int i=0; i<10; i++) parts.add(new P(getWidth(), getHeight(), rain));
            long now = System.currentTimeMillis();
            float dt = last == 0 ? 0 : (now - last) / 1000f; last = now;
            paint.setColor(rain ? 0x80FFFFFF : 0xCCFFFFFF);
            for (P p : parts) {
                p.y += p.s * dt;
                if (p.y > getHeight()) { p.y = -20; p.x = new Random().nextInt(getWidth() > 0 ? getWidth() : 1); }
                if (rain) { paint.setStrokeWidth(3); c.drawLine(p.x, p.y, p.x, p.y + 20, paint); }
                else { p.x += Math.sin(p.y / 20.0) * 2; c.drawCircle(p.x, p.y, p.sz, paint); }
            }
        }
        private static class P { float x, y, s, sz; P(int w, int h, boolean r) { x=new Random().nextInt(w>0?w:1); y=new Random().nextInt(h>0?h:1); s=r?1000+new Random().nextInt(500):100+new Random().nextInt(100); sz=r?2:5+new Random().nextInt(5); } }
    }

    public static class Wind extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private float spd, deg;
        public Wind(Context c, AttributeSet a) { super(c, a); }
        public void set(float s, float d) { spd = s; deg = d; invalidate(); }
        @Override protected void onDraw(Canvas c) {
            float cx = getWidth()/2f, cy = getHeight()/2f, r = Math.min(cx, cy) * 0.8f;
            p.setColor(Color.WHITE); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(6); p.setAlpha(100);
            c.drawArc(cx-r, cy-r, cx+r, cy+r, 135, 270, false, p);
            p.setStyle(Paint.Style.FILL); p.setAlpha(255); p.setTextSize(r*0.4f); p.setTextAlign(Paint.Align.CENTER);
            c.drawText(String.format(Locale.getDefault(), getResources().getString(R.string.wind_speed_format), spd), cx, cy+p.getTextSize()/3, p);
            c.save(); c.rotate(deg, cx, cy);
            path.reset(); float as = r * 0.3f;
            path.moveTo(cx, cy-r); path.lineTo(cx-as/2, cy-r+as); path.lineTo(cx+as/2, cy-r+as); path.close();
            c.drawPath(path, p); c.restore();
        }
    }
}
