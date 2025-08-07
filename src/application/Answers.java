package application;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Answers {
    private List<Answer> answers;

    public Answers() {
        this.answers = new ArrayList<>();
    }

    public void addAnswer(Answer answer) {
        this.answers.add(answer);
    }
    public List<Answer> getAllAnswers() {
        return new ArrayList<>(this.answers);
    }

    public List<Answer> getAnswersForQuestion(int questionId) {
        return answers.stream()
                .filter(answer -> answer.getQuestionId() == questionId)
                .collect(Collectors.toList());
    }

    public void deleteAnswer(Answer answer) {
        answers.remove(answer);
    }

    public void updateAnswer(Answer answer, String newText) {
        answer.setText(newText);
    }
    
    public void markAsAccepted(int answerId) {
    	for (Answer answer : answers) {
    		if (answer.getId() == answerId) {
    			answer.setAccepted(true);
    			break;
    		}
    	}
    }
}
