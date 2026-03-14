/**
 * @file       Default.java
 * @brief      Default class to provide the progress default value.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.common.components.verticalprogress;

/**
 * @breif Pointer class to store the current user pointer value.*/
class PointPosition {

    /**
     * Instance of the current x.
     */
    private double mX;

    /**
     * Instance of the current x.
     */
    private double mY;


    /**
     * @breif Method to set the x value.
     */
    void setX(double x) {
        this.mX = x;
    }

    /**
     * @breif Method to set the y value.
     */
    void setY(double y) {
        this.mY = y;
    }

    /**
     * @breif Method to get the x value.
     */
    double getX() {
        return mX;
    }

    /**
     * @breif Method to get the y value.
     */
    double getY() {
        return mY;
    }

    /**
     * @breif Equals method to check the values are equal or not.*/
    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }
        if (obj != null) {
            if (this.getClass() == obj.getClass()) {
                PointPosition point = (PointPosition) obj;
                if (mX != point.mX) {
                    return false;
                }
                return mY == point.mY;
            } else {
                return false;
            }
        }
        return false;
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }
}
