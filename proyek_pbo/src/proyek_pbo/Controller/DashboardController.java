/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package proyek_pbo.Controller;

/**
 *
 * @author HP
 */
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.scene.Node;

import proyek_pbo.Model.Item;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import proyek_pbo.Database.DatabaseUtil;

public class DashboardController {
    @FXML
    private TableView<Item> itemTable;
    @FXML
    private TableColumn<Item, Integer> idColumn;
    @FXML
    private TableColumn<Item, String> nameColumn;
    @FXML
    private TableColumn<Item, String> categoryColumn;
    @FXML
    private TableColumn<Item, Integer> stockColumn;
    @FXML
    private TableColumn<Item, String> locationColumn;
    @FXML
    private TextField searchField;

    private ObservableList<Item> items = FXCollections.observableArrayList();
    private String username;

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        stockColumn.setCellValueFactory(new PropertyValueFactory<>("stock"));
        locationColumn.setCellValueFactory(new PropertyValueFactory<>("location"));

        loadItemsFromDatabase();
    }

    private void loadItemsFromDatabase() {
        items.clear();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM items");
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                items.add(new Item(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getInt("stock"),
                        rs.getString("location")
                ));
            }
        } catch (SQLException e) {
            showAlert("Error", "Failed to load items from database: " + e.getMessage());
        }
        itemTable.setItems(items);
    }

    public void initData(String username) {
        this.username = username;
        System.out.println("Username logged in: " + username);
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        try {
            Parent login = FXMLLoader.load(getClass().getResource("/proyek_pbo/View/Login.fxml"));
            Scene scene = new Scene(login);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSearch() {
        String searchText = searchField.getText().toLowerCase();
        items.clear();

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT * FROM items WHERE LOWER(name) LIKE ? OR LOWER(category) LIKE ?")) {
            stmt.setString(1, "%" + searchText + "%");
            stmt.setString(2, "%" + searchText + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(new Item(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("category"),
                            rs.getInt("stock"),
                            rs.getString("location")
                    ));
                }
            }
        } catch (SQLException e) {
            showAlert("Error", "Failed to search items: " + e.getMessage());
        }
        itemTable.setItems(items);
    }

    @FXML
    private void handleAddItem() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Add Item");
        dialog.setHeaderText("Enter new item details:");
        dialog.setContentText("Format: Name,Category,Stock,Location");

        dialog.showAndWait().ifPresent(input -> {
            String[] details = input.split(",");
            if (details.length == 4) {
                try (Connection conn = DatabaseUtil.getConnection();
                     PreparedStatement stmt = conn.prepareStatement(
                             "INSERT INTO items (name, category, stock, location) VALUES (?, ?, ?, ?)")) {
                    stmt.setString(1, details[0]);
                    stmt.setString(2, details[1]);
                    stmt.setInt(3, Integer.parseInt(details[2]));
                    stmt.setString(4, details[3]);

                    stmt.executeUpdate();
                    loadItemsFromDatabase();
                } catch (SQLException e) {
                    showAlert("Error", "Failed to add item: " + e.getMessage());
                }
            } else {
                showAlert("Error", "Invalid input format.");
            }
        });
    }

    @FXML
    private void handleEditItem() {
        Item selectedItem = itemTable.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showAlert("Error", "Please select an item to edit.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(selectedItem.getName() + "," + selectedItem.getCategory() + "," + selectedItem.getStock() + "," + selectedItem.getLocation());
        dialog.setTitle("Edit Item");
        dialog.setHeaderText("Edit item details:");
        dialog.setContentText("Format: Name,Category,Stock,Location");

        dialog.showAndWait().ifPresent(input -> {
            String[] details = input.split(",");
            if (details.length == 4) {
                try (Connection conn = DatabaseUtil.getConnection();
                     PreparedStatement stmt = conn.prepareStatement(
                             "UPDATE items SET name = ?, category = ?, stock = ?, location = ? WHERE id = ?")) {
                    stmt.setString(1, details[0]);
                    stmt.setString(2, details[1]);
                    stmt.setInt(3, Integer.parseInt(details[2]));
                    stmt.setString(4, details[3]);
                    stmt.setInt(5, selectedItem.getId());

                    stmt.executeUpdate();
                    loadItemsFromDatabase();
                } catch (SQLException e) {
                    showAlert("Error", "Failed to edit item: " + e.getMessage());
                }
            } else {
                showAlert("Error", "Invalid input format.");
            }
        });
    }

    @FXML
    private void handleDeleteItem() {
        Item selectedItem = itemTable.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showAlert("Error", "Please select an item to delete.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Item");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to delete this item?");

        if (alert.showAndWait().get() == ButtonType.OK) {
            try (Connection conn = DatabaseUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("DELETE FROM items WHERE id = ?")) {
                stmt.setInt(1, selectedItem.getId());
                stmt.executeUpdate();
                loadItemsFromDatabase();
            } catch (SQLException e) {
                showAlert("Error", "Failed to delete item: " + e.getMessage());
            }
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
