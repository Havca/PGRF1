package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.*;

public abstract class Solid {

    private final IndexBuffer indexBuffer;
    private final VertexBuffer vertexBuffer;
    //private Mat4 transformationMatrix = new Mat4Identity();
    private Mat4 scaleTransform = new Mat4Scale(1.0);
    private Mat4 translateTransform = new Mat4Transl(1.0, 1.0, 1.0);
    private Mat4 rotateTransform = new Mat4RotXYZ(0, 0, 0);

    protected Solid(VertexBuffer vertexBuffer, IndexBuffer indexBuffer) {
        if (vertexBuffer == null || indexBuffer == null) {
            throw new IllegalArgumentException("Solid buffers must not be null");
        }
        if (indexBuffer.size() % 2 != 0) {
            throw new IllegalArgumentException("Edge index count must be divisible by two");
        }

        for (int i = 0; i < indexBuffer.size(); i++) {
            int vertexIndex = indexBuffer.get(i);
            if (vertexIndex < 0 || vertexIndex >= vertexBuffer.size()) {
                throw new IllegalArgumentException("Vertex index out of range: " + vertexIndex);
            }
        }

        this.vertexBuffer = vertexBuffer;
        this.indexBuffer = indexBuffer;
    }

    /*public void addTransformation(Mat4 t)
    {
        transformationMatrix.mul(t);
    }*/

    public void setRotateTransform(Mat4 rotateTransform) { this.rotateTransform = rotateTransform; }

    public void setScaleTransform(Mat4 scaleTransform) { this.scaleTransform = scaleTransform; }

    public void setTranslateTransform(Mat4 translateTransform) { this. translateTransform = translateTransform; }

    public Mat4 getTransformationMatrix()
    {
        return translateTransform.mul(rotateTransform).mul(scaleTransform);
    }

    public IndexBuffer getIndexBuffer() {
        return indexBuffer;
    }

    public VertexBuffer getVertexBuffer() {
        return vertexBuffer;
    }

}
