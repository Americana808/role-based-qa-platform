package application;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Questions {
    private List<Question> questions;

    public Questions() {
        this.questions = new ArrayList<>();
    }

    public void addQuestion(Question question) {
        this.questions.add(question);
    }

    public void deleteQuestion(Question question) {
        questions.remove(question);
    }

    public List<Question> getQuestions() {
        return new ArrayList<>(questions);
    }

    public List<Question> getQuestionsByTag(String query) {
        return questions.stream()
                .filter(q -> q.getText().toLowerCase().contains(query.toLowerCase()))
                .collect(Collectors.toList());
    }
}
