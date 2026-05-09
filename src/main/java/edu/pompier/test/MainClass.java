package edu.pompier.test;

import edu.pompier.entities.Pompier;
import edu.pompier.services.PompierService;

public class MainClass {
    public static void main(String[] args) {
        PompierService service = new PompierService();

        // Test ajout
        Pompier p = new Pompier("Boukhriss", "Maram", "maram2@mail.com",
                "55001122", "pass123", "disponible", 1);
        service.addEntity(p);

        // Test affichage
        System.out.println("--- Liste des pompiers ---");
        for (Pompier pompier : service.getData()) {
            System.out.println(pompier);
        }
    }
}
