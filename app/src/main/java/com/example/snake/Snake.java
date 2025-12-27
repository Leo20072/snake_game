package com.example.snake;
import android.graphics.Point;
import java.util.ArrayList;

public class Snake extends GameEntity {

    // לנחש יש תכונות נוספות שאין לתפוח
    private ArrayList<Point> body;
    private String direction;
    private boolean moveToGrow;

    public Snake(int startX, int startY) {
        super(startX, startY); // מגדיר את הראש דרך האבא

        body = new ArrayList<>();
        body.add(this.position); // הראש הוא המיקום של הישות
        body.add(new Point(startX, startY + 1));
        body.add(new Point(startX, startY + 2));

        direction = "up";
        moveToGrow = false;
    }

    public void move() {
        // שומרים את מיקום הראש הנוכחי
        Point head = body.get(0);
        Point newHead = new Point(head.x, head.y);

        switch (direction) {
            case "up": newHead.y--; break;
            case "down": newHead.y++; break;
            case "left": newHead.x--; break;
            case "right": newHead.x++; break;
        }

        // עדכון המיקום במחלקת האב
        this.position = newHead;

        // עדכון הרשימה (הגוף)
        body.add(0, newHead);

        if (!moveToGrow) {
            body.remove(body.size() - 1);
        } else {
            moveToGrow = false;
        }
    }

    public void eat() {
        moveToGrow = true;
    }

    public ArrayList<Point> getBody() {
        return body;
    }

    // בנחש המיקום הראשי הוא הראש
    @Override
    public Point getPosition() {
        return body.get(0);
    }

    public void setDirection(String newDirection) {
        if (direction.equals("up") && newDirection.equals("down")) return;
        if (direction.equals("down") && newDirection.equals("up")) return;
        if (direction.equals("left") && newDirection.equals("right")) return;
        if (direction.equals("right") && newDirection.equals("left")) return;

        this.direction = newDirection;
    }

    public String getDirection() {
        return direction;
    }
}