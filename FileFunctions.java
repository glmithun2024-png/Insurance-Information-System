import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class providing static methods to handle records in text files
 * using BufferedReader and BufferedWriter.
 */
public class FileFunctions {

    /**
     * Opens the specified file and creates it if it does not already exist.
     *
     * @param filePath path to the data file
     * @return Constants.VALID if the file is accessible, Constants.INVALID otherwise
     */
    public static int fnOpenFile(String filePath) {
        File file = new File(filePath);
        try {
            if (!file.exists()) {
                file.createNewFile();
            }
            if (file.canRead() && file.canWrite()) {
                return Constants.VALID;
            }
            return Constants.INVALID;
        } catch (IOException e) {
            return Constants.INVALID;
        }
    }

    /**
     * Reads all non-empty lines from the specified file using BufferedReader.
     *
     * @param filePath path to the data file
     * @return list of record strings read from the file
     */
    public static List<String> fnReadRecords(String filePath) {
        List<String> records = new ArrayList<String>();
        File file = new File(filePath);
        if (!file.exists()) {
            return records;
        }
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    records.add(line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading file: " + filePath);
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                    // Ignore close failure
                }
            }
        }
        return records;
    }

    /**
     * Appends a single record line to the specified file using BufferedWriter.
     *
     * @param filePath path to the data file
     * @param record   formatted record string to append
     * @return Constants.VALID on success, Constants.INVALID on failure
     */
    public static int fnAppendRecord(String filePath, String record) {
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(filePath, true));
            writer.write(record);
            writer.newLine();
            writer.flush();
            return Constants.VALID;
        } catch (IOException e) {
            return Constants.INVALID;
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException e) {
                    // Ignore close failure
                }
            }
        }
    }

    /**
     * Overwrites the specified file with the provided list of records using BufferedWriter.
     *
     * @param filePath path to the data file
     * @param records  list of formatted record strings to write
     * @return Constants.VALID on success, Constants.INVALID on failure
     */
    public static int fnWriteRecords(String filePath, List<String> records) {
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(filePath, false));
            for (String record : records) {
                writer.write(record);
                writer.newLine();
            }
            writer.flush();
            return Constants.VALID;
        } catch (IOException e) {
            return Constants.INVALID;
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException e) {
                    // Ignore close failure
                }
            }
        }
    }

    /**
     * Checks whether the specified data file has no records.
     *
     * @param filePath path to the data file
     * @return true if the file is empty or has no non-empty lines, false otherwise
     */
    public static boolean fnIsFileEmpty(String filePath) {
        return fnReadRecords(filePath).isEmpty();
    }
}

