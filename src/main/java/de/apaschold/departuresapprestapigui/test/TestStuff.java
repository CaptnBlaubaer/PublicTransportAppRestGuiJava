package de.apaschold.departuresapprestapigui.test;

import de.apaschold.departuresapprestapigui.logic.rest.RestRequestManager;

import java.time.LocalDateTime;

public class TestStuff {
    public static void main(String[] args) {
        // This is a placeholder for any test code you want to run.
        System.out.println("TestStuff is running!");
        RestRequestManager.getInstance().getAllDepartureTimes("Halle (Saale), Reileck", LocalDateTime.now());
        //RestRequestManager.getInstance().getAllStops();
        //RestRequestManager.getInstance().findRoutes("Halle (Saale), Reileck", "Halle (Saale), Marktplatz", LocalDateTime.now(), true);

    }
}
