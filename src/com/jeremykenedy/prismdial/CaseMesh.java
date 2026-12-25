package com.jeremykenedy.prismdial;

import java.nio.*;

// A closed case profile swept along the perimeter. The winding crown uses a second axis.
final class CaseMesh {
  private final FloatBuffer data =
      ByteBuffer.allocateDirect(1024 * 1024).order(ByteOrder.nativeOrder()).asFloatBuffer();
  private final float width = .84f, corner = .48f;
  private boolean crown;

  FloatBuffer build() {
    for (int i = 0; i < 6; i++) {
      int k = new int[] {0, 1, 2, 2, 1, 3}[i];
      data.put(new float[] {(k % 2) * 2 - 1, (k / 2) * 2 - 1, 0, 0, 0, 0, -1, 0, 0});
    }
    band(.01f, -.235f, .86f, -.235f, 1);
    band(.86f, -.235f, .94f, -.209f, 1);
    band(.94f, -.209f, .95f, -.177f, 2);
    band(.95f, -.177f, .99f, -.151f, 1);
    band(.99f, -.151f, 1f, -.116f, 1);
    band(1f, -.116f, 1f, -.032f, 2);
    band(1f, -.032f, .994f, -.008f, 1);
    band(.994f, -.008f, .98f, .007f, 1);
    band(.98f, .007f, .971f, .016f, 2);
    band(.971f, .016f, .929f, .06f, 3);
    band(.929f, .06f, .912f, .065f, 1);
    band(.912f, .065f, .912f - .018f, .037f, 1);
    band(.912f - .018f, .037f, .912f - .018f, .02f, 2);
    band(.912f - .018f, .02f, 0, .02f, 0);
    crown = true;
    band(.085f, width - .025f, .106f, width + .02f, 1);
    band(.106f, width + .02f, .106f, width + .098f, 4);
    band(.106f, width + .098f, .096f, width + .111f, 1);
    band(.096f, width + .111f, .061f, width + .115f, 2);
    band(.061f, width + .115f, 0, width + .12f, 1);
    data.flip();
    return data;
  }

  private void band(float r0, float z0, float r1, float z1, int material) {
    int count = crown ? 96 : 192;
    float[] a = null, b = null;
    for (int i = 0; i <= count; i++) {
      float u = (float) i / count;
      float angle = u * 6.2831853f;
      float x = (float) Math.cos(angle), y = (float) Math.sin(angle);
      float dx = crown ? 0 : width - corner, dy = crown ? 0 : 1 - corner;
      int sector = 4 * i / count % 4;
      if (sector == 1 || sector == 2) dx = -dx;
      if (sector >= 2) dy = -dy;
      float[] c = vertex(r0, z0, z1 - z0, r0 - r1, x, y, dx, dy, material, u, 0);
      float[] d = vertex(r1, z1, z1 - z0, r0 - r1, x, y, dx, dy, material, u, 1);
      if (a != null) data.put(a).put(b).put(c).put(c).put(b).put(d);
      a = c;
      b = d;
    }
  }

  private float[] vertex(
      float r,
      float z,
      float nr,
      float nz,
      float x,
      float y,
      float dx,
      float dy,
      int material,
      float u,
      float v) {
    if (crown)
      return new float[] {z, .41f + y * r, x * r - .08f, nz, y * nr, x * nr, material, u, v};
    float radius = r + corner - 1;
    return new float[] {
      r == 0 ? 0 : dx + x * radius,
      r == 0 ? 0 : dy + y * radius,
      z,
      x * nr,
      y * nr,
      nz,
      material,
      u,
      v
    };
  }
}
