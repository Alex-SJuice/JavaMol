import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class Elements {
    private static Map<Element, Float> masses;
    private static Map<Element, Float> radii;
    private static Map<Element, Integer> colors; // 32 bit unsigned int AAAAAAAARRRRRRRRGGGGGGGGBBBBBBBB, input as Hex
    private static Map<Element, Map<Element, Float>> bondlengths;

    public static void loadFromFile(File element_file, File bond_file) throws IOException {
        masses = new HashMap<>();
        radii = new HashMap<>();
        bondlengths = new HashMap<>();

        Scanner input = new Scanner(element_file);
        while(input.hasNextLine()) {
            String line = input.nextLine();
            String[] params = line.split(" ");
            masses.put(Element.valueOf(params[0]), Float.parseFloat(params[1]));
            radii.put(Element.valueOf(params[0]), Float.parseFloat(params[2]));
            colors.put(Element.valueOf(params[0]), Integer.parseInt(params[3], 16));
        }
        input.close();
        input = new Scanner(bond_file);
        while(input.hasNextLine()) {
            String line = input.nextLine();
            String[] params = line.split(" ");
            Element e1 = Element.valueOf(params[0]);
            Element e2 = Element.valueOf(params[1]);
            Map<Element, Float> a = bondlengths.putIfAbsent(e1, new HashMap<>());
            a.put(e2, Float.parseFloat(params[2]));
            Map<Element, Float> b = bondlengths.putIfAbsent(e2, new HashMap<>());
            b.put(e1, Float.parseFloat(params[2]));
        }
        input.close();
    }

    public static float mass (Element e){
        return masses.get(e);
    }
    public static float radius (Element e){
        return radii.get(e);
    }
    public static int color (Element e) { return colors.get(e); }
    public static float bondLength(Element e1, Element e2) { return bondlengths.get(e1).get(e2); }
}