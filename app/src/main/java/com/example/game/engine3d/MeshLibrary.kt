package com.example.game.engine3d

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class GpuMesh(vertices: FloatArray, normals: FloatArray, indices: ShortArray) {
    val indexCount: Int = indices.size
    private val vboIds = IntArray(3)

    init {
        GLES20.glGenBuffers(3, vboIds, 0)

        val vBuf: FloatBuffer = ByteBuffer.allocateDirect(vertices.size * 4)
            .order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
                put(vertices)
                position(0)
            }
        val nBuf: FloatBuffer = ByteBuffer.allocateDirect(normals.size * 4)
            .order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
                put(normals)
                position(0)
            }
        val iBuf: ShortBuffer = ByteBuffer.allocateDirect(indices.size * 2)
            .order(ByteOrder.nativeOrder()).asShortBuffer().apply {
                put(indices)
                position(0)
            }

        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vboIds[0])
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, vertices.size * 4, vBuf, GLES20.GL_STATIC_DRAW)

        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vboIds[1])
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, normals.size * 4, nBuf, GLES20.GL_STATIC_DRAW)

        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, vboIds[2])
        GLES20.glBufferData(GLES20.GL_ELEMENT_ARRAY_BUFFER, indices.size * 2, iBuf, GLES20.GL_STATIC_DRAW)

        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, 0)
    }

    fun draw(posLoc: Int, normalLoc: Int) {
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vboIds[0])
        GLES20.glEnableVertexAttribArray(posLoc)
        GLES20.glVertexAttribPointer(posLoc, 3, GLES20.GL_FLOAT, false, 0, 0)

        if (normalLoc >= 0) {
            GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vboIds[1])
            GLES20.glEnableVertexAttribArray(normalLoc)
            GLES20.glVertexAttribPointer(normalLoc, 3, GLES20.GL_FLOAT, false, 0, 0)
        }

        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, vboIds[2])
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, indexCount, GLES20.GL_UNSIGNED_SHORT, 0)
    }
}

class MeshLibrary {
    val cube: GpuMesh = buildCube()
    val sphere: GpuMesh = buildSphere(12, 16)
    val cylinder: GpuMesh = buildCylinder(14)
    val cone: GpuMesh = buildCone(12)
    val torus: GpuMesh = buildTorus(16, 10, 0.72f, 0.16f)
    val plane: GpuMesh = buildPlane()

    private fun buildPlane(): GpuMesh {
        val v = floatArrayOf(
            -0.5f, 0f, -0.5f,
            0.5f, 0f, -0.5f,
            0.5f, 0f, 0.5f,
            -0.5f, 0f, 0.5f
        )
        val n = floatArrayOf(
            0f, 1f, 0f,
            0f, 1f, 0f,
            0f, 1f, 0f,
            0f, 1f, 0f
        )
        val i = shortArrayOf(0, 2, 1, 0, 3, 2)
        return GpuMesh(v, n, i)
    }

    private fun buildCube(): GpuMesh {
        val v = floatArrayOf(
            // Front
            -0.5f,-0.5f, 0.5f,  0.5f,-0.5f, 0.5f,  0.5f, 0.5f, 0.5f, -0.5f, 0.5f, 0.5f,
            // Back
            0.5f,-0.5f,-0.5f, -0.5f,-0.5f,-0.5f, -0.5f, 0.5f,-0.5f,  0.5f, 0.5f,-0.5f,
            // Left
            -0.5f,-0.5f,-0.5f, -0.5f,-0.5f, 0.5f, -0.5f, 0.5f, 0.5f, -0.5f, 0.5f,-0.5f,
            // Right
            0.5f,-0.5f, 0.5f,  0.5f,-0.5f,-0.5f,  0.5f, 0.5f,-0.5f,  0.5f, 0.5f, 0.5f,
            // Top
            -0.5f, 0.5f, 0.5f,  0.5f, 0.5f, 0.5f,  0.5f, 0.5f,-0.5f, -0.5f, 0.5f,-0.5f,
            // Bottom
            -0.5f,-0.5f,-0.5f,  0.5f,-0.5f,-0.5f,  0.5f,-0.5f, 0.5f, -0.5f,-0.5f, 0.5f
        )
        val n = floatArrayOf(
            0f,0f,1f, 0f,0f,1f, 0f,0f,1f, 0f,0f,1f,
            0f,0f,-1f, 0f,0f,-1f, 0f,0f,-1f, 0f,0f,-1f,
            -1f,0f,0f, -1f,0f,0f, -1f,0f,0f, -1f,0f,0f,
            1f,0f,0f, 1f,0f,0f, 1f,0f,0f, 1f,0f,0f,
            0f,1f,0f, 0f,1f,0f, 0f,1f,0f, 0f,1f,0f,
            0f,-1f,0f, 0f,-1f,0f, 0f,-1f,0f, 0f,-1f,0f
        )
        val idx = mutableListOf<Short>()
        for (f in 0 until 6) {
            val base = (f * 4).toShort()
            idx.add(base); idx.add((base + 1).toShort()); idx.add((base + 2).toShort())
            idx.add(base); idx.add((base + 2).toShort()); idx.add((base + 3).toShort())
        }
        return GpuMesh(v, n, idx.toShortArray())
    }

    private fun buildSphere(stacks: Int, slices: Int): GpuMesh {
        val verts = mutableListOf<Float>()
        val norms = mutableListOf<Float>()
        val indices = mutableListOf<Short>()
        for (i in 0..stacks) {
            val phi = PI * i / stacks
            for (j in 0..slices) {
                val theta = 2.0 * PI * j / slices
                val x = (sin(phi) * cos(theta)).toFloat()
                val y = cos(phi).toFloat()
                val z = (sin(phi) * sin(theta)).toFloat()
                verts.add(x * 0.5f); verts.add(y * 0.5f); verts.add(z * 0.5f)
                norms.add(x); norms.add(y); norms.add(z)
            }
        }
        for (i in 0 until stacks) {
            for (j in 0 until slices) {
                val a = (i * (slices + 1) + j).toShort()
                val b = ((i + 1) * (slices + 1) + j).toShort()
                val c = ((i + 1) * (slices + 1) + j + 1).toShort()
                val d = (i * (slices + 1) + j + 1).toShort()
                indices.add(a); indices.add(b); indices.add(d)
                indices.add(b); indices.add(c); indices.add(d)
            }
        }
        return GpuMesh(verts.toFloatArray(), norms.toFloatArray(), indices.toShortArray())
    }

    private fun buildCylinder(seg: Int): GpuMesh {
        val verts = mutableListOf<Float>()
        val norms = mutableListOf<Float>()
        val indices = mutableListOf<Short>()
        for (i in 0..seg) {
            val a = (2.0 * PI * i / seg).toFloat()
            val x = cos(a) * 0.5f
            val z = sin(a) * 0.5f
            verts.add(x); verts.add(0.5f); verts.add(z)
            norms.add(cos(a)); norms.add(0f); norms.add(sin(a))
            verts.add(x); verts.add(-0.5f); verts.add(z)
            norms.add(cos(a)); norms.add(0f); norms.add(sin(a))
        }
        for (i in 0 until seg) {
            val t0 = (i * 2).toShort()
            val b0 = (i * 2 + 1).toShort()
            val t1 = ((i + 1) * 2).toShort()
            val b1 = ((i + 1) * 2 + 1).toShort()
            indices.add(t0); indices.add(b0); indices.add(t1)
            indices.add(b0); indices.add(b1); indices.add(t1)
        }
        // Top & bottom caps
        val topCenter = (verts.size / 3).toShort()
        verts.add(0f); verts.add(0.5f); verts.add(0f)
        norms.add(0f); norms.add(1f); norms.add(0f)
        for (i in 0..seg) {
            val a = (2.0 * PI * i / seg).toFloat()
            verts.add(cos(a) * 0.5f); verts.add(0.5f); verts.add(sin(a) * 0.5f)
            norms.add(0f); norms.add(1f); norms.add(0f)
        }
        for (i in 0 until seg) {
            indices.add(topCenter)
            indices.add((topCenter + 1 + i + 1).toShort())
            indices.add((topCenter + 1 + i).toShort())
        }
        val botCenter = (verts.size / 3).toShort()
        verts.add(0f); verts.add(-0.5f); verts.add(0f)
        norms.add(0f); norms.add(-1f); norms.add(0f)
        for (i in 0..seg) {
            val a = (2.0 * PI * i / seg).toFloat()
            verts.add(cos(a) * 0.5f); verts.add(-0.5f); verts.add(sin(a) * 0.5f)
            norms.add(0f); norms.add(-1f); norms.add(0f)
        }
        for (i in 0 until seg) {
            indices.add(botCenter)
            indices.add((botCenter + 1 + i).toShort())
            indices.add((botCenter + 1 + i + 1).toShort())
        }
        return GpuMesh(verts.toFloatArray(), norms.toFloatArray(), indices.toShortArray())
    }

    private fun buildCone(seg: Int): GpuMesh {
        val verts = mutableListOf<Float>()
        val norms = mutableListOf<Float>()
        val indices = mutableListOf<Short>()
        for (i in 0 until seg) {
            val a0 = (2.0 * PI * i / seg).toFloat()
            val a1 = (2.0 * PI * (i + 1) / seg).toFloat()
            val am = (a0 + a1) * 0.5f
            val nx = cos(am) * 0.89f
            val nz = sin(am) * 0.89f
            val base = (verts.size / 3).toShort()
            verts.add(0f); verts.add(0.5f); verts.add(0f)
            norms.add(nx); norms.add(0.45f); norms.add(nz)
            verts.add(cos(a0) * 0.5f); verts.add(-0.5f); verts.add(sin(a0) * 0.5f)
            norms.add(cos(a0) * 0.89f); norms.add(0.45f); norms.add(sin(a0) * 0.89f)
            verts.add(cos(a1) * 0.5f); verts.add(-0.5f); verts.add(sin(a1) * 0.5f)
            norms.add(cos(a1) * 0.89f); norms.add(0.45f); norms.add(sin(a1) * 0.89f)
            indices.add(base); indices.add((base + 1).toShort()); indices.add((base + 2).toShort())
        }
        return GpuMesh(verts.toFloatArray(), norms.toFloatArray(), indices.toShortArray())
    }

    private fun buildTorus(majorSeg: Int, minorSeg: Int, majorR: Float, minorR: Float): GpuMesh {
        val verts = mutableListOf<Float>()
        val norms = mutableListOf<Float>()
        val indices = mutableListOf<Short>()
        for (i in 0..majorSeg) {
            val u = (2.0 * PI * i / majorSeg).toFloat()
            val cu = cos(u); val su = sin(u)
            for (j in 0..minorSeg) {
                val v = (2.0 * PI * j / minorSeg).toFloat()
                val cv = cos(v); val sv = sin(v)
                val x = (majorR + minorR * cv) * cu
                val y = minorR * sv
                val z = (majorR + minorR * cv) * su
                verts.add(x); verts.add(y); verts.add(z)
                norms.add(cv * cu); norms.add(sv); norms.add(cv * su)
            }
        }
        for (i in 0 until majorSeg) {
            for (j in 0 until minorSeg) {
                val a = (i * (minorSeg + 1) + j).toShort()
                val b = ((i + 1) * (minorSeg + 1) + j).toShort()
                val c = ((i + 1) * (minorSeg + 1) + j + 1).toShort()
                val d = (i * (minorSeg + 1) + j + 1).toShort()
                indices.add(a); indices.add(b); indices.add(d)
                indices.add(b); indices.add(c); indices.add(d)
            }
        }
        return GpuMesh(verts.toFloatArray(), norms.toFloatArray(), indices.toShortArray())
    }
}
