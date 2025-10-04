package com.miapp;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Optional;

import com.miapp.TransactionsView.Transaction; // Necesario para obtener datos del inventario
import com.miapp.datos.ItemDAO;
import com.miapp.datos.TransactionDAO;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox; // Para la ventana flotante de la factura
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle; // Para mostrar el contenido de la factura
import javafx.scene.text.Font; // Para el diálogo de guardar archivo
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class TransactionsView {

    // --- CAMPOS DE CLASE EXISTENTES ---
    private Label sellLabel;
    private Label historyLabel;
    private Rectangle underline;
    private StackPane tabsStackPane;
    private HBox tabLabelsHBox;
    private VBox sellTabContentVBox;
    private VBox historyTabContentVBox;
    private StackPane contentBelowTabs;

    private ItemDAO itemDAO;
    private TransactionDAO transactionDAO;

    // Campos del formulario en la pestaña "Sell" (tu diseño original)
    private TextField customerNameFieldOriginal;
    private TextField customerPhoneFieldOriginal; // Si lo usas, asegúrate de inicializarlo
    private TextField customerEmailFieldOriginal; // Si lo usas, asegúrate de inicializarlo
    private TextField productNameFieldOriginal;  // Para buscar/ingresar el nombre del producto a añadir al carrito
    private TextField itemsFieldOriginal;        // Para la cantidad del producto actual a añadir al carrito
    private TextField priceFieldOriginal;        // Para mostrar/confirmar el precio unitario del producto a añadir
    private ToggleGroup paymentGroupOriginal;
    private Button sellButtonOriginal;           // Botón "Complete Sale" (tu botón "Sell" original)
    // El `addProductButton` de tu diseño original se conectará a handleAddProductToCart

    private Stage currentStage;
    private String currentUser;

    // --- NUEVOS CAMPOS PARA EL CARRITO DE COMPRAS ---
    private TableView<VentaItemTemporal> carritoTable;
    private ObservableList<VentaItemTemporal> itemsEnCarrito;
    private Label totalVentaLabel;
    // --- FIN DE NUEVOS CAMPOS ---

    public void mostrarVista(Stage primaryStage, String usuario) { // Quitamos el callback si no se usa aquí
        System.out.println("----> [TransactionsView] Dentro de mostrarVista.");

        this.itemDAO = new ItemDAO();
        this.transactionDAO = new TransactionDAO();
        this.currentStage = primaryStage;
        this.currentUser = usuario;

        this.itemsEnCarrito = FXCollections.observableArrayList();

        VBox transactionsLayout = new VBox();
        transactionsLayout.setStyle("-fx-background-color: #e9f4f8;");
        transactionsLayout.setAlignment(Pos.TOP_LEFT);
        transactionsLayout.setPadding(new Insets(0));

        Rectangle topBar = new Rectangle(800, 50);
        topBar.setFill(Color.web("#73d16b"));
        topBar.widthProperty().bind(transactionsLayout.widthProperty());

        VBox sidebar = crearSidebar(primaryStage, usuario);
        sidebar.setMinWidth(130);
        sidebar.setMaxHeight(Double.MAX_VALUE);

        VBox mainContentArea = new VBox(15);
        mainContentArea.setPadding(new Insets(20, 30, 20, 30));
        HBox.setHgrow(mainContentArea, Priority.ALWAYS);

        Label transactionsTitle = new Label("Transactions");
        transactionsTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        transactionsTitle.setTextFill(Color.web("#333f4a"));
        transactionsTitle.setAlignment(Pos.CENTER_LEFT);

        sellLabel = new Label("Sell");
        historyLabel = new Label("History");

        final String activeTabStyle = "-fx-font-family: Arial; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: black;";
        final String inactiveTabStyle = "-fx-font-family: Arial; -fx-font-weight: normal; -fx-font-size: 14px; -fx-text-fill: black;";
        sellLabel.setStyle(activeTabStyle);
        historyLabel.setStyle(inactiveTabStyle);

        tabLabelsHBox = new HBox(20, sellLabel, historyLabel);
        tabLabelsHBox.setAlignment(Pos.CENTER_LEFT);

        underline = new Rectangle(0, 2);
        underline.setFill(Color.BLACK);

        tabsStackPane = new StackPane(tabLabelsHBox, underline);
        StackPane.setAlignment(underline, Pos.BOTTOM_LEFT);

        sellLabel.setOnMouseClicked(event -> selectTab("Sell", this.currentUser));
        historyLabel.setOnMouseClicked(event -> selectTab("History", this.currentUser));

        sellTabContentVBox = createSellTabContent();
        historyTabContentVBox = createHistoryTabContent();

        contentBelowTabs = new StackPane(sellTabContentVBox);
        contentBelowTabs.setAlignment(Pos.TOP_LEFT);
        VBox.setVgrow(contentBelowTabs, Priority.ALWAYS);

        VBox whiteTransactionsContainer = new VBox(contentBelowTabs);
        whiteTransactionsContainer.setStyle(
                "-fx-background-color: white; -fx-border-color: lightgray; " +
                "-fx-border-radius: 10; -fx-border-width: 1;"
        );
        VBox.setVgrow(whiteTransactionsContainer, Priority.ALWAYS);

        ScrollPane scrollPane = new ScrollPane(whiteTransactionsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        mainContentArea.getChildren().addAll(transactionsTitle, tabsStackPane, scrollPane);

        HBox contentBox = new HBox(10, sidebar, mainContentArea);
        contentBox.setAlignment(Pos.TOP_LEFT);
        contentBox.setPadding(new Insets(0));
        HBox.setHgrow(mainContentArea, Priority.ALWAYS);

        VBox mainContainer = new VBox(topBar, contentBox);
        VBox.setVgrow(contentBox, Priority.ALWAYS);
        transactionsLayout.getChildren().add(mainContainer);

        double sceneWidth = (this.currentStage.getScene() != null && this.currentStage.getScene().getWidth() > 0) ? this.currentStage.getScene().getWidth() : 800;
        double sceneHeight = (this.currentStage.getScene() != null && this.currentStage.getScene().getHeight() > 0) ? this.currentStage.getScene().getHeight() : 600;
        Scene scene = new Scene(transactionsLayout, sceneWidth, sceneHeight);

        this.currentStage.setScene(scene);
        this.currentStage.setTitle("Transactions");
        this.currentStage.show();

        Platform.runLater(() -> {
            selectTab("Sell", this.currentUser);
            Platform.runLater(() -> selectTab("Sell", this.currentUser));
            System.out.println("----> Fin de TransactionsView.mostrarVista.");
        });
    }

    private void selectTab(String tab, String usuario) {
        final String activeTabStyle = "-fx-font-family: Arial; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: black;";
        final String inactiveTabStyle = "-fx-font-family: Arial; -fx-font-weight: normal; -fx-font-size: 14px; -fx-text-fill: black;";
        if (tab.equals("Sell")) {
            sellLabel.setStyle(activeTabStyle);
            historyLabel.setStyle(inactiveTabStyle);
            if (contentBelowTabs != null && sellTabContentVBox != null) {
                contentBelowTabs.getChildren().setAll(sellTabContentVBox);
            }
        } else {
            historyLabel.setStyle(activeTabStyle);
            sellLabel.setStyle(inactiveTabStyle);
            historyTabContentVBox = createHistoryTabContent();
            if (contentBelowTabs != null && historyTabContentVBox != null) {
                 contentBelowTabs.getChildren().setAll(historyTabContentVBox);
            }
        }
        Platform.runLater(() -> {
            Label currentUiLabel = tab.equals("Sell") ? sellLabel : historyLabel;
            if (tabsStackPane != null && underline != null && currentUiLabel.getScene() != null && currentUiLabel.getWidth() > 0 && currentUiLabel.getParent() != null && tabLabelsHBox.getBoundsInParent()!=null) {
                Point2D topLeftInScene = currentUiLabel.localToScene(0, 0);
                Point2D topLeftInTabsStackPane = tabsStackPane.sceneToLocal(topLeftInScene);
                underline.setTranslateX(topLeftInTabsStackPane.getX());
                underline.setWidth(currentUiLabel.getWidth());
                underline.setTranslateY(tabLabelsHBox.getBoundsInParent().getMaxY() - underline.getHeight() -2); // Ajuste
            } else if (currentUiLabel != null && currentUiLabel.isVisible()){
                 Platform.runLater(() -> {
                     if (tabsStackPane != null && underline != null && currentUiLabel.getScene() != null && currentUiLabel.getWidth() > 0 && currentUiLabel.getParent() != null && tabLabelsHBox.getBoundsInParent()!=null) {
                        Point2D topLeftInScene = currentUiLabel.localToScene(0, 0);
                        Point2D topLeftInTabsStackPane = tabsStackPane.sceneToLocal(topLeftInScene);
                        underline.setTranslateX(topLeftInTabsStackPane.getX());
                        underline.setWidth(currentUiLabel.getWidth());
                        underline.setTranslateY(tabLabelsHBox.getBoundsInParent().getMaxY() - underline.getHeight() -2); // Ajuste
                     }
                 });
            }
        });
    }

    private VBox createSellTabContent() {
        VBox sellTabOverallContent = new VBox(20);
        sellTabOverallContent.setPadding(new Insets(20));
        sellTabOverallContent.setAlignment(Pos.TOP_CENTER);

        // --- SECCIÓN PARA AÑADIR PRODUCTO AL CARRITO (TU DISEÑO ORIGINAL) ---
        // Esta sección contendrá los campos para buscar un producto y añadirlo al carrito
        VBox productInputSection = new VBox(15);
        productInputSection.setAlignment(Pos.TOP_CENTER);

        Label addItemTitle = new Label("1. Add Product to Current Sale");
        addItemTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        // Usando el GridPane de tu diseño original para la entrada de producto
        GridPane productEntryGrid = new GridPane();
        productEntryGrid.setHgap(10); productEntryGrid.setVgap(10); productEntryGrid.setAlignment(Pos.CENTER);
        ColumnConstraints inputLabelCol = new ColumnConstraints(100, 100, Double.MAX_VALUE); inputLabelCol.setHalignment(HPos.RIGHT);
        ColumnConstraints inputFieldCol = new ColumnConstraints(180, 180, Double.MAX_VALUE);
        productEntryGrid.getColumnConstraints().addAll(inputLabelCol, inputFieldCol);

        productNameFieldOriginal = new TextField(); productNameFieldOriginal.setPromptText("Product Name");
        productNameFieldOriginal.setStyle("-fx-control-inner-background: #f2f2f2; -fx-background-radius: 5; -fx-border-radius: 5;");
        productNameFieldOriginal.setOnKeyReleased(event -> autoFillPriceFromInventory()); // Para autocompletar precio

        itemsFieldOriginal = new TextField(); itemsFieldOriginal.setPromptText("Quantity");
        itemsFieldOriginal.setStyle("-fx-control-inner-background: #f2f2f2; -fx-background-radius: 5; -fx-border-radius: 5;");

        priceFieldOriginal = new TextField(); priceFieldOriginal.setPromptText("Unit Price (auto)");
        priceFieldOriginal.setStyle("-fx-control-inner-background: #e9ecef; -fx-background-radius: 5; -fx-border-radius: 5;"); // Estilo para no editable
        priceFieldOriginal.setEditable(false); // El precio se toma del inventario

        productEntryGrid.add(new Label("Product:"), 0, 0); productEntryGrid.add(productNameFieldOriginal, 1, 0);
        productEntryGrid.add(new Label("Quantity:"), 0, 1); productEntryGrid.add(itemsFieldOriginal, 1, 1);
        productEntryGrid.add(new Label("Price:"), 0, 2); productEntryGrid.add(priceFieldOriginal, 1, 2);

        // Botón "+ Add Product" de tu diseño original, ahora con la acción del carrito
        Button addProductToCartButton = new Button("+ Add Product"); // Tu texto original
        addProductToCartButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #73d16b; -fx-font-weight: bold; -fx-border-color: #73d16b; -fx-border-width: 1; -fx-border-radius: 5; -fx-background-radius: 5;");
        addProductToCartButton.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        // addProductToCartButton.setPrefWidth(140); addProductToCartButton.setMaxWidth(140); // De tu diseño original
        // addProductToCartButton.setAlignment(Pos.CENTER); // De tu diseño original
        addProductToCartButton.setOnAction(event -> handleAddProductToCart()); // Conectar a la lógica
        HBox addBtnHBox = new HBox(addProductToCartButton); addBtnHBox.setAlignment(Pos.CENTER_RIGHT); // Alinear el botón
        productEntryGrid.add(addBtnHBox, 1, 3);


        productInputSection.getChildren().addAll(addItemTitle, new Separator(), productEntryGrid);

        // --- TABLA PARA MOSTRAR EL CARRITO ---
        Label carritoTitle = new Label("2. Current Sale Cart");
        carritoTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        carritoTable = new TableView<>();
        VBox.setVgrow(carritoTable, Priority.ALWAYS);
        carritoTable.setPlaceholder(new Label("Cart is empty. Add products using the form above."));
        // ... (Definición de columnas para carritoTable como en mi respuesta anterior) ...
        TableColumn<VentaItemTemporal, String> nombreProdCol = new TableColumn<>("Product"); nombreProdCol.setCellValueFactory(new PropertyValueFactory<>("nombreProductoProperty")); nombreProdCol.setPrefWidth(180);
        TableColumn<VentaItemTemporal, Integer> cantCol = new TableColumn<>("Qty"); cantCol.setCellValueFactory(new PropertyValueFactory<>("cantidadVendidaProperty")); cantCol.setPrefWidth(60);
        TableColumn<VentaItemTemporal, Double> precioUnitCol = new TableColumn<>("Unit Price"); precioUnitCol.setCellValueFactory(new PropertyValueFactory<>("precioUnitarioVentaProperty")); precioUnitCol.setPrefWidth(90);
        precioUnitCol.setCellFactory(tc -> new TableCell<VentaItemTemporal, Double>() {
            @Override protected void updateItem(Double price, boolean empty) { super.updateItem(price, empty); setText(empty || price == null ? null : String.format(java.util.Locale.US, "%.2f", price)); }
        });
        TableColumn<VentaItemTemporal, Double> subtotalCol = new TableColumn<>("Subtotal"); subtotalCol.setCellValueFactory(new PropertyValueFactory<>("subtotalProperty")); subtotalCol.setPrefWidth(90);
        subtotalCol.setCellFactory(tc -> new TableCell<VentaItemTemporal, Double>() {
            @Override protected void updateItem(Double subtotal, boolean empty) { super.updateItem(subtotal, empty); setText(empty || subtotal == null ? null : String.format(java.util.Locale.US, "%.2f", subtotal)); }
        });
        TableColumn<VentaItemTemporal, Void> removeCol = new TableColumn<>("Action"); removeCol.setPrefWidth(70);
        removeCol.setCellFactory(param -> new TableCell<VentaItemTemporal, Void>() {
            private final Button btnRemove = new Button("X"); {
                btnRemove.setStyle("-fx-background-color: #E06666; -fx-text-fill: white; -fx-font-size:10px; -fx-padding: 2 5;");
                btnRemove.setOnAction(event -> { VentaItemTemporal item = getTableView().getItems().get(getIndex()); itemsEnCarrito.remove(item); actualizarTotalVenta(); });
            }
            @Override protected void updateItem(Void item, boolean empty) { super.updateItem(item, empty); setGraphic(empty ? null : btnRemove); if(!empty) setAlignment(Pos.CENTER); }
        });
        carritoTable.getColumns().setAll(nombreProdCol, cantCol, precioUnitCol, subtotalCol, removeCol);
        carritoTable.setItems(itemsEnCarrito);

        // --- SECCIÓN DE TOTAL, CLIENTE, PAGO Y FINALIZAR VENTA ---
        totalVentaLabel = new Label("Total: $0.00");
        totalVentaLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        HBox totalVentaBox = new HBox(totalVentaLabel); totalVentaBox.setAlignment(Pos.CENTER_RIGHT); totalVentaBox.setPadding(new Insets(10, 0, 0, 0));

        // Usando tu GridPane original para cliente, tipo de pago y botón Sell
        GridPane finalDetailsGrid = new GridPane();
        finalDetailsGrid.setHgap(10); finalDetailsGrid.setVgap(10); finalDetailsGrid.setAlignment(Pos.CENTER); // Alineación original
        finalDetailsGrid.getColumnConstraints().addAll(inputLabelCol, inputFieldCol); // Reusar constraints

        // Customer fields
        VBox customerFieldsVBox = new VBox(5); // Tu VBox original
        customerNameFieldOriginal = new TextField(); customerNameFieldOriginal.setPromptText("Name");
        customerNameFieldOriginal.setStyle("-fx-control-inner-background: #f2f2f2; -fx-background-radius: 5; -fx-border-radius: 5;");customerNameFieldOriginal.setPrefWidth(140); customerNameFieldOriginal.setMaxWidth(140);
        // Si tienes customerPhoneFieldOriginal, customerEmailFieldOriginal como campos de clase, asígnalos aquí
        // y añádelos a customerFieldsVBox
        // customerPhoneFieldOriginal = new TextField(); ...
        // customerEmailFieldOriginal = new TextField(); ...
        // customerFieldsVBox.getChildren().addAll(customerNameFieldOriginal, customerPhoneFieldOriginal, customerEmailFieldOriginal);
        customerFieldsVBox.getChildren().add(customerNameFieldOriginal); // Solo nombre por ahora, añade los otros si es necesario
        finalDetailsGrid.add(new Label("Customer Name:"), 0,0); finalDetailsGrid.add(customerFieldsVBox,1,0);

        // Payment type
        VBox typePaymentBox = new VBox(5); // Tu VBox original
        Label typePaymentLabel = new Label("Type payment"); typePaymentLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        RadioButton rbTotal = new RadioButton("Total"); rbTotal.setUserData("Total");
        RadioButton rbDeposit = new RadioButton("Deposit"); rbDeposit.setUserData("Deposit");
        paymentGroupOriginal = new ToggleGroup(); // Tu ToggleGroup original
        rbTotal.setToggleGroup(paymentGroupOriginal); rbDeposit.setToggleGroup(paymentGroupOriginal);
        rbTotal.setSelected(true);
        HBox paymentRadios = new HBox(15, rbTotal, rbDeposit);
        typePaymentBox.getChildren().addAll(typePaymentLabel, paymentRadios);
        finalDetailsGrid.add(new Label("Payment Type:"), 0,1); finalDetailsGrid.add(typePaymentBox,1,1);

        sellButtonOriginal = new Button("Sell"); // Tu botón "Sell" original
        sellButtonOriginal.setStyle("-fx-background-color: #73d16b; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 8 50 8 50; -fx-border-radius: 5; -fx-background-radius: 5;");
        sellButtonOriginal.setOnAction(event -> handleCompleteMultiProductSale());
        HBox completeSaleBtnContainer = new HBox(sellButtonOriginal); completeSaleBtnContainer.setAlignment(Pos.CENTER);
        finalDetailsGrid.add(completeSaleBtnContainer, 0, 2, 2, 1); // Span y centrar
        GridPane.setHalignment(completeSaleBtnContainer, HPos.CENTER);

        sellTabOverallContent.getChildren().addAll(
            productInputSection,
            new Separator(javafx.geometry.Orientation.HORIZONTAL),
            carritoTitle,
            carritoTable,
            totalVentaBox,
            new Separator(javafx.geometry.Orientation.HORIZONTAL),
            new Label("3. Finalize Sale Details"), // Título para la sección final
            finalDetailsGrid
        );
        return sellTabOverallContent;
    }

    private void autoFillPriceFromInventory() {
        String productName = productNameFieldOriginal.getText().trim();
        if (!productName.isEmpty()) {
            Item item = itemDAO.getItemByName(productName);
            if (item != null && item.getPrice() != null && !item.getPrice().isEmpty()) {
                try {
                    // Asumimos que item.getPrice() es un String como "25.99" o "25,99"
                    double precio = Double.parseDouble(item.getPrice().replace(',', '.'));
                    priceFieldOriginal.setText(String.format(java.util.Locale.US, "%.2f", precio));
                } catch (NumberFormatException e) {
                    priceFieldOriginal.clear();
                    System.err.println("Error al parsear precio autocompletado: " + item.getPrice());
                }
            } else {
                priceFieldOriginal.clear();
            }
        } else {
            priceFieldOriginal.clear();
        }
    }

    private void handleAddProductToCart() {
        System.out.println("===> [TransactionsView] handleAddProductToCart() INICIADO.");

        String productName = productNameFieldOriginal.getText().trim();
        String quantityStr = itemsFieldOriginal.getText().trim();
        String unitPriceStrFromField = priceFieldOriginal.getText().trim(); // Precio del campo (debería autocompletarse)

        System.out.println("       Producto ingresado: [" + productName + "]");
        System.out.println("       Cantidad ingresada: [" + quantityStr + "]");
        System.out.println("       Precio en campo: [" + unitPriceStrFromField + "]");

        if (productName.isEmpty()) {
            mostrarAlerta("Datos Incompletos", "Ingrese nombre del producto.", AlertType.WARNING); return;
        }
        if (quantityStr.isEmpty()) {
            mostrarAlerta("Datos Incompletos", "Ingrese la cantidad.", AlertType.WARNING); return;
        }
        if (unitPriceStrFromField.isEmpty()) {
            mostrarAlerta("Precio Requerido", "El precio del producto es necesario. Intente escribir el nombre del producto de nuevo para autocompletar el precio.", AlertType.WARNING); return;
        }

        int quantity;
        double unitPrice;
        try {
            quantity = Integer.parseInt(quantityStr);
            if (quantity <= 0) {
                mostrarAlerta("Cantidad Inválida", "La cantidad debe ser mayor a cero.", AlertType.WARNING); return;
            }
        } catch (NumberFormatException e) {
            mostrarAlerta("Cantidad Inválida", "La cantidad debe ser un número.", AlertType.ERROR); return;
        }
        try {
            unitPrice = Double.parseDouble(unitPriceStrFromField.replace(',', '.'));
        } catch (NumberFormatException e) {
            mostrarAlerta("Precio Inválido", "El precio unitario no es válido.", AlertType.ERROR); return;
        }

        Item itemDeInventario = itemDAO.getItemByName(productName);
        if (itemDeInventario == null) {
            mostrarAlerta("Producto No Encontrado", "Producto '" + productName + "' no encontrado en inventario.", AlertType.WARNING); return;
        }
        System.out.println("       [DEBUG] Producto encontrado: " + itemDeInventario.getProduct() + ", Stock: " + itemDeInventario.getItems());
        
        for (VentaItemTemporal itemEnCarrito : itemsEnCarrito) {
            if (itemEnCarrito.getItemId() == itemDeInventario.getId()) {
                mostrarAlerta("Producto ya en Carrito", "'" + productName + "' ya fue añadido.", AlertType.INFORMATION); return;
            }
        }
        if (itemDeInventario.getItems() < quantity) {
            mostrarAlerta("Stock Insuficiente", "Stock de '" + productName + "': " + itemDeInventario.getItems() + ". Solicitado: " + quantity, AlertType.WARNING); return;
        }

        System.out.println("       [DEBUG] Añadiendo al carrito: " + quantity + " de " + productName + " a $" + unitPrice);
        VentaItemTemporal itemParaVenta = new VentaItemTemporal(itemDeInventario.getId(), itemDeInventario.getProduct(), quantity, unitPrice);
        itemsEnCarrito.add(itemParaVenta);
        actualizarTotalVenta();

        productNameFieldOriginal.clear();
        itemsFieldOriginal.clear();
        priceFieldOriginal.clear();
        productNameFieldOriginal.requestFocus();
        System.out.println("===> [TransactionsView] handleAddProductToCart() COMPLETADO. Items en carrito: " + itemsEnCarrito.size());
    }

    private void actualizarTotalVenta() {
        double total = 0;
        for (VentaItemTemporal item : itemsEnCarrito) {
            total += item.getSubtotal();
        }
        totalVentaLabel.setText(String.format(java.util.Locale.US, "Total: $%.2f", total));
    }

    private void handleCompleteMultiProductSale() {
        if (itemsEnCarrito.isEmpty()) {
            mostrarAlerta("Carrito Vacío", "Añada productos al carrito antes de completar la venta.", AlertType.INFORMATION);
            return;
        }
        String customerName = customerNameFieldOriginal.getText().trim();
        RadioButton selectedPaymentRadio = (RadioButton) paymentGroupOriginal.getSelectedToggle();
        String paymentType = selectedPaymentRadio != null ? selectedPaymentRadio.getUserData().toString() : "Total";

        Alert confirmacion = new Alert(AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Venta Total");
        confirmacion.setHeaderText("Completar venta con " + itemsEnCarrito.size() + " tipo(s) de producto(s)?");
        confirmacion.setContentText(totalVentaLabel.getText() + "\nCliente: " + (customerName.isEmpty() ? "N/A" : customerName));
        Optional<ButtonType> resultado = confirmacion.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            boolean todasLasActualizacionesOk = true;
            String erroresAcumulados = "";

            for (VentaItemTemporal itemVendido : itemsEnCarrito) {
                Item itemDeInventario = itemDAO.getItemByName(itemVendido.getNombreProducto());
                if (itemDeInventario != null && itemDeInventario.getItems() >= itemVendido.getCantidadVendida()) {
                    int nuevaCantidadStock = itemDeInventario.getItems() - itemVendido.getCantidadVendida();
                    boolean stockActualizado = itemDAO.actualizarCantidadItem(itemVendido.getItemId(), nuevaCantidadStock);

                    if (stockActualizado) {
                        Transaction transaccionHistorial = new Transaction(0, null, // ID y Fecha se generan en BD/DAO
                                itemVendido.getNombreProducto(), itemVendido.getCantidadVendida(),
                                String.format(java.util.Locale.US, "%.2f", itemVendido.getPrecioUnitarioVenta()),
                                customerName.isEmpty() ? "N/A" : customerName, paymentType,
                                String.format(java.util.Locale.US, "%.2f", itemVendido.getSubtotal()));
                        if (!transactionDAO.guardarVenta(transaccionHistorial, this.currentUser)) {
                            todasLasActualizacionesOk = false;
                            erroresAcumulados += "Error guardando historial para: " + itemVendido.getNombreProducto() + "\n";
                        }
                    } else {
                        todasLasActualizacionesOk = false;
                        erroresAcumulados += "Error actualizando stock para: " + itemVendido.getNombreProducto() + "\n";
                    }
                } else {
                    todasLasActualizacionesOk = false;
                    erroresAcumulados += "Stock insuficiente/error al re-obtener: " + itemVendido.getNombreProducto() + "\n";
                }
            }

            if (todasLasActualizacionesOk) {
                mostrarAlerta("Venta Completada", "Todos los productos procesados y el inventario actualizado.", AlertType.INFORMATION);
            } else {
                mostrarAlerta("Venta con Errores", "Algunos productos no pudieron ser procesados:\n" + erroresAcumulados, AlertType.WARNING);
            }
            itemsEnCarrito.clear();
            actualizarTotalVenta();
            customerNameFieldOriginal.clear();
            if (paymentGroupOriginal!= null && !paymentGroupOriginal.getToggles().isEmpty()) {
                ((RadioButton)paymentGroupOriginal.getToggles().get(0)).setSelected(true);
            }
        }
    }

    // --- MÉTODOS RESTANTES (createHistoryTabContent, Transaction class, mostrarAlerta, crearSidebar, etc.) ---
    // Debes asegurarte de que estos métodos estén completos y sean los que quieres usar.
    // He incluido las versiones que tenías en tu último código.
 // Este método es parte de tu clase TransactionsView.java

private VBox createHistoryTabContent() {
    System.out.println("[DEBUG createHistoryTabContent] Iniciando creación de pestaña de historial...");
    VBox historyContent = new VBox(10);
    historyContent.setPadding(new Insets(20));
    historyContent.setAlignment(Pos.TOP_CENTER);
    VBox.setVgrow(historyContent, Priority.ALWAYS);

    Label historyTitle = new Label("Sales History");
    historyTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
    historyTitle.setTextFill(Color.web("#333f4a"));

    // Si historyTable es un campo de clase, usa this.historyTable. Si no, esta instancia es local.
    // Para que el Platform.runLater que aplica estilos de cabecera funcione (si lo tenías antes),
    // historyTable necesitaría ser un campo de clase o accesible de otra forma.
    // Por ahora, asumiré que es local a este método, como en tu código.
    TableView<Transaction> historyTable = new TableView<>();
    historyTable.setStyle(
            "-fx-border-color: lightgray; -fx-border-width: 1; -fx-border-radius: 0; " +
            "-fx-background-color: white; -fx-base: white; " +
            "-fx-control-inner-background: #f9f9f9; -fx-control-inner-background-alt: white;"
    );
    VBox.setVgrow(historyTable, Priority.ALWAYS);

    TableColumn<Transaction, Integer> idColumn = new TableColumn<>("ID");
    idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
    idColumn.setPrefWidth(70);

    TableColumn<Transaction, String> dateColumn = new TableColumn<>("Date");
    dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
    dateColumn.setPrefWidth(140);

    TableColumn<Transaction, String> productColumn = new TableColumn<>("Product");
    productColumn.setCellValueFactory(new PropertyValueFactory<>("product"));
    productColumn.setPrefWidth(150);

    TableColumn<Transaction, Integer> itemsColumn = new TableColumn<>("Items");
    itemsColumn.setCellValueFactory(new PropertyValueFactory<>("items"));
    itemsColumn.setPrefWidth(60);
    itemsColumn.setStyle("-fx-alignment: CENTER;");

    TableColumn<Transaction, String> priceColumn = new TableColumn<>("Price");
    priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
    priceColumn.setPrefWidth(80);
    priceColumn.setStyle("-fx-alignment: CENTER-RIGHT;");

    TableColumn<Transaction, String> customerColumn = new TableColumn<>("Customer");
    customerColumn.setCellValueFactory(new PropertyValueFactory<>("customer"));
    customerColumn.setPrefWidth(120);

    TableColumn<Transaction, String> typeColumn = new TableColumn<>("Type");
    typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
    typeColumn.setPrefWidth(80);

    TableColumn<Transaction, String> priceTotalColumn = new TableColumn<>("Price Total");
    priceTotalColumn.setCellValueFactory(new PropertyValueFactory<>("priceTotal"));
    priceTotalColumn.setPrefWidth(90);
    priceTotalColumn.setStyle("-fx-alignment: CENTER-RIGHT;");

    TableColumn<Transaction, Void> facturaCol = new TableColumn<>("Factura");
    facturaCol.setPrefWidth(70);
    facturaCol.setSortable(false);
    facturaCol.setStyle("-fx-alignment: CENTER;");

    facturaCol.setCellFactory(param -> new TableCell<Transaction, Void>() {
        private final Button btnFactura = new Button();
        // No es necesario iconoFacturaError como campo de clase si solo se usa en el inicializador.

        { // Bloque inicializador para la celda
            // System.out.println("[DEBUG facturaCol.CellFactory] Bloque inicializador de celda factura...");
            boolean iconoCargadoCorrectamente = false;
            try {
                // *** Intenta cargar la imagen usando una ruta que JavaFX Image pueda entender mejor directamente ***
                // Asegúrate que "resources/images/icono_factura.png" sea la ruta correcta desde la raíz del classpath.
                // Si usas Maven/Gradle, "src/main/resources/images/icono_factura.png" se accede con "/images/icono_factura.png"
                String imagePath = "/images/icono_factura.png"; // Ruta desde la raíz del classpath
                Image facturaImg = new Image(getClass().getResourceAsStream(imagePath));

                if (facturaImg != null && !facturaImg.isError()) {
                    ImageView facturaIconView = new ImageView(facturaImg);
                    facturaIconView.setFitWidth(18);
                    facturaIconView.setFitHeight(18);
                    btnFactura.setGraphic(facturaIconView);
                    iconoCargadoCorrectamente = true;
                    System.out.println("[DEBUG facturaCol.CellFactory] Icono '" + imagePath + "' CARGADO y asignado.");
                } else {
                    System.err.println("[DEBUG facturaCol.CellFactory] Icono '" + imagePath + "' NO cargado o CON ERROR. Imagen es null o tiene error. Usando texto 'Ver'.");
                    if (facturaImg != null && facturaImg.getException() != null) {
                        facturaImg.getException().printStackTrace();
                    }
                    btnFactura.setText("Ver");
                }
            } catch (NullPointerException npe) { // Específico si getResourceAsStream devuelve null
                 System.err.println("[DEBUG facturaCol.CellFactory] NullPointerException: Recurso de imagen '/images/icono_factura.png' NO ENCONTRADO. Verifica la ruta y que esté en resources. Usando texto 'Ver'.");
                 npe.printStackTrace();
                 btnFactura.setText("Ver N");
            } catch (Exception e) {
                System.err.println("[DEBUG facturaCol.CellFactory] EXCEPCIÓN GENERAL al crear botón factura: " + e.getMessage());
                e.printStackTrace();
                btnFactura.setText("Err");
            }

            btnFactura.setStyle("-fx-background-color: transparent; -fx-padding: 3;");
            // btnFactura.setFocusTraversable(false); // Evita que el botón tome el foco si no quieres

            btnFactura.setOnAction(event -> {
                // El getIndex() es relativo a los items actualmente mostrados en la tabla.
                // Si la tabla está filtrada o paginada, esto podría ser un problema si esperas un índice absoluto.
                // Pero para obtener el item de la fila actual, está bien.
                if (getIndex() >= 0 && getIndex() < getTableView().getItems().size()) {
                    Transaction selectedTransaction = getTableView().getItems().get(getIndex());
                    System.out.println("[DEBUG facturaCol.CellFactory] Botón 'Factura' presionado para Transacción ID: " + selectedTransaction.getId());
                    mostrarDialogoFactura(selectedTransaction);
                } else {
                     System.err.println("[DEBUG facturaCol.CellFactory] Error: getIndex() fuera de rango o tabla vacía al presionar botón factura.");
                }
            });
        }

        @Override
        protected void updateItem(Void item, boolean empty) {
            super.updateItem(item, empty);
            if (empty) {
                setGraphic(null);
                // System.out.println("   [DEBUG facturaCol.updateItem] Fila " + getIndex() + ": Celda vacía, gráfico a null.");
            } else {
                setGraphic(btnFactura);
                setAlignment(Pos.CENTER);
                // System.out.println("   [DEBUG facturaCol.updateItem] Fila " + getIndex() + ": Celda NO vacía, asignando btnFactura.");
            }
        }
    });

    historyTable.getColumns().setAll(idColumn, dateColumn, productColumn, itemsColumn, priceColumn, customerColumn, typeColumn, priceTotalColumn, facturaCol);
    System.out.println("[DEBUG createHistoryTabContent] Columnas en historyTable: " + historyTable.getColumns().size());
    for(TableColumn<?,?> col : historyTable.getColumns()){
        System.out.println("  -> Columna añadida: " + col.getText() + " (Ancho: " + col.getWidth() + ")");
    }

    if (transactionDAO == null) {
        System.err.println("[DEBUG createHistoryTabContent] transactionDAO es NULL. No se pueden cargar transacciones.");
        historyTable.setPlaceholder(new Label("Error: No se pudo conectar al servicio de transacciones."));
    } else {
        ObservableList<Transaction> transactionsFromDB = transactionDAO.getAllTransactions();
        System.out.println("[DEBUG createHistoryTabContent] Transacciones cargadas para historial: " + (transactionsFromDB != null ? transactionsFromDB.size() : "null"));
        historyTable.setItems(transactionsFromDB);
        if (transactionsFromDB == null || transactionsFromDB.isEmpty()) {
            historyTable.setPlaceholder(new Label("No hay transacciones registradas en el historial."));
        } else {
            // Si hay datos, quitar el placeholder por si acaso se estableció antes
            historyTable.setPlaceholder(null);
        }
    }
    
    // Tu código original tenía una carga duplicada de transactionsFromDB. He eliminado la segunda.
    // ObservableList<Transaction> transactionsFromDB = transactionDAO.getAllTransactions(); <--- ESTA LÍNEA ERA DUPLICADA
    // historyTable.setItems(transactionsFromDB); <--- Y ESTA
    // if (transactionsFromDB.isEmpty()) { <--- Y ESTA CONDICIÓN
    //     historyContent.getChildren().add(new Label("No hay transacciones en el historial."));
    // }
    // historyContent.getChildren().add(historyTable); <--- Y ESTA

    // Asegurar que el título se añade antes que la tabla
    historyContent.getChildren().addAll(historyTitle, historyTable);
    if (historyTable.getItems().isEmpty() && historyTable.getPlaceholder() instanceof Label && ((Label)historyTable.getPlaceholder()).getText().startsWith("No hay transacciones")) {
        // Si la tabla está vacía y tiene el placeholder de "no hay transacciones", no es necesario añadir otro label.
        // Si quieres un mensaje adicional fuera de la tabla cuando está vacía, este es el lugar.
        // Por ahora, el placeholder de la tabla debería ser suficiente.
    }

    System.out.println("[DEBUG createHistoryTabContent] Pestaña de historial creada. Número de hijos en VBox: " + historyContent.getChildren().size());
    return historyContent;
}
 // --- NUEVO MÉTODO PARA MOSTRAR EL DIÁLOGO DE FACTURA ---
    private void mostrarDialogoFactura(Transaction transaction) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(currentStage); // Asocia el diálogo con la ventana principal
        dialog.setTitle("Detalle de Factura - Venta ID: " + transaction.getId());

        // Contenido del diálogo
        VBox dialogContent = new VBox(10);
        dialogContent.setPadding(new Insets(20));
        dialogContent.setPrefWidth(450); // Ancho del diálogo

        // Crear el contenido de la factura como texto
        StringBuilder facturaTexto = new StringBuilder();
        facturaTexto.append("===== DETALLE DE FACTURA =====\n\n");
        facturaTexto.append("ID Venta: ").append(transaction.getId()).append("\n");
        facturaTexto.append("Fecha: ").append(transaction.getDate()).append("\n");
        facturaTexto.append("Cliente: ").append(transaction.getCustomer()).append("\n\n");
        facturaTexto.append("--- Productos ---\n");
        facturaTexto.append("Producto: ").append(transaction.getProduct()).append("\n");
        facturaTexto.append("Cantidad: ").append(transaction.getItems()).append("\n");
        facturaTexto.append("Precio Unitario: $").append(transaction.getPrice()).append("\n");
        facturaTexto.append("Subtotal: $").append(transaction.getPriceTotal()).append("\n\n"); // Asumiendo que getPriceTotal es el subtotal de esta línea
        facturaTexto.append("----------------------------\n");
        facturaTexto.append("Tipo de Pago: ").append(transaction.getType()).append("\n");
        facturaTexto.append("TOTAL VENTA (esta línea): $").append(transaction.getPriceTotal()).append("\n\n"); // O el total general si tu Transaction lo representa
        facturaTexto.append("Atendido por: ").append(this.currentUser).append("\n"); // O el usuario guardado en la transacción si lo tienes

        TextArea textAreaFactura = new TextArea(facturaTexto.toString());
        textAreaFactura.setEditable(false);
        textAreaFactura.setWrapText(true);
        textAreaFactura.setPrefRowCount(15); // Ajusta el número de filas visibles

        ButtonType descargarButtonType = new ButtonType("Descargar Factura", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(descargarButtonType, ButtonType.CANCEL);

        dialogContent.getChildren().add(textAreaFactura);
        dialog.getDialogPane().setContent(dialogContent);

        // Manejar el resultado del diálogo
        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == descargarButtonType) {
            descargarFacturaComoTXT(facturaTexto.toString(), "Factura_Venta_" + transaction.getId());
        }
    }

    // --- NUEVO MÉTODO PARA DESCARGAR LA FACTURA COMO .TXT ---
    private void descargarFacturaComoTXT(String contenidoFactura, String nombreArchivoSugerido) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Guardar Factura Como");
        fileChooser.setInitialFileName(nombreArchivoSugerido + ".txt");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files (*.txt)", "*.txt"));

        File file = fileChooser.showSaveDialog(currentStage); // Usar el stage principal como owner

        if (file != null) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                writer.println(contenidoFactura);
                mostrarAlerta("Descarga Exitosa", "Factura guardada en: " + file.getAbsolutePath(), AlertType.INFORMATION);
            } catch (IOException e) {
                mostrarAlerta("Error de Descarga", "No se pudo guardar el archivo de la factura: " + e.getMessage(), AlertType.ERROR);
                e.printStackTrace();
            }
        } else {
            System.out.println("Descarga cancelada por el usuario.");
        }
    }


    public static class Transaction {
        private int id; private String date; private String product; private int items;
        private String price; private String customer; private String type; private String priceTotal;
        public Transaction(int id, String date, String product, int items, String price, String customer, String type, String priceTotal) {
            this.id = id; this.date = date; this.product = product; this.items = items;
            this.price = price; this.customer = customer; this.type = type; this.priceTotal = priceTotal;
        }
        public int getId() { return id; } public String getDate() { return date; }
        public String getProduct() { return product; } public int getItems() { return items; }
        public String getPrice() { return price; } public String getCustomer() { return customer; }
        public String getType() { return type; } public String getPriceTotal() { return priceTotal; }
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
        sidebar.setMinWidth(130);
        sidebar.setMaxHeight(Double.MAX_VALUE);
        ImageView homeIcon = new ImageView(loadImageSafe("/images/logo1.png"));
        ImageView inventoryIcon = new ImageView(loadImageSafe("/images/logo2.png"));
        ImageView usersIcon = new ImageView(loadImageSafe("/images/logo3.png"));
        ImageView transactionsIcon = new ImageView(loadImageSafe("/images/logo4.png"));
        ImageView[] icons = {homeIcon, inventoryIcon, usersIcon, transactionsIcon};
        for (ImageView icon : icons) { if (icon.getImage() != null) { icon.setFitWidth(20); icon.setFitHeight(20); } }
        Button homeButton = new Button("Home", homeIcon);
        Button inventoryButton = new Button("Inventory", inventoryIcon);
        Button usersButton = new Button("Users", usersIcon);
        Button transactionsButton = new Button("Transactions", transactionsIcon);
        Button[] sidebarButtons = {homeButton, inventoryButton, usersButton, transactionsButton};
        for(Button btn : sidebarButtons) { btn.setPrefWidth(130); btn.setStyle("-fx-background-color: transparent; -fx-text-fill: black; -fx-alignment: top-left;"); }
        homeButton.setOnAction(event -> { MainView mainView = new MainView(); VBox homePane = mainView.crearHome(this.currentUser, this.currentStage); Scene currentScene = this.currentStage.getScene(); this.currentStage.setScene(new Scene(homePane, currentScene.getWidth(), currentScene.getHeight())); this.currentStage.setTitle("Home - Profile"); });
        inventoryButton.setOnAction(event -> { InventoryView inventoryView = new InventoryView(); inventoryView.mostrarVista(this.currentStage, this.currentUser); });
        usersButton.setOnAction(event -> { UsersView usersView = new UsersView(); usersView.mostrarVista(this.currentStage, this.currentUser); });
        transactionsButton.setOnAction(event -> { 
            System.out.println("Ya en Transactions. Refrescando pestaña actual...");
            if (sellLabel.getStyle().contains("bold")) { selectTab("Sell", this.currentUser); }
            else if (historyLabel.getStyle().contains("bold")) { selectTab("History", this.currentUser); }
        });
        sidebar.getChildren().addAll(homeButton, inventoryButton, usersButton, transactionsButton);
        return sidebar;
    }

     private Image loadImageSafe(String path) {
        try {
            Image img = new Image(getClass().getResourceAsStream(path));
            if (img != null && img.isError()) { System.err.println("Error al cargar imagen (isError=true): " + path + " - " + (img.getException() != null ? img.getException().getMessage() : "Unknown")); return null; }
            return img;
        } catch (Exception e) { System.err.println("Excepción al cargar imagen: " + path + " - " + e.getMessage()); return null; }
    }

    private Button createSidebarButton(String text, Image image, Runnable action) { // Este método no se usa en tu código original de TransactionsView, pero lo dejo por si lo añades.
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