module dk.easv.linkedblockingqueueexample {
    requires javafx.controls;
    requires javafx.fxml;


    opens dk.easv.linkedblockingqueueexample to javafx.fxml;
    exports dk.easv.linkedblockingqueueexample;
}