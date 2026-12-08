module cl.duoc.galditrack {
    requires javafx.controls;
    requires javafx.fxml;


    opens cl.duoc.galditrack to javafx.fxml;
    exports cl.duoc.galditrack;
}