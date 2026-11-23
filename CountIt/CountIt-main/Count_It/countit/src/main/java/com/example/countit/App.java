package com.example.countit;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException; // Added for database exception handling

/**
 * JavaFX App
 */
public class App extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        // Initialize the database and create tables on startup[cite: 2, 3]
        try {
            Database db = Database.production(); //
            DatabaseInitializer.initialize(db);  //
            System.out.println("Database initialized successfully.");
        } catch (SQLException e) {
            System.err.println("Failed to initialize database: " + e.getMessage());
        }

        scene = new Scene(loadFXML("primary"), 1200, 800);

        stage.setTitle("CountIt");
        stage.setScene(scene);

        stage.setMinWidth(1200);
        stage.setMinHeight(800);

        stage.setResizable(false);

        stage.centerOnScreen();
        stage.show();
    }

    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }
}