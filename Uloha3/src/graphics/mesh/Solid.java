package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.*;

public abstract class Solid {

    private final IndexBuffer indexBuffer;
    private final VertexBuffer vertexBuffer;
    private double transX, transY, transZ;
    private double rotX, rotY, rotZ;
    private double scaleX = 1.0, scaleY = 1.0, scaleZ = 1.0;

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

    public void setRotation(double x, double y, double z)
    {
        //Mod to avoid overflow
        rotX = (rotX + Math.toRadians(x)) % (2*Math.PI);
        rotY = (rotY + Math.toRadians(y)) % (2*Math.PI);
        rotZ = (rotZ + Math.toRadians(z)) % (2*Math.PI);
    }

    public void setTranslation(double x, double y, double z)
    {
        transX += x;
        transY += y;
        transZ += z;
    }

    public void setScale(double x, double y, double z)
    {
        scaleX = Math.max(0.1, scaleX + x);
        scaleY = Math.max(0.1, scaleY + y);
        scaleZ = Math.max(0.1, scaleZ + z);

    }

    public double[] getTranslation()
    {
        return new double[] {transX, transY, transZ};
    }

    public double[] getRotation()
    {
        return new double[] {Math.toDegrees(rotX), Math.toDegrees(rotY), Math.toDegrees(rotZ)};
    }

    public double[] getScale()
    {
        return new double[] {scaleX, scaleY, scaleZ};
    }

    public void resetTranslation()
    {
        transX = 0.0; transY = 0.0; transZ = 0.0;
    }

    public void resetRotation()
    {
        rotX = 0.0; rotY = 0.0; rotZ = 0.0;
    }

    public void resetScale()
    {
        scaleX = 1.0; scaleY = 1.0; scaleZ = 1.0;
    }



    public Mat4 getTransformationMatrix()
    {
        return new Mat4Transl(transX, transY, transZ).mul(new Mat4RotXYZ(rotX, rotY, rotZ)).mul(new Mat4Scale(scaleX, scaleY, scaleZ));
    }

    public IndexBuffer getIndexBuffer() {
        return indexBuffer;
    }

    public VertexBuffer getVertexBuffer() {
        return vertexBuffer;
    }

}
