package com.example.escapeminesclient.Fragments;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.escapeminesclient.Activities.DashBoard.HomeActivity;
import com.example.escapeminesclient.Activities.GamePage.GameActivity;
import com.example.escapeminesclient.GameLogic.GameView;
import com.example.escapeminesclient.R;

public class GameFragment extends Fragment {

    ImageView resumeBtn, restartBtn, homeBtn;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_game, container, false);

        resumeBtn = view.findViewById(R.id.resume);
        restartBtn = view.findViewById(R.id.restart);
        homeBtn = view.findViewById(R.id.home);

        // Resume button logic
        resumeBtn.setOnClickListener(v -> {
            GameActivity activity = (GameActivity) getActivity();
            if (activity != null) {
                // Remove this fragment
                getParentFragmentManager()
                        .beginTransaction()
                        .remove(GameFragment.this)
                        .commit();
                // Enable controls again
                activity.enableButtons();

            }
        });

        // Restart button logic
        restartBtn.setOnClickListener(v -> {
           resetGame();
        });

        // Home button logic
        homeBtn.setOnClickListener(v -> {
           goToHomeScreen();
        });

        return view;
    }

    public void resetGame() {
        GameActivity activity = (GameActivity) getActivity();
        if (activity != null) {
            activity.resetGameEndedFlag(); // Reset before starting new game
            GameView gameView = activity.findViewById(R.id.gameView);
            if (gameView != null) {
                gameView.resetGame();  // This resets player and gameRunning=0
            }
            activity.enableButtons(); // Optional
        }
        removeFragment();
    }

    private void removeFragment() {
        getParentFragmentManager()
                .beginTransaction()
                .remove(GameFragment.this)
                .commit();
    }

    private void goToHomeScreen() {
        GameActivity activity = (GameActivity) getActivity();
        if (activity != null) {
            activity.updateGameLogEntry(); // ✅ Store endTime and duration before exiting
        }


        activity.updateDuration();

        Intent intent = new Intent(getActivity(), HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        requireActivity().finish();

    }

}
