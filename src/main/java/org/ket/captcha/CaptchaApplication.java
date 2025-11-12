package org.ket.captcha;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

// Класс приложения
public class CaptchaApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(CaptchaApplication.class.getResource("captcha-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Captcha");
        stage.setScene(scene);
        stage.show();
    }
}