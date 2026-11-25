package graphics.clipping;

import model.Line;
import model.Point;
import model.Polygon;

import java.awt.*;

public class CohenSutherlandClipper implements LineClipper{
    private final static int TOP = 0b0001;
    private final static int BOTTOM = 0b0010;
    private final static int RIGHT = 0b0100;
    private final static int LEFT = 0b1000;

    @Override
    public Line clip(Line line, Polygon boundary) {
        double x1 = line.getPoint1().getX();
        double y1 = line.getPoint1().getY();
        double x2 = line.getPoint2().getX();
        double y2 = line.getPoint2().getY();


        int minX = boundary.getLines().getFirst().getPoint1().getX();
        int maxX = boundary.getLines().getFirst().getPoint2().getX();

        int minY = boundary.getLines().get(1).getPoint1().getY();
        int maxY = boundary.getLines().get(1).getPoint2().getY();
        int codeP1 = getPositionCode(x1, y1, maxX, minX, maxY, minY);
        int codeP2 = getPositionCode(x2, y2, maxX, minX, maxY, minY);

        while(true)
        {
            if((codeP1 | codeP2) == 0) return new Line(new Point((int)Math.round(x1), (int)Math.round(y1)), new Point((int)Math.round(x2), (int)Math.round(y2)), Color.RED.getRGB());
            if((codeP1 & codeP2) != 0) return null;

            int c = codeP1 != 0 ? codeP1 : codeP2;
            double x = 0;
            double y = 0;
            if((c & TOP) != 0)
            {
                y = minY;
                x = x1 + (x2 - x1) * (minY - y1) / (y2 - y1);

            }
            else if((c & BOTTOM) !=  0)
            {
                y = maxY;
                x = x1 + (x2 - x1) * (maxY - y1) / (y2 - y1);
            }
            else if((c & LEFT) != 0)
            {
                x = minX;
                y = y1 + (y2 - y1) * (minX - x1) / (x2 - x1);
            }
            else if((c & RIGHT) != 0)
            {
                x = maxX;
                y = y1 + (y2 - y1) * (maxX - x1) / (x2 - x1);
            }

            if(c == codeP1)
            {
                x1 = x;
                y1 = y;
                codeP1 = getPositionCode(x1, y1, maxX, minX, maxY, minY);
            }
            else
            {
                x2 = x;
                y2 = y;
                codeP2 = getPositionCode(x2, y2, maxX, minX, maxY, minY);
            }
        }
    }

    private int getPositionCode(double x, double y, int maxX, int minX, int maxY, int minY)
    {
        //Code: TOP BOTTOM RIGHT LEFT
        int code = 0;
        if(x > maxX) {
            code |= RIGHT;
        } else if(x < minX) {
            code |= LEFT;
        }

        if(y > maxY) {
            code |= BOTTOM;
        } else if(y < minY) {
            code |= TOP;
        }
        return code;
    }
}