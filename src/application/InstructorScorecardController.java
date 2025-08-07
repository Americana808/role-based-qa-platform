package application;

import javafx.collections.*;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.converter.DoubleStringConverter;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.ReadOnlyObjectWrapper;

/**
 * The InstructorScorecardController class provides a user interface for instructors
 * to manage reviewer scorecard parameters. It allows instructors to:
 * - View current scoring parameters
 * - Edit parameter values
 * - Save parameter changes
 */
public class InstructorScorecardController {
    /**
     * Shows the scorecard settings interface in a new window.
     * The interface includes:
     * - A table showing parameter names and values
     * - The ability to edit parameter values
     * - A save button to persist changes
     */
    public static void show() {
        InstructorScorecardService service = new InstructorScorecardService();
        ObservableList<ScorecardParameter> params = FXCollections.observableArrayList(
            service.loadParameters()
        );

        TableView<ScorecardParameter> table = new TableView<>(params);
        table.setEditable(true);

        TableColumn<ScorecardParameter, String> keyCol = new TableColumn<>("Parameter");
        keyCol.setCellValueFactory(c ->
            new ReadOnlyStringWrapper(c.getValue().getKey())
        );

        TableColumn<ScorecardParameter, Double> valueCol = new TableColumn<>("Value");
        valueCol.setCellValueFactory(c ->
            new ReadOnlyObjectWrapper<>(c.getValue().getValue())
        );
        valueCol.setCellFactory(TextFieldTableCell.forTableColumn(new DoubleStringConverter()));
        valueCol.setOnEditCommit(evt -> {
            ScorecardParameter p = evt.getRowValue();
            p.setValue(evt.getNewValue());
            table.refresh();
        });

        table.getColumns().addAll(keyCol, valueCol);

        Button saveBtn = new Button("Save");
        saveBtn.setOnAction(e -> {
            service.saveParameters(params);
            new Alert(Alert.AlertType.INFORMATION, "Parameters saved").showAndWait();
        });

        VBox root = new VBox(10, table, saveBtn);
        root.setPadding(new Insets(10));

        Stage stage = new Stage();
        stage.setScene(new Scene(root, 600, 400));
        stage.setTitle("Scorecard Settings");
        stage.show();
    }
}