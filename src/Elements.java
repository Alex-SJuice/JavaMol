import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class Elements {
    private static Map<Element, Double> masses;
    private static Map<Element, Double> radii;

    public static void loadFromFile(File file) throws IOException {
        masses = new HashMap<>();
        radii = new HashMap<>();

        Scanner input = new Scanner(file);
        while(input.hasNextLine()) {
            String line = input.nextLine();
            String[] params = line.split(" ");
            masses.put(Enuparams[0])
        }
    }

    public static double mass (Element e){
        return masses.get(e);
    }
    public static double radius (Element e){
        return radii.get(e);
    }
}