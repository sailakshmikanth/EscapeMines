package com.example.escapeminesclient.Fragments;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import com.example.escapeminesclient.Activities.DashBoard.HomeActivity;
import com.example.escapeminesclient.Activities.GamePage.GameActivity;
import com.example.escapeminesclient.GameLogic.GameView;
import com.example.escapeminesclient.R;


public class OutFragment extends Fragment {

    ImageView restartBtn,homeBtn;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view =  inflater.inflate(R.layout.fragment_out, container, false);
        restartBtn = view.findViewById(R.id.restart);
        homeBtn = view.findViewById(R.id.home);

        // Restart functionality
        restartBtn.setOnClickListener(v -> {

            Log.d("OutFragment", "Restart button clicked.");

            resetGame();
        });

        // Home functionality
        homeBtn.setOnClickListener(v -> {

            Log.d("OutFragment", "Home button clicked.");
            GameActivity activity = (GameActivity) getActivity();
            if (activity != null) {
                activity.updateGameLogEntry(); // ✅ Store endTime and duration before exiting
            }
            activity.updateDuration();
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
                .remove(OutFragment.this)
                .commit();
    }

    private void goToHomeScreen() {
        Intent intent = new Intent(getActivity(), HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        requireActivity().finish();
    }


}