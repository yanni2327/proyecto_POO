package com.miapp;

import java.util.Optional;
import java.util.function.Predicate;

import com.miapp.datos.ItemDAO;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class InventoryView {

    private TableView<Item> inventoryTable;
    private Rectangle underline;
    private StackPane tabsStackPane;

    private Label allItemsTabLabel;
    private Label missingItemsTabLabel;

    private ItemDAO itemDAO;
    private ObservableList<Item> masterItemList;
    private Label currentActiveTabLabel;
    private String currentUserInInventory;


    public void mostrarVista(Stage primaryStage, String usuario) {
        this.currentUserInInventory = usuario;
        System.out.println("----> [InventoryView] Mostrando vista.");
        itemDAO = new ItemDAO();
        masterItemList = itemDAO.getAllItems();

        VBox inventoryLayout = new VBox();
        inventoryLayout.setStyle("-fx-background-color: #e9f4f8;");
        inventoryLayout.setAlignment(Pos.TOP_LEFT);

        Rectangle topBar = new Rectangle(0, 50);
        topBar.setFill(Color.web("#73d16b"));
        topBar.widthProperty().bind(inventoryLayout.widthProperty());

        VBox sidebar = crearSidebar(primaryStage, usuario);
        sidebar.setMinWidth(160);
        sidebar.setMaxWidth(160);
        VBox.setVgrow(sidebar, Priority.ALWAYS);

        Label inventoryTitleLabel = new Label("Inventory");
        inventoryTitleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        allItemsTabLabel = new Label("All");
        missingItemsTabLabel = new Label("Missing");

        final String activeTabStyle = "-fx-font-family: Arial; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: black;";
        final String inactiveTabStyle = "-fx-font-family: Arial; -fx-font-weight: normal; -fx-font-size: 14px; -fx-text-fill: black;";
        allItemsTabLabel.setStyle(activeTabStyle);
        missingItemsTabLabel.setStyle(inactiveTabStyle);
        currentActiveTabLabel = allItemsTabLabel;

        HBox tabLabelsHBox = new HBox(20, allItemsTabLabel, missingItemsTabLabel);
        tabLabelsHBox.setAlignment(Pos.CENTER_LEFT);

        underline = new Rectangle(0, 2);
        underline.setFill(Color.BLACK);

        tabsStackPane = new StackPane(tabLabelsHBox, underline);
        StackPane.setAlignment(underline, Pos.BOTTOM_LEFT);

        Platform.runLater(() -> {
            selectTab(allItemsTabLabel);
            Platform.runLater(() -> selectTab(allItemsTabLabel));
        });

        allItemsTabLabel.setOnMouseClicked(event -> selectTab(allItemsTabLabel));
        missingItemsTabLabel.setOnMouseClicked(event -> selectTab(missingItemsTabLabel));

        inventoryTable = new TableView<>();
        inventoryTable.setStyle("-fx-border-color: #ffda63; -fx-border-width: 1; -fx-border-radius: 5; -fx-background-color: white;");
        VBox.setVgrow(inventoryTable, Priority.ALWAYS);

        // --- COLUMNA EDITAR ---
        TableColumn<Item, Void> editColumn = new TableColumn<>("Edit");
        editColumn.setPrefWidth(60); editColumn.setResizable(false); editColumn.setSortable(false);
        editColumn.setCellFactory(param -> new TableCell<Item, Void>() {
            private final Button editButton = new Button();
            {
                try {
                    ImageView editIcon = new ImageView(new Image(getClass().getResourceAsStream("/images/logo_lapiz.png")));
                    editIcon.setFitWidth(16); editIcon.setFitHeight(16);
                    editButton.setGraphic(editIcon);
                    editButton.setStyle("-fx-background-color: transparent; -fx-padding: 3;");
                    editButton.setOnAction(event -> {
                        Item itemSeleccionado = getTableView().getItems().get(getIndex());
                        if (itemSeleccionado != null) {
                            System.out.println("[InventoryView] Botón Editar presionado para: " + itemSeleccionado.getProduct() + " (Pestaña: " + (currentActiveTabLabel == allItemsTabLabel ? "All" : "Missing") + ")");
                            UpdateProductView updateView = new UpdateProductView();
                            Stage stage = (Stage) getTableView().getScene().getWindow();
                            updateView.mostrarVista(
                                stage,
                                currentUserInInventory,
                                itemSeleccionado,
                                InventoryView.this::refreshInventoryTable
                            );
                        }
                    });
                } catch (Exception e) { System.err.println("Error al cargar icono de editar: " + e.getMessage()); e.printStackTrace(); }
            }
            @Override
            protected void updateItem(Void itemData, boolean empty) {
                super.updateItem(itemData, empty);
                // *** MODIFICACIÓN: El botón de editar SIEMPRE se muestra si la fila no está vacía ***
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(editButton);
                    setAlignment(Pos.CENTER);
                }
            }
        });

        // --- COLUMNA ELIMINAR ---
        TableColumn<Item, Void> deleteColumn = new TableColumn<>("Del");
        deleteColumn.setPrefWidth(60); deleteColumn.setResizable(false); deleteColumn.setSortable(false);
        deleteColumn.setCellFactory(param -> new TableCell<Item, Void>() {
            private final Button deleteButton = new Button();
            {
                try {
                    ImageView deleteIcon = new ImageView(new Image(getClass().getResourceAsStream("/images/logo_papelera.png")));
                    deleteIcon.setFitWidth(16); deleteIcon.setFitHeight(16);
                    deleteButton.setGraphic(deleteIcon);
                    deleteButton.setStyle("-fx-background-color: transparent; -fx-padding: 3;");
                    deleteButton.setOnAction(event -> {
                        Item item = getTableView().getItems().get(getIndex());
                        Alert alert = new Alert(AlertType.CONFIRMATION);
                        alert.setTitle("Confirmar Eliminación");
                        alert.setHeaderText("Eliminar permanentemente: " + item.getProduct() + "?");
                        alert.setContentText("Esta acción eliminará el producto del inventario.");
                        Optional<ButtonType> result = alert.showAndWait();
                        if (result.isPresent() && result.get() == ButtonType.OK) {
                            boolean deleted = itemDAO.deleteItem(item.getId());
                            if (deleted) {
                                mostrarAlerta("Eliminado", "Producto '" + item.getProduct() + "' eliminado del inventario.", AlertType.INFORMATION);
                                refreshInventoryTable();
                            } else {
                                mostrarAlerta("Error", "No se pudo eliminar el producto '" + item.getProduct() + "'.", AlertType.ERROR);
                            }
                        }
                    });
                } catch (Exception e) { System.err.println("Error al cargar icono de eliminar: " + e.getMessage()); e.printStackTrace(); }
            }
            @Override
            protected void updateItem(Void itemData, boolean empty) {
                super.updateItem(itemData, empty);
                // *** MODIFICACIÓN: El botón de eliminar SIEMPRE se muestra si la fila no está vacía ***
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(deleteButton);
                    setAlignment(Pos.CENTER);
                }
            }
        });

        TableColumn<Item, String> productColumn = new TableColumn<>("Product"); productColumn.setCellValueFactory(new PropertyValueFactory<>("product")); productColumn.setPrefWidth(150);
        TableColumn<Item, Integer> itemsColumn = new TableColumn<>("Items"); itemsColumn.setCellValueFactory(new PropertyValueFactory<>("items")); itemsColumn.setPrefWidth(60); itemsColumn.setStyle("-fx-alignment: CENTER;");
        TableColumn<Item, String> distributorPriceColumn = new TableColumn<>("Distributor price"); distributorPriceColumn.setCellValueFactory(new PropertyValueFactory<>("distributorPrice")); distributorPriceColumn.setPrefWidth(120);
        TableColumn<Item, String> distributorColumn = new TableColumn<>("Distributor"); distributorColumn.setCellValueFactory(new PropertyValueFactory<>("distributor")); distributorColumn.setPrefWidth(120);
        TableColumn<Item, String> priceColumn = new TableColumn<>("Price"); priceColumn.setCellValueFactory(new PropertyValueFactory<>("price")); priceColumn.setPrefWidth(80);
        TableColumn<Item, String> typeColumn = new TableColumn<>("Type"); typeColumn.setCellValueFactory(new PropertyValueFactory<>("type")); typeColumn.setPrefWidth(100);
        TableColumn<Item, String> stateColumn = new TableColumn<>("State"); stateColumn.setCellValueFactory(new PropertyValueFactory<>("state")); stateColumn.setPrefWidth(100);

        inventoryTable.getColumns().setAll(editColumn, deleteColumn, productColumn, itemsColumn, distributorPriceColumn, distributorColumn, priceColumn, typeColumn, stateColumn);

        Button newStockButton = new Button("+ New Stock");
        newStockButton.setStyle("-fx-background-color: #73d16b; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15;");
        newStockButton.setOnAction(event -> {
            AddProductView addProductView = new AddProductView();
            addProductView.mostrarVista(primaryStage, this.currentUserInInventory, this::refreshInventoryTable);
        });

        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox buttonBox = new HBox(spacer, newStockButton);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        buttonBox.setPadding(new Insets(0,0,10,0));

        VBox inventoryContent = new VBox(15, inventoryTitleLabel, tabsStackPane, inventoryTable, buttonBox);
        inventoryContent.setPadding(new Insets(20, 30, 20, 30));
        HBox.setHgrow(inventoryContent, Priority.ALWAYS);

        HBox mainContentAndSidebar = new HBox(sidebar, inventoryContent);
        HBox.setHgrow(inventoryContent, Priority.ALWAYS);
        VBox.setVgrow(mainContentAndSidebar, Priority.ALWAYS);

        VBox mainContainer = new VBox(topBar, mainContentAndSidebar);
        VBox.setVgrow(mainContainer, Priority.ALWAYS);

        inventoryLayout.getChildren().add(mainContainer);

        double sceneWidth = (primaryStage.getScene() != null && primaryStage.getScene().getWidth() > 0) ? primaryStage.getScene().getWidth() : 800;
        double sceneHeight = (primaryStage.getScene() != null && primaryStage.getScene().getHeight() > 0) ? primaryStage.getScene().getHeight() : 600;

        Scene inventoryScene = new Scene(inventoryLayout, sceneWidth, sceneHeight);
        primaryStage.setScene(inventoryScene);
        primaryStage.setTitle("Inventory");
        primaryStage.show();
    }

    public void refreshInventoryTable() {
        masterItemList.setAll(itemDAO.getAllItems());
        System.out.println("[InventoryView] Datos de inventario refrescados. Total en masterList: " + masterItemList.size());
        actualizarTablaSegunTabSeleccionada();
    }

    private void selectTab(Label selectedLabel) {
        if (selectedLabel == null) return;
        currentActiveTabLabel = selectedLabel;
        System.out.println("[InventoryView] Pestaña cambiada a: " + (currentActiveTabLabel == allItemsTabLabel ? "All" : "Missing"));

        final String activeTabStyle = "-fx-font-family: Arial; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: black;";
        final String inactiveTabStyle = "-fx-font-family: Arial; -fx-font-weight: normal; -fx-font-size: 14px; -fx-text-fill: black;";
        allItemsTabLabel.setStyle(selectedLabel == allItemsTabLabel ? activeTabStyle : inactiveTabStyle);
        missingItemsTabLabel.setStyle(selectedLabel == missingItemsTabLabel ? activeTabStyle : inactiveTabStyle);

        actualizarTablaSegunTabSeleccionada();

        Platform.runLater(() -> {
            if (tabsStackPane != null && underline != null && selectedLabel.getScene() != null && selectedLabel.getWidth() > 0 && selectedLabel.getParent() != null && selectedLabel.getParent().getBoundsInLocal().getHeight() > 0) {
                Point2D labelOriginInParent = selectedLabel.localToParent(0,0);
                underline.setTranslateX(labelOriginInParent.getX());
                underline.setWidth(selectedLabel.getWidth());
                underline.setTranslateY(selectedLabel.getParent().getBoundsInLocal().getHeight() - underline.getHeight() - 2);
            } else if (selectedLabel.isVisible()){
                 Platform.runLater(()-> {
                     if (tabsStackPane != null && underline != null && selectedLabel.getScene() != null && selectedLabel.getWidth() > 0 && selectedLabel.getParent() != null && selectedLabel.getParent().getBoundsInLocal().getHeight() > 0) {
                        Point2D labelOriginInParent = selectedLabel.localToParent(0,0);
                        underline.setTranslateX(labelOriginInParent.getX());
                        underline.setWidth(selectedLabel.getWidth());
                        underline.setTranslateY(selectedLabel.getParent().getBoundsInLocal().getHeight() - underline.getHeight() - 2);
                     }
                 });
            }
        });
    }

    private void actualizarTablaSegunTabSeleccionada() {
        Predicate<Item> predicate;
        if (currentActiveTabLabel == allItemsTabLabel) {
            System.out.println("[InventoryView] Aplicando filtro para Pestaña ALL: item.getItems() > 0");
            predicate = item -> item.getItems() > 0;
        } else if (currentActiveTabLabel == missingItemsTabLabel) {
            System.out.println("[InventoryView] Aplicando filtro para Pestaña MISSING: items <= 0 o estado 'missing'/'Service missing'");
            predicate = item -> item.getItems() <= 0 ||
                               "missing".equalsIgnoreCase(item.getState()) ||
                               "Service missing".equalsIgnoreCase(item.getState());
        } else {
             System.out.println("[InventoryView] ADVERTENCIA: Pestaña activa no reconocida. Mostrando todos los ítems.");
             predicate = item -> true;
        }
        actualizarTablaConFiltro(predicate);
        inventoryTable.refresh();
    }

    private void actualizarTablaConFiltro(Predicate<Item> predicate) {
        if (masterItemList == null) {
            inventoryTable.setItems(FXCollections.observableArrayList());
            System.out.println("[InventoryView] MasterItemList es nula. Tabla vacía.");
            return;
        }
        FilteredList<Item> filteredData = new FilteredList<>(masterItemList, predicate);
        inventoryTable.setItems(filteredData);
        System.out.println("[InventoryView] Tabla de inventario filtrada. Items mostrados: " + filteredData.size());
    }

    private void poblarBaseDeDatosConEjemplosSiVacia() {
        if (itemDAO.getAllItems().isEmpty()) {
            System.out.println("[InventoryView] BD vacía. Poblando con ejemplos...");
            ObservableList<Item> ejemplos = FXCollections.observableArrayList(
                new Item("Speaker Pro", 30, "15.50", "TecnoMax", "25.99", "Electronics", "available"),
                new Item("Microphone X1", 0, "10.20", "AudioLive", "18.50", "Audio", "missing"),
                new Item("Screen Protector HD", 50, "2.00", "GSM Shield", "5.00", "Accessory", "available"),
                new Item("Software Update", 1, "N/A", "Celucenter Services", "20.00", "Service", "available")
            );
            for (Item item : ejemplos) { itemDAO.addItem(item); }
            refreshInventoryTable();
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
        sidebar.setPadding(new Insets(20, 0, 20, 0));
        sidebar.setStyle("-fx-background-color: white; -fx-border-color: #d0d0d0; -fx-border-width: 0 1 0 0;");
        sidebar.setMinWidth(160); sidebar.setMaxWidth(160); sidebar.setAlignment(Pos.TOP_CENTER);

        Image homeImg = loadImageSafe("/images/logo1.png");
        Image inventoryImg = loadImageSafe("/images/logo2.png");
        Image usersImg = loadImageSafe("/images/logo3.png");
        Image transactionsImg = loadImageSafe("/images/logo4.png");

        Button homeButton = createSidebarButton("Home", homeImg, () -> {
            MainView mainView = new MainView();
            VBox homePane = mainView.crearHome(this.currentUserInInventory, primaryStage);
            Scene currentScene = primaryStage.getScene();
            primaryStage.setScene(new Scene(homePane, currentScene.getWidth(), currentScene.getHeight()));
            primaryStage.setTitle("Home - Profile");
        });
        Button inventoryButton = createSidebarButton("Inventory", inventoryImg, () -> {
            if (primaryStage.getTitle().equals("Inventory")) {
                System.out.println("[InventoryView] Refrescando Inventario desde botón sidebar...");
                refreshInventoryTable();
            } else {
                mostrarVista(primaryStage, this.currentUserInInventory);
            }
        });
        Button usersButton = createSidebarButton("Users", usersImg, () -> {
            UsersView usersView = new UsersView();
            usersView.mostrarVista(primaryStage, this.currentUserInInventory);
            primaryStage.setTitle("Users");
        });
        Button transactionsButton = createSidebarButton("Transactions", transactionsImg, () -> {
            TransactionsView transactionsView = new TransactionsView();
            transactionsView.mostrarVista(primaryStage, this.currentUserInInventory); // Llama con solo 2 argumentos
            primaryStage.setTitle("Transactions");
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
        } catch (NullPointerException e) {
            System.err.println("No se pudo encontrar el recurso de imagen (NullPointerException): " + path + " - " + e.getMessage());
            return null;
        } catch (Exception e) {
            System.err.println("Excepción al cargar imagen: " + path + " - " + e.getMessage());
            return null;
        }
    }

    private Button createSidebarButton(String text, Image image, Runnable action) {
        Button button = new Button(text);
        if (image != null) { ImageView icon = new ImageView(image); icon.setFitWidth(20); icon.setFitHeight(20); button.setGraphic(icon); }
        else { button.setGraphic(null); }
        button.setPrefWidth(140); button.setPrefHeight(40);
        String normalStyle = "-fx-background-color: transparent; -fx-text-fill: #333; -fx-alignment: center-left; -fx-padding: 0 0 0 20; -fx-font-size: 14px;";
        button.setStyle(normalStyle);
        button.setOnMouseEntered(e -> button.setStyle(normalStyle + "-fx-background-color: #f0f0f0;"));
        button.setOnMouseExited(e -> button.setStyle(normalStyle));
        button.setOnAction(event -> action.run());
        return button;
    }
}