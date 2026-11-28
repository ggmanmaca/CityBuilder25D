package com.citybuilder;
import java.awt.Color;
public class FloatingText {
    public String text;
    public double gx, gy, offsetY = 0;
    public float alpha = 1.0f;
    public Color color;
    public FloatingText(String text, double gx, double gy, Color color) {
        this.text = text; this.gx = gx; this.gy = gy; this.color = color;
    }
    public boolean update() {
        offsetY -= 0.7; alpha -= 0.018f; return alpha > 0;
    }
}
