package com.miapp;

import com.miapp.datos.ItemDAO;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class UpdateProductView {

    private ItemDAO itemDAO;
    private Runnable onProductUpdatedCallback; // Callback para refrescar InventoryView
    private Item itemParaEditar; // El ítem que se está editando

    // Campos del formulario
    private TextField productNameField;
    private TextField itemsField; // Representará la CANTIDAD TOTAL ACTUAL
    private TextField distPriceField;
    private TextField distributorField;
    private TextField priceField;
    private ToggleGroup typeGroup; // Renombrado de typePaymentGroup para claridad
    private ToggleGroup stateGroup;

    private Stage currentStage;
    private String currentUser;

    /**
     * Muestra la vista para actualizar un producto existente.
     * @param primaryStage El stage principal.
     * @param usuario El nombre del usuario logueado.
     * @param itemToEdit El objeto Item que se va a editar.
     * @param callback El Runnable que se ejecutará después de una actualización exitosa.
     */
    public void mostrarVista(Stage primaryStage, String usuario, Item itemToEdit, Runnable callback) {
        System.out.println("----> [UpdateProductView] Mostrando vista para editar: " + itemToEdit.getProduct());
        this.itemDAO = new ItemDAO();
        this.onProductUpdatedCallback = callback;
        this.itemParaEditar = itemToEdit; // Guardar el ítem que se está editando
        this.currentStage = primaryStage;
        this.currentUser = usuario;

        VBox updateProductLayout = new VBox();
        updateProductLayout.setStyle("-fx-background-color: #e9f4f8;");
        updateProductLayout.setAlignment(Pos.TOP_LEFT);

        Rectangle topBar = new Rectangle(0, 50);
        topBar.setFill(Color.web("#73d16b"));
        topBar.widthProperty().bind(updateProductLayout.widthProperty());

        VBox sidebar = crearSidebar(this.currentStage, this.currentUser);
        sidebar.setMinWidth(160);
        sidebar.setMaxWidth(160);

        VBox formContentContainer = new VBox(20);
        formContentContainer.setPadding(new Insets(20, 30, 20, 30));
        formContentContainer.setAlignment(Pos.TOP_CENTER);
        HBox.setHgrow(formContentContainer, Priority.ALWAYS);

        VBox whiteFormBox = new VBox(20);
        whiteFormBox.setStyle("-fx-background-color: white; -fx-border-color: lightgray; -fx-border-radius: 10; -fx-border-width: 1;");
        whiteFormBox.setPadding(new Insets(25));
        whiteFormBox.setMaxWidth(600);

        Label formTitle = new Label("Update Product"); // Título cambiado
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        formTitle.setTextFill(Color.web("#333f4a"));

        Separator separator = new Separator();

        // Crear campos del formulario
        productNameField = createStyledTextField("Product/Service Name");
        itemsField = createStyledTextField("Total Stock Quantity"); // Texto del prompt cambiado
        distPriceField = createStyledTextField("Distributor Price (e.g., 15.50)");
        distributorField = createStyledTextField("Distributor Name");
        priceField = createStyledTextField("Selling Price (e.g., 25.99)");

        Label typeLabel = new Label("Type:");
        typeLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        RadioButton productRadio = new RadioButton("Product"); productRadio.setUserData("Product");
        RadioButton serviceRadio = new RadioButton("Service"); serviceRadio.setUserData("Service");
        typeGroup = new ToggleGroup(); // Renombrado
        productRadio.setToggleGroup(typeGroup); serviceRadio.setToggleGroup(typeGroup);

        Label stateLabelText = new Label("State:");
        stateLabelText.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        RadioButton availableRadio = new RadioButton("Available"); availableRadio.setUserData("available");
        RadioButton missingRadio = new RadioButton("Missing/Out of Stock"); missingRadio.setUserData("missing");
        stateGroup = new ToggleGroup();
        availableRadio.setToggleGroup(stateGroup); missingRadio.setToggleGroup(stateGroup);

        // Poblar campos con datos del itemParaEditar
        populateFormFields();

        Button updateButton = new Button("Update"); // Texto del botón cambiado
        updateButton.setStyle("-fx-background-color: #73d16b; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10 25; -fx-border-radius: 5; -fx-background-radius: 5;");
        updateButton.setOnAction(event -> handleUpdateProduct());

        GridPane formGrid = new GridPane();
        formGrid.setHgap(10); formGrid.setVgap(15); formGrid.setAlignment(Pos.CENTER);
        formGrid.add(new Label("Name:"), 0, 0); formGrid.add(productNameField, 1, 0);
        formGrid.add(new Label("Total Stock:"), 0, 1); formGrid.add(itemsField, 1, 1); // Etiqueta cambiada
        formGrid.add(new Label("Dist. Price:"), 0, 2); formGrid.add(distPriceField, 1, 2);
        formGrid.add(new Label("Distributor:"), 0, 3); formGrid.add(distributorField, 1, 3);
        formGrid.add(new Label("Sell Price:"), 0, 4); formGrid.add(priceField, 1, 4);
        HBox typeRadiosHBox = new HBox(15, productRadio, serviceRadio);
        formGrid.add(typeLabel, 0, 5); formGrid.add(typeRadiosHBox, 1, 5);
        HBox stateRadiosHBox = new HBox(15, availableRadio, missingRadio);
        formGrid.add(stateLabelText, 0, 6); formGrid.add(stateRadiosHBox, 1, 6);

        VBox buttonContainer = new VBox(updateButton);
        buttonContainer.setAlignment(Pos.CENTER);
        buttonContainer.setPadding(new Insets(20, 0, 0, 0));

        whiteFormBox.getChildren().addAll(formTitle, separator, formGrid, buttonContainer);
        formContentContainer.getChildren().add(whiteFormBox);

        HBox contentBox = new HBox(sidebar, formContentContainer);
        HBox.setHgrow(formContentContainer, Priority.ALWAYS);

        VBox mainContainer = new VBox(topBar, contentBox);
        VBox.setVgrow(contentBox, Priority.ALWAYS);

        updateProductLayout.getChildren().add(mainContainer);

        double sceneWidth = (this.currentStage.getScene() != null && this.currentStage.getScene().getWidth() > 0) ? this.currentStage.getScene().getWidth() : 800;
        double sceneHeight = (this.currentStage.getScene() != null && this.currentStage.getScene().getHeight() > 0) ? this.currentStage.getScene().getHeight() : 600;
        Scene updateProductScene = new Scene(updateProductLayout, sceneWidth, sceneHeight);

        this.currentStage.setScene(updateProductScene);
        this.currentStage.setTitle("Update"); // Título cambiado
        this.currentStage.show();
    }

    private void populateFormFields() {
        if (itemParaEditar == null) return;

        productNameField.setText(itemParaEditar.getProduct());
        itemsField.setText(String.valueOf(itemParaEditar.getItems())); // Cantidad total actual
        distPriceField.setText(itemParaEditar.getDistributorPrice());
        distributorField.setText(itemParaEditar.getDistributor());
        priceField.setText(itemParaEditar.getPrice());

        // Seleccionar el RadioButton correcto para Type
        for (javafx.scene.control.Toggle toggle : typeGroup.getToggles()) {
            if (toggle.getUserData() != null && toggle.getUserData().toString().equalsIgnoreCase(itemParaEditar.getType())) {
                toggle.setSelected(true);
                break;
            }
        }
        // Seleccionar el RadioButton correcto para State
        for (javafx.scene.control.Toggle toggle : stateGroup.getToggles()) {
            if (toggle.getUserData() != null && toggle.getUserData().toString().equalsIgnoreCase(itemParaEditar.getState())) {
                toggle.setSelected(true);
                break;
            }
        }
    }

    private TextField createStyledTextField(String promptText) {
        TextField textField = new TextField();
        textField.setPromptText(promptText);
        textField.setStyle("-fx-control-inner-background: #f8f9fa; -fx-background-radius: 5; -fx-border-radius: 5; -fx-border-color: #ced4da; -fx-font-size: 14px;");
        textField.setPrefHeight(35);
        return textField;
    }

    private void handleUpdateProduct() {
        if (itemParaEditar == null) {
            mostrarAlerta("Error", "No hay un ítem seleccionado para actualizar.", AlertType.ERROR);
            return;
        }

        String productName = productNameField.getText().trim();
        String itemsStr = itemsField.getText().trim(); // Esta es la NUEVA cantidad total
        String distPriceStr = distPriceField.getText().trim();
        String distributor = distributorField.getText().trim();
        String priceStr = priceField.getText().trim();

        RadioButton selectedTypeRadio = (RadioButton) typeGroup.getSelectedToggle();
        String type = selectedTypeRadio != null ? selectedTypeRadio.getUserData().toString() : itemParaEditar.getType(); // Mantener tipo original si no se selecciona

        RadioButton selectedStateRadio = (RadioButton) stateGroup.getSelectedToggle();
        String state = selectedStateRadio != null ? selectedStateRadio.getUserData().toString() : itemParaEditar.getState(); // Mantener estado original si no se selecciona

        if (productName.isEmpty()) {
            mostrarAlerta("Error de Validación", "El nombre del producto/servicio no puede estar vacío.", AlertType.ERROR);
            return;
        }

        int newTotalItems;
        try {
            newTotalItems = Integer.parseInt(itemsStr);
            if (newTotalItems < 0) {
                mostrarAlerta("Error de Validación", "La cantidad total de ítems no puede ser negativa.", AlertType.ERROR);
                return;
            }
        } catch (NumberFormatException e) {
            mostrarAlerta("Error de Validación", "La cantidad total de ítems debe ser un número válido.", AlertType.ERROR);
            return;
        }
        
        // Actualizar el objeto itemParaEditar con los nuevos valores del formulario
        itemParaEditar.setProduct(productName);
        itemParaEditar.setItems(newTotalItems); // Establecer la nueva cantidad total
        itemParaEditar.setDistributorPrice(distPriceStr.isEmpty() ? itemParaEditar.getDistributorPrice() : distPriceStr);
        itemParaEditar.setDistributor(distributor.isEmpty() ? itemParaEditar.getDistributor() : distributor);
        itemParaEditar.setPrice(priceStr.isEmpty() ? itemParaEditar.getPrice() : priceStr);
        itemParaEditar.setType(type);
        
        // Actualizar el estado basado en la nueva cantidad si es necesario, o usar el del formulario
        // Si el usuario seleccionó un estado en el formulario, usar ese.
        // Si no, podríamos deducirlo:
        if (selectedStateRadio == null) { // Si el usuario no tocó los radios de estado, deducirlo
            itemParaEditar.setState(newTotalItems > 0 ? "available" : "missing");
        } else {
            itemParaEditar.setState(state);
        }


        boolean success = itemDAO.updateItem(itemParaEditar); // O usuarioDAO.actualizarPerfilUsuario(usuarioAEditar)

    if (success) {
        mostrarAlerta("Éxito", "Producto/Servicio '" + itemParaEditar.getProduct() + "' actualizado correctamente.", AlertType.INFORMATION);
        
        if (onProductUpdatedCallback != null) {
            onProductUpdatedCallback.run(); // Esto llama a refreshInventoryTable() en InventoryView
        }

        // --- INICIO DE LA MODIFICACIÓN: NAVEGAR DE VUELTA A INVENTORYVIEW ---
        System.out.println("[UpdateProductView] Actualización exitosa. Navegando de vuelta a InventoryView...");
        InventoryView inventoryView = new InventoryView();
        // Usamos this.currentStage y this.currentUserLoggedInEmail (o el nombre de usuario que tengas guardado en UpdateProductView)
        inventoryView.mostrarVista(this.currentStage, this.currentUser); 
        // --- FIN DE LA MODIFICACIÓN ---

    } else {
        mostrarAlerta("Error", "No se pudo actualizar el producto/servicio en la base de datos.", AlertType.ERROR);
    }
}
    
    private void mostrarAlerta(String titulo, String mensaje, AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    // Métodos del Sidebar (copiados de tu AddProductView, asegúrate que las vistas referenciadas existan)
    private VBox crearSidebar(Stage primaryStage, String usuario) {
        VBox sidebar = new VBox(15);
        sidebar.setPadding(new Insets(20, 0, 20, 0));
        sidebar.setStyle("-fx-background-color: white; -fx-border-color: #d0d0d0; -fx-border-width: 0 1 0 0;");
        sidebar.setMinWidth(160); sidebar.setMaxWidth(160); sidebar.setAlignment(Pos.TOP_CENTER);

        Image homeImg = loadImageSafe("/images/logo1.png");
        Image inventoryImg = loadImageSafe("/images/logo2.png");
        Image usersImg = loadImageSafe("/images/logo3.png");
        Image transactionsImg = loadImageSafe("/images/logo4.png");

        Button homeButton = createSidebarButton("Home", homeImg, () -> {
            MainView mainView = new MainView();
            VBox homePane = mainView.crearHome(this.currentUser, this.currentStage);
            Scene currentScene = this.currentStage.getScene();
            this.currentStage.setScene(new Scene(homePane, currentScene.getWidth(), currentScene.getHeight()));
            this.currentStage.setTitle("Home - Profile");
        });
        Button inventoryButton = createSidebarButton("Inventory", inventoryImg, () -> {
            InventoryView inventoryView = new InventoryView();
            inventoryView.mostrarVista(this.currentStage, this.currentUser);
        });
        Button usersButton = createSidebarButton("Users", usersImg, () -> {
            UsersView usersView = new UsersView();
            usersView.mostrarVista(this.currentStage, this.currentUser);
            this.currentStage.setTitle("Users");
        });
        Button transactionsButton = createSidebarButton("Transactions", transactionsImg, () -> {
            TransactionsView transactionsView = new TransactionsView();
            transactionsView.mostrarVista(this.currentStage, this.currentUser); // Ajustado: solo se pasan Stage y String
            this.currentStage.setTitle("Transactions");
        });
        sidebar.getChildren().addAll(homeButton, inventoryButton, usersButton, transactionsButton);
        return sidebar;
    }

     private Image loadImageSafe(String path) {
        try {
            Image img = new Image(getClass().getResourceAsStream(path));
            if (img.isError()) {
                System.err.println("Error al cargar imagen (isError=true): " + path + " - " + (img.getException() != null ? img.getException().getMessage() : "Unknown image error"));
                return null;
            }
            return img;
        } catch (Exception e) {
            System.err.println("Excepción al cargar imagen desde UpdateProductView: " + path + " - " + e.getMessage());
            return null;
        }
    }

    private Button createSidebarButton(String text, Image image, Runnable action) {
        Button button = new Button(text);
        if (image != null) { ImageView icon = new ImageView(image); icon.setFitWidth(20); icon.setFitHeight(20); button.setGraphic(icon); }
        button.setPrefWidth(140); button.setPrefHeight(40);
        String normalStyle = "-fx-background-color: transparent; -fx-text-fill: #333; -fx-alignment: center-left; -fx-padding: 0 0 0 20; -fx-font-size: 14px;";
        button.setStyle(normalStyle);
        button.setOnMouseEntered(e -> button.setStyle(normalStyle + "-fx-background-color: #f0f0f0;"));
        button.setOnMouseExited(e -> button.setStyle(normalStyle));
        button.setOnAction(event -> action.run());
        return button;
    }
}