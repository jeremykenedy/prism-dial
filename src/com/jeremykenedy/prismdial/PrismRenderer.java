package com.jeremykenedy.prismdial;

import static android.opengl.GLES20.*;

import android.content.Context;
import android.graphics.Bitmap;
import android.opengl.GLSurfaceView;
import android.opengl.GLUtils;
import java.io.*;
import java.nio.*;
import java.util.Calendar;
import java.util.TimeZone;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

final class PrismRenderer implements GLSurfaceView.Renderer {
  private final Context context;
  private final PrismOptions options;
  volatile float seconds;
  private int program, timeLocation, clockLocation;
  private long displayedMinute = Long.MIN_VALUE;
  private Calendar clock = Calendar.getInstance();
  private FloatBuffer vertices;

  PrismRenderer(Context context, PrismOptions options) {
    this.context = context;
    this.options = options;
  }

  private int shader(int type, String file) {
    try (InputStream stream = context.getAssets().open(file)) {
      ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      byte[] chunk = new byte[4096];
      for (int n; (n = stream.read(chunk)) != -1; ) bytes.write(chunk, 0, n);
      int shader = glCreateShader(type);
      glShaderSource(shader, bytes.toString("UTF-8"));
      glCompileShader(shader);
      int[] status = new int[1];
      glGetShaderiv(shader, GL_COMPILE_STATUS, status, 0);
      if (status[0] == 0) throw new IllegalStateException(file + " " + glGetShaderInfoLog(shader));
      return shader;
    } catch (IOException e) {
      throw new IllegalStateException(file, e);
    }
  }

  private int link(String fragment) {
    int p = glCreateProgram();
    int vs = shader(GL_VERTEX_SHADER, "scene.vert"), fs = shader(GL_FRAGMENT_SHADER, fragment);
    glAttachShader(p, vs);
    glAttachShader(p, fs);
    glBindAttribLocation(p, 0, "point");
    glBindAttribLocation(p, 1, "normal");
    glBindAttribLocation(p, 2, "surface");
    glLinkProgram(p);
    glDeleteShader(vs);
    glDeleteShader(fs);
    int[] status = new int[1];
    glGetProgramiv(p, GL_LINK_STATUS, status, 0);
    if (status[0] == 0) throw new IllegalStateException(glGetProgramInfoLog(p));
    glUseProgram(p);
    glUniform1f(glGetUniformLocation(p, "brightness"), options.brightness);
    glUniform1f(glGetUniformLocation(p, "density"), options.density);
    glUniform1f(glGetUniformLocation(p, "palette"), options.palette);
    return p;
  }

  @Override
  public void onSurfaceCreated(GL10 gl, EGLConfig config) {
    program = link("scene.frag");
    glEnableVertexAttribArray(0);

    glEnableVertexAttribArray(1);
    glEnableVertexAttribArray(2);

    vertices = new CaseMesh().build();
    glUniform1f(glGetUniformLocation(program, "stones"), options.diamonds ? 1f : 0f);
    int[] texture = new int[1];
    glGenTextures(1, texture, 0);
    glBindTexture(GL_TEXTURE_2D, texture[0]);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR_MIPMAP_LINEAR);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
    bakeBackdrop(texture[0]);
    displayedMinute = Long.MIN_VALUE;
    clockLocation = glGetUniformLocation(program, "hands");
    timeLocation = glGetUniformLocation(program, "t");
  }

  // Cache the out-of-focus studio lights so only the watch needs full shading each frame.
  private void bakeBackdrop(int dial) {
    int[] texture = new int[1], buffer = new int[1];
    glGenTextures(1, texture, 0);
    glBindTexture(GL_TEXTURE_2D, texture[0]);
    glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA, 896, 504, 0, GL_RGBA, GL_UNSIGNED_BYTE, null);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
    glGenFramebuffers(1, buffer, 0);
    glBindFramebuffer(GL_FRAMEBUFFER, buffer[0]);
    glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, texture[0], 0);
    glBindTexture(GL_TEXTURE_2D, dial);
    int bake = glGetUniformLocation(program, "bake");
    glUniform1i(bake, 1);
    glViewport(0, 0, 896, 504);
    glUniform2f(glGetUniformLocation(program, "resolution"), 896, 504);
    for (int k = 0; k < 3; k++) {
      vertices.position(k * 3);
      glVertexAttribPointer(k, 3, GL_FLOAT, false, 36, vertices);
    }
    glDrawArrays(GL_TRIANGLES, 0, 6);
    glBindFramebuffer(GL_FRAMEBUFFER, 0);
    glDeleteFramebuffers(1, buffer, 0);
    glUniform1i(bake, 0);
    glActiveTexture(GL_TEXTURE1);
    glBindTexture(GL_TEXTURE_2D, texture[0]);
    glUniform1i(glGetUniformLocation(program, "studio"), 1);
    glActiveTexture(GL_TEXTURE0);
    glEnable(GL_DEPTH_TEST);
  }

  @Override
  public void onSurfaceChanged(GL10 gl, int w, int h) {
    glViewport(0, 0, w, h);
    glUniform2f(glGetUniformLocation(program, "resolution"), w, h);
  }

  @Override
  public void onDrawFrame(GL10 gl) {

    long now = System.currentTimeMillis();
    if (displayedMinute != now / 60000) {
      clock.setTimeZone(TimeZone.getDefault());
      clock.setTimeInMillis(now);
      Bitmap face = Face.draw(clock, options.density, options.palette, options.mode);
      GLUtils.texImage2D(GL_TEXTURE_2D, 0, face, 0);
      glGenerateMipmap(GL_TEXTURE_2D);
      face.recycle();
      displayedMinute = now / 60000;
    }
    float second = (now % 60000) / 1000f;
    float minute = clock.get(Calendar.MINUTE) + second / 60f;
    float hour = clock.get(Calendar.HOUR) + minute / 60f;
    glUniform3f(clockLocation, hour / 12f, minute / 60f, second / 60f);
    glUniform1f(timeLocation, seconds * options.speed);
    glClear(GL_DEPTH_BUFFER_BIT);
    for (int k = 0; k < 3; k++) {
      vertices.position(3 * k);
      glVertexAttribPointer(k, 3, GL_FLOAT, false, 36, vertices);
    }
    glDrawArrays(GL_TRIANGLES, 6, vertices.limit() / 9 - 6);
    glDrawArrays(GL_TRIANGLES, 0, 6);
  }
}
