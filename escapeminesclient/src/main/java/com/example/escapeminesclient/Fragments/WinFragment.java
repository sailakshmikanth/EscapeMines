package com.example.escapeminesclient.Fragments;

import android.annotation.SuppressLint;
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


public class WinFragment extends Fragment {


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view =  inflater.inflate(R.layout.fragment_win, container, false);
        ImageView nextGameBtn,restartBtn,homeBtn;

        nextGameBtn = view.findViewById(R.id.nextGame);
        restartBtn = view.findViewById(R.id.restart);
        homeBtn = view.findViewById(R.id.home);

        // Home functionality
        homeBtn.setOnClickListener(v -> {
            Log.d("WinFragment", "Home button clicked.");
            goToHomeScreen();
        });


        // Restart functionality
        restartBtn.setOnClickListener(v -> {
            Log.d("WinFragment", "Restart button clicked.");
            resetGame();
        });

        nextGameBtn.setOnClickListener(v -> {
            GameActivity activity = (GameActivity) getActivity();
            if (activity != null) {
                activity.enableButtons();
                newGamw();

                Log.d("WinFragment", "Resume button clicked - game should continue.");
            } else {
                Log.e("WinFragment", "Failed to resume - activity is null");
            }

            removeFragment();
        });


        return view;
    }

    private void newGamw() {
        GameActivity activity = (GameActivity) getActivity();
        if (activity != null) {
            activity.resetGameEndedFlag(); // Reset before starting new game
            GameView gameView = activity.findViewById(R.id.gameView);
            if (gameView != null) {
                gameView.newGame();  // Call the GameView's newGame method
            }
            activity.enableButtons(); // Optional: re-enable movement buttons
        }
        removeFragment();
    }

    private void goToHomeScreen() {
        Intent intent = new Intent(getActivity(), HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);

        GameActivity activity = (GameActivity) getActivity();
        if (activity != null) {
            activity.updateGameLogEntry(); // ✅ Store endTime and duration before exiting
        }
        activity.updateDuration();
        startActivity(intent);
        requireActivity().finish();
    }

    private void resetGame() {
        GameActivity activity = (GameActivity) getActivity();
        if (activity != null) {
            activity.resetGameEndedFlag(); // Reset before starting new game
            GameView gameView = activity.findViewById(R.id.gameView);
            if (gameView != null) {
                gameView.resetGame();  // Call the GameView's reset method
            }
            activity.enableButtons(); // Optional: re-enable movement buttons
        }
        removeFragment(); // Dismiss the fragment after resetting
    }

    private void removeFragment() {
        getParentFragmentManager()
                .beginTransaction()
                .remove(WinFragment.this)
                .commit();
    }

}