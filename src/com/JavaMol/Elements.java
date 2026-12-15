package com.JavaMol;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * Stores all of the data about every available element
 */
public class Elements {
    private static Map<Element, Float> masses;
    private static Map<Element, Float> radii;
    private static Map<Element, Integer> colors; // 32 bit unsigned int AAAAAAAARRRRRRRRGGGGGGGGBBBBBBBB, input as Hex
    private static Map<Element, Map<Element, Float>> singleBondLengths;
    private static Map<Element, Map<Element, Float>> doubleBondLengths;
    private static Map<Element, Map<Element, Float>> tripleBondLengths;

    /**
     * Loads data about each element from a file
     * mass, radius, color (arbitrary), single, double, triple bond length between every other element
     * @param file the data file
     * @throws IOException
     */
    public static void loadFromFile(File file) throws IOException {
        masses = new HashMap<>();
        radii = new HashMap<>();
        colors = new HashMap<>();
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
                    colors.put(Element.valueOf(params[0]), Integer.parseUnsignedInt(params[3], 16));
                    break;
                case 1:
                    Element e1 = Element.valueOf(params[0]);
                    Element e2 = Element.valueOf(params[1]);
                    singleBondLengths.putIfAbsent(e1, new HashMap<>());
                    Map<Element, Float> a = singleBondLengths.get(e1);
                    a.put(e2, Float.parseFloat(params[2]));
                    singleBondLengths.putIfAbsent(e2, new HashMap<>());
                    Map<Element, Float> b = singleBondLengths.get(e2);
                    b.put(e1, Float.parseFloat(params[2]));
                    break;
                case 2:
                    e1 = Element.valueOf(params[0]);
                    e2 = Element.valueOf(params[1]);
                    doubleBondLengths.putIfAbsent(e1, new HashMap<>());
                    a = doubleBondLengths.get(e1);
                    a.put(e2, Float.parseFloat(params[2]));
                    doubleBondLengths.putIfAbsent(e2, new HashMap<>());
                    b = doubleBondLengths.get(e2);
                    b.put(e1, Float.parseFloat(params[2]));
                    break;
                case 3:
                    e1 = Element.valueOf(params[0]);
                    e2 = Element.valueOf(params[1]);
                    tripleBondLengths.putIfAbsent(e1, new HashMap<>());
                    a = tripleBondLengths.get(e1);
                    a.put(e2, Float.parseFloat(params[2]));
                    tripleBondLengths.putIfAbsent(e2, new HashMap<>());
                    b = tripleBondLengths.get(e2);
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