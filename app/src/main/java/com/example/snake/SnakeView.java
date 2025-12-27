package com.example.snake;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Point;
import android.os.Handler;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;

public class SnakeView extends View {

    private final int COLS = 12;
    private final int ROWS = 22;
    private int tileSize;

    private Snake snake;
    private Apple apple;

    private Paint lightGreenPaint;
    private Paint darkGreenPaint;
    private Paint snakeBodyPaint;
    private Paint textPaint;

    private Bitmap headBitmap;
    private Bitmap appleBitmap;

    private boolean isGameOver = false;
    private Handler handler = new Handler();
    private Runnable runnable = new Runnable() {
        @Override
        public void run() {
            update();
            invalidate();
        }
    };

    public SnakeView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private int spToPx(float sp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP,
                sp,
                getResources().getDisplayMetrics()
        );
    }

    private void init(Context context) {
        lightGreenPaint = new Paint();
        lightGreenPaint.setColor(Color.parseColor("#A2D149"));

        darkGreenPaint = new Paint();
        darkGreenPaint.setColor(Color.parseColor("#AAD751"));

        snakeBodyPaint = new Paint();
        // צבע התואם לראש הירוק
        snakeBodyPaint.setColor(Color.parseColor("#009688"));
        // הוספת Anti-alias כדי שהעיגולים ייראו חלקים ולא מפוקסלים בקצוות
        snakeBodyPaint.setAntiAlias(true);

        textPaint = new Paint();
        textPaint.setColor(Color.RED);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);
        textPaint.setTextSize(spToPx(50));

        try {
            headBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.snake_head);
            appleBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.apple);
        } catch (Exception e) {
            e.printStackTrace();
        }

        startNewGame();
    }

    private void startNewGame() {
        isGameOver = false;
        snake = new Snake(COLS / 2, ROWS / 2);
        apple = new Apple(3, 3);

        handler.removeCallbacks(runnable);
        handler.postDelayed(runnable, 200);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        tileSize = w / COLS;

        if (headBitmap != null) {
            headBitmap = Bitmap.createScaledBitmap(headBitmap, tileSize, tileSize, true);
        }
        if (appleBitmap != null) {
            appleBitmap = Bitmap.createScaledBitmap(appleBitmap, tileSize, tileSize, true);
        }
    }

    private void update() {
        if (isGameOver) return;

        snake.move();

        Point head = snake.getPosition();

        if (head.x < 0 || head.y < 0 || head.x >= COLS || head.y >= ROWS) {
            isGameOver = true;
            return;
        }

        ArrayList<Point> body = snake.getBody();
        for (int i = 1; i < body.size(); i++) {
            if (head.equals(body.get(i).x, body.get(i).y)) {
                isGameOver = true;
                return;
            }
        }

        Point applePos = apple.getPosition();
        if (head.equals(applePos.x, applePos.y)) {
            snake.eat();
            apple.respawn(COLS, ROWS);
        }

        handler.postDelayed(runnable, 200);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        drawBackground(canvas);

        Point applePos = apple.getPosition();
        if (appleBitmap != null) {
            canvas.drawBitmap(appleBitmap, applePos.x * tileSize, applePos.y * tileSize, null);
        } else {
            Paint p = new Paint(); p.setColor(Color.RED); p.setAntiAlias(true);
            canvas.drawCircle((applePos.x + 0.5f)*tileSize, (applePos.y + 0.5f)*tileSize, tileSize/2.5f, p);
        }

        ArrayList<Point> body = snake.getBody();
        for (int i = 0; i < body.size(); i++) {
            Point part = body.get(i);
            if (i == 0 && headBitmap != null) {
                drawRotatedHead(canvas, part.x * tileSize, part.y * tileSize);
            } else {
                // --- השינוי כאן ---
                // במקום לצייר מלבן, אנו מחשבים את המרכז ומציירים עיגול
                float cx = (part.x + 0.5f) * tileSize; // מרכז ה-X של המשבצת
                float cy = (part.y + 0.5f) * tileSize; // מרכז ה-Y של המשבצת
                float radius = tileSize / 2f; // הרדיוס הוא חצי מגודל המשבצת

                canvas.drawCircle(cx, cy, radius, snakeBodyPaint);
            }
        }

        if (isGameOver) {
            canvas.drawColor(Color.argb(150, 0, 0, 0));
            canvas.drawText("Game Over", getWidth() / 2f, getHeight() / 2f, textPaint);
            Paint subTextPaint = new Paint(textPaint);
            subTextPaint.setTextSize(spToPx(24));
            subTextPaint.setColor(Color.WHITE);
            canvas.drawText("Tap to Restart", getWidth() / 2f, getHeight() / 2f + spToPx(60), subTextPaint);
        }
    }

    private void drawRotatedHead(Canvas canvas, float x, float y) {
        Matrix matrix = new Matrix();
        matrix.postTranslate(x, y);

        float degrees = 0;
        // וודא שהוספת את הפונקציה getDirection() למחלקה Snake.java
        switch (snake.getDirection()) {
            case "up": degrees = 0; break;
            case "right": degrees = 90; break;
            case "down": degrees = 180; break;
            case "left": degrees = 270; break;
        }
        matrix.postRotate(degrees, x + tileSize / 2f, y + tileSize / 2f);
        canvas.drawBitmap(headBitmap, matrix, null);
    }

    private void drawBackground(Canvas canvas) {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                Paint p = ((row + col) % 2 == 0) ? lightGreenPaint : darkGreenPaint;
                canvas.drawRect(col*tileSize, row*tileSize, (col+1)*tileSize, (row+1)*tileSize, p);
            }
        }
    }

    private float dX, dY;
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                if (isGameOver) {
                    startNewGame();
                } else {
                    dX = event.getX();
                    dY = event.getY();
                }
                return true;
            case MotionEvent.ACTION_UP:
                if (isGameOver) return true;
                float diffX = event.getX() - dX;
                float diffY = event.getY() - dY;

                if (Math.abs(diffX) > Math.abs(diffY)) {
                    if (Math.abs(diffX) > 10) {
                        if (diffX > 0) snake.setDirection("right");
                        else snake.setDirection("left");
                    }
                } else {
                    if (Math.abs(diffY) > 10) {
                        if (diffY > 0) snake.setDirection("down");
                        else snake.setDirection("up");
                    }
                }
                return true;
        }
        return super.onTouchEvent(event);
    }
}