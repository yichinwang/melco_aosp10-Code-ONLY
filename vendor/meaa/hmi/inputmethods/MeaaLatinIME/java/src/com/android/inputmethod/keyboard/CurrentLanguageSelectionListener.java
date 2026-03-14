/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.inputmethod.keyboard;

import android.view.inputmethod.InputMethodSubtype;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public interface CurrentLanguageSelectionListener {
    void onCurrentLanguageSelected(InputMethodSubtype subtype);
}
