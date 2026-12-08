package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Cubic;
import transforms.Point3D;

public class VivianiCurve extends Solid{
    private final static int SEGMENTS = 100;



    public VivianiCurve(double radius)
    {
        super(
            new VertexBuffer(getVertices(radius)),
            new IndexBuffer(generateIndices())
        );
    }

    public static int[] generateIndices()
    {
        int[] indices = new int[SEGMENTS * 2];
        for(int i = 0; i < SEGMENTS; i++)
        {
            indices[i * 2] = i;
            indices[i * 2 + 1] = i + 1;
        }
        return indices;
    }

    public static Point3D[] getVertices(double radius)
    {
        Point3D[] vertices = new Point3D[SEGMENTS + 1];
        double maxT = 4.0 * Math.PI;

        for(int i = 0; i <= SEGMENTS; i++)
        {
            double t = maxT * ((double) i / SEGMENTS);

            double x = radius * Math.cos(t) * Math.cos(t);
            double y = radius * Math.cos(t) * Math.sin(t);
            double z = radius * Math.sin(t);

            vertices[i] = new Point3D(x, y, z);
        }

        return vertices;
    }
}
