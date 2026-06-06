module com.trustbridge.trustbridge {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.trustbridge.trustbridge to javafx.fxml;
    opens com.trustbridge.trustbridge.ui to javafx.fxml;

    exports com.trustbridge.trustbridge;
    exports com.trustbridge.trustbridge.core;
    exports com.trustbridge.trustbridge.models;
    exports com.trustbridge.trustbridge.ui;
}