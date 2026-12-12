package controller;

import rasterize.LineRasterizer;
import rasterize.LineRasterizerGraphics;
import renderer.WireRenderer;
import solid.*;
import transforms.*;
import view.Panel;

import javax.swing.*;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class Controller3D {
    private final Panel panel;
    private LineRasterizer lr;
    private WireRenderer renderer;
    private Camera camera;
    private Mat4 proj;
    private boolean perspective = true;
    private int lastX = 0, lastY = 0;
    private double mouseSensitivity = 0.005;
    private Solid axisX, axisY, axisZ, arrow, cube, kuzel, torus, helicoid;
    private Curve bezierCurve, fergusonCurve, coonsCurve;
    private List<Solid> solids;
    private List<Solid> axisLines;
    private int activeSolidIndex = 0;
    private Solid gizmoX, gizmoY, gizmoZ;
    private JSlider tx, ty, tz, rx, ry, rz, scale;
    private JCheckBox perspectiveBox;
    private double angle = 0;
    private Mat4 torusPose = new Mat4Transl(-1, 1, 0); // kvuli animaci

    public Controller3D(Panel panel) {
        this.panel = panel;

        lr = new LineRasterizerGraphics(panel.getRaster());

        renderer = new WireRenderer(lr, panel.getRaster().getWidth(), panel.getRaster().getHeight());

        // vytvorim kameru
        camera = new Camera()
                .withPosition(new Vec3D(0.2, -1.5, 1))
                .withAzimuth(Math.toRadians(90))
                .withZenith(Math.toRadians(-25))
                .withFirstPerson(true);

        // predam view matici rendereru
        renderer.setView(camera.getViewMatrix());

        setProjection();
        initScene();
        initControls();
        initListeners();
        drawScene();

        new Timer(10, e -> {
            angle = (angle + 0.001) % (2 * Math.PI);
            torus.setModel(new Mat4RotZ(angle).mul(torusPose));
            drawScene();
        }).start();
    }

    private void initListeners() {
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                lastX = e.getX();
                lastY = e.getY();
                panel.requestFocusInWindow();

                drawScene();
            }
        });

        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_W:
                        camera = camera.forward(0.25);
                        renderer.setView(camera.getViewMatrix());
                        break;
                    case KeyEvent.VK_A:
                        camera = camera.left(0.25);
                        renderer.setView(camera.getViewMatrix());
                        break;
                    case KeyEvent.VK_S:
                        camera = camera.backward(0.25);
                        renderer.setView(camera.getViewMatrix());
                        break;
                    case KeyEvent.VK_D:
                        camera = camera.right(0.25);
                        renderer.setView(camera.getViewMatrix());
                        break;
                    case KeyEvent.VK_SHIFT:
                        camera = camera.up(0.25);
                        renderer.setView(camera.getViewMatrix());
                        break;
                    case KeyEvent.VK_CONTROL:
                        camera = camera.down(0.25);
                        renderer.setView(camera.getViewMatrix());
                        break;
                    case KeyEvent.VK_Q:
                        camera = camera.addAzimuth(0.1);
                        renderer.setView(camera.getViewMatrix());
                        break;
                    case KeyEvent.VK_E:
                        camera = camera.addAzimuth(-0.1);
                        renderer.setView(camera.getViewMatrix());
                        break;
                    case KeyEvent.VK_P:
                        perspectiveBox.setSelected(!perspectiveBox.isSelected());
                        break;
                    case KeyEvent.VK_SPACE:
                        activeSolidIndex = (activeSolidIndex + 1) % solids.size();
                        setActiveSolid();
                        break;
                }
                drawScene();
            }
        });

        panel.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                int dx = e.getX() - lastX;
                int dy = e.getY() - lastY;
                lastX = e.getX();
                lastY = e.getY();

                camera = camera.addAzimuth(-dx * mouseSensitivity)
                            .addZenith(-dy * mouseSensitivity);
                renderer.setView(camera.getViewMatrix());
                drawScene();
            }
        });
    }

    private void drawScene() {
        panel.getRaster().clear();

        setActiveSolid();
        Solid active = solids.get(activeSolidIndex);
        renderGizmo(active);

        for (Solid solid : solids) {
            renderer.render(solid);
        }
        for (Solid solid : axisLines) {
            renderer.render(solid);
        }
        panel.repaint();
    }

    private void initScene() {
        axisX = new AxisX();
        axisY = new AxisY();
        axisZ = new AxisZ();
        arrow = new Arrow();
        cube = new Cube();
        kuzel = new Kuzel();
        torus = new Torus();
        helicoid = new Helicoid();

        Point3D start = new Point3D(0, 0, 0);
        Point3D end = new Point3D(1, 1, 1);
        bezierCurve = new Curve(Cubic.BEZIER,
                start,
                new Point3D(1.2, -0.4, 0.2),
                new Point3D(-0.2, 1.3, 0.6),
                end);
        fergusonCurve = new Curve(Cubic.FERGUSON,
                start,
                end,
                new Point3D(1.5, -0.5, 0),
                new Point3D(0, 1.2, -0.4));
        coonsCurve = new Curve(Cubic.COONS,
                new Point3D(-4.8, 0, -1.2),
                new Point3D(1.2, -0.3, 0.2),
                new Point3D(0, 1.2, 0.4),
                new Point3D(4.8, 1.5, 4.2));

        Mat4 onCube = new Mat4Transl(0.5, 0.5, 0.5);
        cube.setModel(onCube);
        bezierCurve.setModel(onCube);
        fergusonCurve.setModel(onCube);
        coonsCurve.setModel(onCube);
        arrow.setModel(new Mat4RotZ(Math.toRadians(25)));
        kuzel.setModel(new Mat4Transl(0, 0, 0.5));
        torus.setModel(new Mat4Transl(-1, 1, 0));
        helicoid.setModel(new Mat4Transl(2, -1, 0));

        axisLines = List.of(axisX, axisY, axisZ);
        solids = List.of(arrow, bezierCurve, fergusonCurve, coonsCurve, cube, kuzel, torus, helicoid);
        gizmoX = new AxisX();
        gizmoY = new AxisY();
        gizmoZ = new AxisZ();
    }

    private void setProjection() {
        double k = panel.getRaster().getHeight() / (double) panel.getRaster().getWidth();
        if (perspective) {
            proj = new Mat4PerspRH(Math.toRadians(90), k, 0.1, 100);
        } else {
            double w = 4;
            proj = new Mat4OrthoRH(w, w * k, 0.1, 100);
        }
        renderer.setProj(proj);
    }

    private void setActiveSolid() {
        solids.get(activeSolidIndex).setColor(0xffff00);
        for (int i = 0; i < solids.size(); i++) {
            if (i != activeSolidIndex) {
                solids.get(i).setColor(0xffffff);
            }
        }
    }

    private void renderGizmo(Solid active) {
        Vec3D c = active.centerOf();
        Mat4 gizmo = new Mat4Scale(0.3)
                .mul(new Mat4Transl(c.getX(), c.getY(), c.getZ()))
                .mul(active.getModel());

        for (Solid axis : List.of(gizmoX, gizmoY, gizmoZ)) {
            axis.setModel(gizmo);
            renderer.render(axis);
        }
    }

    private void initControls() {
        JPanel controls = new JPanel();
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
        controls.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        controls.setFocusable(false);

        tx = addSlider(controls, "Translace X", -100, 100, 0);
        ty = addSlider(controls, "Translace Y", -100, 100, 0);
        tz = addSlider(controls, "Translace Z", -100, 100, 0);
        rx = addSlider(controls, "Rotace X", -180, 180, 0);
        ry = addSlider(controls, "Rotace Y", -180, 180, 0);
        rz = addSlider(controls, "Rotace Z", -180, 180, 0);
        scale = addSlider(controls, "Scale", 10, 300, 100);
        JSlider precision = addSlider(controls, "Presnost krivky", 4, 100, 100);

        perspectiveBox = new JCheckBox("Perspektiva", perspective);
        perspectiveBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        perspectiveBox.setFocusable(false);
        controls.add(perspectiveBox);

        ChangeListener listener = e -> {
            applyActiveTransform();
            drawScene();
        };
        for (JSlider slider : List.of(tx, ty, tz, rx, ry, rz, scale)) {
            slider.addChangeListener(listener);
        }
        precision.addChangeListener(e -> {
            int segments = precision.getValue();
            bezierCurve.setSegments(segments);
            fergusonCurve.setSegments(segments);
            coonsCurve.setSegments(segments);
            drawScene();
        });
        perspectiveBox.addItemListener(e -> {
            perspective = perspectiveBox.isSelected();
            setProjection();
            drawScene();
        });

        panel.getParent().add(controls, BorderLayout.EAST);
        SwingUtilities.getWindowAncestor(panel).pack();
        panel.requestFocusInWindow();
    }

    private JSlider addSlider(JPanel controls, String label, int min, int max, int value) {
        JLabel jLabel = new JLabel(label);
        jLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        controls.add(jLabel);

        JSlider slider = new JSlider(min, max, value);
        slider.setAlignmentX(Component.LEFT_ALIGNMENT);
        slider.setFocusable(false);
        slider.setMaximumSize(new Dimension(220, slider.getPreferredSize().height));
        controls.add(slider);
        return slider;
    }

    private void applyActiveTransform() {
        Solid active = solids.get(activeSolidIndex);
        Vec3D c = active.centerOf();
        active.setModel(new Mat4Transl(-c.getX(), -c.getY(), -c.getZ())
                .mul(new Mat4Scale(scale.getValue() / 100.0))
                .mul(new Mat4RotXYZ(
                        Math.toRadians(rx.getValue()),
                        Math.toRadians(ry.getValue()),
                        Math.toRadians(rz.getValue())))
                .mul(new Mat4Transl(c.getX(), c.getY(), c.getZ()))
                .mul(new Mat4Transl(tx.getValue() / 100.0, ty.getValue() / 100.0, tz.getValue() / 100.0)));
        if (active == torus) {
            torusPose = active.getModel();
        }
    }

}
