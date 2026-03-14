/*
 * COPYRIGHT (c) 2021. MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs;

import android.content.Context;
import android.view.View;

public abstract class MainMenuTabItem {
    public abstract void prepareTabToShow(View view, Context context);
}
