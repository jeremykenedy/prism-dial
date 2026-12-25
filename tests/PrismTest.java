package com.jeremykenedy.prismdial;

import java.util.Arrays;
import java.util.Random;

public final class PrismTest {
  private static void check(boolean condition) {
    if (!condition) throw new AssertionError();
  }

  public static void main(String[] args) {
    String[] values = new String[PrismOptions.SCHEMA.length];
    for (int row = 0; row < values.length; row++) values[row] = PrismOptions.SCHEMA[row][2];
    PrismOptions defaults = new PrismOptions(values, new Random(1), false);
    check(
        defaults.palette == 0
            && defaults.density == 1
            && defaults.speed == 1
            && defaults.brightness == 1);
    check(!PrismOptions.supported(null, "random"));
    check(!PrismOptions.supported("palette", null));
    check(!PrismOptions.supported("palette", "invalid"));
    check(!PrismOptions.supported("randomize_all", "random"));
    check(PrismOptions.supported("randomize_all", "true"));
    check(PrismOptions.supported("randomize_all", "false"));
    for (int row = 0; row < values.length; row++) {
      String[] spec = PrismOptions.SCHEMA[row];
      check(PrismOptions.row(spec[0]) == row);
      for (int option = 3; option < spec.length; option++) {
        values[row] = spec[option];
        check(PrismOptions.supported(spec[0], values[row]));
        PrismOptions resolved = new PrismOptions(values, new Random(1), false);
        check(resolved.speed > 0 && resolved.brightness > 0);
      }
      values[row] = null;
      PrismOptions fallback = new PrismOptions(values, new Random(1), false);
      check(fallback.speed > 0);
      values[row] = spec[2];
      check(PrismOptions.supported(spec[0], "random"));
    }
    Arrays.fill(values, "random");

    values[4] = "on";
    values[5] = PrismOptions.SCHEMA[5][4];
    PrismOptions custom = new PrismOptions(values, new Random(0), false);
    check(custom.diamonds && !custom.mode);
    values[4] = "off";
    values[5] = PrismOptions.SCHEMA[5][3];
    custom = new PrismOptions(values, new Random(0), false);
    check(!custom.diamonds && custom.mode);
    boolean slow = false, fast = false;
    for (int seed = 0; seed < 100; seed++) {
      PrismOptions opts = new PrismOptions(values, new Random(seed * 73), seed % 2 == 0);
      check(opts.palette >= 0 && opts.palette <= 2 && opts.density >= 0 && opts.density <= 2);
      slow |= opts.speed < 1;
      fast |= opts.speed > 1;
    }
    check(slow && fast);
    values[0] = "invalid";
    check(new PrismOptions(values, new Random(5), false).palette == 0);
  }
}
