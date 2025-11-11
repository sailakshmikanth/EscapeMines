package com.example.escapemineslib.ui.fragments;



import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.fragment.app.Fragment;


import com.example.escapemineslib.ui.activities.GameActivity;
import com.example.escapemineslib.view.GameView;
import com.example.escapemineslib.R;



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
                activity.updateGameLogEntry(); // Store endTime, duration, etc. before restarting

                Intent intent = new Intent(activity, GameActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION);

                activity.finish(); // Finish current activity
                activity.overridePendingTransition(0, 0); // Disable animation on finish

                startActivity(intent); // Start new activity
                requireActivity().overridePendingTransition(0, 0); // Disable animation on start

                Log.d("WinFragment", "Next Game clicked - new GameActivity started");
            } else {
                Log.e("WinFragment", "Failed to start next game - activity is null");
            }
        });



        return view;
    }


    private void goToHomeScreen() {
//        Intent intent = new Intent(getActivity(), HomeActivity.class);
//        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
//
//        GameActivity activity = (GameActivity) getActivity();
//        if (activity != null) {
//            activity.updateGameLogEntry(); // ✅ Store endTime and duration before exiting
//        }
//        activity.updateDuration();
//        startActivity(intent);
//        requireActivity().finish();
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