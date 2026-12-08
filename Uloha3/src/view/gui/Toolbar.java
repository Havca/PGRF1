package view.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JRadioButton;
import javax.swing.SwingConstants;

import view.gui.icons.ShapesIcon;

public final class Toolbar extends JPanel {

    public enum TransformType {
        TRANSLATION,
        ROTATION,
        SCALE
    }

    public enum Axis {
        X,
        Y,
        Z
    }

    @FunctionalInterface
    public interface TransformStepListener {
        void onStep(TransformType type, Axis axis, int direction);
    }

    @FunctionalInterface
    public interface TransformResetListener {
        void onReset(TransformType type);
    }

    private static final Color DIVIDER = new Color(0x3A3E43);
    private static final Color BACKGROUND = new Color(0x25282C);
    private static final String DEFAULT_SELECTED_SHAPE_TEXT = "Vybrany objekt";

    private final Button resetButton;
    private final Button shapesButton;
    private final CheckBox arrowCheckBox;
    private final CheckBox axesCheckBox;
    private final JPopupMenu shapesPopup;
    private final JPanel shapeOptionsPanel = new JPanel();
    private final Map<String, CheckBox> shapeOptions = new LinkedHashMap<>();

    private final Button selectedShapeButton;
    private final JPopupMenu selectedShapePopup;
    private final JPanel selectedShapeOptionsPanel = new JPanel();
    private final ButtonGroup selectedShapeGroup = new ButtonGroup();
    private final Map<String, JRadioButton> selectedShapeOptions = new LinkedHashMap<>();

    private final Button translationButton;
    private final Button rotationButton;
    private final Button scaleButton;
    private final JPopupMenu translationPopup;
    private final JPopupMenu rotationPopup;
    private final JPopupMenu scalePopup;
    private final Map<Axis, JLabel> translationValueLabels = new LinkedHashMap<>();
    private final Map<Axis, JLabel> rotationValueLabels = new LinkedHashMap<>();
    private final Map<Axis, JLabel> scaleValueLabels = new LinkedHashMap<>();

    private String selectedShape;
    private Consumer<String> onShapeSelected;
    private TransformStepListener onTransformStep;
    private TransformResetListener onTransformReset;

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- Constructors -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public Toolbar() {
        super(new BorderLayout());
        setOpaque(true);
        setFocusable(true);
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, DIVIDER),
                BorderFactory.createEmptyBorder(10, 6, 4, 6)
        ));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        controls.setOpaque(false);

        shapesButton = new Button("Tvary  ▾", false);
        shapesButton.setOutlineVisible(false);
        shapesButton.setIcon(new ShapesIcon());
        shapesButton.setIconTextGap(7);
        shapesButton.setToolTipText("Vyberte žádný, jeden nebo více tvarů");
        JPanel shapesControl = new JPanel(new BorderLayout());
        shapesControl.setOpaque(false);
        shapesControl.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 6));
        shapesControl.add(shapesButton, BorderLayout.CENTER);
        controls.add(shapesControl);

        arrowCheckBox = new CheckBox("Šipka");
        arrowCheckBox.setSelected(true);
        arrowCheckBox.setToolTipText("Zobrazit nebo skrýt šipku");

        axesCheckBox = new CheckBox("Osy");
        axesCheckBox.setFont(axesCheckBox.getFont().deriveFont(Font.BOLD, 12f));
        axesCheckBox.setToolTipText("Zobrazit souřadnicové osy");
        controls.add(axesCheckBox);

        selectedShapePopup = createSelectedShapePopup();
        selectedShapeButton = new Button(DEFAULT_SELECTED_SHAPE_TEXT + "  ▾", false);
        selectedShapeButton.setToolTipText("Vyberte právě jeden aktivní objekt");
        selectedShapeButton.addActionListener(e ->
                selectedShapePopup.show(selectedShapeButton, 0, selectedShapeButton.getHeight())
        );
        controls.add(selectedShapeButton);

        translationPopup = createTransformPopup("Posun", TransformType.TRANSLATION, translationValueLabels, "0.0");
        translationButton = new Button("Posun  ▾", false);
        translationButton.setToolTipText("Posun vybraného objektu v osách X, Y, Z");
        translationButton.addActionListener(e ->
                translationPopup.show(translationButton, 0, translationButton.getHeight())
        );
        controls.add(translationButton);

        rotationPopup = createTransformPopup("Rotace", TransformType.ROTATION, rotationValueLabels, "0°");
        rotationButton = new Button("Rotace  ▾", false);
        rotationButton.setToolTipText("Rotace vybraného objektu kolem os X, Y, Z");
        rotationButton.addActionListener(e ->
                rotationPopup.show(rotationButton, 0, rotationButton.getHeight())
        );
        controls.add(rotationButton);

        scalePopup = createTransformPopup("Měřítko", TransformType.SCALE, scaleValueLabels, "1.0");
        scaleButton = new Button("Měřítko  ▾", false);
        scaleButton.setToolTipText("Změna měřítka vybraného objektu v osách X, Y, Z");
        scaleButton.addActionListener(e ->
                scalePopup.show(scaleButton, 0, scaleButton.getHeight())
        );
        controls.add(scaleButton);

        setTransformControlsEnabled(false);

        add(controls, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        resetButton = new Button("Reset");
        actions.setOpaque(false);
        actions.add(resetButton);
        add(actions, BorderLayout.EAST);

        shapesPopup = createShapesPopup();
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- */

    private JPopupMenu createShapesPopup() {
        JPopupMenu popup = new JPopupMenu();
        popup.setOpaque(true);
        popup.setBackground(BACKGROUND);
        popup.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JPanel contents = new JPanel(new BorderLayout(0, 8));
        contents.setBackground(BACKGROUND);
        contents.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DIVIDER),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        JLabel title = new JLabel("Zobrazované tvary");
        title.setForeground(Color.WHITE);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        contents.add(title, BorderLayout.NORTH);
        shapeOptionsPanel.setOpaque(false);
        shapeOptionsPanel.setLayout(new BoxLayout(shapeOptionsPanel, BoxLayout.Y_AXIS));
        contents.add(shapeOptionsPanel, BorderLayout.CENTER);
        contents.add(arrowCheckBox, BorderLayout.SOUTH);
        popup.add(contents);

        return popup;
    }

    private JPopupMenu createSelectedShapePopup() {
        JPopupMenu popup = new JPopupMenu();
        popup.setOpaque(true);
        popup.setBackground(BACKGROUND);
        popup.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JPanel contents = new JPanel(new BorderLayout(0, 8));
        contents.setBackground(BACKGROUND);
        contents.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DIVIDER),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        JLabel title = new JLabel("Vybraný objekt");
        title.setForeground(Color.WHITE);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        contents.add(title, BorderLayout.NORTH);

        selectedShapeOptionsPanel.setOpaque(false);
        selectedShapeOptionsPanel.setLayout(new BoxLayout(selectedShapeOptionsPanel, BoxLayout.Y_AXIS));
        contents.add(selectedShapeOptionsPanel, BorderLayout.CENTER);

        popup.add(contents);
        JRadioButton radioOption = new JRadioButton("None");
        radioOption.setOpaque(false);
        radioOption.setForeground(Color.WHITE);
        radioOption.setFocusPainted(false);
        radioOption.addActionListener(e -> {
            setSelectedShape("None");
            selectedShapePopup.setVisible(false);
        });
        selectedShapeGroup.add(radioOption);
        selectedShapeOptions.put("None", radioOption);
        selectedShapeOptionsPanel.add(radioOption);
        selectedShapeOptionsPanel.revalidate();
        return popup;
    }

    private JPopupMenu createTransformPopup(
            String titleText,
            TransformType type,
            Map<Axis, JLabel> valueLabels,
            String initialValueText
    ) {
        JPopupMenu popup = new JPopupMenu();
        popup.setOpaque(true);
        popup.setBackground(BACKGROUND);
        popup.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JPanel contents = new JPanel(new BorderLayout(0, 10));
        contents.setBackground(BACKGROUND);
        contents.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DIVIDER),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        JLabel title = new JLabel(titleText);
        title.setForeground(Color.WHITE);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        contents.add(title, BorderLayout.NORTH);

        JPanel axesGrid = new JPanel(new GridBagLayout());
        axesGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 2, 3, 2);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        for (Axis axis : Axis.values()) {
            JLabel axisLabel = new JLabel(axis.name());
            axisLabel.setForeground(Color.LIGHT_GRAY);
            axisLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
            axisLabel.setPreferredSize(new Dimension(18, 24));

            Button minusButton = new Button("-", false);
            minusButton.setPreferredSize(new Dimension(30, 24));
            minusButton.addActionListener(e -> {
                if (onTransformStep != null) {
                    onTransformStep.onStep(type, axis, -1);
                }
            });

            JLabel valueLabel = new JLabel(initialValueText, SwingConstants.CENTER);
            valueLabel.setForeground(Color.WHITE);
            valueLabel.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            valueLabel.setPreferredSize(new Dimension(56, 24));
            valueLabels.put(axis, valueLabel);

            Button plusButton = new Button("+", false);
            plusButton.setPreferredSize(new Dimension(30, 24));
            plusButton.addActionListener(e -> {
                if (onTransformStep != null) {
                    onTransformStep.onStep(type, axis, 1);
                }
            });

            gbc.gridy = row;
            gbc.gridx = 0;
            axesGrid.add(axisLabel, gbc);

            gbc.gridx = 1;
            axesGrid.add(minusButton, gbc);

            gbc.gridx = 2;
            axesGrid.add(valueLabel, gbc);

            gbc.gridx = 3;
            axesGrid.add(plusButton, gbc);

            row++;
        }

        contents.add(axesGrid, BorderLayout.CENTER);

        Button resetTransformButton = new Button("Resetovat", false);
        resetTransformButton.addActionListener(e -> {
            if (onTransformReset != null) {
                onTransformReset.onReset(type);
            }
        });

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        footer.add(resetTransformButton);
        contents.add(footer, BorderLayout.SOUTH);

        popup.add(contents);
        return popup;
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Setters -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public void registerShapeOption(String shapeName) {
        CheckBox option = new CheckBox(shapeName);
        shapeOptions.put(shapeName, option);
        shapeOptionsPanel.add(option);
        shapeOptionsPanel.revalidate();

        JRadioButton radioOption = new JRadioButton(shapeName);
        radioOption.setOpaque(false);
        radioOption.setForeground(Color.WHITE);
        radioOption.setFocusPainted(false);
        radioOption.addActionListener(e -> {
            setSelectedShape(shapeName);
            selectedShapePopup.setVisible(false);
        });
        selectedShapeGroup.add(radioOption);
        selectedShapeOptions.put(shapeName, radioOption);
        selectedShapeOptionsPanel.add(radioOption);
        selectedShapeOptionsPanel.revalidate();
    }

    public void setSelectedShape(String shapeName) {
        JRadioButton radio = shapeName != null ? selectedShapeOptions.get(shapeName) : null;
        if (radio != null && !"None".equals(shapeName)) {
            this.selectedShape = shapeName;
            radio.setSelected(true);
            selectedShapeButton.setText(shapeName + "  ▾");
            setTransformControlsEnabled(true);
        } else {
            if ("None".equals(shapeName) && radio != null) {
                radio.setSelected(true);
            } else {
                selectedShapeGroup.clearSelection();
            }
            this.selectedShape = null;
            selectedShapeButton.setText(DEFAULT_SELECTED_SHAPE_TEXT + "  ▾");
            setTransformControlsEnabled(false);
        }
        if (onShapeSelected != null) {
            onShapeSelected.accept(this.selectedShape);
        }
    }

    public void setTransformControlsEnabled(boolean enabled) {
        translationButton.setEnabled(enabled);
        rotationButton.setEnabled(enabled);
        scaleButton.setEnabled(enabled);
        if (!enabled) {
            translationPopup.setVisible(false);
            rotationPopup.setVisible(false);
            scalePopup.setVisible(false);
        }
    }

    public void setTransformValues(TransformType type, String xText, String yText, String zText) {
        Map<Axis, JLabel> labels = switch (type) {
            case TRANSLATION -> translationValueLabels;
            case ROTATION -> rotationValueLabels;
            case SCALE -> scaleValueLabels;
        };
        labels.get(Axis.X).setText(xText);
        labels.get(Axis.Y).setText(yText);
        labels.get(Axis.Z).setText(zText);
    }

    public void setOnShapeSelected(Consumer<String> onShapeSelected) {
        this.onShapeSelected = onShapeSelected;
    }

    public void setOnTransformStep(TransformStepListener onTransformStep) {
        this.onTransformStep = onTransformStep;
    }

    public void setOnTransformReset(TransformResetListener onTransformReset) {
        this.onTransformReset = onTransformReset;
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Getters -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public Button getShapesButton() {
        return shapesButton;
    }

    public Button getSelectedShapeButton() {
        return selectedShapeButton;
    }

    public JPopupMenu getSelectedShapePopup() {
        return selectedShapePopup;
    }

    public Button getTranslationButton() {
        return translationButton;
    }

    public Button getRotationButton() {
        return rotationButton;
    }

    public Button getScaleButton() {
        return scaleButton;
    }

    public JPopupMenu getTranslationPopup() {
        return translationPopup;
    }

    public JPopupMenu getRotationPopup() {
        return rotationPopup;
    }

    public JPopupMenu getScalePopup() {
        return scalePopup;
    }

    public String getSelectedShape() {
        return selectedShape;
    }

    public Button getResetButton() {
        return resetButton;
    }

    public CheckBox getAxesCheckBox() {
        return axesCheckBox;
    }

    public CheckBox getArrowCheckBox() {
        return arrowCheckBox;
    }

    public JPopupMenu getShapesPopup() {
        return shapesPopup;
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension preferredSize = super.getPreferredSize();
        preferredSize.height = 56;
        return preferredSize;
    }

    public Map<String, CheckBox> getShapeOptions() {
        return Collections.unmodifiableMap(shapeOptions);
    }

    public Map<String, JRadioButton> getSelectedShapeOptions() {
        return Collections.unmodifiableMap(selectedShapeOptions);
    }
}