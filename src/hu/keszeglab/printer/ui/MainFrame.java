package hu.keszeglab.printer.ui;

import hu.keszeglab.printer.model.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MainFrame extends JFrame implements MenuBarBuilder.MenuActions {

    private Document document;
    private PaperPanel paperPanel;
    private ToolPanel toolPanel;
    private JLabel statusLabel;

    public MainFrame() {
        super("Thermal Printer Document Editor - CSN-A2");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(400, 300));

        document = createDemoDocument();

        paperPanel = new PaperPanel(document, PrinterConstants.DEFAULT_ZOOM);
        JScrollPane paperScroll = new JScrollPane(paperPanel);
        paperScroll.getVerticalScrollBar().setUnitIncrement(20);
        paperScroll.setBackground(new Color(96, 96, 96));

        toolPanel = new ToolPanel(paperPanel);
        toolPanel.setOnDocumentChanged(this::updateStatus);

        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(180, 180, 180)));
        statusLabel = new JLabel();
        statusBar.add(statusLabel);
        updateStatus();

        setJMenuBar(MenuBarBuilder.build(this));

        JRootPane rootPane = getRootPane();
        InputMap inputMap = rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = rootPane.getActionMap();

        int extPlus = KeyEvent.getExtendedKeyCodeForChar('+');
        if (extPlus != KeyEvent.VK_UNDEFINED) {
            inputMap.put(KeyStroke.getKeyStroke(extPlus, InputEvent.CTRL_DOWN_MASK), "zoomIn");
            inputMap.put(KeyStroke.getKeyStroke(extPlus, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK), "zoomIn");
        }

        int extMinus = KeyEvent.getExtendedKeyCodeForChar('-');
        if (extMinus != KeyEvent.VK_UNDEFINED) {
            inputMap.put(KeyStroke.getKeyStroke(extMinus, InputEvent.CTRL_DOWN_MASK), "zoomOut");
            inputMap.put(KeyStroke.getKeyStroke(extMinus, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK), "zoomOut");
        }

        actionMap.put("zoomIn", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                zoomIn();
            }
        });
        actionMap.put("zoomOut", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                zoomOut();
            }
        });

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, toolPanel, paperScroll);
        splitPane.setDividerLocation(260);
        splitPane.setDividerSize(4);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(splitPane, BorderLayout.CENTER);
        getContentPane().add(statusBar, BorderLayout.SOUTH);

        setSize(600, 450);
        setLocationRelativeTo(null);
    }

    private Document createDemoDocument() {
        Document doc = new Document();

        TextElement title = new TextElement("Receipt Header",
                new TextFormat()
                        .setFont(TextFormat.Font.FONT_A)
                        .setJustification(TextFormat.Justification.CENTER)
                        .setBold(true)
                        .setDoubleWidth(true)
                        .setDoubleHeight(true));
        doc.addElement(title);

        doc.addElement(new FeedElement(16));

        TextElement subtitle = new TextElement("Shop Name Here",
                new TextFormat()
                        .setJustification(TextFormat.Justification.CENTER));
        doc.addElement(subtitle);

        TextElement address = new TextElement("123 Main Street\nCity, State 12345\nTel: 555-0123",
                new TextFormat()
                        .setFont(TextFormat.Font.FONT_B)
                        .setJustification(TextFormat.Justification.CENTER));
        doc.addElement(address);

        doc.addElement(new FeedElement(24));

        TextElement dash = new TextElement("--------------------------------",
                new TextFormat().setFont(TextFormat.Font.FONT_A));
        doc.addElement(dash);

        TextElement items = new TextElement(
                "Item 1               $10.00\n" +
                "Item 2                $5.50\n" +
                "Item 3 (long name)    $3.25",
                new TextFormat().setFont(TextFormat.Font.FONT_B));
        doc.addElement(items);

        doc.addElement(new TextElement("--------------------------------",
                new TextFormat().setFont(TextFormat.Font.FONT_A)));

        TextElement total = new TextElement("TOTAL: $18.75",
                new TextFormat()
                        .setBold(true)
                        .setDoubleWidth(true)
                        .setJustification(TextFormat.Justification.RIGHT));
        doc.addElement(total);

        doc.addElement(new FeedElement(24));

        BarcodeElement barcode = new BarcodeElement(
                BarcodeElement.BarcodeType.CODE128, "1234567890");
        barcode.setBarcodeHeight(80);
        doc.addElement(barcode);

        doc.addElement(new FeedElement(16));
        TextElement thanks = new TextElement("Thank you!",
                new TextFormat()
                        .setJustification(TextFormat.Justification.CENTER));
        doc.addElement(thanks);

        return doc;
    }

    private void updateStatus() {
        int elCount = document.getElementCount();
        int contentH = document.getContentHeightDots();
        double contentMm = contentH * PrinterConstants.DOT_SIZE_MM;
        int zoom = paperPanel.getZoom();
        statusLabel.setText(String.format(
                "Elements: %d  |  Content: %d dots (%.1f mm)  |  Paper: %s  |  Zoom: %dx",
                elCount, contentH, contentMm,
                document.isFixedLength()
                        ? document.getFixedLengthDots() + " dots (fixed)"
                        : "dynamic",
                zoom));
    }

    @Override
    public void newDocument() {
        int result = JOptionPane.showConfirmDialog(this,
                "Create a new empty document? Current document will be lost.",
                "New Document", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            document = new Document();
            paperPanel.setDocument(document);
            toolPanel.updateProperties();
            updateStatus();
        }
    }

    @Override
    public void debugPrint() {
        System.out.println(document.toDebugString());
    }

    @Override
    public void exit() {
        System.exit(0);
    }

    @Override
    public void deleteElement() {
        int idx = paperPanel.getSelectedIndex();
        if (idx >= 0 && idx < document.getElementCount()) {
            document.removeElement(idx);
            if (idx >= document.getElementCount()) {
                paperPanel.setSelectedIndex(document.getElementCount() - 1);
            } else {
                paperPanel.setSelectedIndex(idx);
            }
            paperPanel.refreshDocument();
            toolPanel.updateProperties();
            updateStatus();
        }
    }

    @Override
    public void moveElementUp() {
        int idx = paperPanel.getSelectedIndex();
        if (idx > 0) {
            document.moveElementUp(idx);
            paperPanel.setSelectedIndex(idx - 1);
            paperPanel.refreshDocument();
            updateStatus();
        }
    }

    @Override
    public void moveElementDown() {
        int idx = paperPanel.getSelectedIndex();
        if (idx >= 0 && idx < document.getElementCount() - 1) {
            document.moveElementDown(idx);
            paperPanel.setSelectedIndex(idx + 1);
            paperPanel.refreshDocument();
            updateStatus();
        }
    }

    @Override
    public void zoomIn() {
        paperPanel.setZoom(paperPanel.getZoom() + 1);
        updateStatus();
    }

    @Override
    public void zoomOut() {
        paperPanel.setZoom(paperPanel.getZoom() - 1);
        updateStatus();
    }

    @Override
    public void resetZoom() {
        paperPanel.setZoom(PrinterConstants.DEFAULT_ZOOM);
        updateStatus();
    }

    @Override
    public void setPaperLength() {
        String[] options = {"Dynamic", "Fixed Length"};
        int choice = JOptionPane.showOptionDialog(this,
                "Select paper length mode:",
                "Paper Length",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null, options,
                document.isFixedLength() ? options[1] : options[0]);

        if (choice == 0) {
            document.setFixedLength(false);
            paperPanel.refreshDocument();
            updateStatus();
        } else if (choice == 1) {
            String input = JOptionPane.showInputDialog(this,
                    "Enter paper length in mm:",
                    String.format("%.1f", document.getFixedLengthDots() * PrinterConstants.DOT_SIZE_MM));
            if (input != null) {
                try {
                    double mm = Double.parseDouble(input);
                    int dots = (int) Math.round(mm / PrinterConstants.DOT_SIZE_MM);
                    document.setFixedLength(true);
                    document.setFixedLengthDots(dots);
                    paperPanel.refreshDocument();
                    updateStatus();
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid number.", "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    @Override
    public void about() {
        JOptionPane.showMessageDialog(this,
                "Thermal Printer Document Editor\n" +
                "For CSN-A2 58mm Thermal Printer\n\n" +
                "Print width: 48mm (384 dots)\n" +
                "Resolution: 8 dots/mm (~203 DPI)\n" +
                "Font A: 12x24 (32 chars/line)\n" +
                "Font B: 9x17 (42 chars/line)\n\n" +
                "Keszeglab 2026",
                "About",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
