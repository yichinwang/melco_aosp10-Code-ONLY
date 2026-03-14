/**
 * @file FotaDrawableConstants.java
 * @brief This file contains the constants used for FOTA hmi.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *       ALL RIGHTS RESERVED.
 * @author Nimitha
 */

package com.mitsubishielectric.ahu.app.fotahmi.common;

import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief This class contains the drawable constants used for FOTA hmi
 */
public class FotaDrawableConstants {

    /**
     * Constants for Selector items.
     */
    @StringDef({Selector.SELECTOR_BTN_PINK,
            Selector.SELECTOR_BTN_RED,
            Selector.SELECTOR_BTN_WHITE,
            Selector.IC_BG_ITEM_SELECTOR
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Selector {
        String SELECTOR_BTN_WHITE = "selector_btn_white";
        String SELECTOR_BTN_PINK = "selector_btn_pink";
        String SELECTOR_BTN_RED = "selector_btn_red";
        String IC_BG_ITEM_SELECTOR = "ic_bg_item_selector";
    }

    /**
     * @brief Default constructor of the class FotaDrawableConstants.
     */
    private FotaDrawableConstants() {
    }
}
