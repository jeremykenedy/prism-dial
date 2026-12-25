package com.jeremykenedy.prismdial;

import android.graphics.*;
import java.text.SimpleDateFormat;
import java.util.*;

final class Face {
  private static void label(Canvas c, Paint p, String text, int y, int size, int color) {
    p.setShader(null);
    p.setStyle(Paint.Style.FILL);
    p.setTypeface(
        Typeface.create(size < 90 ? "sans-serif-medium" : "sans-serif-light", Typeface.NORMAL));
    p.setTextSize(size);
    p.setTextAlign(Paint.Align.CENTER);
    p.setColor(color);
    p.setTextScaleX(1);
    p.setTextScaleX(Math.min(1.21f, 615f / p.measureText(text)));
    c.drawText(text, 512, y, p);
  }

  private static String format(Calendar time, String pattern) {
    SimpleDateFormat f = new SimpleDateFormat(pattern, Locale.US);
    f.setTimeZone(time.getTimeZone());
    return f.format(time.getTime()).toUpperCase(Locale.US);
  }

  static Bitmap draw(Calendar time, int model, int palette, boolean mode) {
    Bitmap b = Bitmap.createBitmap(1024, 1024, Bitmap.Config.ARGB_8888);
    Canvas c = new Canvas(b);
    Paint p = new Paint(5);
    int[] colors =
        new int[][] {
              {0xff9dffda, 0xff28d9bb, 0xffa28aff},
              {0xffffcf7b, 0xffff7832, 0xffff3163},
              {0xffd5f6ff, 0xff73cfff, 0xff6881ff}
            }
            [palette];
    c.drawColor(0xff020507);
    p.setShader(
        new RadialGradient(120, 125, 1040, colors[2], Color.TRANSPARENT, Shader.TileMode.CLAMP));
    p.setAlpha(65);
    c.drawPaint(p);
    p.setAlpha(255);
    String hour = format(time, mode ? "HH" : "hh"), minute = format(time, "mm");
    String date = format(time, "EEE   dd");
    p.setStyle(Paint.Style.STROKE);
    p.setStrokeCap(Paint.Cap.ROUND);
    if (model == 2) {
      for (int i = -2; i < 12; i++) {
        Path path = new Path();
        float x = i * 105;
        path.moveTo(x, -70);
        path.cubicTo(x + 565, 290, x - 485, 710, x + 60, 1150);
        p.setStrokeWidth(68);
        p.setShader(
            new LinearGradient(
                0,
                0,
                290,
                1030,
                new int[] {colors[2], colors[1], colors[0], colors[2]},
                null,
                Shader.TileMode.CLAMP));
        c.drawPath(path, p);
      }
      p.setShader(new RadialGradient(512, 512, 565, 0xfa010312, 0x30000000, Shader.TileMode.CLAMP));
      c.drawPaint(p);
    } else {
      for (int i = 0; i < (model == 0 ? 3 : 1); i++) {
        float x = 97 + i * 39;
        RectF oval = new RectF(x, x + 49, 1024 - x, 975 - x);
        p.setStrokeWidth(model == 0 ? 26 : 14);
        p.setColor(0xff19242b);
        c.drawArc(oval, 128, 284, false, p);
        p.setShader(
            new SweepGradient(
                512,
                512,
                new int[] {
                  colors[(2 + i) % 3], colors[(1 + i) % 3], colors[i], colors[(2 + i) % 3]
                },
                null));
        float fraction =
            new float[] {
                  time.get(Calendar.HOUR) / 12f,
                  time.get(Calendar.MINUTE) / 60f,
                  (time.get(Calendar.DAY_OF_MONTH) - 1) / 30f
                }
                [i];
        c.drawArc(oval, 128, model == 0 ? 284 * fraction : 284, false, p);
        p.setShader(null);
      }
      if (model == 1) {
        for (int k = 0; k < 60; k++) {
          c.save();
          c.scale(1.17f, 1, 512, 512);
          c.rotate(6 * k, 512, 512);
          p.setColor(colors[0]);
          p.setAlpha(k % 5 == 0 ? 220 : 95);
          p.setStrokeWidth(k % 5 == 0 ? 5 : 2);
          c.drawLine(512, 187, 512, k % 5 == 0 ? 206 : 195, p);
          c.restore();
        }
      }
    }
    if (model == 0) {
      label(c, p, date, 404, 41, colors[0]);
      label(c, p, hour + ":" + minute, 580, 151, 0xfff2feff);
      label(c, p, format(time, mode ? "MMM" : "MMM   a"), 728, 39, colors[0]);
    } else {
      label(c, p, date, 294, 43, colors[0]);
      label(c, p, hour, 517, 245, 0xfff4fcff);
      label(c, p, minute, 735, 245, colors[0]);
      label(c, p, format(time, mode ? "MMM" : "a"), 895, 37, colors[0]);
    }
    return b;
  }
}
