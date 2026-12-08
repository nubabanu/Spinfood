package Controller;

import Model.*;
import View.GUI;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The entry point for the SpinFood event application.
 * This class handles reading participant data from a CSV file, initializing SpinFood event,
 * and printing summary information about participants and pairs.
 */
public class Main {

    /**
     * Reads a CSV file from the specified file path and returns the data as a list of lists of strings.
     * @param filepath the path to the CSV file.
     * @return a list of lists of strings containing the data from the CSV file.
     */
    public static List<List<String>> readCsv(String filepath) {
        List<List<String>> output = new ArrayList<>();
        try {
            BufferedReader br = new BufferedReader(new FileReader(filepath));
            String line = br.readLine();  // first line contains column headings, not the participant information
            while ((line = br.readLine()) != null) {
                String[] participant = line.split(",");
                output.add(Arrays.asList(participant));
            }
        } catch (FileNotFoundException e) {
            throw new RuntimeException("File Not Found.");
        } catch (IOException e) {
            throw new RuntimeException("IO Exception.");
        }
        return output;
    }
    public static List<Group> getGroupsCluster(Group group, List<Group> eventGroups) {
        return GroupAlgorithm.findGroupsCluster(group, eventGroups);
    }

    /**
     * The main method initializes the SpinFood event by reading participant data from a CSV file.
     */
    public static void main(String[] args) {
        GUI gui = new GUI();
        gui.createAndShowGUI();
    }


}
