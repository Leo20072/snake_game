package com.example.snake;
import android.graphics.Point;

// abstract אומר שאי אפשר ליצור סתם "ישות", חייבים ליצור או נחש או תפוח
public abstract class GameEntity {

    protected Point position; // המיקום על הלוח

    public GameEntity(int x, int y) {
        this.position = new Point(x, y);
    }

    public Point getPosition() {
        return position;
    }

    // כל ישות יכולה לקבל מיקום חדש
    public void setPosition(int x, int y) {
        this.position.set(x, y);
    }
}