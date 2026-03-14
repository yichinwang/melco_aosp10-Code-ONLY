/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.graphics;

/**
 * Mock of Binder class from android.util SDK
 */
public class Point {

    int Y_position = 0;
    int X_position = 0;

    public Point(int Y_position, int X_position) {
        this.Y_position = Y_position;
        this.X_position = X_position;
    }
}
