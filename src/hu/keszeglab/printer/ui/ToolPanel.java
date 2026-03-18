package hu.keszeglab.printer.ui;

import hu.keszeglab.printer.model.*;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class ToolPanel extends JPanel {

    private final PaperPanel paperPanel;
    private final JPanel propertiesPanel;
    private final JPanel propertiesContent;

    private Runnable onDocumentChanged;

    public ToolPanel(PaperPanel paperPanel) {
        this.paperPanel = paperPanel;
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(260, 0));
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(180, 180, 180)));

        JPanel addPanel = new JPanel();
        addPanel.setLayout(new BoxLayout(addPanel, BoxLayout.Y_AXIS));
        addPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Add Element",
                TitledBorder.LEFT, TitledBorder.TOP));

        String[][] elementTypes = {
                {"Text", "Add a text block with formatting"},
                {"Image", "Add a monochrome bitmap image"},
                {"Barcode", "Add a barcode (CODE128, EAN, etc.)"},
                {"Feed / Spacing", "Add vertical paper feed"}
        };

        for (String[] et : elementTypes) {
            JButton btn = new JButton(et[0]);
            btn.setToolTipText(et[1]);
            btn.setAlignmentX(Component.LEFT_ALIGNMENT);
            btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
            btn.setMargin(new Insets(2, 8, 2, 8));
            btn.addActionListener(e -> addElement(et[0]));
            addPanel.add(btn);
            addPanel.add(Box.createVerticalStrut(4));
        }

        add(addPanel, BorderLayout.NORTH);

        propertiesPanel = new JPanel(new BorderLayout());
        propertiesPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Properties",
                TitledBorder.LEFT, TitledBorder.TOP));

        propertiesContent = new JPanel();
        propertiesContent.setLayout(new BoxLayout(propertiesContent, BoxLayout.Y_AXIS));

        JScrollPane propsScroll = new JScrollPane(propertiesContent);
        propsScroll.setBorder(null);
        propsScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        propertiesPanel.add(propsScroll, BorderLayout.CENTER);

        JLabel noSelection = new JLabel("No element selected");
        noSelection.setForeground(Color.GRAY);
        noSelection.setHorizontalAlignment(SwingConstants.CENTER);
        propertiesContent.add(noSelection);

        add(propertiesPanel, BorderLayout.CENTER);

        paperPanel.setOnSelectionChanged(this::updateProperties);
    }

    public void setOnDocumentChanged(Runnable listener) {
        this.onDocumentChanged = listener;
    }

    private void fireDocumentChanged() {
        paperPanel.refreshDocument();
        if (onDocumentChanged != null) {
            onDocumentChanged.run();
        }
    }

    private void addElement(String typeName) {
        Document doc = paperPanel.getDocument();
        DocumentElement el;

        switch (typeName) {
            case "Text" -> {
                TextElement te = new TextElement("Hello World", new TextFormat());
                el = te;
            }
            case "Image" -> {
                el = new ImageElement(PrinterConstants.PRINT_WIDTH_DOTS, 80);
            }
            case "Barcode" -> {
                BarcodeElement be = new BarcodeElement(
                        BarcodeElement.BarcodeType.CODE128, "12345678");
                el = be;
            }
            case "Feed / Spacing" -> {
                el = new FeedElement(PrinterConstants.DEFAULT_LINE_SPACING_DOTS);
            }
            default -> { return; }
        }

        int insertIdx = paperPanel.getSelectedIndex();
        if (insertIdx >= 0 && insertIdx < doc.getElementCount()) {
            doc.insertElement(insertIdx + 1, el);
            paperPanel.setSelectedIndex(insertIdx + 1);
        } else {
            doc.addElement(el);
            paperPanel.setSelectedIndex(doc.getElementCount() - 1);
        }

        fireDocumentChanged();
        paperPanel.scrollToElement(paperPanel.getSelectedIndex());
    }

    public void updateProperties() {
        propertiesContent.removeAll();
        DocumentElement el = paperPanel.getSelectedElement();

        if (el == null) {
            JLabel noSel = new JLabel("No element selected");
            noSel.setForeground(Color.GRAY);
            noSel.setHorizontalAlignment(SwingConstants.CENTER);
            propertiesContent.add(noSel);
        } else {
            switch (el.getType()) {
                case TEXT -> buildTextProperties((TextElement) el);
                case IMAGE -> buildImageProperties((ImageElement) el);
                case BARCODE -> buildBarcodeProperties((BarcodeElement) el);
                case FEED -> buildFeedProperties((FeedElement) el);
            }
        }

        propertiesContent.revalidate();
        propertiesContent.repaint();
    }

    private void buildTextProperties(TextElement el) {
        TextFormat fmt = el.getFormat();

        addLabel("Text Element");
        addSeparator();

        addLabel("Content:");
        JTextArea textArea = new JTextArea(el.getText(), 4, 20);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        JScrollPane textScroll = new JScrollPane(textArea);
        textScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        textScroll.setAlignmentX(LEFT_ALIGNMENT);
        propertiesContent.add(textScroll);

        textArea.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { update(); }
            public void removeUpdate(DocumentEvent e) { update(); }
            public void changedUpdate(DocumentEvent e) { update(); }
            private void update() {
                el.setText(textArea.getText());
                fireDocumentChanged();
            }
        });

        addSeparator();

        addLabel("Font:");
        JComboBox<TextFormat.Font> fontCombo = new JComboBox<>(TextFormat.Font.values());
        fontCombo.setSelectedItem(fmt.getFont());
        fontCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
        fontCombo.setAlignmentX(LEFT_ALIGNMENT);
        fontCombo.addActionListener(e -> {
            fmt.setFont((TextFormat.Font) fontCombo.getSelectedItem());
            fireDocumentChanged();
        });
        propertiesContent.add(fontCombo);

        addLabel("Code Page:");
        JComboBox<TextFormat.CodePage> cpCombo = new JComboBox<>(TextFormat.CodePage.values());
        cpCombo.setSelectedItem(fmt.getCodePage());
        cpCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
        cpCombo.setAlignmentX(LEFT_ALIGNMENT);
        cpCombo.addActionListener(e -> {
            fmt.setCodePage((TextFormat.CodePage) cpCombo.getSelectedItem());
            fireDocumentChanged();
        });
        propertiesContent.add(cpCombo);

        addLabel("Justification:");
        JComboBox<TextFormat.Justification> justCombo = new JComboBox<>(TextFormat.Justification.values());
        justCombo.setSelectedItem(fmt.getJustification());
        justCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
        justCombo.setAlignmentX(LEFT_ALIGNMENT);
        justCombo.addActionListener(e -> {
            fmt.setJustification((TextFormat.Justification) justCombo.getSelectedItem());
            fireDocumentChanged();
        });
        propertiesContent.add(justCombo);

        addSeparator();
        addLabel("Style:");

        JCheckBox boldCb = new JCheckBox("Bold", fmt.isBold());
        boldCb.setAlignmentX(LEFT_ALIGNMENT);
        boldCb.addActionListener(e -> { fmt.setBold(boldCb.isSelected()); fireDocumentChanged(); });
        propertiesContent.add(boldCb);

        JCheckBox ulCb = new JCheckBox("Underline", fmt.isUnderline());
        ulCb.setAlignmentX(LEFT_ALIGNMENT);
        ulCb.addActionListener(e -> { fmt.setUnderline(ulCb.isSelected()); fireDocumentChanged(); });
        propertiesContent.add(ulCb);

        JCheckBox dwCb = new JCheckBox("Double Width", fmt.isDoubleWidth());
        dwCb.setAlignmentX(LEFT_ALIGNMENT);
        dwCb.addActionListener(e -> { fmt.setDoubleWidth(dwCb.isSelected()); fireDocumentChanged(); });
        propertiesContent.add(dwCb);

        JCheckBox dhCb = new JCheckBox("Double Height", fmt.isDoubleHeight());
        dhCb.setAlignmentX(LEFT_ALIGNMENT);
        dhCb.addActionListener(e -> { fmt.setDoubleHeight(dhCb.isSelected()); fireDocumentChanged(); });
        propertiesContent.add(dhCb);

        JCheckBox revCb = new JCheckBox("Reverse (white on black)", fmt.isReverse());
        revCb.setAlignmentX(LEFT_ALIGNMENT);
        revCb.addActionListener(e -> { fmt.setReverse(revCb.isSelected()); fireDocumentChanged(); });
        propertiesContent.add(revCb);

        JCheckBox udCb = new JCheckBox("Upside Down", fmt.isUpsideDown());
        udCb.setAlignmentX(LEFT_ALIGNMENT);
        udCb.addActionListener(e -> { fmt.setUpsideDown(udCb.isSelected()); fireDocumentChanged(); });
        propertiesContent.add(udCb);


        addSeparator();
        addLabel("Scale:");

        JPanel wScalePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        wScalePanel.setAlignmentX(LEFT_ALIGNMENT);
        wScalePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
        wScalePanel.add(new JLabel("Width:"));
        JSpinner wSpinner = new JSpinner(new SpinnerNumberModel(fmt.getWidthScale(), 1, 8, 1));
        wSpinner.addChangeListener(e -> { fmt.setWidthScale((int) wSpinner.getValue()); fireDocumentChanged(); });
        wScalePanel.add(wSpinner);
        propertiesContent.add(wScalePanel);

        JPanel hScalePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        hScalePanel.setAlignmentX(LEFT_ALIGNMENT);
        hScalePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
        hScalePanel.add(new JLabel("Height:"));
        JSpinner hSpinner = new JSpinner(new SpinnerNumberModel(fmt.getHeightScale(), 1, 8, 1));
        hSpinner.addChangeListener(e -> { fmt.setHeightScale((int) hSpinner.getValue()); fireDocumentChanged(); });
        hScalePanel.add(hSpinner);
        propertiesContent.add(hScalePanel);

        addSeparator();
        JPanel lsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        lsPanel.setAlignmentX(LEFT_ALIGNMENT);
        lsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
        lsPanel.add(new JLabel("Line spacing (dots):"));
        JSpinner lsSpinner = new JSpinner(new SpinnerNumberModel(fmt.getLineSpacing(), 0, 255, 1));
        lsSpinner.addChangeListener(e -> { fmt.setLineSpacing((int) lsSpinner.getValue()); fireDocumentChanged(); });
        lsPanel.add(lsSpinner);
        propertiesContent.add(lsPanel);

        addSeparator();
        addLabel("Chars/line: " + fmt.getCharsPerLine());
        addLabel("Char size: " + fmt.getEffectiveCharWidth() + "x" + fmt.getEffectiveCharHeight() + " dots");
    }


    private void buildImageProperties(ImageElement el) {
        addLabel("Image Element");
        addSeparator();

        addLabel("Size: " + el.getWidthDots() + "x" + el.getHeightDots() + " dots");
        addLabel("(" + String.format("%.1f", el.getWidthDots() * PrinterConstants.DOT_SIZE_MM) +
                "x" + String.format("%.1f", el.getHeightDots() * PrinterConstants.DOT_SIZE_MM) + " mm)");

        addSeparator();

        JButton loadBtn = new JButton("Load Image...");
        loadBtn.setAlignmentX(LEFT_ALIGNMENT);
        loadBtn.addActionListener(e -> loadImage(el));
        propertiesContent.add(loadBtn);
    }

    private void loadImage(ImageElement el) {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Images", "png", "jpg", "jpeg", "bmp", "gif"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                BufferedImage img = ImageIO.read(fc.getSelectedFile());
                if (img != null) {
                    if (img.getWidth() > PrinterConstants.PRINT_WIDTH_DOTS) {
                        double scale = (double) PrinterConstants.PRINT_WIDTH_DOTS / img.getWidth();
                        int newH = (int) (img.getHeight() * scale);
                        BufferedImage scaled = new BufferedImage(
                                PrinterConstants.PRINT_WIDTH_DOTS, newH, BufferedImage.TYPE_INT_RGB);
                        Graphics2D g2 = scaled.createGraphics();
                        g2.drawImage(img, 0, 0, PrinterConstants.PRINT_WIDTH_DOTS, newH, null);
                        g2.dispose();
                        img = scaled;
                    }
                    el.setImage(img);
                    updateProperties();
                    fireDocumentChanged();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to load image: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }


    private void buildBarcodeProperties(BarcodeElement el) {
        addLabel("Barcode Element");
        addSeparator();

        addLabel("Type:");
        JComboBox<BarcodeElement.BarcodeType> typeCombo =
                new JComboBox<>(BarcodeElement.BarcodeType.values());
        typeCombo.setSelectedItem(el.getBarcodeType());
        typeCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
        typeCombo.setAlignmentX(LEFT_ALIGNMENT);
        typeCombo.addActionListener(e -> {
            el.setBarcodeType((BarcodeElement.BarcodeType) typeCombo.getSelectedItem());
            fireDocumentChanged();
        });
        propertiesContent.add(typeCombo);

        addLabel("Data:");
        JTextField dataField = new JTextField(el.getData(), 20);
        dataField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
        dataField.setAlignmentX(LEFT_ALIGNMENT);
        dataField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { update(); }
            public void removeUpdate(DocumentEvent e) { update(); }
            public void changedUpdate(DocumentEvent e) { update(); }
            private void update() {
                el.setData(dataField.getText());
                fireDocumentChanged();
            }
        });
        propertiesContent.add(dataField);

        addSeparator();

        JPanel hPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        hPanel.setAlignmentX(LEFT_ALIGNMENT);
        hPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
        hPanel.add(new JLabel("Height (dots):"));
        JSpinner hSpinner = new JSpinner(new SpinnerNumberModel(el.getBarcodeHeight(), 1, 255, 1));
        hSpinner.addChangeListener(e -> { el.setBarcodeHeight((int) hSpinner.getValue()); fireDocumentChanged(); });
        hPanel.add(hSpinner);
        propertiesContent.add(hPanel);

        JPanel wPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        wPanel.setAlignmentX(LEFT_ALIGNMENT);
        wPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
        wPanel.add(new JLabel("Width module:"));
        JSpinner wSpinner = new JSpinner(new SpinnerNumberModel(el.getWidthModule(), 2, 6, 1));
        wSpinner.addChangeListener(e -> { el.setWidthModule((int) wSpinner.getValue()); fireDocumentChanged(); });
        wPanel.add(wSpinner);
        propertiesContent.add(wPanel);

        addLabel("HRI text:");
        JComboBox<BarcodeElement.HriPosition> hriCombo =
                new JComboBox<>(BarcodeElement.HriPosition.values());
        hriCombo.setSelectedItem(el.getHriPosition());
        hriCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
        hriCombo.setAlignmentX(LEFT_ALIGNMENT);
        hriCombo.addActionListener(e -> {
            el.setHriPosition((BarcodeElement.HriPosition) hriCombo.getSelectedItem());
            fireDocumentChanged();
        });
        propertiesContent.add(hriCombo);

        addLabel("Justification:");
        JComboBox<TextFormat.Justification> justCombo =
                new JComboBox<>(TextFormat.Justification.values());
        justCombo.setSelectedItem(el.getJustification());
        justCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
        justCombo.setAlignmentX(LEFT_ALIGNMENT);
        justCombo.addActionListener(e -> {
            el.setJustification((TextFormat.Justification) justCombo.getSelectedItem());
            fireDocumentChanged();
        });
        propertiesContent.add(justCombo);
    }


    private void buildFeedProperties(FeedElement el) {
        addLabel("Feed / Spacing Element");
        addSeparator();

        JPanel dotsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        dotsPanel.setAlignmentX(LEFT_ALIGNMENT);
        dotsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
        dotsPanel.add(new JLabel("Feed (dots):"));
        JSpinner dotsSpinner = new JSpinner(new SpinnerNumberModel(el.getDots(), 1, 2000, 1));
        dotsSpinner.addChangeListener(e -> {
            el.setDots((int) dotsSpinner.getValue());
            fireDocumentChanged();
        });
        dotsPanel.add(dotsSpinner);
        propertiesContent.add(dotsPanel);

        addLabel(String.format("= %.2f mm", el.getMillimeters()));
    }

    private void addLabel(String text) {
        JLabel label = new JLabel(text);
        label.setAlignmentX(LEFT_ALIGNMENT);
        label.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        propertiesContent.add(label);
    }

    private void addSeparator() {
        JSeparator sep = new JSeparator();
        sep.setAlignmentX(LEFT_ALIGNMENT);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));
        propertiesContent.add(sep);
    }
}
