package application;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import databasePart1.DatabaseHelper;

public class ForumPage {
    private Questions questionList = new Questions(); 
    private ObservableList<Question> observableQuestions = FXCollections.observableArrayList();
    private User currentuser;
    private Answers answerList = new Answers();
    private ObservableList<Answer> observableAnswers = FXCollections.observableArrayList();
    private final DatabaseHelper databaseHelper;

    // Sample data arrays
    private static final List<String> USERS = Arrays.asList("Rampage", "Planter Peanut", "Marco", "Mr. Krabs", "Eve");
    private static final List<String> SAMPLE_QUESTIONS = Arrays.asList(
        "When is the asteroid hitting us?",
        "When is finals week?",
        "Could a woodchuck chuck wood?"
    );
    private static final List<String> SAMPLE_ANSWERS = Arrays.asList(
        "There isn't an answer.",
        "Try somewhere else.",
        "No I don't think I'll answer.",
        "I'm tired of these questions.",
        "This forum is filled with bots."
    );
    
    // Sample review texts for preprogramming reviews into answers.
    private static final List<String> SAMPLE_REVIEWS = Arrays.asList(
        "Great answer!", "Needs more detail.", "I disagree.", "Very helpful."
    );

    public ForumPage(User user, DatabaseHelper databaseHelper) {
        this.currentuser = user;
        this.databaseHelper = databaseHelper;
        generateSampleData();
    }
    
    public Questions getQuestionList() {
        return questionList;
    }
    
    public Answers getAnswerList() {
        return answerList;
    }
    
    // Generate sample questions, answers, and preprogram some reviews.
    private void generateSampleData() {
        Random random = new Random();

        for (int i = 0; i < SAMPLE_QUESTIONS.size(); i++) {
            String questionText = SAMPLE_QUESTIONS.get(i);
            String author = USERS.get(random.nextInt(USERS.size()));
            Question question = new Question(questionText, author);
            questionList.addQuestion(question);

            int numAnswers = random.nextInt(3) + 1; // 1 to 3 answers per question
            for (int j = 0; j < numAnswers; j++) {
                String answerText = SAMPLE_ANSWERS.get(random.nextInt(SAMPLE_ANSWERS.size()));
                String answerAuthor = USERS.get(random.nextInt(USERS.size()));
                Answer answer = new Answer(answerList.getAllAnswers().size() + 1, question.getId(), answerText, answerAuthor);
                
                // Preprogram reviews: add one or two reviews randomly.
                if (random.nextBoolean()) {
                    int reviewId = 1;
                    String reviewText = SAMPLE_REVIEWS.get(random.nextInt(SAMPLE_REVIEWS.size()));
                    int initialRating = random.nextInt(5); // rating between 0 and 4
                    answer.addReview(new Review(reviewId, reviewText, initialRating));
                }
                if (random.nextBoolean()) {
                    int reviewId = answer.getReviews().size() + 1;
                    String reviewText = SAMPLE_REVIEWS.get(random.nextInt(SAMPLE_REVIEWS.size()));
                    int initialRating = random.nextInt(5);
                    answer.addReview(new Review(reviewId, reviewText, initialRating));
                }
                answerList.addAnswer(answer);
            }
        }
        observableQuestions.setAll(questionList.getQuestions());
    }
    
    public void show(Stage primaryStage) {
        VBox layout = new VBox();
        layout.setStyle("-fx-alignment: center; -fx-padding: 20;");

        Label userLabel = new Label("Forum Page!");
        userLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        // Question submission controls
        TextField questionField = new TextField();
        questionField.setPromptText("Enter your question here");
        questionField.setMaxWidth(250);
        Button submitQuestionButton = new Button("Submit");

        // List of questions
        ListView<Question> questionListView = new ListView<>(observableQuestions);

        // Controls for updating/deleting questions (omitted for brevity)
        TextField updateField = new TextField();
        updateField.setPromptText("Edit questions here");
        updateField.setMaxWidth(250);
        updateField.setVisible(false);
        Button updateButton = new Button("Update Question");
        updateButton.setVisible(false);
        Button deleteButton = new Button("Delete");
        deleteButton.setDisable(true);

        // Answer submission controls
        TextField answerField = new TextField();
        answerField.setPromptText("Enter your answer here");
        answerField.setMaxWidth(250);
        Button submitAnswerButton = new Button("Submit Answer");

        // List of answers
        ListView<Answer> answerListView = new ListView<>(observableAnswers);

        // Controls for updating/deleting answers (omitted for brevity)
        TextField updateAnswerField = new TextField();
        updateAnswerField.setPromptText("Edit your answer here");
        updateAnswerField.setMaxWidth(250);
        updateAnswerField.setVisible(false);
        Button updateAnswerButton = new Button("Update Answer");
        updateAnswerButton.setVisible(false);
        Button deleteAnswerButton = new Button("Delete Answer");
        deleteAnswerButton.setDisable(true);

        // ----- NEW: Review submission controls (only for reviewers) -----
        TextField reviewField = new TextField();
        reviewField.setPromptText("Enter your review for the selected answer");
        reviewField.setMaxWidth(250);
        reviewField.setVisible(false);
        Button submitReviewButton = new Button("Submit Review");
        submitReviewButton.setVisible(false);
        // ---------------------------------------------------------------

        // ----- NEW: "View Reviews" button (always visible for all users) -----
        Button viewReviewsButton = new Button("View Reviews");
        // ---------------------------------------------------------------------

        // Search and back controls (unchanged)
        TextField searchfield = new TextField();
        searchfield.setPromptText("Search");
        searchfield.setMaxWidth(250);
        Button searchButton = new Button("Search");

        Button backButton = new Button("Back");
        backButton.setOnAction(e -> {
            String role = currentuser.getRole();
            switch (role.toLowerCase()) {
                case "student":
                    StudentHomePage studentHomePage = new StudentHomePage(databaseHelper);
                    studentHomePage.setUser(currentuser);
                    studentHomePage.show(primaryStage);
                    break;
                case "staff":
                    StaffHomePage staffHomePage = new StaffHomePage(databaseHelper, currentuser);
                    staffHomePage.show(primaryStage);
                    break;
                case "instructor":
                    InstructorHomePage instructorHomePage = new InstructorHomePage();
                    instructorHomePage.InstructorPage(databaseHelper, currentuser);
                    instructorHomePage.show(primaryStage);
                    break;
                case "reviewer":
                    ReviewerHomePage reviewerHomePage = new ReviewerHomePage(databaseHelper, currentuser);
                    reviewerHomePage.show(primaryStage);
                    break;
                default:
                    showAlert("Unknown role: " + role);
                    break;
            }
        });

        // ----- Event Handlers -----
        // Submit Question
        submitQuestionButton.setOnAction(a -> {
            String questionText = questionField.getText().trim();
            if (questionText.isEmpty()) {
                showAlert("Question cannot be empty.");
                return;
            }
            Question newQuestion = new Question(questionText, currentuser.getUserName());
            questionList.addQuestion(newQuestion);
            observableQuestions.setAll(questionList.getQuestions());
            questionField.clear();
        });

        // Submit Answer
        submitAnswerButton.setOnAction(a -> {
            Question selectedQuestion = questionListView.getSelectionModel().getSelectedItem();
            if (selectedQuestion == null) {
                showAlert("Please select a question to answer.");
                return;
            }
            String answerText = answerField.getText().trim();
            if (answerText.isEmpty()) {
                showAlert("Answer cannot be empty.");
                return;
            }
            Answer newAnswer = new Answer(answerList.getAllAnswers().size() + 1, 
                                          selectedQuestion.getId(), 
                                          answerText, 
                                          currentuser.getUserName());
            answerList.addAnswer(newAnswer);
            observableAnswers.setAll(answerList.getAnswersForQuestion(selectedQuestion.getId()));
            answerField.clear();
        });

        // ----- NEW: Submit Review (only visible to reviewers) -----
        submitReviewButton.setOnAction(e -> {
            Answer selectedAnswer = answerListView.getSelectionModel().getSelectedItem();
            if (selectedAnswer == null) {
                showAlert("Please select an answer to review.");
                return;
            }
            String reviewText = reviewField.getText().trim();
            if (reviewText.isEmpty()) {
                showAlert("Review cannot be empty.");
                return;
            }
            int reviewId = selectedAnswer.getReviews().size() + 1;
            Review newReview = new Review(reviewId, reviewText, 0);
            selectedAnswer.addReview(newReview);
            reviewField.clear();
            showAlert("Review submitted successfully.");
            // (Optional) Persist the review using a DatabaseHelper method if needed.
        });

        // ----- NEW: View Reviews (available to all users) -----
        viewReviewsButton.setOnAction(e -> {
            Answer selectedAnswer = answerListView.getSelectionModel().getSelectedItem();
            if (selectedAnswer == null) {
                showAlert("Please select an answer to view reviews.");
                return;
            }
            showReviewsWindow(selectedAnswer);
        });

        // When an answer is selected, show review submission controls only if the user is a reviewer.
        answerListView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                if (databaseHelper.getUserRole(currentuser.getUserName()).equalsIgnoreCase("reviewer")) {
                    reviewField.setVisible(true);
                    submitReviewButton.setVisible(true);
                } else {
                    reviewField.setVisible(false);
                    submitReviewButton.setVisible(false);
                }
            } else {
                reviewField.setVisible(false);
                submitReviewButton.setVisible(false);
            }
        });

        // When a question is selected, update the answers list and hide review submission controls.
        questionListView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                observableAnswers.setAll(answerList.getAnswersForQuestion(newSelection.getId()));
                reviewField.setVisible(false);
                submitReviewButton.setVisible(false);
            }
        });

        layout.getChildren().addAll(
            userLabel, 
            questionField, submitQuestionButton, 
            questionListView,
            updateField, updateButton, deleteButton, 
            answerField, submitAnswerButton, 
            answerListView,
            updateAnswerField, updateAnswerButton, deleteAnswerButton,
            // Add review controls for submission (only visible for reviewers)
            reviewField, submitReviewButton,
            // Always add the "View Reviews" button so everyone can see reviews
            viewReviewsButton,
            searchfield, searchButton,
            backButton
        );

        Scene forumScene = new Scene(layout, 800, 800);
        primaryStage.setScene(forumScene);
        primaryStage.setTitle("Forum Page");
        primaryStage.show();
    }
    
    // ----- NEW: Method to show reviews in a new window with upvote/downvote controls -----
    private void showReviewsWindow(Answer selectedAnswer) {
        Stage reviewStage = new Stage();
        VBox layout = new VBox(10);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center;");

        Label header = new Label("Reviews for Answer ID: " + selectedAnswer.getId());
        header.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        layout.getChildren().add(header);

        // For each review, display its details with Upvote and Downvote buttons.
        for (Review review : selectedAnswer.getReviews()) {
            HBox reviewItem = new HBox(10);
            reviewItem.setStyle("-fx-alignment: center-left;");

            Label reviewLabel = new Label("Review ID: " + review.getId() +
                                          "\nText: " + review.getText() +
                                          "\nRating: " + review.getFeedbackCount());
            Button upvoteButton = new Button("Upvote");
            Button downvoteButton = new Button("Downvote");

            upvoteButton.setOnAction(e -> {
                review.addFeedback();
                reviewLabel.setText("Review ID: " + review.getId() +
                                    "\nText: " + review.getText() +
                                    "\nRating: " + review.getFeedbackCount());
            });
            downvoteButton.setOnAction(e -> {
                review.removeFeedback();
                reviewLabel.setText("Review ID: " + review.getId() +
                                    "\nText: " + review.getText() +
                                    "\nRating: " + review.getFeedbackCount());
            });

            reviewItem.getChildren().addAll(reviewLabel, upvoteButton, downvoteButton);
            layout.getChildren().add(reviewItem);
        }

        Scene scene = new Scene(layout, 400, 300);
        reviewStage.setScene(scene);
        reviewStage.setTitle("Reviews for Answer " + selectedAnswer.getId());
        reviewStage.show();
    }
    
    // Utility method to show alerts
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.setTitle("Notification");
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
