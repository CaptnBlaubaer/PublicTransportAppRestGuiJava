module de.apaschold.departuresapprestapigui {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;

    requires org.kordamp.bootstrapfx.core;

    opens de.apaschold.departuresapprestapigui to javafx.fxml;
    exports de.apaschold.departuresapprestapigui;

    exports de.apaschold.departuresapprestapigui.ui.singlestop;
    opens de.apaschold.departuresapprestapigui.ui.singlestop to javafx.fxml;

    exports de.apaschold.departuresapprestapigui.ui.recentlyusedstops;
    opens de.apaschold.departuresapprestapigui.ui.recentlyusedstops to javafx.fxml;

    exports de.apaschold.departuresapprestapigui.ui;
    opens de.apaschold.departuresapprestapigui.ui to javafx.fxml;

    exports de.apaschold.departuresapprestapigui.ui.directroutesearch;
    opens de.apaschold.departuresapprestapigui.ui.directroutesearch to javafx.fxml;

    exports de.apaschold.departuresapprestapigui.model;
    opens de.apaschold.departuresapprestapigui.model to com.google.gson;
}