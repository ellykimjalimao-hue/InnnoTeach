package com.example.innoteach;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.innoteach.databinding.FragmentProgressBinding;
import java.util.List;
import java.util.concurrent.Executors;

public class ProgressFragment extends Fragment {
    private FragmentProgressBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProgressBinding.inflate(inflater, container, false);

        binding.progressRoadSigns.setProgress(100);
        binding.progressMotherboard.setProgress(85);

        loadProgress();

        return binding.getRoot();
    }

    private void loadProgress() {
        AppDatabase db = AppDatabase.getDatabase(requireContext());
        Executors.newSingleThreadExecutor().execute(() -> {
            List<QuizResult> results = db.quizDao().getAllResults();
            if (!results.isEmpty()) {
                QuizResult latest = results.get(0);
                String text = "Latest Mock Score: " + latest.score + "/" + latest.total;
                requireActivity().runOnUiThread(() -> binding.tvLastScore.setText(text));
            } else {
                requireActivity().runOnUiThread(() -> binding.tvLastScore.setText("No assessments yet"));
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}