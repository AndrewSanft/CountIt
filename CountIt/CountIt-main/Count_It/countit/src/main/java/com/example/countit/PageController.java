package com.example.countit;

import java.io.IOException;
import javafx.fxml.FXML;

public class PageController {

    @FXML
    private void goHome() throws IOException {
        App.setRoot("dashboardpage");
    }
}
