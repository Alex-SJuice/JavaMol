import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class Elements {
    private static Map<Element, Float> masses;
    private static Map<Element, Float> radii;
    private static Map<Element, Integer> colors; // 32 bit unsigned int AAAAAAAARRRRRRRRGGGGGGGGBBBBBBBB, input as Hex
    private static Map<Element, Map<Element, Float>> singleBondLengths;
    private static Map<Element, Map<Element, Float>> doubleBondLengths;
    private static Map<Element, Map<Element, Float>> tripleBondLengths;

    public static void loadFromFile(File file) throws IOException {
        masses = new HashMap<>();
        radii = new HashMap<>();
        singleBondLengths = new HashMap<>();
        doubleBondLengths = new HashMap<>();
        tripleBondLengths = new HashMap<>();

        int mode = 0;
        Scanner input = new Scanner(file);
        while(input.hasNextLine()) {
            String line = input.nextLine();
            String[] params = line.split(" ");
            if (params[0].charAt(0) == '#') {
                mode ++;
                continue;
            }
            switch(mode) {
                case 0:
                    masses.put(Element.valueOf(params[0]), Float.parseFloat(params[1]));
                    radii.put(Element.valueOf(params[0]), Float.parseFloat(params[2]));
                    colors.put(Element.valueOf(params[0]), Integer.parseInt(params[3], 16));
                    break;
                case 1:
                    Element e1 = Element.valueOf(params[0]);
                    Element e2 = Element.valueOf(params[1]);
                    Map<Element, Float> a = singleBondLengths.putIfAbsent(e1, new HashMap<>());
                    a.put(e2, Float.parseFloat(params[2]));
                    Map<Element, Float> b = singleBondLengths.putIfAbsent(e2, new HashMap<>());
                    b.put(e1, Float.parseFloat(params[2]));
                    break;
                case 2:
                    e1 = Element.valueOf(params[0]);
                    e2 = Element.valueOf(params[1]);
                    a = doubleBondLengths.putIfAbsent(e1, new HashMap<>());
                    a.put(e2, Float.parseFloat(params[2]));
                    b = doubleBondLengths.putIfAbsent(e2, new HashMap<>());
                    b.put(e1, Float.parseFloat(params[2]));
                    break;
                case 3:
                    e1 = Element.valueOf(params[0]);
                    e2 = Element.valueOf(params[1]);
                    a = tripleBondLengths.putIfAbsent(e1, new HashMap<>());
                    a.put(e2, Float.parseFloat(params[2]));
                    b = tripleBondLengths.putIfAbsent(e2, new HashMap<>());
                    b.put(e1, Float.parseFloat(params[2]));
                    break;
            }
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
    public static float singleBondLength(Element e1, Element e2) { return singleBondLengths.get(e1).get(e2); }
    public static float doubleBondLength(Element e1, Element e2) { return doubleBondLengths.get(e1).get(e2); }
    public static float tripleBondLength(Element e1, Element e2) { return tripleBondLengths.get(e1).get(e2); }

}