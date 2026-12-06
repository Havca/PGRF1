package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;


public class Sphere extends Solid {

    private static final int STACKS = 12;
    private static final int SECTORS = 16;

    public Sphere() {
        super(
                buildVertexBuffer(STACKS, SECTORS),
                buildIndexBuffer(STACKS, SECTORS)
        );
    }

    private static VertexBuffer buildVertexBuffer(int stacks, int sectors) {
        int ringCount = stacks + 1;
        Point3D[] vertices = new Point3D[ringCount * sectors];

        double cx = 0;
        double cy = 0;
        double cz = 0;
        double radius = 0.35;

        int idx = 0;
        for (int r = 0; r < ringCount; r++) {
            double phi = Math.PI * r / stacks;
            double sinPhi = Math.sin(phi);
            double cosPhi = Math.cos(phi);
            double z = cz + radius * cosPhi;

            for (int s = 0; s < sectors; s++) {
                double theta = 2.0 * Math.PI * s / sectors;
                double x = cx + radius * sinPhi * Math.cos(theta);
                double y = cy + radius * sinPhi * Math.sin(theta);
                vertices[idx++] = new Point3D(x, y, z);
            }
        }

        return new VertexBuffer(vertices);
    }

    private static IndexBuffer buildIndexBuffer(int stacks, int sectors) {
        int ringCount = stacks + 1;

        int horizontalIndices = ringCount * sectors * 2;
        int verticalIndices = stacks * sectors * 2;
        int[] indices = new int[horizontalIndices + verticalIndices];

        int pos = 0;

        for (int r = 0; r < ringCount; r++) {
            int rowStart = r * sectors;
            for (int s = 0; s < sectors; s++) {
                int current = rowStart + s;
                int next = rowStart + ((s + 1) % sectors);
                indices[pos++] = current;
                indices[pos++] = next;
            }
        }

        for (int r = 0; r < stacks; r++) {
            int currentRow = r * sectors;
            int nextRow = (r + 1) * sectors;
            for (int s = 0; s < sectors; s++) {
                indices[pos++] = currentRow + s;
                indices[pos++] = nextRow + s;
            }
        }

        return new IndexBuffer(indices);
    }
}
