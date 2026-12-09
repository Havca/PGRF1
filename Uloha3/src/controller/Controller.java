package controller;

import graphics.mesh.*;
import graphics.rasterizer.GraphicsLineRasterizer;
import graphics.rasterizer.WireframeMeshRenderer;
import transforms.*;
import view.Canvas;
import view.gui.Toolbar;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.HashMap;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;

import static javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW;
import static javax.swing.KeyStroke.getKeyStroke;

public class Controller {
    //Test objects
    private final Arrow arrow;
    private final Cube testCube;
    private final Pyramid testPyramid;
    private final Cone testCone;
    private final Sphere testSphere;
    private final Solid coon;
    private final Solid ferguson;
    private final Solid bezier;
    private final Solid viviani;

    private final Canvas canvas;
    private final Toolbar toolbar;
    private final CameraController cameraController;
    private final WireframeMeshRenderer meshRenderer;
    private final Timer movementTimer;
    private final Timer animationTimer;
    private final HashMap<String, Solid> objectNames = new HashMap<>();
    private long lastTickNanos = System.nanoTime();

    public Controller(Canvas canvas, Toolbar toolbar) {
        this.canvas = canvas;
        this.toolbar = toolbar;
        this.canvas.setFocusable(true);
        this.meshRenderer = new WireframeMeshRenderer(
                new GraphicsLineRasterizer(canvas.getRaster()),
                canvas.getRaster().getWidth(),
                canvas.getRaster().getHeight()
        );

        this.arrow = new Arrow();
        this.testCube = new Cube();
        this.testPyramid = new Pyramid();
        this.testCone = new Cone();
        this.testSphere = new Sphere();
        this.coon = Curve.coons();
        this.ferguson = Curve.ferguson();
        this.bezier = Curve.bezier();
        this.viviani = new VivianiCurve(1.0);

        toolbar.registerShapeOption("Krychle");
        toolbar.registerShapeOption("Pyramida");
        toolbar.registerShapeOption("Kuzel");
        toolbar.registerShapeOption("Koule");
        toolbar.registerShapeOption("Bezier");
        toolbar.registerShapeOption("Coons");
        toolbar.registerShapeOption("Ferguson");
        toolbar.registerShapeOption("Viviani");
        toolbar.getShapeOptions().get("Krychle").setSelected(true);
        toolbar.getShapeOptions().get("Pyramida").setSelected(true);
        toolbar.getShapeOptions().get("Kuzel").setSelected(true);
        toolbar.getShapeOptions().get("Koule").setSelected(true);
        toolbar.getShapeOptions().get("Bezier").setSelected(true);
        toolbar.getShapeOptions().get("Coons").setSelected(true);
        toolbar.getShapeOptions().get("Ferguson").setSelected(true);
        toolbar.getShapeOptions().get("Viviani").setSelected(true);
        objectNames.put("Krychle", testCube);
        objectNames.put("Pyramida", testPyramid);
        objectNames.put("Kuzel", testCone);
        objectNames.put("Koule", testSphere);
        objectNames.put("Bezier", bezier);
        objectNames.put("Coons", coon);
        objectNames.put("Ferguson", ferguson);
        objectNames.put("Viviani", viviani);

        this.cameraController = new CameraController(canvas, this::render, 0.1, 100.0);
        this.movementTimer = new Timer(16, _ -> stepCameraMovement());
        this.animationTimer = new Timer(16, _ -> { testCube.setRotation(1.0, -1.0, 1.0); render(); });

    }

    public void init() {
        registerToolbarActions();
        registerShapesPopupListener();
        registerInputListeners();
        registerResetShortcut();
        lastTickNanos = System.nanoTime();
        movementTimer.start();
        animationTimer.start();
        stageShowcase();
        render();
    }

    private void stepCameraMovement() {
        long now = System.nanoTime();
        double dt = Math.clamp((double)(now - lastTickNanos) / 1_000_000_000.0, 0.0, 0.05);
        lastTickNanos = now;
        testCube.setRotation(0.0, 0.0, 1.0);

        // cameraController.update(dt) invokes onCameraChanged (this::render) when moved is true
        cameraController.update(dt);
    }

    private void registerToolbarActions() {
        toolbar.getAxesCheckBox().addActionListener(_ -> render());
        toolbar.getArrowCheckBox().addActionListener(_ -> render());
        toolbar.getResetButton().addActionListener(_ -> resetScene());
        toolbar.getShapesButton().addActionListener(_ -> showShapesMenu());
        toolbar.getShapeOptions().get("Krychle").addActionListener(_ -> render());
        toolbar.getShapeOptions().get("Pyramida").addActionListener(_ -> render());
        toolbar.getShapeOptions().get("Kuzel").addActionListener(_ -> render());
        toolbar.getShapeOptions().get("Koule").addActionListener(_ -> render());
        toolbar.getShapeOptions().get("Bezier").addActionListener(_ -> render());
        toolbar.getShapeOptions().get("Coons").addActionListener(_ -> render());
        toolbar.getShapeOptions().get("Ferguson").addActionListener(_ -> render());
        toolbar.getShapeOptions().get("Viviani").addActionListener(_ -> render());

        toolbar.getSelectedShapeButton().addActionListener(_ ->
                toolbar.getSelectedShapePopup().show(
                        toolbar.getSelectedShapeButton(), 0,
                        toolbar.getSelectedShapeButton().getHeight()
                )
        );
        toolbar.setOnShapeSelected(_ -> render());

        toolbar.setOnTransformStep((type, axis, direction) -> {
            String selectedName = toolbar.getSelectedShape();
            if(selectedName == null)
            {
                return;
            }

            Solid selected = objectNames.get(selectedName);
            switch (type)
            {
                case TRANSLATION -> {
                    double delta = 0.1 * direction;
                    switch (axis)
                    {
                         case X -> selected.setTranslation(delta, 0, 0);
                         case Y -> selected.setTranslation(0, delta, 0);
                         case Z -> selected.setTranslation(0, 0, delta);
                    }
                }
                case ROTATION -> {
                    double delta = 15 * direction;
                    switch (axis)
                    {
                        case X -> selected.setRotation(delta, 0, 0);
                        case Y -> selected.setRotation(0, delta, 0);
                        case Z -> selected.setRotation(0, 0, delta);
                    }
                }
                case SCALE -> {
                    double delta = 0.1 * direction;
                    switch (axis)
                    {
                        case X -> selected.setScale(delta, 0, 0);
                        case Y -> selected.setScale(0, delta, 0);
                        case Z -> selected.setScale(0, 0, delta);
                    }
                }
            }
            updateToolbarValues(selected);
            render();
        });

        toolbar.setOnTransformReset(type -> {
            String selectedName = toolbar.getSelectedShape();
            if(selectedName == null)
            {
                return;
            }
            Solid selected = objectNames.get(selectedName);
            switch (type)
            {
                case TRANSLATION -> selected.resetTranslation();
                case ROTATION -> selected.resetRotation();
                case SCALE -> selected.resetScale();
            }

            updateToolbarValues(selected);
            render();
        });

    }

    private void showShapesMenu() {
        toolbar.getShapesPopup().show(
                toolbar.getShapesButton(), 0,
                toolbar.getShapesButton().getHeight()
        );
    }

    private void restoreToolbarFocus() {
        SwingUtilities.invokeLater(toolbar::requestFocusInWindow);
    }

    private void registerShapesPopupListener() {
        toolbar.getShapesPopup().addPopupMenuListener(new PopupMenuListener() {
            @Override
            public void popupMenuCanceled(PopupMenuEvent e) {
                restoreToolbarFocus();
            }

            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent e) {}

            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
                restoreToolbarFocus();
            }
        });
    }

    private void registerResetShortcut() {
        // A window-level binding lets R reset the scene even when the canvas does not have focus.
        canvas.getInputMap(WHEN_IN_FOCUSED_WINDOW).put(getKeyStroke(KeyEvent.VK_R, 0), "resetScene");
        canvas.getActionMap().put("resetScene", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resetScene();
            }
        });
    }

    private void registerInputListeners() {
        canvas.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                cameraController.handleKeyPressed(e.getKeyCode());
            }

            @Override
            public void keyReleased(KeyEvent e) {
                cameraController.handleKeyReleased(e.getKeyCode());
            }
        });

        canvas.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                cameraController.clearPressedKeys();
            }
        });

        canvas.addMouseMotionListener(cameraController);
        canvas.addMouseListener(cameraController);
    }

    private void render() {
        canvas.clear();
        Camera camera = cameraController.getCamera();
        Mat4 projection = cameraController.getProjection();

        var selectedShape = toolbar.getSelectedShape();

        if (toolbar.getArrowCheckBox().isSelected()) {
            meshRenderer.renderTransformed(arrow, camera, projection, Color.white.getRGB());
        }

        if (toolbar.getShapeOptions().get("Krychle").isSelected()) {
            var renderColor = (selectedShape != null && selectedShape.equals("Krychle")) ? Color.YELLOW.getRGB() : Color.white.getRGB();
            meshRenderer.renderTransformed(testCube, testCube.getTransformationMatrix(), camera, projection, renderColor);
        }

        if (toolbar.getShapeOptions().get("Pyramida").isSelected()) {
            var renderColor = (selectedShape != null && selectedShape.equals("Pyramida")) ? Color.YELLOW.getRGB() : Color.white.getRGB();
            meshRenderer.renderTransformed(testPyramid, testPyramid.getTransformationMatrix(), camera, projection, renderColor);
        }

        if (toolbar.getShapeOptions().get("Kuzel").isSelected()) {
            var renderColor = (selectedShape != null && selectedShape.equals("Kuzel")) ? Color.YELLOW.getRGB() : Color.white.getRGB();
            meshRenderer.renderTransformed(testCone, testCone.getTransformationMatrix(), camera, projection, renderColor);
        }

        if (toolbar.getShapeOptions().get("Koule").isSelected()) {
            var renderColor = (selectedShape != null && selectedShape.equals("Koule")) ? Color.YELLOW.getRGB() : Color.white.getRGB();
            meshRenderer.renderTransformed(testSphere, testSphere.getTransformationMatrix(), camera, projection, renderColor);
        }

        if (toolbar.getShapeOptions().get("Bezier").isSelected()) {
            var renderColor = (selectedShape != null && selectedShape.equals("Bezier")) ? Color.YELLOW.getRGB() : Color.white.getRGB();
            meshRenderer.renderTransformed(bezier, bezier.getTransformationMatrix(), camera, projection, renderColor);
        }

        if (toolbar.getShapeOptions().get("Coons").isSelected()) {
            var renderColor = (selectedShape != null && selectedShape.equals("Coons")) ? Color.YELLOW.getRGB() : Color.white.getRGB();
            meshRenderer.renderTransformed(coon, coon.getTransformationMatrix(), camera, projection, renderColor);
        }

        if (toolbar.getShapeOptions().get("Ferguson").isSelected()) {
            var renderColor = (selectedShape != null && selectedShape.equals("Ferguson")) ? Color.YELLOW.getRGB() : Color.white.getRGB();
            meshRenderer.renderTransformed(ferguson, ferguson.getTransformationMatrix(), camera, projection, renderColor);
        }

        if (toolbar.getShapeOptions().get("Viviani").isSelected()) {
            var renderColor = (selectedShape != null && selectedShape.equals("Viviani")) ? Color.YELLOW.getRGB() : Color.white.getRGB();
            meshRenderer.renderTransformed(viviani, viviani.getTransformationMatrix(), camera, projection, renderColor);
        }

        if (toolbar.getAxesCheckBox().isSelected()) {
            meshRenderer.renderLine(new Point3D(-1.1, 0.0, 0.0), new Point3D(1.1, 0.0, 0.0), camera, projection, Color.red.getRGB());
            meshRenderer.renderLine(new Point3D(0.0, -1.1, 0.0), new Point3D(0.0, 1.1, 0.0), camera, projection, Color.green.getRGB());
            meshRenderer.renderLine(new Point3D(0.0, 0.0, -1.1), new Point3D(0.0, 0.0, 1.1), camera, projection, Color.blue.getRGB());
        }
        canvas.repaint();
    }

    private void resetScene() {
        toolbar.getAxesCheckBox().setSelected(false);
        toolbar.getArrowCheckBox().setSelected(false);
        toolbar.getShapeOptions().get("Krychle").setSelected(true);
        toolbar.getShapeOptions().get("Pyramida").setSelected(true);
        toolbar.getShapeOptions().get("Kuzel").setSelected(true);
        toolbar.getShapeOptions().get("Koule").setSelected(true);

        cameraController.reset();
        render();
    }

    private void updateToolbarValues(Solid object)
    {
        double[] translation = object.getTranslation();
        double[] rotation = object.getRotation();
        double[] scale = object.getScale();

        toolbar.setTransformValues(
            Toolbar.TransformType.TRANSLATION,
            String.format("%.1f", translation[0]),
            String.format("%.1f", translation[1]),
            String.format("%.1f", translation[2])
        );
        toolbar.setTransformValues(
            Toolbar.TransformType.ROTATION,
            String.format("%.1f", rotation[0]),
            String.format("%.1f", rotation[1]),
            String.format("%.1f", rotation[2])
        );
        toolbar.setTransformValues(
            Toolbar.TransformType.SCALE,
            String.format("%.1f", scale[0]),
            String.format("%.1f", scale[1]),
            String.format("%.1f", scale[2])
        );

    }

    private void stageShowcase()
    {
        testCube.setRotation(0.0, 60.0, 0.0);
        testCube.setTranslation(-0.1, 1.2, 1.7);

        testPyramid.setTranslation(0.3, -0.9, 0.2);
        testPyramid.setRotation(0.0, -30.0, 0.0);

        testCone.setTranslation(-0.2, 0.4, 0.3);
        testCone.setRotation(0.0, 165.0, 0.0);

        testSphere.setTranslation(-2.0, -0.9, -0.5);
        testSphere.setScale(-0.5, -0.5, -0.5);

        viviani.setTranslation(-0.2, -0.5, 0.0);
        viviani.setRotation(0.0, 0.0, 60.0);
    }
}