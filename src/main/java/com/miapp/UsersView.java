package com.miapp;

import java.util.Optional;

import com.miapp.datos.UsuarioDAO;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button; // Necesario para el diálogo de confirmación
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label; // Necesario para la CellFactory
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage; // Para usar los tipos de alerta

public class UsersView {

    private TableView<User> usersTable;
    private UsuarioDAO usuarioDAO;
    private ObservableList<User> masterUserList;

    private Stage currentStage;
    private String currentUserLoggedIn;

    public void mostrarVista(Stage primaryStage, String usuario) {
        System.out.println("----> [UsersView] Dentro de mostrarVista.");
        this.usuarioDAO = new UsuarioDAO();
        this.currentStage = primaryStage;
        this.currentUserLoggedIn = usuario;

        VBox usersLayout = new VBox();
        usersLayout.setStyle("-fx-background-color: #e9f4f8;");
        usersLayout.setAlignment(Pos.TOP_LEFT);

        Rectangle topBar = new Rectangle(0, 50);
        topBar.setFill(Color.web("#73d16b"));
        topBar.widthProperty().bind(usersLayout.widthProperty());

        VBox sidebar = crearSidebar(primaryStage, usuario);
        sidebar.setMinWidth(160);
        sidebar.setMaxWidth(160);

        VBox mainContentArea = new VBox(15);
        mainContentArea.setPadding(new Insets(20, 30, 20, 30));
        HBox.setHgrow(mainContentArea, Priority.ALWAYS);

        Label usersTitle = new Label("Users");
        usersTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        usersTitle.setTextFill(Color.web("#333f4a"));

        VBox whiteUsersContainer = new VBox(10);
        whiteUsersContainer.setStyle(
                "-fx-background-color: white; " +
                "-fx-border-color: lightgray; " +
                "-fx-border-radius: 10; " +
                "-fx-border-width: 1;"
        );
        whiteUsersContainer.setPadding(new Insets(20));
        VBox.setVgrow(whiteUsersContainer, Priority.ALWAYS);

        usersTable = new TableView<>();
        usersTable.setStyle(
                "-fx-border-color: lightgray; -fx-border-width: 1; -fx-border-radius: 0; " +
                "-fx-background-color: white; -fx-base: white; " +
                "-fx-control-inner-background: #f9f9f9; -fx-control-inner-background-alt: white;"
        );
        VBox.setVgrow(usersTable, Priority.ALWAYS);

        // --- COLUMNA ELIMINAR (CON ICONO Y LÓGICA) ---
        TableColumn<User, Void> deleteColumn = new TableColumn<>("Delete"); // Título opcional
        deleteColumn.setPrefWidth(70); // Un poco más de ancho para el título "Delete"
        deleteColumn.setResizable(false);
        deleteColumn.setSortable(false);
        deleteColumn.setCellFactory(param -> new TableCell<User, Void>() {
            private final Button deleteButton = new Button();
            {
                try {
                    ImageView deleteIcon = new ImageView(new Image(getClass().getResourceAsStream("/images/logo_papelera.png")));
                    deleteIcon.setFitWidth(16);
                    deleteIcon.setFitHeight(16);
                    deleteButton.setGraphic(deleteIcon);
                    deleteButton.setStyle("-fx-background-color: transparent; -fx-padding: 3;");
                    deleteButton.setOnAction(event -> {
                        User userToDelete = getTableView().getItems().get(getIndex());
                        if (userToDelete != null) {
                            Alert confirmDialog = new Alert(AlertType.CONFIRMATION);
                            confirmDialog.setTitle("Confirmar Eliminación");
                            confirmDialog.setHeaderText("Eliminar Usuario: " + userToDelete.getFullName());
                            confirmDialog.setContentText("¿Estás seguro de que quieres eliminar a este usuario de forma permanente?");
                            
                            Optional<ButtonType> result = confirmDialog.showAndWait();
                            if (result.isPresent() && result.get() == ButtonType.OK) {
                                boolean deleted = usuarioDAO.eliminarUsuario(userToDelete.getIdUsuario());
                                if (deleted) {
                                    mostrarAlerta("Usuario Eliminado", "El usuario '" + userToDelete.getFullName() + "' ha sido eliminado.", AlertType.INFORMATION);
                                    refreshUsersTable(); // Actualizar la tabla
                                } else {
                                    mostrarAlerta("Error", "No se pudo eliminar el usuario. Puede que ya no exista o haya un error en la BD.", AlertType.ERROR);
                                }
                            }
                        }
                    });
                } catch (Exception e) {
                    System.err.println("Error al cargar icono de papelera: " + e.getMessage());
                    deleteButton.setText("Del"); // Fallback a texto si el icono falla
                }
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(deleteButton);
                    setAlignment(Pos.CENTER);
                }
            }
        });


        TableColumn<User, String> nameColumn = new TableColumn<>("Full Name");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        nameColumn.setPrefWidth(200);

        TableColumn<User, String> idNumberColumn = new TableColumn<>("ID Number");
        idNumberColumn.setCellValueFactory(new PropertyValueFactory<>("identificacion"));
        idNumberColumn.setPrefWidth(120);
        
        TableColumn<User, String> emailColumn = new TableColumn<>("Email");
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailColumn.setPrefWidth(250);

        TableColumn<User, String> phoneColumn = new TableColumn<>("Phone");
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));
        phoneColumn.setPrefWidth(120);

        TableColumn<User, String> userTypeColumn = new TableColumn<>("Type");
        userTypeColumn.setCellValueFactory(new PropertyValueFactory<>("userType"));
        userTypeColumn.setPrefWidth(100);

        // --- ELIMINADA LA COLUMNA DE EDITAR ---
        usersTable.getColumns().setAll(deleteColumn, nameColumn, idNumberColumn, emailColumn, phoneColumn, userTypeColumn);

        refreshUsersTable();

        Button newUserButton = new Button("+ New User");
        newUserButton.setStyle("-fx-background-color: #73d16b; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        newUserButton.setPadding(new Insets(8, 15, 8, 15));
        newUserButton.setOnAction(event -> {
            System.out.println("----> Click en botón + New User (UsersView).");
            AddUserView addUserView = new AddUserView();
            addUserView.mostrarVista(this.currentStage, this.currentUserLoggedIn, this::refreshUsersTable);
            System.out.println("----> Navegado a AddUser View.");
        });

        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox buttonBox = new HBox(spacer, newUserButton);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        whiteUsersContainer.getChildren().addAll(usersTable, buttonBox);

        mainContentArea.getChildren().addAll(usersTitle, whiteUsersContainer);

        HBox contentBox = new HBox(sidebar, mainContentArea);
        HBox.setHgrow(mainContentArea, Priority.ALWAYS);
        VBox.setVgrow(contentBox, Priority.ALWAYS);

        VBox mainContainer = new VBox(topBar, contentBox);
        VBox.setVgrow(mainContainer, Priority.ALWAYS);

        usersLayout.getChildren().add(mainContainer);

        double sceneWidth = (this.currentStage.getScene() != null && this.currentStage.getScene().getWidth() > 0) ? this.currentStage.getScene().getWidth() : 800;
        double sceneHeight = (this.currentStage.getScene() != null && this.currentStage.getScene().getHeight() > 0) ? this.currentStage.getScene().getHeight() : 600;
        Scene scene = new Scene(usersLayout, sceneWidth, sceneHeight);

        this.currentStage.setScene(scene);
        this.currentStage.setTitle("Users");
        this.currentStage.show();
        System.out.println("----> Fin de UsersView.mostrarVista.");
    }

    private void refreshUsersTable() {
        System.out.println("[UsersView] Refrescando tabla de usuarios...");
        if (usuarioDAO != null) {
            masterUserList = usuarioDAO.obtenerTodosLosUsuarios();
            usersTable.setItems(masterUserList);
            System.out.println("[UsersView] Usuarios cargados: " + (masterUserList != null ? masterUserList.size() : "null"));
        } else {
            System.err.println("[UsersView] Error: usuarioDAO es null. No se pueden cargar usuarios.");
            usersTable.setItems(FXCollections.observableArrayList());
        }
    }
    
    private void mostrarAlerta(String titulo, String mensaje, AlertType tipoAlerta) {
        Alert alert = new Alert(tipoAlerta);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private VBox crearSidebar(Stage primaryStage, String usuario) {
        VBox sidebar = new VBox(15);
        sidebar.setPadding(new Insets(10, 0, 10, 0));
        sidebar.setStyle("-fx-background-color: white;");
        sidebar.setMinWidth(130); // Consistente con tu código original
        sidebar.setMaxHeight(Double.MAX_VALUE);

        Image imgHome = loadImageSafe("/images/logo1.png");
        ImageView homeIcon = (imgHome != null) ? new ImageView(imgHome) : null;
        Image imgInventory = loadImageSafe("/images/logo2.png");
        ImageView inventoryIcon = (imgInventory != null) ? new ImageView(imgInventory) : null;
        Image imgUsers = loadImageSafe("/images/logo3.png");
        ImageView usersIcon = (imgUsers != null) ? new ImageView(imgUsers) : null;
        Image imgTransactions = loadImageSafe("/images/logo4.png");
        ImageView transactionsIcon = (imgTransactions != null) ? new ImageView(imgTransactions) : null;

        if (homeIcon != null) { homeIcon.setFitWidth(20); homeIcon.setFitHeight(20); }
        if (inventoryIcon != null) { inventoryIcon.setFitWidth(20); inventoryIcon.setFitHeight(20); }
        if (usersIcon != null) { usersIcon.setFitWidth(20); usersIcon.setFitHeight(20); }
        if (transactionsIcon != null) { transactionsIcon.setFitWidth(20); transactionsIcon.setFitHeight(20); }

        Button homeButton = new Button("Home", homeIcon);
        Button inventoryButton = new Button("Inventory", inventoryIcon);
        Button usersButton = new Button("Users", usersIcon);
        Button transactionsButton = new Button("Transactions", transactionsIcon);

        Button[] sidebarButtons = {homeButton, inventoryButton, usersButton, transactionsButton};
        for(Button btn : sidebarButtons) {
            btn.setPrefWidth(130); // Consistente con tu código original
            btn.setStyle("-fx-background-color: transparent; -fx-text-fill: black; -fx-alignment: top-left;");
        }

        homeButton.setOnAction(event -> {
            System.out.println("----> Click en botón Home (UsersView sidebar).");
            MainView mainView = new MainView();
            VBox homePane = mainView.crearHome(this.currentUserLoggedIn, this.currentStage);
             if (this.currentStage.getScene() != null) {
                Scene homeScene = new Scene(homePane, this.currentStage.getScene().getWidth(), this.currentStage.getScene().getHeight());
                this.currentStage.setScene(homeScene);
            } else {
                this.currentStage.setScene(new Scene(homePane, 800, 600));
            }
            this.currentStage.setTitle("Home - Profile");
        });
        inventoryButton.setOnAction(event -> {
            System.out.println("----> Click en botón Inventory (UsersView sidebar).");
            InventoryView inventoryView = new InventoryView(); 
            inventoryView.mostrarVista(this.currentStage, this.currentUserLoggedIn);
        });
        usersButton.setOnAction(event -> {
            System.out.println("----> Click en botón Users (UsersView sidebar). (Ya en esta vista, refrescando)");
            refreshUsersTable(); 
        });
        transactionsButton.setOnAction(event -> {
            System.out.println("----> Click en botón Transactions (UsersView sidebar).");
            TransactionsView transactionsView = new TransactionsView();
            // Ajusta la llamada según la firma de mostrarVista en tu TransactionsView
            transactionsView.mostrarVista(this.currentStage, this.currentUserLoggedIn); 
            this.currentStage.setTitle("Transactions");
        });

        sidebar.getChildren().addAll(homeButton, inventoryButton, usersButton, transactionsButton);
        return sidebar;
    }

     private Image loadImageSafe(String path) {
        try {
            Image img = new Image(getClass().getResourceAsStream(path));
            if (img != null && img.isError()) {
                System.err.println("Error al cargar imagen (isError=true): " + path + " - " + (img.getException() != null ? img.getException().getMessage() : "Unknown image error"));
                return null;
            }
            return img;
        } catch (Exception e) {
            System.err.println("Excepción al cargar imagen desde UsersView: " + path + " - " + e.getMessage());
            return null;
        }
    }
}