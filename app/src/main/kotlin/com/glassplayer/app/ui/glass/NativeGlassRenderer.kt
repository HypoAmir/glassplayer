package com.glassplayer.app.ui.glass

import android.graphics.Bitmap
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLSurface
import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer

/**
 * Small off-screen GLES2 renderer. All EGL/GLES work is serialized on the caller's
 * worker thread; callers must never invoke render() from the UI thread.
 */
internal object NativeGlassRenderer {
    private const val VERTEX = """
        attribute vec2 aPosition;
        attribute vec2 aUv;
        varying vec2 vUv;
        void main() {
            vUv = aUv;
            gl_Position = vec4(aPosition, 0.0, 1.0);
        }
    """

    private const val FRAGMENT = """
        precision highp float;
        varying vec2 vUv;
        uniform sampler2D uBackdrop;
        uniform vec2 uScreen;
        uniform vec4 uRect;
        uniform vec2 uSize;
        uniform float uRadius;
        uniform float uIor;
        uniform float uThickness;
        uniform float uDispersion;
        uniform float uDark;

        float roundedBox(vec2 p, vec2 b, float r) {
            vec2 q = abs(p) - b + r;
            return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
        }

        void main() {
            vec2 local = vUv * uSize;
            vec2 halfSize = uSize * 0.5;
            float d = roundedBox(local - halfSize, halfSize, uRadius);
            float alpha = 1.0 - smoothstep(-1.0, 1.0, d);
            if (alpha <= 0.001) {
                gl_FragColor = vec4(0.0);
                return;
            }

            float edge = clamp(-d / max(min(uSize.x, uSize.y) * 0.22, 1.0), 0.0, 1.0);
            vec2 screenUv = vec2(uRect.x + vUv.x * uRect.z, uRect.y + (1.0 - vUv.y) * uRect.w);
            vec2 normal2 = normalize((local - halfSize) / max(uSize, vec2(1.0)));
            float bend = (1.0 - edge) * (uThickness / max(uScreen.y, 1.0)) * 0.95;
            vec2 offset = -normal2 * bend * (1.0 / max(uIor, 1.01));
            vec2 uv = clamp(screenUv + offset, vec2(0.001), vec2(0.999));

            float dispersion = uDispersion * 0.0045 * (1.0 - edge);
            vec4 center = texture2D(uBackdrop, uv);
            float red = texture2D(uBackdrop, clamp(uv + offset * dispersion * 18.0, 0.001, 0.999)).r;
            float blue = texture2D(uBackdrop, clamp(uv - offset * dispersion * 18.0, 0.001, 0.999)).b;
            vec3 color = vec3(red, center.g, blue);

            float fresnel = pow(1.0 - clamp(1.0 - edge * 0.72, 0.0, 1.0), 2.2);
            float rim = 1.0 - smoothstep(0.0, 0.14, abs(edge - 0.08));
            float spec = pow(max(0.0, 1.0 - length((vUv - vec2(0.28, 0.12)) * vec2(1.0, 1.5))), 18.0);
            float tint = mix(0.035, 0.075, edge);
            color = mix(color, vec3(uDark > 0.5 ? 0.10 : 0.92), tint);
            color += vec3(0.34, 0.40, 0.52) * fresnel * 0.34;
            color += vec3(1.0) * (rim * 0.18 + spec * 0.10);
            gl_FragColor = vec4(clamp(color, 0.0, 1.0), alpha);
        }
    """

    @Synchronized
    fun render(
        backdrop: Bitmap,
        x: Float,
        y: Float,
        width: Int,
        height: Int,
        screenWidth: Float,
        screenHeight: Float,
        radius: Float,
        ior: Float,
        thickness: Float,
        dispersion: Float,
        dark: Boolean
    ): Bitmap? {
        if (backdrop.isRecycled || width < 2 || height < 2) return null
        var display: EGLDisplay = EGL14.EGL_NO_DISPLAY
        var context: EGLContext = EGL14.EGL_NO_CONTEXT
        var surface: EGLSurface = EGL14.EGL_NO_SURFACE
        var outputTexture = 0
        var framebuffer = 0
        var inputTexture = 0
        try {
            display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
            if (display == EGL14.EGL_NO_DISPLAY) return null
            val versions = IntArray(2)
            if (!EGL14.eglInitialize(display, versions, 0, versions, 1)) return null
            val attrs = intArrayOf(
                EGL14.EGL_RENDERABLE_TYPE, 4,
                EGL14.EGL_SURFACE_TYPE, EGL14.EGL_PBUFFER_BIT,
                EGL14.EGL_RED_SIZE, 8, EGL14.EGL_GREEN_SIZE, 8,
                EGL14.EGL_BLUE_SIZE, 8, EGL14.EGL_ALPHA_SIZE, 8,
                EGL14.EGL_NONE
            )
            val configs = arrayOfNulls<EGLConfig>(1)
            val count = IntArray(1)
            if (!EGL14.eglChooseConfig(display, attrs, 0, configs, 0, 1, count, 0) || count[0] == 0) return null
            val config = configs[0] ?: return null
            val contextAttrs = intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE)
            context = EGL14.eglCreateContext(display, config, EGL14.EGL_NO_CONTEXT, contextAttrs, 0)
            val pbufferAttrs = intArrayOf(EGL14.EGL_WIDTH, width, EGL14.EGL_HEIGHT, height, EGL14.EGL_NONE)
            surface = EGL14.eglCreatePbufferSurface(display, config, pbufferAttrs, 0)
            if (context == EGL14.EGL_NO_CONTEXT || surface == EGL14.EGL_NO_SURFACE) return null
            if (!EGL14.eglMakeCurrent(display, surface, surface, context)) return null

            val program = createProgram(VERTEX, FRAGMENT)
            if (program == 0) return null
            inputTexture = textureFromBitmap(backdrop)
            val textures = IntArray(1)
            GLES20.glGenTextures(1, textures, 0)
            outputTexture = textures[0]
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, outputTexture)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
            GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGBA, width, height, 0, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, null)
            val fbos = IntArray(1)
            GLES20.glGenFramebuffers(1, fbos, 0)
            framebuffer = fbos[0]
            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, framebuffer)
            GLES20.glFramebufferTexture2D(GLES20.GL_FRAMEBUFFER, GLES20.GL_COLOR_ATTACHMENT0, GLES20.GL_TEXTURE_2D, outputTexture, 0)
            if (GLES20.glCheckFramebufferStatus(GLES20.GL_FRAMEBUFFER) != GLES20.GL_FRAMEBUFFER_COMPLETE) return null

            GLES20.glViewport(0, 0, width, height)
            GLES20.glClearColor(0f, 0f, 0f, 0f)
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
            GLES20.glUseProgram(program)
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, inputTexture)
            GLES20.glUniform1i(GLES20.glGetUniformLocation(program, "uBackdrop"), 0)
            uniform2(program, "uScreen", screenWidth, screenHeight)
            uniform4(program, "uRect", x / screenWidth, y / screenHeight, width / screenWidth, height / screenHeight)
            uniform2(program, "uSize", width.toFloat(), height.toFloat())
            GLES20.glUniform1f(GLES20.glGetUniformLocation(program, "uRadius"), radius)
            GLES20.glUniform1f(GLES20.glGetUniformLocation(program, "uIor"), ior)
            GLES20.glUniform1f(GLES20.glGetUniformLocation(program, "uThickness"), thickness)
            GLES20.glUniform1f(GLES20.glGetUniformLocation(program, "uDispersion"), dispersion)
            GLES20.glUniform1f(GLES20.glGetUniformLocation(program, "uDark"), if (dark) 1f else 0f)

            val vertices = floatArrayOf(
                -1f, -1f, 0f, 0f,  1f, -1f, 1f, 0f,
                -1f,  1f, 0f, 1f,  1f,  1f, 1f, 1f
            )
            val buffer: FloatBuffer = ByteBuffer.allocateDirect(vertices.size * 4)
                .order(ByteOrder.nativeOrder()).asFloatBuffer().put(vertices).also { it.position(0) }
            val stride = 4 * 4
            val pos = GLES20.glGetAttribLocation(program, "aPosition")
            val uv = GLES20.glGetAttribLocation(program, "aUv")
            buffer.position(0)
            GLES20.glEnableVertexAttribArray(pos)
            GLES20.glVertexAttribPointer(pos, 2, GLES20.GL_FLOAT, false, stride, buffer)
            buffer.position(2)
            GLES20.glEnableVertexAttribArray(uv)
            GLES20.glVertexAttribPointer(uv, 2, GLES20.GL_FLOAT, false, stride, buffer)
            GLES20.glEnable(GLES20.GL_BLEND)
            GLES20.glBlendFunc(GLES20.GL_ONE, GLES20.GL_ONE_MINUS_SRC_ALPHA)
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
            GLES20.glFinish()

            val pixels = ByteBuffer.allocateDirect(width * height * 4).order(ByteOrder.nativeOrder())
            GLES20.glReadPixels(0, 0, width, height, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, pixels)
            val raw = IntArray(width * height)
            for (row in 0 until height) for (col in 0 until width) {
                val i = (row * width + col) * 4
                val r = pixels.get(i).toInt() and 255
                val g = pixels.get(i + 1).toInt() and 255
                val b = pixels.get(i + 2).toInt() and 255
                val a = pixels.get(i + 3).toInt() and 255
                raw[(height - 1 - row) * width + col] = (a shl 24) or (r shl 16) or (g shl 8) or b
            }
            return Bitmap.createBitmap(raw, width, height, Bitmap.Config.ARGB_8888)
        } catch (_: Throwable) {
            return null
        } finally {
            if (display != EGL14.EGL_NO_DISPLAY) {
                if (EGL14.eglGetCurrentContext() != EGL14.EGL_NO_CONTEXT) EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
                if (framebuffer != 0) GLES20.glDeleteFramebuffers(1, intArrayOf(framebuffer), 0)
                if (outputTexture != 0) GLES20.glDeleteTextures(1, intArrayOf(outputTexture), 0)
                if (inputTexture != 0) GLES20.glDeleteTextures(1, intArrayOf(inputTexture), 0)
                if (surface != EGL14.EGL_NO_SURFACE) EGL14.eglDestroySurface(display, surface)
                if (context != EGL14.EGL_NO_CONTEXT) EGL14.eglDestroyContext(display, context)
                EGL14.eglTerminate(display)
            }
        }
    }

    private fun uniform2(p: Int, n: String, x: Float, y: Float) =
        GLES20.glUniform2f(GLES20.glGetUniformLocation(p, n), x, y)
    private fun uniform4(p: Int, n: String, x: Float, y: Float, z: Float, w: Float) =
        GLES20.glUniform4f(GLES20.glGetUniformLocation(p, n), x, y, z, w)

    private fun textureFromBitmap(bitmap: Bitmap): Int {
        val ids = IntArray(1)
        GLES20.glGenTextures(1, ids, 0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, ids[0])
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
        android.opengl.GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0)
        return ids[0]
    }

    private fun createProgram(vertex: String, fragment: String): Int {
        fun compile(type: Int, source: String): Int {
            val shader = GLES20.glCreateShader(type)
            GLES20.glShaderSource(shader, source)
            GLES20.glCompileShader(shader)
            val status = IntArray(1)
            GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0)
            if (status[0] == 0) {
                GLES20.glDeleteShader(shader)
                return 0
            }
            return shader
        }
        val vs = compile(GLES20.GL_VERTEX_SHADER, vertex)
        val fs = compile(GLES20.GL_FRAGMENT_SHADER, fragment)
        if (vs == 0 || fs == 0) return 0
        val program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, vs)
        GLES20.glAttachShader(program, fs)
        GLES20.glLinkProgram(program)
        val status = IntArray(1)
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, status, 0)
        GLES20.glDeleteShader(vs)
        GLES20.glDeleteShader(fs)
        if (status[0] == 0) {
            GLES20.glDeleteProgram(program)
            return 0
        }
        return program
    }
}
