package edu.pompier.tools;

import java.util.*;

public class LocalisationData {

    private static final Map<String, List<String[]>> DATA = new LinkedHashMap<>();

    static {
        // Bizerte
        List<String[]> bizerte = new ArrayList<>();
        bizerte.add(new String[]{"Centre Bizerte",     "37.2746", "9.8737"});
        bizerte.add(new String[]{"Zarzouna",           "37.2850", "9.8630"});
        bizerte.add(new String[]{"Menzel Bourguiba",   "37.1570", "9.7895"});
        bizerte.add(new String[]{"Mateur",             "37.0395", "9.6648"});
        bizerte.add(new String[]{"Sejnane",            "37.0575", "9.2396"});
        bizerte.add(new String[]{"Ghezala",            "37.1200", "9.5300"});
        DATA.put("Bizerte", bizerte);

        // Jendouba
        List<String[]> jendouba = new ArrayList<>();
        jendouba.add(new String[]{"Centre Jendouba",   "36.5011", "8.7757"});
        jendouba.add(new String[]{"Ain Draham",        "36.7800", "8.6900"});
        jendouba.add(new String[]{"Tabarka",           "36.9544", "8.7578"});
        jendouba.add(new String[]{"Bou Salem",         "36.6200", "8.9700"});
        jendouba.add(new String[]{"Fernana",           "36.6500", "8.7000"});
        jendouba.add(new String[]{"Ghardimaou",        "36.4500", "8.4300"});
        DATA.put("Jendouba", jendouba);

        // Beja
        List<String[]> beja = new ArrayList<>();
        beja.add(new String[]{"Centre Beja",           "36.7256", "9.1817"});
        beja.add(new String[]{"Nefza",                 "37.0230", "9.0350"});
        beja.add(new String[]{"Testour",               "36.5500", "9.4500"});
        beja.add(new String[]{"Thibar",                "36.7300", "9.0900"});
        beja.add(new String[]{"Amdoun",                "36.7800", "8.9200"});
        DATA.put("Beja", beja);

        // Le Kef
        List<String[]> kef = new ArrayList<>();
        kef.add(new String[]{"Centre Le Kef",          "36.1826", "8.7145"});
        kef.add(new String[]{"Sakiet Sidi Youssef",    "36.2300", "8.3500"});
        kef.add(new String[]{"Tajerouine",             "35.8900", "8.5600"});
        kef.add(new String[]{"Kalaat Khasba",          "35.9700", "8.6300"});
        DATA.put("Le Kef", kef);

        // Siliana
        List<String[]> siliana = new ArrayList<>();
        siliana.add(new String[]{"Centre Siliana",     "36.0847", "9.3703"});
        siliana.add(new String[]{"Bou Arada",          "36.3600", "9.6200"});
        siliana.add(new String[]{"Makthar",            "35.8500", "9.2100"});
        siliana.add(new String[]{"Kesra",              "35.8200", "9.3700"});
        DATA.put("Siliana", siliana);

        // Kasserine
        List<String[]> kasserine = new ArrayList<>();
        kasserine.add(new String[]{"Centre Kasserine", "35.1676", "8.8365"});
        kasserine.add(new String[]{"Sbeitla",          "35.2300", "9.1200"});
        kasserine.add(new String[]{"Thala",            "35.5700", "8.6700"});
        kasserine.add(new String[]{"Foussana",         "35.2000", "8.7800"});
        DATA.put("Kasserine", kasserine);

        // Nabeul
        List<String[]> nabeul = new ArrayList<>();
        nabeul.add(new String[]{"Centre Nabeul",       "36.4513", "10.7352"});
        nabeul.add(new String[]{"Kelibia",             "36.8467", "11.0969"});
        nabeul.add(new String[]{"Hammamet",            "36.4000", "10.6167"});
        nabeul.add(new String[]{"Grombalia",           "36.6000", "10.5000"});
        DATA.put("Nabeul", nabeul);

        // Zaghouan
        List<String[]> zaghouan = new ArrayList<>();
        zaghouan.add(new String[]{"Centre Zaghouan",   "36.4020", "10.1430"});
        zaghouan.add(new String[]{"Zriba",             "36.3600", "10.2900"});
        zaghouan.add(new String[]{"El Fahs",           "36.3800", "9.9100"});
        DATA.put("Zaghouan", zaghouan);

        // Sfax
        List<String[]> sfax = new ArrayList<>();
        sfax.add(new String[]{"Centre Sfax",           "34.7406", "10.7603"});
        sfax.add(new String[]{"Sakiet Ezzit",          "34.7800", "10.7200"});
        sfax.add(new String[]{"Chihia",                "34.6900", "10.6900"});
        sfax.add(new String[]{"Bir Ali Ben Khalifa",   "34.7200", "10.0900"});
        DATA.put("Sfax", sfax);

        // Sousse
        List<String[]> sousse = new ArrayList<>();
        sousse.add(new String[]{"Centre Sousse",       "35.8288", "10.6399"});
        sousse.add(new String[]{"Msaken",              "35.7300", "10.5700"});
        sousse.add(new String[]{"Enfidha",             "36.1300", "10.3800"});
        DATA.put("Sousse", sousse);

        // Tunis
        List<String[]> tunis = new ArrayList<>();
        tunis.add(new String[]{"Centre Tunis",         "36.8190", "10.1658"});
        tunis.add(new String[]{"La Marsa",             "36.8781", "10.3247"});
        tunis.add(new String[]{"Ariana",               "36.8625", "10.1956"});
        tunis.add(new String[]{"Ben Arous",            "36.7533", "10.2281"});
        tunis.add(new String[]{"Manouba",              "36.8092", "10.0978"});
        DATA.put("Tunis", tunis);
    }

    public static List<String> getVilles() {
        return new ArrayList<>(DATA.keySet());
    }

    public static List<String> getZones(String ville) {
        List<String[]> zones = DATA.get(ville);
        if (zones == null) return new ArrayList<>();
        List<String> noms = new ArrayList<>();
        for (String[] z : zones) noms.add(z[0]);
        return noms;
    }

    public static double[] getCoordonnees(String ville, String zone) {
        List<String[]> zones = DATA.get(ville);
        if (zones == null) return null;
        for (String[] z : zones) {
            if (z[0].equals(zone)) {
                return new double[]{
                        Double.parseDouble(z[1]),
                        Double.parseDouble(z[2])
                };
            }
        }
        return null;
    }
}
