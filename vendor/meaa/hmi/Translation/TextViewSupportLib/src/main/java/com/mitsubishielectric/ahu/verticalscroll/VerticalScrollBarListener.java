/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package  com.mitsubishielectric.ahu.verticalscroll;

/**
 * Created by sergii.muzychuk@globallogic.com on 29.06.21.
 */
public interface VerticalScrollBarListener {
    default void canNotScroll() {};

    default void enableScroll(boolean enableScroll) {};

    default void onScroll(ScrollDirection direction) {}

    default void onScrollDone() {}

    default boolean canScroll(ScrollDirection scrollDirection) { return true; }

    default boolean positionChangedOnElementRestored() { return true; }
}
