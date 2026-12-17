package com.example.game.engine3d

import android.opengl.GLES20

class ToonShaderProgram {
    val programId: Int
    val uMvpLoc: Int
    val uModelLoc: Int
    val uLightDirLoc: Int
    val uCameraPosLoc: Int
    val uColorLoc: Int
    val uRimColorLoc: Int
    val uEmissiveLoc: Int
    val aPosLoc: Int
    val aNormalLoc: Int

    val outlineProgramId: Int
    val outlineMvpLoc: Int
    val outlineThicknessLoc: Int
    val outlineColorLoc: Int
    val outlinePosLoc: Int
    val outlineNormalLoc: Int

    init {
        programId = linkProgram(TOON_VERTEX_SHADER, TOON_FRAGMENT_SHADER)
        uMvpLoc = GLES20.glGetUniformLocation(programId, "uMVP")
        uModelLoc = GLES20.glGetUniformLocation(programId, "uModel")
        uLightDirLoc = GLES20.glGetUniformLocation(programId, "uLightDir")
        uCameraPosLoc = GLES20.glGetUniformLocation(programId, "uCameraPos")
        uColorLoc = GLES20.glGetUniformLocation(programId, "uColor")
        uRimColorLoc = GLES20.glGetUniformLocation(programId, "uRimColor")
        uEmissiveLoc = GLES20.glGetUniformLocation(programId, "uEmissive")
        aPosLoc = GLES20.glGetAttribLocation(programId, "aPosition")
        aNormalLoc = GLES20.glGetAttribLocation(programId, "aNormal")

        outlineProgramId = linkProgram(OUTLINE_VERTEX_SHADER, OUTLINE_FRAGMENT_SHADER)
        outlineMvpLoc = GLES20.glGetUniformLocation(outlineProgramId, "uMVP")
        outlineThicknessLoc = GLES20.glGetUniformLocation(outlineProgramId, "uThickness")
        outlineColorLoc = GLES20.glGetUniformLocation(outlineProgramId, "uOutlineColor")
        outlinePosLoc = GLES20.glGetAttribLocation(outlineProgramId, "aPosition")
        outlineNormalLoc = GLES20.glGetAttribLocation(outlineProgramId, "aNormal")
    }

    private fun compileShader(type: Int, code: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, code)
        GLES20.glCompileShader(shader)
        return shader
    }

    private fun linkProgram(vs: String, fs: String): Int {
        val v = compileShader(GLES20.GL_VERTEX_SHADER, vs)
        val f = compileShader(GLES20.GL_FRAGMENT_SHADER, fs)
        val p = GLES20.glCreateProgram()
        GLES20.glAttachShader(p, v)
        GLES20.glAttachShader(p, f)
        GLES20.glLinkProgram(p)
        GLES20.glDeleteShader(v)
        GLES20.glDeleteShader(f)
        return p
    }

    companion object {
        private const val TOON_VERTEX_SHADER = """
            uniform mat4 uMVP;
            uniform mat4 uModel;
            attribute vec3 aPosition;
            attribute vec3 aNormal;
            varying vec3 vWorldPos;
            varying vec3 vWorldNormal;
            void main() {
                vec4 worldPos = uModel * vec4(aPosition, 1.0);
                vWorldPos = worldPos.xyz;
                vWorldNormal = normalize(mat3(uModel) * aNormal);
                gl_Position = uMVP * vec4(aPosition, 1.0);
            }
        """

        private const val TOON_FRAGMENT_SHADER = """
            precision mediump float;
            uniform vec3 uLightDir;
            uniform vec3 uCameraPos;
            uniform vec4 uColor;
            uniform vec3 uRimColor;
            uniform float uEmissive;
            varying vec3 vWorldPos;
            varying vec3 vWorldNormal;
            void main() {
                vec3 N = normalize(vWorldNormal);
                vec3 L = normalize(uLightDir);
                vec3 V = normalize(uCameraPos - vWorldPos);

                float ndotl = dot(N, L);
                // 3-band anime cel-shading
                float shade = 0.42;
                if (ndotl > 0.55) {
                    shade = 1.05;
                } else if (ndotl > 0.12) {
                    shade = 0.80;
                } else if (ndotl > -0.20) {
                    shade = 0.58;
                }

                // Specular anime highlight
                vec3 H = normalize(L + V);
                float spec = smoothstep(0.92, 0.96, max(dot(N, H), 0.0)) * 0.25;

                // Rim lighting
                float rim = pow(1.0 - max(dot(N, V), 0.0), 3.0);
                float rimBand = smoothstep(0.45, 0.65, rim) * 0.55;

                vec3 lit = uColor.rgb * max(shade, uEmissive) + vec3(spec) + uRimColor * rimBand;
                lit = mix(lit, uColor.rgb * 1.35, clamp(uEmissive, 0.0, 1.0));
                gl_FragColor = vec4(lit, uColor.a);
            }
        """

        private const val OUTLINE_VERTEX_SHADER = """
            uniform mat4 uMVP;
            uniform float uThickness;
            attribute vec3 aPosition;
            attribute vec3 aNormal;
            void main() {
                vec3 extruded = aPosition + normalize(aNormal) * uThickness;
                gl_Position = uMVP * vec4(extruded, 1.0);
            }
        """

        private const val OUTLINE_FRAGMENT_SHADER = """
            precision mediump float;
            uniform vec4 uOutlineColor;
            void main() {
                gl_FragColor = uOutlineColor;
            }
        """
    }
}
