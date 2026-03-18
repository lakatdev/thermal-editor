package hu.keszeglab.printer.ui;

import hu.keszeglab.printer.model.*;

import javax.swing.*;
import java.awt.event.*;

public class MenuBarBuilder {

    public interface MenuActions {
        void newDocument();
        void debugPrint();
        void exit();
        void deleteElement();
        void moveElementUp();
        void moveElementDown();
        void zoomIn();
        void zoomOut();
        void resetZoom();
        void setPaperLength();
        void about();
    }

    public static JMenuBar build(MenuActions actions) {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic(KeyEvent.VK_F);

        JMenuItem newItem = new JMenuItem("New Document");
        newItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK));
        newItem.addActionListener(e -> actions.newDocument());
        fileMenu.add(newItem);

        fileMenu.addSeparator();

        JMenuItem debugItem = new JMenuItem("Debug Print to Console");
        debugItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_D, InputEvent.CTRL_DOWN_MASK));
        debugItem.addActionListener(e -> actions.debugPrint());
        fileMenu.add(debugItem);

        fileMenu.addSeparator();

        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK));
        exitItem.addActionListener(e -> actions.exit());
        fileMenu.add(exitItem);

        menuBar.add(fileMenu);

        JMenu editMenu = new JMenu("Edit");
        editMenu.setMnemonic(KeyEvent.VK_E);

        JMenuItem deleteItem = new JMenuItem("Delete Element");
        deleteItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0));
        deleteItem.addActionListener(e -> actions.deleteElement());
        editMenu.add(deleteItem);

        editMenu.addSeparator();

        JMenuItem moveUpItem = new JMenuItem("Move Element Up");
        moveUpItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_UP,
                InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK));
        moveUpItem.addActionListener(e -> actions.moveElementUp());
        editMenu.add(moveUpItem);

        JMenuItem moveDownItem = new JMenuItem("Move Element Down");
        moveDownItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN,
                InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK));
        moveDownItem.addActionListener(e -> actions.moveElementDown());
        editMenu.add(moveDownItem);

        menuBar.add(editMenu);

        JMenu viewMenu = new JMenu("View");
        viewMenu.setMnemonic(KeyEvent.VK_V);

        JMenuItem zoomInItem = new JMenuItem("Zoom In");
        zoomInItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_PLUS, InputEvent.CTRL_DOWN_MASK));
        zoomInItem.addActionListener(e -> actions.zoomIn());
        viewMenu.add(zoomInItem);

        JMenuItem zoomOutItem = new JMenuItem("Zoom Out");
        zoomOutItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_MINUS, InputEvent.CTRL_DOWN_MASK));
        zoomOutItem.addActionListener(e -> actions.zoomOut());
        viewMenu.add(zoomOutItem);

        JMenuItem resetZoomItem = new JMenuItem("Reset Zoom"); 
        resetZoomItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_0, InputEvent.CTRL_DOWN_MASK));
        resetZoomItem.addActionListener(e -> actions.resetZoom());
        viewMenu.add(resetZoomItem);

        menuBar.add(viewMenu);

        JMenu docMenu = new JMenu("Document");
        docMenu.setMnemonic(KeyEvent.VK_D);

        JMenuItem paperLenItem = new JMenuItem("Paper Length...");
        paperLenItem.addActionListener(e -> actions.setPaperLength());
        docMenu.add(paperLenItem);

        menuBar.add(docMenu);

        JMenu helpMenu = new JMenu("Help");
        helpMenu.setMnemonic(KeyEvent.VK_H);

        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> actions.about());
        helpMenu.add(aboutItem);

        menuBar.add(helpMenu);

        return menuBar;
    }
}
