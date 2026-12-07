package view.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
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

import view.gui.icons.ShapesIcon;

public final class Toolbar extends JPanel {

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

    private String selectedShape;
    private Consumer<String> onShapeSelected;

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
        this.selectedShape = shapeName;
        JRadioButton radio = shapeName != null ? selectedShapeOptions.get(shapeName) : null;
        if (radio != null) {
            radio.setSelected(true);
            selectedShapeButton.setText(shapeName + "  ▾");
        } else {
            selectedShapeGroup.clearSelection();
            this.selectedShape = null;
            selectedShapeButton.setText(DEFAULT_SELECTED_SHAPE_TEXT + "  ▾");
        }
        if (onShapeSelected != null) {
            onShapeSelected.accept(this.selectedShape);
        }
    }

    public void setOnShapeSelected(Consumer<String> onShapeSelected) {
        this.onShapeSelected = onShapeSelected;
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