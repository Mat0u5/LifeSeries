package net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.wildcard.trivia;

import com.google.gson.*;
import com.google.gson.annotations.JsonAdapter;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class TriviaQuestion {
    private String question;
    private List<String> answers;
    @JsonAdapter(CorrectAnswersAdapter.class)
    private List<Integer> correct_answer_index;
    @Nullable
    private String player; // Optional

    public TriviaQuestion(String question, List<String> answers, int correct_answer_index) {
        this(question, answers, List.of(correct_answer_index), null);
    }

    public TriviaQuestion(String question, List<String> answers, List<Integer> correct_answer_index, @Nullable String player) {
        this.question = question;
        this.answers = answers;
        this.correct_answer_index = correct_answer_index;
        if (this.question != null) {
            this.question = this.question.trim();
        }
        this.player = cleanPlayerName(player);
    }

    public String getQuestion() {
        if (this.question != null) {
            this.question = this.question.trim();
        }
        return question;
    }

    public List<String> getAnswers() {
        return answers;
    }

    public List<Integer> getCorrectAnswers() {
        if (correct_answer_index == null) return List.of(0);
        return correct_answer_index;
    }

    public boolean isCorrectAnswer(int answer) {
        return getCorrectAnswers().contains(answer);
    }

    @Nullable
    public String getPlayer() {
        return cleanPlayerName(player);
    }

    public boolean hasPlayer() {
        return getPlayer() != null;
    }

    public boolean isForPlayer(@Nullable String playerName) {
        String questionPlayer = getPlayer();
        return questionPlayer != null && playerName != null && questionPlayer.equalsIgnoreCase(playerName.trim());
    }

    @Nullable
    private static String cleanPlayerName(@Nullable String player) {
        if (player == null) return null;
        player = player.trim();
        return player.isEmpty() ? null : player;
    }

    public static String joinCorrectAnswerIndexes(List<Integer> indexes) {
        return String.join(",", indexes.stream().map(String::valueOf).toList());
    }

    public static List<Integer> parseCorrectAnswerIndexes(String text) {
        List<Integer> result = new ArrayList<>();
        for (String index : text.split(",")) {
            if (!index.isBlank()) result.add(Integer.parseInt(index.trim()));
        }
        return result;
    }

    private static class CorrectAnswersAdapter implements JsonSerializer<List<Integer>>, JsonDeserializer<List<Integer>> {
        @Override
        public List<Integer> deserialize(JsonElement json, Type type, JsonDeserializationContext context) {
            List<Integer> result = new ArrayList<>();
            if (json.isJsonArray()) {
                for (JsonElement index : json.getAsJsonArray()) result.add(index.getAsInt());
            }
            else {
                result.add(json.getAsInt());
            }
            return result;
        }

        @Override
        public JsonElement serialize(List<Integer> indexes, Type type, JsonSerializationContext context) {
            if (indexes.size() == 1) return new JsonPrimitive(indexes.get(0));
            JsonArray result = new JsonArray();
            for (Integer index : indexes) result.add(index);
            return result;
        }
    }

    public static TriviaQuestion getDefault() {
        return new TriviaQuestion("Something seems to have gone wrong!", List.of("placeholder1","placeholder2","placeholder3","placeholder4"), 0);
    }
}
