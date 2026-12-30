import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        if (args.length != 2) {
            java.lang.System.err.println("Usage: java Main <input file> <output file>");
            return;
        }

        RealEstateSystem system = new RealEstateSystem();
        StringBuilder output = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(new FileReader(args[0]));
             BufferedWriter writer = new BufferedWriter(new FileWriter(args[1]))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    system.execute(line, output);
                }
            }
            writer.write(output.toString());
        } catch (IOException exception) {
            java.lang.System.err.println("File operation failed: " + exception.getMessage());
        }
    }
}
