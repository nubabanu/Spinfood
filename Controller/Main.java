import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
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

    /**
     * The main method initializes the SpinFood event by reading participant data from a CSV file.
     */
     public static void main(String[] args) {
         // read the input files of participants list and after party location
         String filepath_inputList = "Daten/teilnehmerliste.csv";
         String filepath_partyLocation = "Daten/partyLocation.csv";
         List<List<String>> inputList = readCsv(filepath_inputList);
         List<String> partyLocationList = readCsv(filepath_partyLocation).get(0);

        // initialize SpinfoodEvent with the given input list
         Location partyLocation = new Location(
                 Double.parseDouble(partyLocationList.get(0)),
                 Double.parseDouble(partyLocationList.get(1)));
         SpinfoodEvent event1 = new SpinfoodEvent(partyLocation);
         event1.createInitialParticipantsAndPairs(inputList);
         System.out.println("Number of participants: " + event1.getParticipants().size());
         System.out.println("Number of pairs: " + event1.getPairs().size());
         System.out.println("Number of kitchens: " + event1.getKitchens().size());

         // there are 3 criteria which the user can determine their importance:
         // criteria 6.6: minimal food preference deviation
         // criteria 6.7: minimal age difference
         // criteria 6.8: maximal gender diversity
         // 1 = most important, 2 = next important, 3 = least important; no repetitions allowed (must be 1x 1, 1x 2 & 1x 3)
         int foodPreference = 1;
         int ageDifference = 2;
         int genderDiversity = 3;
         event1.createPairs(foodPreference, ageDifference, genderDiversity);
         System.out.println("Number of participants: " + event1.getParticipants().size());
         System.out.println("Number of pairs: " + event1.getPairs().size());
         event1.showMetricsOfPairs();
         event1.numberThePairs();


         event1.createGroups();
         event1.numberTheGroups();



         int a = 0;
         int b = 0;
         int c = 0;
         System.out.println("Appetizer Groups: " );
         for(Group group : event1.getGroups()) {
             if(group.getCourse().equals(Course.APPETIZER)) {
                 System.out.println(group + "->" + group.getGroupPairs());
                 a++;
             }
         }
         System.out.println("Main Groups: " );
         for(Group group : event1.getGroups()) {
             if(group.getCourse().equals(Course.MAIN)) {
                 System.out.println(group + "->" + group.getGroupPairs());
                 b++;
             }
         }
         System.out.println("Dessert Groups: " );
         for(Group group : event1.getGroups()) {
             if(group.getCourse().equals(Course.DESSERT)) {
                 System.out.println(group + "->" + group.getGroupPairs());
                 c++;
             }
         }

         System.out.println("Number of groups for appetizer: " + a);
         System.out.println("Number of groups for main: " + b);
         System.out.println("Number of groups for dessert: " + c);

         System.out.println("Number of groups: " + event1.getGroups().size());


         double sum = 0;
         System.out.println("Pairs path length: ");
         for(Pair pair : event1.findPairsWithGroups()) {
             event1.measurePathLength(pair);
             sum = sum + pair.getPathLength();
             System.out.println("Pair"  + pair.getNumber() + " : " + pair.getPathLength());
         }
         System.out.println("Path length of all groups : " + sum);




         event1.writeCsvMilestone2("Daten/output.csv");
    }


}
