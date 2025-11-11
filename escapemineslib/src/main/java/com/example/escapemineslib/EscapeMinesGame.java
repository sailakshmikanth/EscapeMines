package com.example.escapemineslib;

import android.content.Context;
import android.content.Intent;

import com.example.escapemineslib.ui.activities.GameActivity;

public class EscapeMinesGame {
    public static void startGame(Context context) {
        Intent intent = new Intent(context, GameActivity.class);
        context.startActivity(intent);
    }
}
