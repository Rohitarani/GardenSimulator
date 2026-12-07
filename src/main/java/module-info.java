module com.gardensimulator.gardensimulator {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.gardensimulator.gardensimulator to javafx.fxml;
    exports com.gardensimulator.gardensimulator;
}
