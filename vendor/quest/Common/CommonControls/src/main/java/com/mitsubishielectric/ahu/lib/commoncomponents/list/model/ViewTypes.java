/**
 * @file        ViewTypes.java
 * @brief       This file contains the different view types used.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Suvindas E
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.list.model;


/**
 * @brief This class contains different view Types used in Common list.
 */
public class ViewTypes {
    /**
     *Constant for representing list item with one label.
     */
    public static final int VIEW_TYPE_LABEL = 0;

    /**
     *Constant for representing list item with one label and a data string.
     */
    public static final int VIEW_TYPE_LABEL_WITH_STRING = 1;

    /**
     *Constant for representing list item with one label and one icon.
     */
    public static final int VIEW_TYPE_LABEL_IMAGE_BUTTON = 2;

    /**
     *Constant for representing list item with one label,one data string and one icon.
     */
    public static final int VIEW_TYPE_LABEL_IMAGE_BUTTON_WITH_STRING = 3;

    /**
     *Constant for representing list item with one label,one data string and two icons.
     */
    public static final int VIEW_TYPE_LABEL_2ICON_WITH_STRING = 4;

    /**
     *Constant for representing list item with one label,two data strings and two radio buttons.
     */
    public static final int VIEW_TYPE_LABEL_2RADIO_WITH_STRING = 5;

    /**
     *Constant for representing list item with one label,three data strings and three radio buttons.
     */
    public static final int VIEW_TYPE_LABEL_3RADIO_WITH_STRING = 6;

    /**
     *Constant for representing list item with one label,one data string and one switch.
     */
    public static final int VIEW_TYPE_LABEL_SWITCH_WITH_STRING = 7;

    /**
     *Constant for representing list item with three label,two data strings and two switch.
     */
    public static final int VIEW_TYPE_LABEL_2SWITCH_WITH_STRING = 8;

    /**
     *Constant for representing list item with one label and one checkbox.
     */
    public static final int VIEW_TYPE_LABEL_CHECKBOX = 9;

    /**
     *Constant for representing list item with one label and one stepper with string data.
     */
    public static final int VIEW_TYPE_LABEL_STEPPER_WITH_STRING = 10;

    private ViewTypes() {
    }

}
