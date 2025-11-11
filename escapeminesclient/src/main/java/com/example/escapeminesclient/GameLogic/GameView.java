package com.example.escapeminesclient.GameLogic;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Point;
import android.os.Handler;
import android.util.AttributeSet;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.escapeminesclient.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameView extends View {

    private int NUM_ROWS;
    private int NUM_COLS;
    private int cellSize = 100;

    private Paint paint = new Paint();
    private Bitmap mineBitmap;
    private Bitmap playerBitmap;
    private Context context;

    private Point player;
    private List<Point> mines = new ArrayList<>();
    int gameRunning=0;

    // Movement & speed handling
    private int moveDx = 0, moveDy = 0;
    private int moveDelay = 300;
    private Handler handler = new Handler();
    private Runnable moveRunnable;
    private boolean isMoving = false;
    // Add these to the class
    private float animatedX = 0;
    private float animatedY = 0;

    private GameEventListener listener;


    public interface GameEventListener {
        void onGameOver();
        void onGameWin();
    }

    public void setGameEventListener(GameEventListener listener) {
        this.listener = listener;
    }

    public GameView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        this.context = context;

        playerBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.person);
        mineBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.mine);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);

        NUM_COLS = w / cellSize;
        NUM_ROWS = h / cellSize;

        player = new Point(0, NUM_ROWS - 1);

        generateMines((int)(Math.random() * 26) + 10);
    }

    public void generateMines(int count) {
        Random rand = new Random();
        mines.clear();
        while (mines.size() < count) {
            Point mine = new Point(rand.nextInt(NUM_COLS), rand.nextInt(NUM_ROWS));
            if (!mine.equals(player) && !mines.contains(mine)) {
                mines.add(mine);
            }
        }
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        paint.setColor(Color.GRAY);
        for (int i = 0; i <= NUM_ROWS; i++) {
            canvas.drawLine(0, i * cellSize, getWidth(), i * cellSize, paint);
        }
        for (int i = 0; i <= NUM_COLS; i++) {
            canvas.drawLine(i * cellSize, 0, i * cellSize, cellSize * NUM_ROWS, paint);
        }

        for (Point mine : mines) {
            canvas.drawBitmap(Bitmap.createScaledBitmap(mineBitmap, cellSize, cellSize, false),
                    mine.x * cellSize, mine.y * cellSize, null);
        }

        if (player != null) {
            canvas.drawBitmap(Bitmap.createScaledBitmap(playerBitmap, cellSize, cellSize, false),
                    player.x * cellSize, player.y * cellSize, null);
        }
    }

    public void resetGame() {
        player.set(0, NUM_ROWS - 1);
        gameRunning = 0;  // Reset game state here!
        moveDelay = 1;
        invalidate();
    }
    public  void newGame(){
        resetGame();
        generateMines((int)(Math.random() * 26) + 10);
    }

    public void movePlayer(int dx, int dy) {
        final int newX = player.x + dx;
        final int newY = player.y + dy;

        if (newX >= 0 && newX < NUM_COLS && newY >= 0 && newY < NUM_ROWS) {
            final int oldX = player.x;
            final int oldY = player.y;

            ObjectAnimator animX = ObjectAnimator.ofFloat(this, "animatedX", oldX * cellSize, newX * cellSize);
            ObjectAnimator animY = ObjectAnimator.ofFloat(this, "animatedY", oldY * cellSize, newY * cellSize);

            animX.setDuration(200);
            animY.setDuration(200);

            animY.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(android.animation.Animator animation) {
                    player.set(newX, newY);

                    for (Point mine : mines) {
                        if (mine.equals(player)) {
                            gameRunning = -1;
                            stopMoving();
                            if (listener != null) {
                                listener.onGameOver();
                                return ;
                            }
                        }
                    }

                    if (player.y == 0) {
                        gameRunning = 1;
                        stopMoving();
                        if (listener != null) {
                            listener.onGameWin();
                        }
                    }
                }
            });

            animX.start();
            animY.start();
        }
    }

    public void setAnimatedX(float x) {
        this.animatedX = x;
        invalidate();
    }

    public void setAnimatedY(float y) {
        this.animatedY = y;
        invalidate();
    }



    public void startMoving(int dx, int dy, int delay) {
        moveDx = dx;
        moveDy = dy;
        moveDelay = delay;

        if (isMoving) stopMoving(); // clear previous

        isMoving = true;

        moveRunnable = new Runnable() {
            @Override
            public void run() {
                movePlayer(moveDx, moveDy);
                if (isMoving) {
                    handler.postDelayed(this, moveDelay);
                }
            }
        };

        handler.post(moveRunnable);
    }

    public void stopMoving() {
        isMoving = false;
        handler.removeCallbacks(moveRunnable);
    }

    public int gameRunning() {
        return  gameRunning;
    }
}
