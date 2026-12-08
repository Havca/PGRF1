package controller;

import transforms.*;
import view.Canvas;

import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashSet;
import java.util.Set;

public final class CameraController extends MouseAdapter {


    private static final double MOVE_SPEED = 2.0;       // units per second
    private static final double TURN_SPEED = 0.5;       // radians per second
    private static final double DAMPING = 14.0;         // higher = snappier stop, lower = more glide
    private static final double FALLBACK_STEP = 0.1;
    private static final double FALLBACK_TURN = 0.05;

    private final Canvas canvas;
    private final Runnable onCameraChanged;
    private Mat4 projection;
    private boolean projectionPerspective = true;
    private final Set<Integer> pressedKeys = new HashSet<>();

    private Camera camera;
    private Point lastPosition;
    private final double near;
    private final double far;

    private double velForward = 0.0;
    private double velRight = 0.0;
    private double velUp = 0.0;
    private double velTurn = 0.0;

    public CameraController(Canvas canvas, Runnable onCameraChanged, double near, double far) {
        this.canvas = canvas;
        this.near = near;
        this.far = far;
        this.onCameraChanged = onCameraChanged;
        int width = canvas.getRaster().getWidth();
        int height = canvas.getRaster().getHeight();
        this.projection = createProjection(width, height, near, far);
        reset();
    }

    public boolean handleKeyPressed(int keyCode) {
        if (!isCameraKey(keyCode)) {
            if(keyCode == KeyEvent.VK_P)
            {
                switchProjection();
                onCameraChanged.run();
            }
            return false;
        }
        pressedKeys.add(keyCode);
        //applyDirectStep(keyCode);
        return true;
    }

    public boolean handleKeyReleased(int keyCode) {
        return pressedKeys.remove(keyCode);
    }

    public void clearPressedKeys() {
        pressedKeys.clear();
    }

    public boolean update(double dt) {
        if (dt <= 0.0) {
            return false;
        }

        double clampedDt = Math.min(dt, 0.05); // prevents huge jumps after pauses/breakpoints

        double targetForward = 0.0;
        double targetRight = 0.0;
        double targetUp = 0.0;
        double targetTurn = 0.0;

        if (pressedKeys.contains(KeyEvent.VK_W)) targetForward += MOVE_SPEED;
        if (pressedKeys.contains(KeyEvent.VK_S)) targetForward -= MOVE_SPEED;
        if (pressedKeys.contains(KeyEvent.VK_D)) targetRight += MOVE_SPEED;
        if (pressedKeys.contains(KeyEvent.VK_A)) targetRight -= MOVE_SPEED;

        if (pressedKeys.contains(KeyEvent.VK_SPACE) || pressedKeys.contains(KeyEvent.VK_SHIFT)) {
            targetUp += MOVE_SPEED;
        }
        if (pressedKeys.contains(KeyEvent.VK_CONTROL)) {
            targetUp -= MOVE_SPEED;
        }

        if (pressedKeys.contains(KeyEvent.VK_Q)) targetTurn += TURN_SPEED;
        if (pressedKeys.contains(KeyEvent.VK_E)) targetTurn -= TURN_SPEED;

        double horizMag = Math.hypot(targetForward, targetRight);
        if (horizMag > MOVE_SPEED) {
            double scale = MOVE_SPEED / horizMag;
            targetForward *= scale;
            targetRight *= scale;
        }

        double alpha = 1.0 - Math.exp(-DAMPING * clampedDt);
        velForward += (targetForward - velForward) * alpha;
        velRight += (targetRight - velRight) * alpha;
        velUp += (targetUp - velUp) * alpha;
        velTurn += (targetTurn - velTurn) * alpha;

        if (Math.abs(velForward) < 1e-4 && targetForward == 0.0) velForward = 0.0;
        if (Math.abs(velRight) < 1e-4 && targetRight == 0.0) velRight = 0.0;
        if (Math.abs(velUp) < 1e-4 && targetUp == 0.0) velUp = 0.0;
        if (Math.abs(velTurn) < 1e-4 && targetTurn == 0.0) velTurn = 0.0;

        boolean moved = false;

        double dForward = velForward * clampedDt;
        if (dForward > 0.0) {
            camera = camera.forward(dForward);
            moved = true;
        } else if (dForward < 0.0) {
            camera = camera.backward(-dForward);
            moved = true;
        }

        double dRight = velRight * clampedDt;
        if (dRight > 0.0) {
            camera = camera.right(dRight);
            moved = true;
        } else if (dRight < 0.0) {
            camera = camera.left(-dRight);
            moved = true;
        }

        double dUp = velUp * clampedDt;
        if (dUp > 0.0) {
            camera = camera.up(dUp);
            moved = true;
        } else if (dUp < 0.0) {
            camera = camera.down(-dUp);
            moved = true;
        }

        double dTurn = velTurn * clampedDt;
        if (Math.abs(dTurn) > 0.0) {
            camera = camera.addAzimuth(dTurn);
            moved = true;
        }

        if (moved && onCameraChanged != null) {
            onCameraChanged.run();
        }
        return moved;
    }

    public void reset() {
        camera = new Camera(new Vec3D(-2.0, 0.0, 0.0), 0.0, 0.0, 1.0, true);
        pressedKeys.clear();
        velForward = 0.0;
        velRight = 0.0;
        velUp = 0.0;
        velTurn = 0.0;
    }

    @Override
    public void mousePressed(MouseEvent e) {
        lastPosition = e.getPoint();
        canvas.requestFocusInWindow();
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (lastPosition == null) {
            return;
        }

        int deltaX = e.getX() - lastPosition.x;
        int deltaY = e.getY() - lastPosition.y;
        lastPosition = e.getPoint();
        rotate(deltaX, deltaY);
        onCameraChanged.run();
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        lastPosition = null;
    }

    public void switchProjection()
    {
        int width = canvas.getWidth();
        int height = canvas.getHeight();
        double aspect = (double) width / height;
        double k = 1.0 / aspect;
        double FOV = Math.toRadians(60.0);
        if(projectionPerspective)
        {
            projectionPerspective = !projectionPerspective;
            double dist = this.getCamera().getPosition().length();
            double h = 2.0 * dist * Math.tan(FOV / 2.0);
            double w = h / k;
            projection = new Mat4OrthoRH(w, h, near, far);
        }
        else
        {
            projectionPerspective = !projectionPerspective;
            projection = new Mat4PerspRH(FOV, k, near, far);

        }
    }

    private void rotate(int deltaX, int deltaY) {
        camera = camera.addAzimuth(-deltaX * 0.01).addZenith(-deltaY * 0.01);
    }

    private void applyDirectStep(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_W -> camera = camera.forward(FALLBACK_STEP);
            case KeyEvent.VK_S -> camera = camera.backward(FALLBACK_STEP);
            case KeyEvent.VK_A -> camera = camera.left(FALLBACK_STEP);
            case KeyEvent.VK_D -> camera = camera.right(FALLBACK_STEP);
            case KeyEvent.VK_Q -> camera = camera.addAzimuth(FALLBACK_TURN);
            case KeyEvent.VK_E -> camera = camera.addAzimuth(-FALLBACK_TURN);
            case KeyEvent.VK_SHIFT, KeyEvent.VK_SPACE -> camera = camera.up(FALLBACK_STEP);
            case KeyEvent.VK_CONTROL -> camera = camera.down(FALLBACK_STEP);
            default -> {
            }
        }
    }

    private static boolean isCameraKey(int keyCode) {
        return switch (keyCode) {
            case KeyEvent.VK_W,
                 KeyEvent.VK_S,
                 KeyEvent.VK_A,
                 KeyEvent.VK_D,
                 KeyEvent.VK_Q,
                 KeyEvent.VK_E,
                 KeyEvent.VK_SHIFT,
                 KeyEvent.VK_CONTROL,
                 KeyEvent.VK_SPACE -> true;
            default -> false;
        };
    }

    private static Mat4 createProjection(int width, int height, double near, double far) {
        if (!Double.isFinite(near) || !Double.isFinite(far) || near <= 0.0 || far <= near) {
            throw new IllegalArgumentException("Clipping planes must satisfy 0 < near < far");
        }
        double aspect = (double) width / height;
        return new Mat4PerspRH(Math.toRadians(60.0), 1.0 / aspect, near, far);
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Getters -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public Camera getCamera() {
        return camera;
    }

    public Mat4 getProjection() {
        return projection;
    }
}