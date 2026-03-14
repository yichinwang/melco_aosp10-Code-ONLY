/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.notification;

import androidx.annotation.NonNull;

import java.util.function.Consumer;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */

public interface Executioner<E> {
    void performEntry(@NonNull Consumer<E> entry);
}
