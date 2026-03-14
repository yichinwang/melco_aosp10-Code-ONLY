/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.widget;

public interface Checkable {

    void setChecked(boolean checked);
    boolean isChecked();
    void toggle();
}