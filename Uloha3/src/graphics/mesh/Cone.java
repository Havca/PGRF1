package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

import java.util.ArrayList;
import java.util.List;

public class Cone extends Solid {

    private static final int SEGMENTS = 12;

    public Cone() {
        super(
                buildVertexBuffer(SEGMENTS),
                buildIndexBuffer(SEGMENTS)
        );
    }

    private static VertexBuffer buildVertexBuffer(int segments) {
        Point3D apex = new Point3D(0.0, 0.0, 0.75);
        Point3D[] baseRim = createBaseRim(segments);

        List<Point3D> vertices = new ArrayList<>(segments + 1);
        vertices.add(apex);
        for (Point3D p : baseRim) {
            vertices.add(p);
        }

        return new VertexBuffer(vertices.toArray(new Point3D[0]));
    }

    private static IndexBuffer buildIndexBuffer(int segments) {
        int[] indices = new int[segments * 4];
        int apexIndex = 0;
        int pos = 0;

        //Connecting to apex
        for (int i = 0; i < segments; i++) {
            int baseIndex = i + 1;
            indices[pos++] = baseIndex;
            indices[pos++] = apexIndex;
        }

        //
        for (int i = 0; i < segments; i++) {
            int current = i + 1;
            int next = ((i + 1) % segments) + 1;
            indices[pos++] = current;
            indices[pos++] = next;
        }

        return new IndexBuffer(indices);
    }

    private static Point3D[] createBaseRim(int segments) {
        Point3D[] rim = new Point3D[segments];
        double centerX = 0.0;
        double centerY = 0.0;
        double radius = 0.25;
        double baseZ = 0.0;

        for (int i = 0; i < segments; i++) {
            double angle = 2.0 * Math.PI * i / segments;
            double x = centerX + radius * Math.cos(angle);
            double y = centerY + radius * Math.sin(angle);
            rim[i] = new Point3D(x, y, baseZ);
        }
        return rim;
    }
}