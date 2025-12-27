package com.example.snake;
import java.util.Random;

public class Apple extends GameEntity {

    public Apple(int x, int y) {
        super(x, y); // קורא לבנאי של האבא ומגדיר את המיקום
    }

    // פונקציה ייחודית רק לתפוח
    public void respawn(int maxX, int maxY) {
        Random random = new Random();
        int x = random.nextInt(maxX);
        int y = random.nextInt(maxY);

        // מעדכן את המיקום שנמצא במחלקת האב
        this.setPosition(x, y);
    }
}
