/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.data.group;

/**
 * Created by Sergii Muzychuk (sergii.muzychuk@globallogic.com) on 21.05.19.
 */

public interface ITimeStampItem<T> {

    int HEADER = 0;
    int CHILD = 1;

    int getType();
    long getTime();
    void setText(String text);

    T createGroupInstance();
}
