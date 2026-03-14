
/**
 * @file       PhoneDrawableConstants.java
 * @brief      Class for storing UI drawable constants.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.phone.common;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * The class contains only Ui related drawable constants.
 */
public final class PhoneDrawableConstants {

    /**
     * Constants for Number Keypad.
     */
    @StringDef({NumberKeyPad.BTN_ONE,
            NumberKeyPad.BTN_TWO,
            NumberKeyPad.BTN_THREE,
            NumberKeyPad.BTN_FOUR,
            NumberKeyPad.BTN_FIVE,
            NumberKeyPad.BTN_SIX,
            NumberKeyPad.BTN_SEVEN,
            NumberKeyPad.BTN_EIGHT,
            NumberKeyPad.BTN_NINE,
            NumberKeyPad.BTN_ZERO,
            NumberKeyPad.BTN_STAR,
            NumberKeyPad.BTN_HASH,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface NumberKeyPad {
        String BTN_ONE = "btn_one";
        String BTN_TWO = "btn_two";
        String BTN_THREE = "btn_three";
        String BTN_FOUR = "btn_four";
        String BTN_FIVE = "btn_five";
        String BTN_SIX = "btn_six";
        String BTN_SEVEN = "btn_seven";
        String BTN_EIGHT = "btn_eight";
        String BTN_NINE = "btn_nine";
        String BTN_ZERO = "btn_zero";
        String BTN_STAR = "btn_star";
        String BTN_HASH = "btn_hash";
    }

    /**
     * Constants for Signal Strength in status bar.
     */
    @StringDef({
            SignalStrength.IC_PHONE_SIGNAL_BAR_0_SELECTED,
            SignalStrength.IC_PHONE_SIGNAL_BAR_1_SELECTED,
            SignalStrength.IC_PHONE_SIGNAL_BAR_2_SELECTED,
            SignalStrength.IC_PHONE_SIGNAL_BAR_3_SELECTED,
            SignalStrength.IC_PHONE_SIGNAL_BAR_4_SELECTED,
            SignalStrength.IC_PHONE_SIGNAL_BAR_5_SELECTED,
            SignalStrength.IC_PHONE_SIGNAL_BAR_DND_0_SELECTED,
            SignalStrength.IC_PHONE_SIGNAL_BAR_DND_1_SELECTED,
            SignalStrength.IC_PHONE_SIGNAL_BAR_DND_2_SELECTED,
            SignalStrength.IC_PHONE_SIGNAL_BAR_DND_3_SELECTED,
            SignalStrength.IC_PHONE_SIGNAL_BAR_DND_4_SELECTED,
            SignalStrength.IC_PHONE_SIGNAL_BAR_DND_5_SELECTED,
            SignalStrength.IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_0,
            SignalStrength.IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_1,
            SignalStrength.IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_2,
            SignalStrength.IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_3,
            SignalStrength.IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_4,
            SignalStrength.IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_5,
            SignalStrength.IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_DND_0,
            SignalStrength.IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_DND_1,
            SignalStrength.IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_DND_2,
            SignalStrength.IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_DND_3,
            SignalStrength.IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_DND_4,
            SignalStrength.IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_DND_5
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SignalStrength {
        String IC_PHONE_SIGNAL_BAR_0_SELECTED = "ic_phone_signal_bar_0_selector";
        String IC_PHONE_SIGNAL_BAR_1_SELECTED = "ic_phone_signal_bar_1_selector";
        String IC_PHONE_SIGNAL_BAR_2_SELECTED = "ic_phone_signal_bar_2_selector";
        String IC_PHONE_SIGNAL_BAR_3_SELECTED = "ic_phone_signal_bar_3_selector";
        String IC_PHONE_SIGNAL_BAR_4_SELECTED = "ic_phone_signal_bar_4_selector";
        String IC_PHONE_SIGNAL_BAR_5_SELECTED = "ic_phone_signal_bar_5_selector";
        String IC_PHONE_SIGNAL_BAR_DND_0_SELECTED = "ic_phone_signal_bar_dnd_0_selector";
        String IC_PHONE_SIGNAL_BAR_DND_1_SELECTED = "ic_phone_signal_bar_dnd_1_selector";
        String IC_PHONE_SIGNAL_BAR_DND_2_SELECTED = "ic_phone_signal_bar_dnd_2_selector";
        String IC_PHONE_SIGNAL_BAR_DND_3_SELECTED = "ic_phone_signal_bar_dnd_3_selector";
        String IC_PHONE_SIGNAL_BAR_DND_4_SELECTED = "ic_phone_signal_bar_dnd_4_selector";
        String IC_PHONE_SIGNAL_BAR_DND_5_SELECTED = "ic_phone_signal_bar_dnd_5_selector";
        String IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_0 = "ic_popup_notification_phone_signal_bar_0";
        String IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_1 = "ic_popup_notification_phone_signal_bar_1";
        String IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_2 = "ic_popup_notification_phone_signal_bar_2";
        String IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_3 = "ic_popup_notification_phone_signal_bar_3";
        String IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_4 = "ic_popup_notification_phone_signal_bar_4";
        String IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_5 = "ic_popup_notification_phone_signal_bar_5";
        String IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_DND_0 = "ic_popup_notification_phone_signal_bar_dnd_0";
        String IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_DND_1 = "ic_popup_notification_phone_signal_bar_dnd_0";
        String IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_DND_2 = "ic_popup_notification_phone_signal_bar_dnd_0";
        String IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_DND_3 = "ic_popup_notification_phone_signal_bar_dnd_0";
        String IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_DND_4 = "ic_popup_notification_phone_signal_bar_dnd_0";
        String IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_DND_5 = "ic_popup_notification_phone_signal_bar_dnd_0";
    }

    /**
     * Constants for Signal Strength in connected device.
     */
    @IntDef({
            SignalStrengthConnectedDevice.IC_SIGNAL_0,
            SignalStrengthConnectedDevice.IC_SIGNAL_1,
            SignalStrengthConnectedDevice.IC_SIGNAL_2,
            SignalStrengthConnectedDevice.IC_SIGNAL_3,
            SignalStrengthConnectedDevice.IC_SIGNAL_4,
            SignalStrengthConnectedDevice.IC_SIGNAL_5,
            SignalStrengthConnectedDevice.IC_SIGNAL_0_40,
            SignalStrengthConnectedDevice.IC_SIGNAL_1_40,
            SignalStrengthConnectedDevice.IC_SIGNAL_2_40,
            SignalStrengthConnectedDevice.IC_SIGNAL_3_40,
            SignalStrengthConnectedDevice.IC_SIGNAL_4_40,
            SignalStrengthConnectedDevice.IC_SIGNAL_5_40,
            SignalStrengthConnectedDevice.IC_SIGNAL_0_SELECTED,
            SignalStrengthConnectedDevice.IC_SIGNAL_1_SELECTED,
            SignalStrengthConnectedDevice.IC_SIGNAL_2_SELECTED,
            SignalStrengthConnectedDevice.IC_SIGNAL_3_SELECTED,
            SignalStrengthConnectedDevice.IC_SIGNAL_4_SELECTED,
            SignalStrengthConnectedDevice.IC_SIGNAL_5_SELECTED,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SignalStrengthConnectedDevice {
        int IC_SIGNAL_0 = hmi.common.resources.R.drawable.ic_signalbar_0_24;
        int IC_SIGNAL_1 = hmi.common.resources.R.drawable.ic_signalbar_1_24;
        int IC_SIGNAL_2 = hmi.common.resources.R.drawable.ic_signalbar_2_24;
        int IC_SIGNAL_3 = hmi.common.resources.R.drawable.ic_signalbar_3_24;
        int IC_SIGNAL_4 = hmi.common.resources.R.drawable.ic_signalbar_4_24;
        int IC_SIGNAL_5 = hmi.common.resources.R.drawable.ic_signalbar_5_24;
        int IC_SIGNAL_0_40 = hmi.common.resources.R.drawable.ic_signalbar_0_40;
        int IC_SIGNAL_1_40 = hmi.common.resources.R.drawable.ic_signalbar_1_40;
        int IC_SIGNAL_2_40 = hmi.common.resources.R.drawable.ic_signalbar_2_40;
        int IC_SIGNAL_3_40 = hmi.common.resources.R.drawable.ic_signalbar_3_40;
        int IC_SIGNAL_4_40 = hmi.common.resources.R.drawable.ic_signalbar_4_40;
        int IC_SIGNAL_5_40 = hmi.common.resources.R.drawable.ic_signalbar_5_40;
        int IC_SIGNAL_0_SELECTED = hmi.common.resources.R.drawable.ic_phone_connected_signalbar_0_selector;
        int IC_SIGNAL_1_SELECTED = hmi.common.resources.R.drawable.ic_phone_connected_signalbar_1_selector;
        int IC_SIGNAL_2_SELECTED = hmi.common.resources.R.drawable.ic_phone_connected_signalbar_2_selector;
        int IC_SIGNAL_3_SELECTED = hmi.common.resources.R.drawable.ic_phone_connected_signalbar_3_selector;
        int IC_SIGNAL_4_SELECTED = hmi.common.resources.R.drawable.ic_phone_connected_signalbar_4_selector;
        int IC_SIGNAL_5_SELECTED = hmi.common.resources.R.drawable.ic_phone_connected_signalbar_5_selector;
    }

    /**
     * Constants for Favorite Phone setup.
     */
    @StringDef({Favorite.IC_FAVORITE_ONE_SELECTED,
            Favorite.IC_FAVORITE_ONE_UNSELECTED,
            Favorite.IC_FAVORITE_TWO_SELECTED,
            Favorite.IC_FAVORITE_TWO_UNSELECTED,
            Favorite.IC_FAVORITE_OUTLINE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Favorite {
        String IC_FAVORITE_ONE_SELECTED = "ic_favorite_one_selected";
        String IC_FAVORITE_ONE_UNSELECTED = "ic_star_40";
        String IC_FAVORITE_TWO_SELECTED = "ic_favorite_two_selected";
        String IC_FAVORITE_TWO_UNSELECTED = "ic_star_no_fill_40";
        String IC_FAVORITE_OUTLINE = "ic_star_no_fill_56";
        String IC_FAVORITE_SELECTED = "ic_star_56";
        String IC_FAVORITE_SELECTED_FILL = "ic_star_selected_40";
    }

    /**
     * Constants for Call Operation.
     */
    @StringDef({Call.IC_CALL_ENDED_WHITE,
            Call.IC_CALL_GREEN,
            Call.IC_CALL_MISSED_RED,
            Call.IC_CALL_OUTGOING_YELLOW,
            Call.IC_CALL_RECEIVED_GREEN,
            Call.IC_CALL_REJECT,
            Call.IC_CALL_SPEAKER_OFF,
            Call.IC_CALL_TRANSFER,
            Call.IC_PHONE_TRANSFER_40,
            Call.IC_PHONE_TRANSFER_64,
            Call.IC_CALL_WHITE,
            Call.IC_CALL_SPEAKER_RED,
            Call.LAYER_SWAP,
            Call.LAYER_WIDGET_SWAP,
            Call.IC_CALL_SPEAKER_RED,
            Call.IC_CALL_SPEAKER_UNAVAILABLE,
            Call.IC_CALL_GREEN_HANGUP,
            Call.IC_SPEAKER_OFF_SELECTED,
            Call.IC_SPEAKER_OFF_BACKGROUND_PRIMARY,
            Call.IC_PROFILE,
            Call.IC_CALL_GREEN_HANGUP,
            Call.IC_CALL_ENDED_ENABLED,
            Call.IC_CALL_ENDED_DISABLED,
            Call.IC_CALL_SUCESS,
            Call.IC_CALL_GREEN_CALL_8_4,
            Call.IC_CALL_GREEN_CALL_10_1
    })
    @Retention(RetentionPolicy.SOURCE)
    public  @interface Call {
        String IC_CALL_GREEN = "ic_call_64";
        String IC_CALL_REJECT = "ic_hangup_64";
        String IC_CALL_TRANSFER = "ic_phone_transfer_forward_64";
        String IC_PHONE_TRANSFER_40 = "ic_phone_transfer_forward_call_40";
        String IC_PHONE_TRANSFER_64 = "ic_phone_transfer_forward_call_64";
        String IC_CALL_SPEAKER_OFF = "ic_speaker_off_background_primary_64";
        String IC_CALL_ENDED_WHITE = "ic_call_ended_white";
        String IC_CALL_ENDED_ENABLED = "ic_end_call_enabled";
        String IC_CALL_ENDED_DISABLED = "ic_end_call_disabled";
        String IC_CALL_RECEIVED_GREEN = "ic_call_received_40";
        String IC_CALL_OUTGOING_YELLOW = "ic_call_made_40";
        String IC_CALL_MISSED_RED = "ic_call_missed_40";
        String IC_CALL_MISSED_RED_56 = "ic_call_missed_56";
        String IC_CALL_SPEAKER_RED = "ic_call_speaker_red";
        String IC_CALL_WHITE = "ic_call_white";
        String BTN_CALL_MAKE_CLOSE = "btn_call_make_close_notification";
        String LAYER_SWAP = "layer_swap_icon";
        String IC_SWAP_WHITE = "ic_swap_white";
        String IC_CALL_SPEAKER_UNAVAILABLE = "ic_speaker_off_background_primary_64_disabled";
        String LAYER_WIDGET_SWAP = "layer_widget_swap";
        String IC_CALL_GREEN_HANGUP = "ic_call_hangup_selected_80";
        String IC_CALL_GREEN_CALL_8_4 = "ic_call_64";
        String IC_CALL_GREEN_CALL_10_1 = "ic_call_80";
        String IC_SPEAKER_OFF_SELECTED = "ic_speaker_off_selected_64";
        String IC_SPEAKER_OFF_BACKGROUND_PRIMARY = "ic_speaker_off_background_primary_64";
        String IC_SPEAKER_OFF_SELECTED_40 = "ic_mute_selected_40";
        String IC_SPEAKER_OFF_BACKGROUND_PRIMARY_40 = "ic_mute_call_40";
        String IC_SPEAKER_OFF_SELECTED_64 = "ic_mute_selected_64";
        String IC_SPEAKER_OFF_BACKGROUND_PRIMARY_64 = "ic_mute_call_64";
        String IC_PROFILE = "ic_profile_disabled_64";
        String IC_CALL_SUCESS = "ic_call_success_56";
    }

    /**
     * Constants for Pop up.
     */
    @StringDef({Popup.IC_PROFILE_DISABLED_80,
            Popup.IC_PHONE_GREY_80,
            Popup.IC_PROFILE_DISABLED_64,
            Popup.ANDROID_AUTO,
            Popup.CAR_PLAY,
            Popup.IC_PROFILE_56,
            Popup.IC_PROFILE_80,
            Popup.DISABLE_RIGHT_ARROW_ICON
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Popup {
        String IC_PROFILE_DISABLED_80 = "ic_profile_disabled_80";
        String IC_PHONE_GREY_80 = "ic_phone_disabled_80";
        String IC_PROFILE_DISABLED_64 = "ic_profile_disabled_64";
        String IC_PROFILE_56 = "ic_profile_56";
        String IC_PROFILE_80 = "ic_profile_80";
        String ANDROID_AUTO = "ic_android_auto_64";
        String CAR_PLAY = "ic_carplay_icon_80";
        String CAR_PLAY_ICON = "ic_carplay_64";
        String CAR_PLAY_ICON_56 = "ic_carplay_56";
        String ANDROID_AUTO_56 = "ic_android_auto_56";
        String DISABLE_RIGHT_ARROW_ICON = "ic_arrow_right_disabled_40";
    }

    /**
     * Constants for Selector items.
     */
    @StringDef({Selector.SELECTOR_BTN_HOLD,
            Selector.SELECTOR_BTN_JOIN_CALL,
            Selector.SELECTOR_BTN_MEDIA_FUNCTION,
            Selector.SELECTOR_BTN_MEDIA_FUNCTION_EPF,
            Selector.SELECTOR_BTN_MUTE,
            Selector.SELECTOR_BTN_PHONE_FUNCTION,
            Selector.SELECTOR_BTN_PHONE_FUNCTION_EPF,
            Selector.SELECTOR_BTN_CAR_LIFE_FUNCTION,
            Selector.SELECTOR_BTN_CAR_LIFE_FUNCTION_EPF,
            Selector.SELECTOR_BTN_CAR_PLAY_FUNCTION,
            Selector.SELECTOR_BTN_CAR_PLAY_FUNCTION_EPF,
            Selector.SELECTOR_BTN_PINK,
            Selector.SELECTOR_BTN_PROJECTION_FUNCTION,
            Selector.SELECTOR_BTN_ANDROID_AUTO_FUNCTION,
            Selector.SELECTOR_BTN_ANDROID_AUTO_FUNCTION_EPF,
            Selector.SELECTOR_BTN_RED,
            Selector.SELECTOR_BTN_TRANSFER_TO_PHONE,
            Selector.SELECTOR_BTN_WHITE,
            Selector.SELECTOR_KEYPAD_CALL_BTN,
            Selector.IC_BG_ITEM_SELECTOR,
            Selector.SELECTOR_WIDGET_BTN_JOIN,
            Selector.SELECTOR_WIDGET_BTN_MUTE,
            Selector.IC_BG_ITEM_SELECTOR,
            Selector.SELECTOR_CHECKBOX,
            Selector.SELECTOR_FAV_CHECKBOX,
            Selector.SELECTOR_BORDER,
            Selector.SELECTOR_NORMAL_LIST,
            Selector.WIDGET_SELECTOR_JOIN_CALL_8_4,
            Selector.SELECTOR_IC_SWAP_BTN_CALL_SCREEN,
            Selector.WIDGET_SELECTOR_SWAP_BTN,
            Selector.MULTICALL_SELECTOR_JOIN_CALL_8_4,
            Selector.WIDGET_SELECTOR_MUTE_8_4,
            Selector.WIDGET_SELECTOR_TRANSFER_TO_PHONE_8_4,
            Selector.WIDGET_IC_CALL_HOLD_40,
            Selector.WIDGET_SELECTOR_SWAP_CALL_8_4,
            Selector.SELECTOR_PHONE_SIGNAL_STRENGTH_0,
            Selector.SELECTOR_PHONE_SIGNAL_STRENGTH_1,
            Selector.SELECTOR_PHONE_SIGNAL_STRENGTH_2,
            Selector.SELECTOR_PHONE_SIGNAL_STRENGTH_3,
            Selector.SELECTOR_PHONE_SIGNAL_STRENGTH_4,
            Selector.SELECTOR_PHONE_SIGNAL_STRENGTH_5,
            Selector.SELECTOR_PHONE_SIGNAL_STRENGTH_0_DND,
            Selector.SELECTOR_PHONE_SIGNAL_STRENGTH_1_DND,
            Selector.SELECTOR_PHONE_SIGNAL_STRENGTH_2_DND,
            Selector.SELECTOR_PHONE_SIGNAL_STRENGTH_3_DND,
            Selector.SELECTOR_PHONE_SIGNAL_STRENGTH_4_DND,
            Selector.SELECTOR_PHONE_SIGNAL_STRENGTH_5_DND
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Selector {
        String SELECTOR_BTN_WHITE = "selector_btn_white";
        String SELECTOR_BTN_PINK = "selector_btn_pink";
        String SELECTOR_BTN_RED = "selector_btn_red";
        String SELECTOR_BTN_JOIN_CALL = "selector_btn_join_call";
        String SELECTOR_BTN_MEDIA_FUNCTION = "selector_btn_media_function";
        String SELECTOR_BTN_MEDIA_FUNCTION_EPF = "selector_btn_media_function_epf";
        String SELECTOR_BTN_ANDROID_AUTO_FUNCTION = "selector_btn_android_auto_function";
        String SELECTOR_BTN_ANDROID_AUTO_FUNCTION_EPF = "selector_btn_android_auto_function_epf";
        String SELECTOR_BTN_PROJECTION_FUNCTION = "selector_btn_projection_function";
        String SELECTOR_BTN_PHONE_FUNCTION = "selector_btn_phone_function";
        String SELECTOR_BTN_PHONE_FUNCTION_EPF = "selector_btn_phone_function_epf";
        String SELECTOR_BTN_CAR_LIFE_FUNCTION = "selector_btn_car_life_function";
        String SELECTOR_BTN_CAR_LIFE_FUNCTION_EPF = "selector_btn_car_life_function_epf";
        String SELECTOR_BTN_CAR_PLAY_FUNCTION = "selector_btn_car_play_function";
        String SELECTOR_BTN_CAR_PLAY_FUNCTION_EPF = "selector_btn_car_play_function_epf";
        String SELECTOR_BTN_TRANSFER_TO_PHONE = "selector_btn_transfer_to_phone";
        String SELECTOR_BTN_HOLD = "phone_hold_bt_bg";
        String SELECTOR_BTN_MUTE = "selector_btn_mute";
        String SELECTOR_WIDGET_BTN_JOIN = "selector_widget_btn_join";
        String SELECTOR_CHECKBOX = "selector_r1checkbox";
        String SELECTOR_FAV_CHECKBOX = "selector_fav_checkbox";
        String SELECTOR_WIDGET_BTN_MUTE = "selector_widget_btn_mute";
        String SELECTOR_KEYPAD_CALL_BTN = "phone_dial_bt_bg";
        String IC_BG_ITEM_SELECTOR = "ic_bg_item_selector";
        String SELECTOR_BORDER = "selector_border";
        String SELECTOR_NORMAL_LIST = "background_secondary_selector";
        String WIDGET_SELECTOR_JOIN_CALL_8_4 = "selector_widget_btn_join_call_8_4";
        String MULTICALL_SELECTOR_JOIN_CALL_8_4 = "selector_multicall_btn_join_call_8_4";
        String SELECTOR_IC_SWAP_BTN_CALL_SCREEN = "ic_swap_btn_selector";
        String WIDGET_SELECTOR_SWAP_BTN = "ic_widget_swap_btn_selector";
        String WIDGET_SELECTOR_MUTE_8_4 = "selector_widget_btn_mute_8_4";
        String WIDGET_SELECTOR_TRANSFER_TO_PHONE_8_4 = "selector_widget_btn_transfer_to_phone_8_4";
        String WIDGET_IC_CALL_HOLD_40 = "ic_call_hold_40";
        String WIDGET_IC_CALL_HOLD_32 = "ic_call_hold_32";
        String WIDGET_IC_CALL_HOLD_DISABLED_32 = "ic_call_hold_disabled_32";
        String WIDGET_SELECTOR_SWAP_CALL_8_4 = "layer_widget_swap_icon_8_4";
        String SELECTOR_PHONE_SIGNAL_STRENGTH_0 = "ic_phone_signal_bar_0_menubar_icon_selector";
        String SELECTOR_PHONE_SIGNAL_STRENGTH_1 = "ic_phone_signal_bar_1_menubar_icon_selector";
        String SELECTOR_PHONE_SIGNAL_STRENGTH_2 = "ic_phone_signal_bar_2_menubar_icon_selector";
        String SELECTOR_PHONE_SIGNAL_STRENGTH_3 = "ic_phone_signal_bar_3_menubar_icon_selector";
        String SELECTOR_PHONE_SIGNAL_STRENGTH_4 = "ic_phone_signal_bar_4_menubar_icon_selector";
        String SELECTOR_PHONE_SIGNAL_STRENGTH_5 = "ic_phone_signal_bar_5_menubar_icon_selector";
        String SELECTOR_PHONE_SIGNAL_STRENGTH_0_DND = "ic_phone_signal_bar_dnd_0_menubar_icon_selector";
        String SELECTOR_PHONE_SIGNAL_STRENGTH_1_DND = "ic_phone_signal_bar_dnd_1_menubar_icon_selector";
        String SELECTOR_PHONE_SIGNAL_STRENGTH_2_DND = "ic_phone_signal_bar_dnd_2_menubar_icon_selector";
        String SELECTOR_PHONE_SIGNAL_STRENGTH_3_DND = "ic_phone_signal_bar_dnd_3_menubar_icon_selector";
        String SELECTOR_PHONE_SIGNAL_STRENGTH_4_DND = "ic_phone_signal_bar_dnd_4_menubar_icon_selector";
        String SELECTOR_PHONE_SIGNAL_STRENGTH_5_DND = "ic_phone_signal_bar_dnd_5_menubar_icon_selector";
    }

    /**
     * Constants for Contact type.
     */
    @StringDef({ContactType.HOME_TYPE,
            ContactType.PHONE_TYPE,
            ContactType.OTHER_TYPE,
            ContactType.IC_CONTACT_WORK
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ContactType {
        String HOME_TYPE = "home_type";
        String PHONE_TYPE = "phone_type";
        String OTHER_TYPE = "other_type";
        String IC_CONTACT_WORK = "ic_contact_work";
    }

    /**
     * Constants for Battery level.
     */
    @StringDef({BatteryLevel.IC_LOW_BATTERY,
            BatteryLevel.IC_ABOVE_TWENTY_BATTERY,
            BatteryLevel.IC_ABOVE_FIFTY_BATTERY,
            BatteryLevel.IC_ABOVE_SEVENTY_BATTERY,
            BatteryLevel.IC_FULL_BATTERY,
            BatteryLevel.IC_LOW_BATTERY_56_SELECTED,
            BatteryLevel.IC_ABOVE_TWENTY_BATTERY_56_SELECTED,
            BatteryLevel.IC_ABOVE_FIFTY_BATTERY_56_SELECTED,
            BatteryLevel.IC_ABOVE_SEVENTY_BATTERY_56_SELECTED,
            BatteryLevel.IC_FULL_BATTERY_56_SELECTED

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface BatteryLevel {
        String IC_LOW_BATTERY = "ic_battery_0_24";
        String IC_ABOVE_TWENTY_BATTERY = "ic_battery_1_24";
        String IC_ABOVE_FIFTY_BATTERY = "ic_battery_2_24";
        String IC_ABOVE_SEVENTY_BATTERY = "ic_battery_3_24";
        String IC_FULL_BATTERY = "ic_battery_4_24";
        String IC_LOW_BATTERY_56_SELECTED = "ic_battery_0_selected_56";
        String IC_ABOVE_TWENTY_BATTERY_56_SELECTED = "ic_battery_1_selected_56";
        String IC_ABOVE_FIFTY_BATTERY_56_SELECTED = "ic_battery_2_selected_56";
        String IC_ABOVE_SEVENTY_BATTERY_56_SELECTED = "ic_battery_3_selected_56";
        String IC_FULL_BATTERY_56_SELECTED = "ic_battery_4_selected_56";
    }

    /**
     * Constants for Battery level.
     */
    @IntDef({BatteryLevelDrawableRef.IC_ABOVE_SEVENTY_BATTERY,
            BatteryLevelDrawableRef.IC_ABOVE_FIFTY_BATTERY,
            BatteryLevelDrawableRef.IC_ABOVE_TWENTY_BATTERY,
            BatteryLevelDrawableRef.IC_FULL_BATTERY,
            BatteryLevelDrawableRef.IC_LOW_BATTERY,
            BatteryLevelDrawableRef.IC_LOW_BATTERY_40,
            BatteryLevelDrawableRef.IC_ABOVE_TWENTY_BATTERY_40,
            BatteryLevelDrawableRef.IC_ABOVE_FIFTY_BATTERY_40,
            BatteryLevelDrawableRef.IC_ABOVE_SEVENTY_BATTERY_40,
            BatteryLevelDrawableRef.IC_FULL_BATTERY_40
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface BatteryLevelDrawableRef {
        int IC_LOW_BATTERY = hmi.common.resources.R.drawable.ic_battery_0_active;
        int IC_ABOVE_TWENTY_BATTERY = hmi.common.resources.R.drawable.ic_battery_1_active;
        int IC_ABOVE_FIFTY_BATTERY = hmi.common.resources.R.drawable.ic_battery_2_active;
        int IC_ABOVE_SEVENTY_BATTERY = hmi.common.resources.R.drawable.ic_battery_3_active;
        int IC_FULL_BATTERY = hmi.common.resources.R.drawable.ic_battery_4_active;

        /*Battery level icons for 8.4 varaint*/
        int IC_LOW_BATTERY_40 = hmi.common.resources.R.drawable.ic_phone_connected_battery_0_selector;
        int IC_ABOVE_TWENTY_BATTERY_40 = hmi.common.resources.R.drawable.ic_phone_connected_battery_1_selector;
        int IC_ABOVE_FIFTY_BATTERY_40 = hmi.common.resources.R.drawable.ic_phone_connected_battery_2_selector;
        int IC_ABOVE_SEVENTY_BATTERY_40 = hmi.common.resources.R.drawable.ic_phone_connected_battery_3_selector;
        int IC_FULL_BATTERY_40 = hmi.common.resources.R.drawable.ic_phone_connected_battery_4_selector;
    }



    @StringDef({NavigationKey.CHEVRON_DOWN_OFF,
            NavigationKey.CHEVRON_UP_OFF,
            NavigationKey.IC_ARROW_BACK,
            NavigationKey.IC_BACKSPACE_WHITE,
            NavigationKey.IC_DOWN_WHITE,
            NavigationKey.IC_LESS_WHITE,
            NavigationKey.IC_RIGHT_WHITE,
            NavigationKey.IC_UP_WHITE,
            NavigationKey.ICON_CLOSE,
            NavigationKey.ICON_SETTINGS,
            NavigationKey.ICON_DOWN_WHITE_CARET_24,
            NavigationKey.ICON_DOWN_WHITE_CARET_40,
            NavigationKey.IC_BACKSPACE_DISABLE,

    })
    @Retention(RetentionPolicy.SOURCE)
    public  @interface NavigationKey {
        String IC_BACKSPACE_WHITE = "ic_clear_64";
        String ICON_CLOSE = "ic_close_40";
        String IC_BACK_SPACE_WHITE = "ic_backspace_white";
        String IC_RIGHT_WHITE = "ic_arrow_right_40";
        String CHEVRON_DOWN_OFF = "chevron_down_off";
        String CHEVRON_UP_OFF = "chevron_up_off";
        String IC_ARROW_BACK = "ic_arrow_back";
        String IC_UP_WHITE = "ic_up_white";
        String IC_LESS_WHITE = "ic_less_white";
        String IC_DOWN_WHITE = "ic_arrow_down_24";
        String ICON_SETTINGS = "ic_settings_40";
        String ICON_DOWN_WHITE_CARET_24 = "ic_arrow_down_caret_24";
        String ICON_DOWN_WHITE_CARET_40 = "ic_arrow_down_caret_40";
        String IC_BACK = "ic_back_56";
        String IC_BACKSPACE_DISABLE = "ic_clear_disabled_64";
        String ICON_ARROW_DOWN_24 = "ic_arrow_down_24";
    }

    /**
     * Constant for denoting dnd icon in Menu bar.
     */
    public static final String IC_DO_NOT_DISTRUB_MENU_BAR = "ic_phone_do_not_disturb_64";

    /**
     * Constant for denoting dnd icon selector in AppDrawer.
     */
    public static final String IC_DO_NOT_DISTURB_SELECTOR = "ic_phone_do_not_disturb_selector";

    /**
     * Constant for denoting Phone icon selector in AppDrawer.
     */
    public static final String IC_MEAA_PHONE = "ic_meaa_phone";

    /**
     * Constant for denoting Phone icon selector in AppDrawer Popup notification.
     */
    public static final String IC_POPUP_NOTIFICATION_PHONE = "ic_popup_notification_phone";

    /**
     * Constant for denoting dnd icon selector in AppDrawer Popup notification.
     */
    public static final String IC_POPUP_NOTIFICATION_PHONE_DND = "ic_popup_notification_phone_do_not_disturb";

    /**
     * Constant for denoting dnd icon selector in Menu bar.
     */
    public static final String IC_PHONE_DND_MENUBAR_ICON_SELECTOR = "ic_phone_do_not_disturb_menubar_icon_selector";

    /**
     * Constant for denoting dnd icon in Menu bar.
     */
    public static final String IC_INFO_BUTTON_DEVICE_MANAGER = "ic_info_64";

    /**
     * Constant for denoting phone icon in Menu bar.
     */
    public static final String IC_PHONE_MENU_BAR = "item_phone";


    /**
     * Constant for PhoneFragment Background
     */
    public static final String APP_BG = "app_bg";

    /**
     * Constant for denoting Roaming symbol.
     */
    public static final String IC_ROAMING_STATUS = "ic_roaming_status";

    /**
     * Constant for denoting dnd symbol in Connected phone tab.
     */
    public static final String IC_DND_CONNECTED_TAB = "ic_shape";

    /**
     * Constant for denoting layer resume icon.
     */
    public static final String LAYER_RESUME_ICON_ENABLED = "layer_resume_icon_enabled";

    /**
     * Constant for denoting Download button.
     */
    public static final String IC_DOWNLOAD_WHITE = "ic_download_40";

    /**
     * Constant for denoting Settings button.
     */
    public static final String IC_SETTINGS_ACTIVE = "ic_settings_56";

    /**
     * Constant for representing contact image.
     */
    public static final String CONTACT_IMAGE = "graphics_contact_default_small";

    /**
     * Constant for make a call shortcut icon.
     */
    public static final int MAKE_CALL_SHORTCUT_ICON = hmi.common.resources.R.drawable.ic_make_call_selector;

    /**
     * Constant for representing contact image in Contact info.
     */
    public static final String CONTACT_INFO_IMAGE = "graphics_contact_default";

    /**
     * Constant for representing dnd image.
     */
    public static final String DND_IMAGE = "ic_dnd_24";
    public static final String IC_DO_NOT_DISTURB_ICON = "ic_dnd_24";
    public static final String IC_DO_ADD_DEVICE_ICON = "home_icon_add";

    /**
     * Constant for device details bluettoth icon image selected
     */
    public static final String IC_DEV_MANAGER_BLUETOOTH_SELCTED = "ic_bluetooth_device_manager_selected_56";
    /**
     * Constant for device details bluettoth icon image unselected
     */
    public static final String IC_DEV_MANAGER_BLUETOOTH_UNSELCTED = "ic_bluetooth_device_manager_56";
    /**
     * Constant for dnd icon selected
     */
    public static final String IC_DND_SELECTED = "ic_dnd_all_selected_56";
    /**
     * Constant for dnd icon unselected
     */
    public static final String IC_DND_UNSELECTED = "ic_dnd_all_disabled_56";
    /**
     * Constant for background of device details selected for 7 and 10.25
     */
    public static final String BACKGROUND_SELECTED_DEVICE = "phone_device_info_bt_bg_selected";
    /**
     * Constant for background of device details selected unselected for 7 and 10.25
     */
    public static final String BACKGROUND_UNSELECTED_DEVICE = "phone_device_info_bt_bg_active";
    /**
     * Constant for background of device details selected 8.4 and 10.1
     */
    public static final String BACKGROUND_SELECTED_SINGLE_DEVICE_EIGHT_POINT_FOUR = "phone_connected_left_bt_bg";
    /**
     * Constant for background of primary device details selected 8.4 and 10.1 multi phone connected state
     */
    public static final String BACKGROUND_PRIMARY_SELECTED_MULTI_CONN_DEVICE_EIGHT_POINT_FOUR
            = "phone_connected_left_bt_bg_selected";
    /**
     * Constant for background of primary device details unselected 8.4 and 10.1 multi phone connected state
     */
    public static final String BACKGROUND_PRIMARY_UNSELECTED_MULTI_CONN_DEVICE_EIGHT_POINT_FOUR
            = "phone_connected_left_bt_bg_active";
    /**
     * Constant for background of secondary  device details selected 8.4 and 10.1 multi phone connected state
     */
    public static final String BACKGROUND_SECONDARY_SELECTED_MULTI_CONN_DEVICE_EIGHT_POINT_FOUR
            = "phone_connected_center_bt_bg_selected";
    /**
     * Constant for background of secondary device details selected 8.4 and 10.1 multi phone connected state
     */
    public static final String BACKGROUND_SECONDARY_UNSELECTED_MULTI_CONN_DEVICE_EIGHT_POINT_FOUR
            = "phone_connected_center_bt_bg_active";
    /**
     * Constant for background of single device 10.25 and 8.4
     */
    public static final String BACKGROUD_SINGLE_DEVICE = "phone_device_info_bt_bg_active";
    /**
     * Constant for representing device list backgrounds
     */
    public static final String SELECTOR_DEVICE_LIST_CONNECTED = "selector_device_list_item_connected";

    public static final String SELECTOR_DEVICE_LIST_NOT_CONNECTED = "selector_device_list_item_not_connected";

    /**
     * Constant for Device manager image.
     */
    public static final String IC_PHONE_DEVICE_MANAGER = "ic_phone_device_manager";

    /**
     * Constant for list item background.
     */
    public static final String COMMON_LIST_ITEM_BACKGROUND = "list_item_bg";

    /**
     * Constant for list item button background.
     */
    public static final String LIST_ITEM_BT_BACKGROUND = "list_item_bt_1_bg";
    public static final String IC_STAR_80 = "ic_star_80";

    public static final String IC_CLOSE_64 = "ic_close_64";

    public static final String IC_STAR_DISABLED_80 = "ic_star_disabled_80";

    public static final String IC_CLOSE_DISABLED_64 = "ic_close_disabled_64";

    public static final String FAVORITE_CONTACT_BACKGROUND_SELECTOR = "favorite_contact_background_selector";

    public static final String INACTIVE_BACKGROUND = "phone_list_item_device_bt_bg";

    public static final String  ACTIVE_BACKGROUND = "active_background";

    public static final String BACKGROUND_SECONDARY_SELECTOR = "background_secondary_selector";

    public static final String GRAPHICS_CONTACT_DEFAULT_SMALL = "graphics_contact_default_small";

    public static final String SELECTOR_DEVICE_DND_CHECKBOX = "ic_checkbox_device_dnd_selector";

    public static final String IC_DND_ALL_DISABLED_56 = "ic_dnd_all_disabled_56";
    public static final String IC_DND_ALL_DISABLED_40 = "ic_dnd_all_disabled_40";
    public static final String IC_DND_ALL_DISABLED_64 = "ic_dnd_all_disabled_64";

    public static final String SELECTOR_DEVICE_DND_CHECKBOX_DISABED = "ic_checkbox_disabed_device_dnd_selector";

    public static final String IC_DND_ALL_56 = "ic_dnd_all_56";
    public static final String IC_DND_ALL_40 = "ic_dnd_all_40";
    public static final String IC_DND_ALL_64 = "ic_dnd_all_64";

    public static final String COMMON_IMAGE_ROUND_SELECTOR = "common_image_round_selector";

    public static final String LAYER_SWAP_ICON_CALL = "layer_swap_icon_call";
    public static final String LAYER_SWAP_MULTICALL_ICON_CALL = "layer_swap_multicall_icon_call";

    public static final String IC_DOWNLOAD_DISABLED_80 = "ic_download_disabled_80";
    public static final int IC_POPUP_NOTIFICATION_DOWNLOAD = hmi.common.resources.R.drawable
            .ic_popup_notification_download;




    public static final String COMMON_LIST_TRANSPARENT_SELECTOR = "color_master_transparent";
    public static final String WIDGET_TITLE_BG = "widget_title_bg";
    public static final String WIDGET_BG = "widget_bg";

    /**
     * Constant for list item button background.
     */
    public static final String ANIMATION = "three_dot_loading_animation";

    public static final String COLOR_BASE = "color_base";

    public static final String COLOR_DIVIDER = "color_divider";

    public static final String COLOR_SELECTED = "color_selected";
    public static final String IC_POPUP_NOTIFICATION_STAR = "ic_popup_notification_star";

    public static final int INVALID_SIGNAL_STRENGTH = -1;

    /**
     * @brief Constructor for PhoneDrawableConstants.
     */
    private PhoneDrawableConstants() {
           // Empty constructor to hide the implicit public one(SonarQube)
    }
}

