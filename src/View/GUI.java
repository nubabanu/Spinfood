package View;

import Controller.Main;
import Model.*;

import javax.swing.*;
import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.util.*;
import java.util.List;

/**
 * The graphical user interface for the event.
 */

public class GUI {
    private JFrame frame;
    private String language = "Deutsch";
    private SpinfoodEvent event1;

    public void createAndShowGUI() {
        frame = new JFrame("Spinfood Event");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        StartScreen startScreen = new StartScreen(frame);
        startScreen.showLanguageSelectionScreen();

        frame.setSize(1200, 800);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }






}