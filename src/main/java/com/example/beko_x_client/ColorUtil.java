package com.example.beko_x_client;

public final class ColorUtil {
    private ColorUtil() {}

    public static int rgba(int r, int g, int b, int a) {
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static int argb(int a, int r, int g, int b) {
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static int rainbow(long offset, float speed, float saturation, float brightness) {
        float hue = ((System.currentTimeMillis() + offset) % (int) (360000 / speed)) / (360000f / speed);
        return hsvToRgb(hue, saturation, brightness);
    }

    public static int hsvToRgb(float h, float s, float v) {
        int i = (int) (h * 6);
        float f = h * 6 - i;
        float p = v * (1 - s);
        float q = v * (1 - f * s);
        float t = v * (1 - (1 - f) * s);
        
        switch (i % 6) {
            case 0: return rgba((int) (v * 255), (int) (t * 255), (int) (p * 255), 255);
            case 1: return rgba((int) (q * 255), (int) (v * 255), (int) (p * 255), 255);
            case 2: return rgba((int) (p * 255), (int) (v * 255), (int) (t * 255), 255);
            case 3: return rgba((int) (p * 255), (int) (q * 255), (int) (v * 255), 255);
            case 4: return rgba((int) (t * 255), (int) (p * 255), (int) (v * 255), 255);
            case 5: return rgba((int) (v * 255), (int) (p * 255), (int) (q * 255), 255);
        }
        return 0xFFFFFFFF;
    }

    public static float[] rgbToHsv(int color) {
        float r = ((color >> 16) & 0xFF) / 255.0f;
        float g = ((color >> 8) & 0xFF) / 255.0f;
        float b = (color & 0xFF) / 255.0f;
        
        float max = Math.max(r, Math.max(g, b));
        float min = Math.min(r, Math.min(g, b));
        float delta = max - min;
        
        float h = 0, s = 0, v = max;
        if (delta != 0) {
            s = delta / max;
            if (r == max) h = (g - b) / delta;
            else if (g == max) h = 2 + (b - r) / delta;
            else h = 4 + (r - g) / delta;
            h /= 6;
            if (h < 0) h += 1;
        }
        return new float[]{h, s, v};
    }
}