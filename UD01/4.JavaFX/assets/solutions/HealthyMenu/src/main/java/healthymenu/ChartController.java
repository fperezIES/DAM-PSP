package healthymenu;

import healthymenu.model.Food;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ChartController {

    @FXML
    private PieChart pieChart;

    /** Called by MainController, after loading this view, with the current food list. */
    public void showData(List<Food> food) {
        // Update the pie chart data from the food list data
        pieChart.getData().clear();

        // We get a map with all the categories and the sum of its weights
        Map<String, Integer> result = food.stream()
                .collect(Collectors.groupingBy(
                        Food::getCategory,
                        Collectors.summingInt(Food::getWeight)));

        // We add an entry for the pie chart with each category and its sum
        result.forEach((cat, sum) -> pieChart.getData().add(new PieChart.Data(cat, sum)));
    }

    @FXML
    private void back(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(HealthyMenu.class.getResource("main.fxml"));
        Parent view1 = loader.load();
        Scene view1Scene = new Scene(view1);
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.hide();
        stage.setScene(view1Scene);
        stage.show();
    }
}
