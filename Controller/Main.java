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

    /**
     * The main method initializes the SpinFood event by reading participant data from a CSV file.
     */
     public static void main(String[] args) {
         // read the input files of participants list and after party location
         String filepath_inputList = "Daten/teilnehmerliste.csv";
         String filepath_partyLocation = "Daten/partyLocation.csv";
         List<List<String>> inputList = readCsv(filepath_inputList);
         List<String> partyLocationList = readCsv(filepath_partyLocation).get(0);

    //        String[] test_arr_1 = {"3", "01c1372d-d120-4459-9b65-39d56d1ad430", "Person4", "veggie", "23", "male", "yes", "1.0",
    //                "8.683278559866123", "50.58156255986612", "ab81bb52-28b6-47dc-8d54-8d7c42ceaea1", "Personx2", "24.0", "female"};
    //        String[] test_arr_2 = {"4", "033d5f60-5853-4931-8b38-1d3da9910e6d", "Person5", "meat", "28", "male", "yes", "2.0", "8.681891196038887", "50.576791396038885"};
    //        String[] test_arr_3 = {"5", "03ec42b3-de71-424d-a51d-f8a3977dac38", "Person6", "none", "24", "male", "no", "2.0"};
    //        List<List<String>> test_list = new ArrayList<>();
    //        test_list.add(Arrays.asList(test_arr_1));
    //        test_list.add(Arrays.asList(test_arr_2));
    //        test_list.add(Arrays.asList(test_arr_3));
    //        List<List<String>> inputList = List.copyOf(test_list);
    //
    //        for (List<String> sublist:inputList) {
    //            System.out.println(sublist);
    //        }

        // initialize SpinfoodEvent with the given input list
         Location partyLocation = new Location(
                 Double.parseDouble(partyLocationList.get(0)),
                 Double.parseDouble(partyLocationList.get(1)));
         SpinfoodEvent event1 = new SpinfoodEvent(partyLocation);
         event1.createInitialParticipantsAndPairs(inputList);
         System.out.println("Number of participants: " + event1.getParticipants().size());
         System.out.println("Number of pairs: " + event1.getPairs().size());
         System.out.println("Number of kitchens: " + event1.getKitchens().size());

    }


}
