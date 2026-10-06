package healthymenu;

import healthymenu.model.Food;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class MainController {

    @FXML
    private TableView<Food> tableFood;
    @FXML
    private TableColumn<Food, String> colFoodName;
    @FXML
    private TableColumn<Food, String> colFoodCategory;
    @FXML
    private TableColumn<Food, Integer> colWeightG;
    @FXML
    private TableColumn<Food, String> colWeightOz;
    @FXML
    private TextField txtName;
    @FXML
    private ChoiceBox<String> choiceCategory;
    @FXML
    private TextField txtWeight;
    @FXML
    private Button btnAdd;
    @FXML
    private Button btnDelete;

    private ObservableList<Food> food;

    @FXML
    private void initialize() {
        choiceCategory.setItems(FXCollections.observableArrayList(
                "Fruits and vegetables", "Meat and fish",
                "Milk derivatives", "Other"));

        food = FXCollections.observableArrayList(readFile());

        colFoodName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colFoodCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colWeightG.setCellValueFactory(new PropertyValueFactory<>("weight"));
        colWeightOz.setCellValueFactory(new PropertyValueFactory<>("weightInOz"));
        tableFood.setItems(food);
    }

    private static List<Food> readFile() {
        // try-with-resources closes the file when the stream is no longer needed
        try (Stream<String> lines = Files.lines(Paths.get("food.txt"))) {
            return lines.map(line -> line.split(";"))
                    .map(parts -> new Food(parts[0], parts[1], Integer.parseInt(parts[2])))
                    .collect(Collectors.toList());
        } catch (IOException e) {
            System.err.println("Cannot read food.txt: " + e.getMessage());
            return new ArrayList<>(); // start with an empty list
        }
    }

    private static void saveFile(List<Food> food) {
        try (PrintWriter pw = new PrintWriter("food.txt")) {
            food.forEach(pw::println);
        } catch (IOException e) {
            System.err.println("Cannot save food.txt: " + e.getMessage());
        }
    }

    @FXML
    private void addFood(ActionEvent event) {
        if (txtName.getText().equals("") ||
                choiceCategory.getSelectionModel().getSelectedIndex() < 0 ||
                txtWeight.getText().equals("")) {
            Alert dialog = new Alert(AlertType.ERROR);
            dialog.setTitle("Error");
            dialog.setHeaderText("Error adding data");
            dialog.setContentText("No field can be empty");
            dialog.showAndWait();
        } else {
            food.add(new Food(txtName.getText(),
                    choiceCategory.getSelectionModel().getSelectedItem(),
                    Integer.parseInt(txtWeight.getText())));
            saveFile(food);
        }
    }

    // ===== Exercise 4: delete the selected row =====
    @FXML
    private void deleteFood(ActionEvent event) {
        Food selected = tableFood.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert dialog = new Alert(AlertType.ERROR);
            dialog.setTitle("Error");
            dialog.setHeaderText("Error deleting data");
            dialog.setContentText("Select a row of the table first");
            dialog.showAndWait();
            return;
        }

        Alert dialog = new Alert(AlertType.CONFIRMATION);
        dialog.setTitle("Confirmation");
        dialog.setHeaderText("Delete food");
        dialog.setContentText("Are you sure you want to delete \"" + selected.getName() + "\"?");
        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            food.remove(selected); // the table is updated automatically
            saveFile(food);
        }
    }

    @FXML
    private void goToChartView(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(HealthyMenu.class.getResource("chart.fxml"));
        Parent view1 = loader.load();

        // Pass the current food list to the controller of the chart view
        ChartController chartController = loader.getController();
        chartController.showData(food);

        Scene view1Scene = new Scene(view1);
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.hide();
        stage.setScene(view1Scene);
        stage.show();
    }
}
