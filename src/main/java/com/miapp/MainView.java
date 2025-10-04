package com.miapp;

import com.miapp.datos.UsuarioDAO;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class MainView {
     private UsuarioDAO usuarioDAO; 

    public VBox crearHome(String usuario, Stage primaryStage) {
                this.usuarioDAO = new UsuarioDAO(); // Inicializar DAO
             User usuarioActual = usuarioDAO.obtenerUsuarioPorEmail(usuario);
               // Si no se encuentra el usuario, mostrar datos genéricos o un error
        String nombreDisplay = "Usuario";
        String emailDisplay = "email@example.com";
        String tipoDisplay = "Tipo";
        String identificacionDisplay = "N/A"; // Para tenerlo si es necesario

        if (usuarioActual != null) {
            nombreDisplay = usuarioActual.getFirstName() + " " + usuarioActual.getLastName();
            emailDisplay = usuarioActual.getEmail();
            tipoDisplay = usuarioActual.getUserType();
            identificacionDisplay = usuarioActual.getIdentificacion(); // Guardamos la identificación
        }

        VBox homeLayout = new VBox();
        homeLayout.setStyle("-fx-background-color: #e9f4f8;");
        homeLayout.setAlignment(Pos.TOP_LEFT);
        homeLayout.setPadding(new Insets(0));

        Rectangle topBar = new Rectangle(800, 50);
        topBar.setFill(Color.web("#73d16b"));
        topBar.widthProperty().bind(homeLayout.widthProperty());

        VBox sidebar = crearSidebar(primaryStage, usuario); // usuario es el email
        sidebar.setMinWidth(160); // Consistente
        sidebar.setMaxWidth(160);
        // sidebar.setMinHeight(600); // Puedes quitar esto si Vgrow se encarga
        // sidebar.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(sidebar, Priority.ALWAYS); // Para que el sidebar ocupe altura


        Label profileTitle = new Label("Profile");
        profileTitle.setFont(Font.font("Arial", FontWeight.NORMAL, 16));
        profileTitle.setTextFill(Color.web("#3f4a59"));
        profileTitle.setStyle("-fx-font-weight: bold;");

        Circle profileImageClip = new Circle(50);
        profileImageClip.setFill(Color.web("#d2d6d1"));
        HBox profileImageContainer = new HBox(profileImageClip);
        profileImageContainer.setAlignment(Pos.TOP_LEFT);
        profileImageContainer.setPadding(new Insets(-20, 0, 0, 0));

        Label userNameLabel = new Label(usuario);
        userNameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        userNameLabel.setTextFill(Color.web("#3f4a59"));

        Label mainTypeLabel = new Label("Admin");
        mainTypeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        mainTypeLabel.setTextFill(Color.web("#3f4a59"));

        Label emailLabel = new Label("example@example.com");
        emailLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 16));
        emailLabel.setTextFill(Color.web("#3f4a59"));

        Label typeLabel = new Label("Admin");
        typeLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 16));
        typeLabel.setTextFill(Color.web("#3f4a59"));

        Button editButton = new Button("Edit");
        editButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #73d16b; -fx-font-weight: bold; -fx-border-color: #73d16b; -fx-border-width: 2px; -fx-padding: 2px 6px;");
 // --- ACCIÓN DEL BOTÓN EDITAR ---
        editButton.setOnAction(event -> {
            System.out.println("[MainView] Botón Editar Perfil presionado para: " + usuario);
            User userToEdit = usuarioDAO.obtenerUsuarioPorEmail(usuario); // Obtener el usuario actual de nuevo por si acaso
            if (userToEdit != null) {
                EditProfileView editProfileView = new EditProfileView();
                editProfileView.mostrarVista(primaryStage, usuario, userToEdit, () -> {
                    // Callback para refrescar MainView después de actualizar el perfil
                    System.out.println("[MainView] Refrescando perfil después de la edición...");
                    // Re-crear y re-establecer la escena de Home es una forma de refrescar
                    VBox updatedHomePane = crearHome(usuario, primaryStage); // Vuelve a crear el home
                    Scene currentScene = primaryStage.getScene();
                    primaryStage.setScene(new Scene(updatedHomePane, currentScene.getWidth(), currentScene.getHeight()));
                });
            } else {
                Alert alert = new Alert(AlertType.ERROR, "No se pudieron cargar los datos del usuario para editar.");
                alert.showAndWait();
            }
        });
        // --- FIN ACCIÓN ---
        HBox emailAndEditBox = new HBox(50, emailLabel, editButton);
        emailAndEditBox.setAlignment(Pos.CENTER_LEFT);

        VBox userInfoBox = new VBox(5, mainTypeLabel, emailAndEditBox, typeLabel);
        userInfoBox.setAlignment(Pos.TOP_LEFT);

        HBox profileInfo = new HBox(15, profileImageContainer, userInfoBox);
        profileInfo.setAlignment(Pos.CENTER_LEFT);
        profileInfo.setPadding(new Insets(10, 20, 10, 0));

        VBox profileLayout = new VBox(20, profileTitle, profileInfo);
        profileLayout.setAlignment(Pos.TOP_LEFT);
        profileLayout.setPadding(new Insets(30, 20, 20, 20));

        HBox contentBox = new HBox(10, sidebar, profileLayout);
        contentBox.setAlignment(Pos.TOP_LEFT);
        contentBox.setPadding(new Insets(0));

        VBox mainContainer = new VBox(topBar, contentBox);
        VBox.setVgrow(contentBox, javafx.scene.layout.Priority.ALWAYS);

        homeLayout.getChildren().addAll(mainContainer);

        return homeLayout;
    }

    private VBox crearSidebar(Stage primaryStage, String usuario) {
        VBox sidebar = new VBox(15);
        sidebar.setPadding(new Insets(10, 0, 10, 0));
        sidebar.setStyle("-fx-background-color: white;");
        sidebar.setMinWidth(130);
        sidebar.setMinHeight(600);
        sidebar.setMaxHeight(Double.MAX_VALUE);

        ImageView homeIcon = new ImageView();
        ImageView inventoryIcon = new ImageView();
        ImageView usersIcon = new ImageView();
        ImageView transactionsIcon = new ImageView();

        try {
            homeIcon.setImage(new Image(getClass().getResourceAsStream("/images/logo1.png")));
            inventoryIcon.setImage(new Image(getClass().getResourceAsStream("/images/logo2.png")));
            usersIcon.setImage(new Image(getClass().getResourceAsStream("/images/logo3.png")));
            transactionsIcon.setImage(new Image(getClass().getResourceAsStream("/images/logo4.png")));
        } catch (Exception e) {
            e.printStackTrace();
             System.err.println("Error loading sidebar images in MainView. Check paths.");
        }

        homeIcon.setFitWidth(20); homeIcon.setFitHeight(20);
        inventoryIcon.setFitWidth(20); inventoryIcon.setFitHeight(20);
        usersIcon.setFitWidth(20); usersIcon.setFitHeight(20);
        transactionsIcon.setFitWidth(20); transactionsIcon.setFitHeight(20);

        Button homeButton = new Button("Home", homeIcon);
        Button inventoryButton = new Button("Inventory", inventoryIcon);
        Button usersButton = new Button("Users", usersIcon);
        Button transactionsButton = new Button("Transactions", transactionsIcon);

        homeButton.setPrefWidth(130);
        inventoryButton.setPrefWidth(130);
        usersButton.setPrefWidth(130);
        transactionsButton.setPrefWidth(130);

        homeButton.setStyle("-fx-background-color: transparent; -fx-text-fill: black; -fx-alignment: top-left;");
        inventoryButton.setStyle("-fx-background-color: transparent; -fx-text-fill: black; -fx-alignment: top-left;");
        usersButton.setStyle("-fx-background-color: transparent; -fx-text-fill: black; -fx-alignment: top-left;");
        transactionsButton.setStyle("-fx-background-color: transparent; -fx-text-fill: black; -fx-alignment: top-left;");

        // --- Acciones de navegación (usando el Stage pasado) ---

        homeButton.setOnAction(event -> {
            System.out.println("----> Click en botón Home (MainView sidebar).");
            MainView mainView = new MainView();
            VBox homePane = mainView.crearHome(usuario, primaryStage);
            Scene homeScene = new Scene(homePane, primaryStage.getScene().getWidth(), primaryStage.getScene().getHeight());
            primaryStage.setScene(homeScene);
            primaryStage.setTitle("Home - Profile");
            System.out.println("----> Navegado a Home View desde MainView sidebar.");
        });

        inventoryButton.setOnAction(event -> {
            System.out.println("----> Click en botón Inventory (MainView sidebar).");
            InventoryView inventoryView = new InventoryView();
            inventoryView.mostrarVista(primaryStage, usuario);
            System.out.println("----> Navegado a Inventory View desde MainView sidebar.");
        });

        // *** CORRECCIÓN: Navegación a UsersView ***
        usersButton.setOnAction(event -> {
            System.out.println("----> Click en botón Users (MainView sidebar).");
             Stage stage = primaryStage;
             UsersView usersView = new UsersView(); // Crear instancia de UsersView
             usersView.mostrarVista(stage, usuario); // Llamar a su método mostrarVista, pasando Stage y usuario
             System.out.println("----> Navegado a Users View.");
        });


        transactionsButton.setOnAction(event -> {
            System.out.println("----> Click en botón Transactions (MainView sidebar).");
            try {
                TransactionsView transactionsView = new TransactionsView();
                System.out.println("----> Instancia de TransactionsView creada.");
                transactionsView.mostrarVista(primaryStage, usuario);
                System.out.println("----> Llamado a mostrarVista(stage, usuario) en TransactionsView.");
            } catch (Exception e) {
                 System.err.println("----> Error durante la navegación a TransactionsView desde MainView sidebar: " + e.getMessage());
                 e.printStackTrace();
            }
             System.out.println("----> Fin del manejador de Transactions.");
        });

        // --- Fin Acciones de navegación ---

        sidebar.getChildren().addAll(homeButton, inventoryButton, usersButton, transactionsButton);

        return sidebar;
    }
}