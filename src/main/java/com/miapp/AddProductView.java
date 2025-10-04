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
import javafx.scene.control.ToggleGroup; // Importar AlertType explícitamente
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

public class AddProductView {

    private ItemDAO itemDAO;
    private Runnable onProductAddedCallback;

    private TextField productNameField;
    private TextField itemsField;
    private TextField distPriceField;
    private TextField distributorField;
    private TextField priceField;
    private ToggleGroup typePaymentGroup; // De tu código original, representa el "Type" del producto
    private ToggleGroup stateGroup;

    // Guardar referencias para primaryStage y usuario
    private Stage currentStage;
    private String currentUser;


    public void mostrarVista(Stage primaryStage, String usuario, Runnable callback) {
        System.out.println("----> [AddProductView] Mostrando vista.");
        this.itemDAO = new ItemDAO();
        this.onProductAddedCallback = callback;
        this.currentStage = primaryStage; // Guardar referencia
        this.currentUser = usuario;       // Guardar referencia


        VBox addProductLayout = new VBox();
        addProductLayout.setStyle("-fx-background-color: #e9f4f8;");
        addProductLayout.setAlignment(Pos.TOP_LEFT);

        Rectangle topBar = new Rectangle(0, 50);
        topBar.setFill(Color.web("#73d16b"));
        topBar.widthProperty().bind(addProductLayout.widthProperty());

        // Usar this.currentStage y this.currentUser en crearSidebar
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

        Label formTitle = new Label("Add/Update Product Stock"); // Título actualizado
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        formTitle.setTextFill(Color.web("#333f4a"));

        Separator separator = new Separator();

        productNameField = createStyledTextField("Product/Service Name");
        itemsField = createStyledTextField("Number of Items to Add"); // Texto del prompt actualizado
        distPriceField = createStyledTextField("Distributor Price (e.g., 15.50)");
        distributorField = createStyledTextField("Distributor Name");
        priceField = createStyledTextField("Selling Price (e.g., 25.99)");

        Label typeLabel = new Label("Type:");
        typeLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        RadioButton productRadio = new RadioButton("Product"); productRadio.setUserData("Product");
        RadioButton serviceRadio = new RadioButton("Service"); serviceRadio.setUserData("Service");
        typePaymentGroup = new ToggleGroup(); // Era typePaymentGroup en tu código
        productRadio.setToggleGroup(typePaymentGroup); serviceRadio.setToggleGroup(typePaymentGroup);
        productRadio.setSelected(true);
        HBox typeRadiosHBox = new HBox(15, productRadio, serviceRadio);

        Label stateLabelText = new Label("State:");
        stateLabelText.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        RadioButton availableRadio = new RadioButton("Available"); availableRadio.setUserData("available");
        RadioButton missingRadio = new RadioButton("Missing/Out of Stock"); missingRadio.setUserData("missing");
        stateGroup = new ToggleGroup();
        availableRadio.setToggleGroup(stateGroup); missingRadio.setToggleGroup(stateGroup);
        availableRadio.setSelected(true);
        HBox stateRadiosHBox = new HBox(15, availableRadio, missingRadio);

        Button addButton = new Button("Save Stock / Add New"); // Texto del botón actualizado
        addButton.setStyle("-fx-background-color: #73d16b; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10 25; -fx-border-radius: 5; -fx-background-radius: 5;");
        // Pasar this.currentStage y this.currentUser a handleAddProduct
        addButton.setOnAction(event -> handleSaveOrUpdateProduct());


        GridPane formGrid = new GridPane();
        formGrid.setHgap(10); formGrid.setVgap(15); formGrid.setAlignment(Pos.CENTER);
        formGrid.add(new Label("Name:"), 0, 0); formGrid.add(productNameField, 1, 0);
        formGrid.add(new Label("Items to Add:"), 0, 1); formGrid.add(itemsField, 1, 1); // Etiqueta actualizada
        formGrid.add(new Label("Dist. Price:"), 0, 2); formGrid.add(distPriceField, 1, 2);
        formGrid.add(new Label("Distributor:"), 0, 3); formGrid.add(distributorField, 1, 3);
        formGrid.add(new Label("Sell Price:"), 0, 4); formGrid.add(priceField, 1, 4);
        formGrid.add(typeLabel, 0, 5); formGrid.add(typeRadiosHBox, 1, 5);
        formGrid.add(stateLabelText, 0, 6); formGrid.add(stateRadiosHBox, 1, 6);

        VBox buttonContainer = new VBox(addButton);
        buttonContainer.setAlignment(Pos.CENTER);
        buttonContainer.setPadding(new Insets(20, 0, 0, 0));

        whiteFormBox.getChildren().addAll(formTitle, separator, formGrid, buttonContainer);
        formContentContainer.getChildren().add(whiteFormBox);

        HBox contentBox = new HBox(sidebar, formContentContainer);
        HBox.setHgrow(formContentContainer, Priority.ALWAYS);

        VBox mainContainer = new VBox(topBar, contentBox);
        VBox.setVgrow(contentBox, Priority.ALWAYS);

        addProductLayout.getChildren().add(mainContainer);

        double sceneWidth = (this.currentStage.getScene() != null && this.currentStage.getScene().getWidth() > 0) ? this.currentStage.getScene().getWidth() : 800;
        double sceneHeight = (this.currentStage.getScene() != null && this.currentStage.getScene().getHeight() > 0) ? this.currentStage.getScene().getHeight() : 600;
        Scene addProductScene = new Scene(addProductLayout, sceneWidth, sceneHeight);

        this.currentStage.setScene(addProductScene);
        this.currentStage.setTitle("Add/Update Product Stock"); // Título actualizado
        this.currentStage.show();
    }

    private TextField createStyledTextField(String promptText) {
        TextField textField = new TextField();
        textField.setPromptText(promptText);
        textField.setStyle("-fx-control-inner-background: #f8f9fa; -fx-background-radius: 5; -fx-border-radius: 5; -fx-border-color: #ced4da; -fx-font-size: 14px;");
        textField.setPrefHeight(35);
        return textField;
    }

    // Renombrado y modificado para manejar tanto añadir nuevo como actualizar existente
    private void handleSaveOrUpdateProduct() {
        String productName = productNameField.getText().trim();
        String itemsToAddStr = itemsField.getText().trim(); // Cantidad a AÑADIR al stock existente
        String distPriceStr = distPriceField.getText().trim();
        String distributor = distributorField.getText().trim();
        String priceStr = priceField.getText().trim();

        RadioButton selectedTypeRadio = (RadioButton) typePaymentGroup.getSelectedToggle();
        String type = selectedTypeRadio != null ? selectedTypeRadio.getUserData().toString() : "Product";

        // El estado se determinará más adelante basado en la cantidad final
        // String initialState = selectedStateRadio != null ? selectedStateRadio.getUserData().toString() : "available";

        if (productName.isEmpty()) {
            mostrarAlerta("Error de Validación", "El nombre del producto/servicio no puede estar vacío.", AlertType.ERROR);
            return;
        }

        int itemsToAdd = 0;
        if (!itemsToAddStr.isEmpty()) {
            try {
                itemsToAdd = Integer.parseInt(itemsToAddStr);
                if (itemsToAdd < 0) { // No se puede añadir una cantidad negativa de stock
                    mostrarAlerta("Error de Validación", "La cantidad de ítems a añadir no puede ser negativa.", AlertType.ERROR);
                    return;
                }
            } catch (NumberFormatException e) {
                mostrarAlerta("Error de Validación", "La cantidad de ítems a añadir debe ser un número válido.", AlertType.ERROR);
                return;
            }
        } else {
            // Si se dejan los ítems vacíos, asumimos que no se quiere cambiar el stock si el producto existe,
            // o que es 0 si es un producto nuevo. O podrías requerirlo.
            // Para añadir stock, este campo debería ser > 0.
            // Si el objetivo es solo editar otros campos de un producto existente sin tocar stock, esta lógica cambiaría.
            // Por ahora, si está vacío, no se añade stock.
             mostrarAlerta("Información", "No se especificó cantidad de ítems a añadir.", AlertType.INFORMATION);
             // itemsToAdd se queda en 0
        }


        // --- LÓGICA PARA VERIFICAR SI EL PRODUCTO EXISTE ---
        Item existingItem = itemDAO.getItemByName(productName); // Usa la búsqueda insensible a mayúsculas/minúsculas
        boolean success;
        String successMessage;

        if (existingItem != null) {
            // --- PRODUCTO EXISTENTE: ACTUALIZAR STOCK Y OTROS CAMPOS ---
            System.out.println("[AddProductView] Producto existente encontrado: " + existingItem.getProduct() + ", Stock actual: " + existingItem.getItems());
            
            existingItem.setItems(existingItem.getItems() + itemsToAdd); // Sumar al stock existente
            
            // Actualizar otros campos si se proporcionaron (si están vacíos en el form, no los cambiamos)
            if (!distPriceStr.isEmpty()) existingItem.setDistributorPrice(distPriceStr);
            if (!distributor.isEmpty()) existingItem.setDistributor(distributor);
            if (!priceStr.isEmpty()) existingItem.setPrice(priceStr);
            if (selectedTypeRadio != null) existingItem.setType(type); // Actualizar tipo

            // Determinar el nuevo estado basado en la cantidad final de ítems
            if (existingItem.getItems() > 0) {
                existingItem.setState("available");
            } else {
                existingItem.setState("missing"); // O el estado que uses para stock cero
            }
            
            success = itemDAO.updateItem(existingItem); // updateItem usa el ID del existingItem
            successMessage = "Stock del producto '" + existingItem.getProduct() + "' actualizado correctamente.\nNuevo stock: " + existingItem.getItems();

        } else {
            // --- PRODUCTO NUEVO: AÑADIR AL INVENTARIO ---
            System.out.println("[AddProductView] Producto no existente. Creando nuevo: " + productName);
            if (itemsToAdd <= 0 && "Product".equalsIgnoreCase(type)) {
                // Si es un producto nuevo y la cantidad es 0 o negativa, no tiene mucho sentido añadirlo como "available"
                // Podrías pedir confirmación o establecer estado a "missing"
                mostrarAlerta("Advertencia", "Está añadiendo un producto nuevo con 0 ítems. Se marcará como 'missing'.", AlertType.WARNING);
            }

            String finalState = (itemsToAdd > 0) ? "available" : "missing";
            if ("Service".equalsIgnoreCase(type)) { // Los servicios pueden no tener "items" o estado "missing" de la misma manera
                finalState = "available"; // O un estado específico para servicios
                if (itemsToAdd == 0) itemsToAdd = 1; // Por defecto para servicios si no se especifica items
            }

            Item newItem = new Item(productName, itemsToAdd, distPriceStr, distributor, priceStr, type, finalState);
            success = itemDAO.addItem(newItem);
            successMessage = "Producto/Servicio '" + newItem.getProduct() + "' añadido correctamente con ID: " + newItem.getId() + " y Stock: " + newItem.getItems();
        }

        // --- FEEDBACK Y ACCIONES POST-GUARDADO/ACTUALIZACIÓN ---
        if (success) {
            mostrarAlerta("Éxito", successMessage, AlertType.INFORMATION);
            clearFormFields(); // Limpiar campos del formulario
            if (onProductAddedCallback != null) {
                onProductAddedCallback.run(); // Llama al callback para refrescar InventoryView
            }
        } else {
            mostrarAlerta("Error", "No se pudo guardar o actualizar el producto/servicio en la base de datos.", AlertType.ERROR);
        }
    }
    
    private void clearFormFields(){
        productNameField.clear();
        itemsField.clear();
        distPriceField.clear();
        distributorField.clear();
        priceField.clear();
        if (!typePaymentGroup.getToggles().isEmpty()) {
             ((RadioButton)typePaymentGroup.getToggles().get(0)).setSelected(true);
        }
       if (!stateGroup.getToggles().isEmpty()) {
            ((RadioButton)stateGroup.getToggles().get(0)).setSelected(true);
       }
    }

    private void mostrarAlerta(String titulo, String mensaje, AlertType tipo) { // Sobrecarga para especificar tipo
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    // Tu método crearSidebar y helpers (loadImageSafe, createSidebarButton)
    // Deben estar completos como en tu versión original que me pasaste.
    // Los incluyo aquí para que la clase esté completa.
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
            // Asumiendo que mostrarVista de TransactionsView ahora solo toma primaryStage y usuario
            // o si espera un callback que aquí no es relevante, pasar null
            transactionsView.mostrarVista(this.currentStage, this.currentUser); // Ajustar si es necesario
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
            System.err.println("Excepción al cargar imagen desde AddProductView: " + path + " - " + e.getMessage());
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