package application;

import javafx.geometry.Insets;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/**
 * The InstructorModerationDashboard class provides a user interface for instructors to moderate
 * content in the system. It allows instructors to:
 * - View and moderate questions, answers, and feedback
 * - Flag inappropriate content
 * - Add coaching notes for users
 */
public class InstructorModerationDashboard extends Stage{
	
	/**
	 * Constructs a new InstructorModerationDashboard with the specified moderation store.
	 * The dashboard includes tabs for moderating questions, answers, and feedback.
	 * 
	 * @param store The moderation store that provides access to content requiring moderation
	 */
	public InstructorModerationDashboard(InstructorModerationStore store) {
		setTitle("Instructor Moderation");
		
		TabPane tabs = new TabPane(
			createTab("Questions", store, InstructorModerationItem.Type.QUESTION),
			createTab("Answers", store, InstructorModerationItem.Type.ANSWER),
			createTab("Feedback", store, InstructorModerationItem.Type.FEEDBACK)
		);
		
		setScene(new Scene(tabs, 700, 500));
	}
	
	/**
	 * Creates a tab for moderating a specific type of content.
	 * Each tab includes:
	 * - A table showing the content items
	 * - Columns for author, text, flag status, and instructor notes
	 * - Buttons for flagging content and adding notes
	 * 
	 * @param title The title of the tab
	 * @param store The moderation store for accessing content
	 * @param type The type of content to moderate (QUESTION, ANSWER, or FEEDBACK)
	 * @return A Tab containing the moderation interface
	 */
	private Tab createTab(String title, InstructorModerationStore store, InstructorModerationItem.Type type) {
		TableView<InstructorModerationItem> table = new TableView<>();
		table.setItems(FXCollections.observableArrayList(store.fetchAll(type)));
		
		TableColumn<InstructorModerationItem, String> authorCol = new TableColumn<>("Author");
		authorCol.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getText()));
		
		TableColumn<InstructorModerationItem, String> textCol = new TableColumn<>("Text");
		textCol.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getText()));
		
		TableColumn<InstructorModerationItem, Boolean> flagCol = new TableColumn<>("Flagged");
		flagCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().isFlagged()));
		
		TableColumn<InstructorModerationItem, String> noteCol = new TableColumn<>("Notes");
		noteCol.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getInstructorNote()));
		
		table.getColumns().addAll(authorCol, textCol, flagCol, noteCol);
		
		Button flagBtn = new Button("Flag");
		flagBtn.setOnAction(e -> {
			InstructorModerationItem sel = table.getSelectionModel().getSelectedItem();
			if (sel != null) {
				store.flagItem(sel);
				table.refresh();
			}
		});
		
		Button noteBtn = new Button("Add Note");
		noteBtn.setOnAction(e -> {
			InstructorModerationItem sel = table.getSelectionModel().getSelectedItem();
			if (sel != null) {
				TextInputDialog dlg = new TextInputDialog(sel.getInstructorNote());
				dlg.setHeaderText("Add coaching note");
				dlg.showAndWait().ifPresent(n -> {
					store.addNote(sel, n);
					table.refresh();
				});
			}
		});
		
		HBox buttons = new HBox(10, flagBtn, noteBtn);
		VBox layout = new VBox(10, table, buttons);
		layout.setPadding(new Insets(10));
		
		return new Tab(title, layout);
	}
}
