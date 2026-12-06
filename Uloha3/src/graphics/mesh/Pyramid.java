package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public class Pyramid extends Solid{
    public Pyramid()
    {
        super(
            new VertexBuffer(
                new Point3D(0.25, 0.25, 0),
                new Point3D(0.25, -0.25, 0),
                new Point3D(-0.25, -0.25, 0),
                new Point3D(-0.25, 0.25, 0),
                new Point3D(0, 0, 0.5)
            ),
            new IndexBuffer(0, 1, 1, 2, 2, 3, 3, 0, 4, 0, 4, 1, 4, 2, 4, 3)
        );
    }
}
