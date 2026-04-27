package com.example.innoteach;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.innoteach.databinding.FragmentQuizBinding;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class QuizFragment extends Fragment {
    private FragmentQuizBinding binding;
    private int currentQuestion = 0;
    private int score = 0;

    private final List<Question> questions = new ArrayList<>();

    public static class Question {
        String text;
        int imageRes;
        List<String> options;
        int correct;

        public Question(String text, int imageRes, List<String> options, int correct) {
            this.text = text;
            this.imageRes = imageRes;
            this.options = options;
            this.correct = correct;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentQuizBinding.inflate(inflater, container, false);

        // Using built-in Android icons (no need to add images yet)
        questions.add(new Question("What does this road sign mean?", android.R.drawable.ic_menu_directions,
                java.util.Arrays.asList("No U-turn", "Stop", "Yield", "Pedestrian"), 0));
        questions.add(new Question("Which component is shown?", android.R.drawable.ic_menu_manage,
                java.util.Arrays.asList("CPU", "RAM", "Motherboard", "GPU"), 2));
        questions.add(new Question("Best napkin folding style?", android.R.drawable.ic_menu_gallery,
                java.util.Arrays.asList("Bishop's Hat", "Fan", "Rose", "Pyramid"), 0));

        showQuestion();

        binding.btnNext.setOnClickListener(v -> {
            int selectedId = binding.rgOptions.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Toast.makeText(requireContext(), "Please select an answer", Toast.LENGTH_SHORT).show();
                return;
            }
            RadioButton selected = binding.rgOptions.findViewById(selectedId);
            int chosen = binding.rgOptions.indexOfChild(selected);
            if (chosen == questions.get(currentQuestion).correct) score++;

            currentQuestion++;
            if (currentQuestion < questions.size()) {
                showQuestion();
            } else {
                saveResult();
                Toast.makeText(requireContext(), "🎉 Mock Assessment Finished! Score: " + score + "/" + questions.size(), Toast.LENGTH_LONG).show();
                currentQuestion = 0;
                score = 0;
                showQuestion();
            }
        });

        return binding.getRoot();
    }

    private void showQuestion() {
        Question q = questions.get(currentQuestion);
        binding.tvQuestion.setText((currentQuestion + 1) + ". " + q.text);
        binding.imgQuestion.setImageResource(q.imageRes);
        binding.rgOptions.removeAllViews();
        for (String opt : q.options) {
            RadioButton rb = new RadioButton(requireContext());
            rb.setText(opt);
            binding.rgOptions.addView(rb);
        }
    }

    private void saveResult() {
        AppDatabase db = AppDatabase.getDatabase(requireContext());
        Executors.newSingleThreadExecutor().execute(() -> {
            db.quizDao().insert(new QuizResult("Mixed Mock Test", score, questions.size()));
            db.progressDao().insert(new ProgressEntity("Road Signs", 100));
            db.progressDao().insert(new ProgressEntity("Motherboard Components", 85));
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}