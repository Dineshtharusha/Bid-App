module com.pearl {
    requires javafx.controls;
    requires javafx.fxml;
    requires transitive javafx.graphics;

    
    opens lk.ijse.bidapp to javafx.fxml;
    exports lk.ijse.bidapp;
}