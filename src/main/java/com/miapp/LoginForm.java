package com.miapp;

import com.miapp.datos.UsuarioDAO;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class LoginForm extends Application {
    private VBox mainLayout;

    @Override
    public void start(Stage primaryStage) {
        mainLayout = new VBox();
        mainLayout.setStyle("-fx-background-color: #e9f4f8;");
        mainLayout.setAlignment(Pos.TOP_CENTER);

        // Franja superior verde oscuro
        Rectangle topBar = new Rectangle(800, 50);
        topBar.setFill(Color.web("#73d16b"));

        // Imagen redonda más grande
        Image logoImage = new Image(getClass().getResource("/images/usuario_logo.png").toExternalForm());
        ImageView logo = new ImageView(logoImage);
        logo.setFitWidth(240);
        logo.setFitHeight(240);
        logo.setClip(new Circle(120, 120, 120));

        VBox leftPane = new VBox(logo);
        leftPane.setAlignment(Pos.CENTER_RIGHT);
        leftPane.setPadding(new Insets(0, 20, 0, 40));

        // Formulario de login
        Label title = new Label("Login");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        title.setAlignment(Pos.CENTER);
        title.setMaxWidth(Double.MAX_VALUE);

        TextField emailField = new TextField();
        emailField.setPromptText("Email ID");
        emailField.setPrefWidth(180);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setPrefWidth(180);

        Button loginButton = new Button("Login");
        loginButton.setStyle("-fx-background-color: #73d16b; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 20px;");
        loginButton.setPrefWidth(180);

        // Manejador del botón login
        loginButton.setOnAction(event -> {
            String usuario = emailField.getText().trim();
            String contraseña = passwordField.getText().trim();

            UsuarioDAO usuarioDAO = new UsuarioDAO();
            boolean validado = usuarioDAO.validarUsuario(usuario, contraseña);

            if (validado) {
                System.out.println("Login exitoso");
                // Cambiar a la pantalla principal después del login
                Stage stage = (Stage) loginButton.getScene().getWindow();
                MainView mainView = new MainView();
                VBox home = mainView.crearHome(usuario, stage);  // Pasamos el nombre del usuario y el stage a la pantalla de perfil
                Scene scene = new Scene(home, 800, 600);
                stage.setScene(scene);
                stage.show();
            } else {
                System.out.println("Usuario o contraseña incorrectos");
            }
        });

        VBox rightPane = new VBox(15, title, emailField, passwordField, loginButton);
        rightPane.setAlignment(Pos.TOP_CENTER);
        rightPane.setPadding(new Insets(20, 40, 0, 20));

        HBox contentBox = new HBox(10, leftPane, rightPane);
        contentBox.setAlignment(Pos.CENTER);
        contentBox.setPadding(new Insets(40));
        contentBox.setStyle("-fx-background-color: white; -fx-background-radius: 10px; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");
        contentBox.setMaxWidth(700);

        mainLayout.getChildren().addAll(topBar, contentBox);

        VBox.setMargin(contentBox, new Insets(50, 0, 0, 0));

        Scene scene = new Scene(mainLayout, 800, 500);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Login");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}