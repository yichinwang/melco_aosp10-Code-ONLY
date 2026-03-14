/**
 * @file EditMenuManager.java
 * @brief Edit menu list manager class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Al Ameen M.
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.editmenu;

import static com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.editmenu.EditMenuItem.TYPE_LIST;
import static com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.editmenu.EditMenuItem.TYPE_RADIO;

import android.content.Context;

import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;

import java.util.ArrayList;
import java.util.List;


/**
 * The type Edit menu manager.
 */
public class EditMenuManager {

    public static final String EMPTY = "";
    public static final String TEXT_EDIT_PROFILE_LIST_ITEM_EDIT_NAME
            = "pa_text_edit_profile_list_item_edit_name";
    public static final String TEXT_EDIT_PROFILE_LIST_ITEM_CHANGE_AVATAR
            = "pa_text_edit_profile_list_item_change_avatar";
    public static final String TEXT_EDIT_PROFILE_LIST_ITEM_MEMORY_SEAT
            = "pa_text_edit_profile_list_item_memory_seat_new";
    public static final String TEXT_EDIT_PROFILE_LIST_ITEM_POPUP_SIZE
            = "pa_text_edit_profile_list_item_popup_size_new";
    public static final String TEXT_EDIT_PROFILE_LIST_ITEM_CONNECT_CLOUD
            = "pa_button_text_fca_account";
    public static final String TEXT_EDIT_PROFILE_LIST_ITEM_TUTORIAL
            = "pa_button_text_tutorial";
    public static final String TEXT_EDIT_PROFILE_LIST_ITEM_DELETE_PROFILE
            = "pa_text_edit_profile_list_item_delete_profile";
    public static final String TEXT_EDIT_PROFILE_LIST_ITEM_PROFILE_INFO
            = "pa_text_edit_profile_list_item_profile_info";
    public static final String TEXT_EDIT_PROFILE_LIST_ITEM_VEHICLE_SETTINGS
            = "pa_text_edit_profile_list_item_vehicle_settings";

    /**
     * @brief Method to get the list of profile edit page menu.
     * @param vehicleModel : Current vehicle model.
     * @param screenSize : Size of the device screen.
     * @param context : Instance of context
     * @param memorySeatAvailability : Memory seat availability
     * @return list of menu items.
     */
    public static List<EditMenuItem> getEditItemList(int vehicleModel, int screenSize, Context context,
                                                     boolean memorySeatAvailability) {
        List<EditMenuItem> menuItems;
        switch (vehicleModel) {
            case PersonalAccountConstants.VehicleModel.TORO:
            case PersonalAccountConstants.VehicleModel.STRADA:
                menuItems = getProfileEditListToro();
                break;
            case PersonalAccountConstants.VehicleModel.DT:
            case PersonalAccountConstants.VehicleModel.DS:
            case PersonalAccountConstants.VehicleModel.DJ_D2:
            case PersonalAccountConstants.VehicleModel.RU:
            case PersonalAccountConstants.VehicleModel.G_CHEROKEE:
            case PersonalAccountConstants.VehicleModel.DT25:
                menuItems = getProfileEditListHdccDtDs(screenSize, context, memorySeatAvailability);
                break;
            case PersonalAccountConstants.VehicleModel.COMPASS:
            case PersonalAccountConstants.VehicleModel.RENEGADE:
                menuItems = getProfileEditListRenegade(screenSize, context);
                break;
            default:
                menuItems = getProfileEditList(screenSize, context);
                break;
        }
        return menuItems;
    }

    /**
     * Gets profile edit list.
     * @param context  Instance of context
     * @return the profile edit list
     */
    private static List<EditMenuItem> getProfileEditListRenegade(int screenSize, Context context) {
        List<EditMenuItem> menuItems = new ArrayList<>();
        EditMenuItem editMenuItem = new EditMenuItem(
                hmi.common.resources.R.string.pa_text_edit_profile_list_item_edit_name);
        editMenuItem.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_EDIT_NAME);
        menuItems.add(editMenuItem);
        EditMenuItem menuItemChangeAvatar =
                new EditMenuItem(hmi.common.resources.R.string.pa_text_edit_profile_list_item_change_avatar);
        menuItemChangeAvatar.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_CHANGE_AVATAR);
        menuItems.add(menuItemChangeAvatar);

        EditMenuItem menuItem = new EditMenuItem(
                hmi.common.resources.R.string.pa_text_edit_profile_list_item_popup_size_new, false);
        menuItem.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_POPUP_SIZE);
        if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
            menuItem.setListItemType(TYPE_LIST);
        } else {
            menuItem.setListItemType(TYPE_RADIO);
            menuItem.setRadio1Type(EditMenuItem.RADIO_TYPE_TEXT_WITH_RADIO);
            menuItem.setRadio2Type(EditMenuItem.RADIO_TYPE_TEXT_WITH_RADIO);
            menuItem.setRadio3Type(EditMenuItem.RADIO_TYPE_TEXT_WITH_RADIO);
            menuItem.setRadio1Name(context.getString(hmi.common.resources.R.string.pa_action_dialog_popup_size_off));
            menuItem.setRadio2Name(context.getString(hmi.common.resources.R.string.pa_action_dialog_popup_size_small));
            menuItem.setRadio3Name(context.getString(hmi.common.resources.R.string.pa_action_dialog_popup_size_large));
        }
        menuItems.add(menuItem);

        EditMenuItem editMenuVehicleSettings = new EditMenuItem(
                hmi.common.resources.R.string.pa_text_edit_profile_list_item_vehicle_settings,
                false);
        editMenuVehicleSettings.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_VEHICLE_SETTINGS);
        menuItems.add(editMenuVehicleSettings);

        EditMenuItem editMenuDelete = new EditMenuItem(
                hmi.common.resources.R.string.pa_text_edit_profile_list_item_delete_profile);
        editMenuDelete.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_DELETE_PROFILE);
        menuItems.add(editMenuDelete);

        EditMenuItem editMenuInfo = new EditMenuItem(
                hmi.common.resources.R.string.pa_text_edit_profile_list_item_profile_info);
        editMenuInfo.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_PROFILE_INFO);
        editMenuInfo.setNavDrawable(hmi.common.resources.R.drawable.ic_info_56);
        menuItems.add(editMenuInfo);

        return menuItems;
    }

    /**
     * Gets profile edit list.
     *
     * @param screenSize the screen size
     * @param context Instance of context
     * @return the profile edit list
     */
    private static List<EditMenuItem> getProfileEditList(int screenSize, Context context) {
        List<EditMenuItem> menuItems = new ArrayList<>();
        EditMenuItem editMenuItem = new EditMenuItem(
                hmi.common.resources.R.string.pa_text_edit_profile_list_item_edit_name);
        editMenuItem.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_EDIT_NAME);
        menuItems.add(editMenuItem);
        EditMenuItem menuItemChangeAvatar =
                new EditMenuItem(hmi.common.resources.R.string.pa_text_edit_profile_list_item_change_avatar);
        menuItemChangeAvatar.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_CHANGE_AVATAR);
        menuItems.add(menuItemChangeAvatar);

        if (PersonalAccountServiceInterfaceManager.getInstance().getCloudConnectionStatus()) {
            EditMenuItem editMenuFcaAccount = new EditMenuItem(
                    hmi.common.resources.R.string.pa_button_text_fca_account, false);
            editMenuFcaAccount.setListItemType(EditMenuItem.TYPE_CLOUD);
            editMenuFcaAccount.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_CONNECT_CLOUD);
            menuItems.add(editMenuFcaAccount);
        }

        EditMenuItem menuItem = new EditMenuItem(
                hmi.common.resources.R.string.pa_text_edit_profile_list_item_popup_size_new, false);
        menuItem.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_POPUP_SIZE);

        if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            menuItem.setListItemType(TYPE_LIST);
        } else if (screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            menuItem.setListItemType(TYPE_RADIO);
            menuItem.setRadio1Type(EditMenuItem.RADIO_TYPE_TEXT_WITH_RADIO);
            menuItem.setRadio2Type(EditMenuItem.RADIO_TYPE_TEXT_WITH_RADIO);
            menuItem.setRadio3Type(EditMenuItem.RADIO_TYPE_TEXT_WITH_RADIO);
            menuItem.setRadio1Name(context.getString(hmi.common.resources.R.string.pa_action_dialog_popup_size_off));
            menuItem.setRadio2Name(context.getString(hmi.common.resources.R.string.pa_action_dialog_popup_size_small));
            menuItem.setRadio3Name(context.getString(hmi.common.resources.R.string.pa_action_dialog_popup_size_large));
        } else {
            menuItem.setListItemType(TYPE_RADIO);
            menuItem.setRadio1Name(context.getString(hmi.common.resources.R.string.pa_action_dialog_popup_size_off));
            menuItem.setRadio2Name(context.getString(hmi.common.resources.R.string.pa_action_dialog_popup_size_small));
            menuItem.setRadio3Name(context.getString(hmi.common.resources.R.string.pa_action_dialog_popup_size_large));
        }
        menuItems.add(menuItem);

        EditMenuItem editMenuDelete = new EditMenuItem(
                hmi.common.resources.R.string.pa_text_edit_profile_list_item_delete_profile);
        editMenuDelete.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_DELETE_PROFILE);
        menuItems.add(editMenuDelete);

        EditMenuItem editMenuInfo = new EditMenuItem(
                hmi.common.resources.R.string.pa_text_edit_profile_list_item_profile_info);
        editMenuInfo.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_PROFILE_INFO);
        editMenuInfo.setNavDrawable(hmi.common.resources.R.drawable.ic_info_56);
        menuItems.add(editMenuInfo);

        EditMenuItem editMenuTutorial = new EditMenuItem(
                hmi.common.resources.R.string.pa_button_text_tutorial);
        editMenuTutorial.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_TUTORIAL);
        menuItems.add(editMenuTutorial);

        EditMenuItem editMenuVehicleSettings = new EditMenuItem(
                hmi.common.resources.R.string.pa_text_edit_profile_list_item_vehicle_settings,
                false);
        editMenuVehicleSettings.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_VEHICLE_SETTINGS);
        menuItems.add(editMenuVehicleSettings);

        return menuItems;
    }

    /**
     * @brief Gets profile list for SR22 car models
     * @param screenSize : screen size of the variant
     * @param context : Instance of context
     * @param memorySeatAvailability : Memory seat availability
     * @return the profile list for SR22 car models
     */
    private static List<EditMenuItem> getProfileEditListHdccDtDs(int screenSize, Context context,
                                                                 boolean memorySeatAvailability) {
        List<EditMenuItem> menuItems = new ArrayList<>();
        EditMenuItem editMenuItem = new EditMenuItem(
                hmi.common.resources.R.string.pa_text_edit_profile_list_item_edit_name);
        editMenuItem.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_EDIT_NAME);
        menuItems.add(editMenuItem);

        EditMenuItem menuItemChangeAvatar =
                new EditMenuItem(hmi.common.resources.R.string.pa_text_edit_profile_list_item_change_avatar);
        menuItemChangeAvatar.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_CHANGE_AVATAR);
        menuItems.add(menuItemChangeAvatar);

        if (PersonalAccountServiceInterfaceManager.getInstance().getCloudConnectionStatus()) {
            EditMenuItem editMenuFcaAccount = new EditMenuItem(
                    hmi.common.resources.R.string.pa_button_text_fca_account, false);
            editMenuFcaAccount.setListItemType(EditMenuItem.TYPE_CLOUD);
            editMenuFcaAccount.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_CONNECT_CLOUD);
            menuItems.add(editMenuFcaAccount);
        }

        EditMenuItem menuItem1 = new EditMenuItem(
                hmi.common.resources.R.string.pa_text_edit_profile_list_item_memory_seat_new, false);
        menuItem1.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_MEMORY_SEAT);

        if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
            menuItem1.setListItemType(TYPE_LIST);
        } else if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            menuItem1.setListItemType(TYPE_RADIO);

            menuItem1.setRadio1Type(EditMenuItem.RADIO_TYPE_TEXT_WITH_RADIO);
            menuItem1.setRadio1Name(context.getString(hmi.common.resources
                    .R.string.pa_memory_seat_action_btn_none_text));

            menuItem1.setRadio2Type(EditMenuItem.RADIO_TYPE_IMAGE_WITH_RADIO);
            menuItem1.setRadio2Drawable(hmi.common.resources.R.drawable.ic_memory_seat_large_1_64);

            menuItem1.setRadio3Type(EditMenuItem.RADIO_TYPE_IMAGE_WITH_RADIO);
            menuItem1.setRadio3Drawable(hmi.common.resources.R.drawable.ic_memory_seat_large_2_64);
        } else {
            menuItem1.setListItemType(TYPE_RADIO);

            menuItem1.setRadio1Type(EditMenuItem.RADIO_TYPE_TEXT_WITH_RADIO);
            menuItem1.setRadio1Name(context.getString(hmi.common.resources
                    .R.string.pa_memory_seat_action_btn_none_text));

            menuItem1.setRadio2Type(EditMenuItem.RADIO_TYPE_IMAGE_WITH_RADIO);
            menuItem1.setRadio2Drawable(hmi.common.resources.R.drawable.ic_memory_seat_large_1_64);

            menuItem1.setRadio3Type(EditMenuItem.RADIO_TYPE_IMAGE_WITH_RADIO);
            menuItem1.setRadio3Drawable(hmi.common.resources.R.drawable.ic_memory_seat_large_2_64);
        }

        if (memorySeatAvailability) {
            menuItems.add(menuItem1);
        }

        EditMenuItem menuItem2 = new EditMenuItem(
                hmi.common.resources.R.string.pa_text_edit_profile_list_item_popup_size_new, false);
        menuItem2.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_POPUP_SIZE);
        if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
            menuItem2.setListItemType(TYPE_LIST);
        } else if  (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            menuItem2.setListItemType(TYPE_RADIO);
            menuItem2.setRadio1Type(EditMenuItem.RADIO_TYPE_TEXT_WITH_RADIO);
            menuItem2.setRadio2Type(EditMenuItem.RADIO_TYPE_TEXT_WITH_RADIO);
            menuItem2.setRadio3Type(EditMenuItem.RADIO_TYPE_TEXT_WITH_RADIO);
            menuItem2.setRadio1Name(context.getString(hmi.common.resources.R.string.pa_action_dialog_popup_size_off));
            menuItem2.setRadio2Name(context.getString(hmi.common.resources.R.string.pa_action_dialog_popup_size_small));
            menuItem2.setRadio3Name(context.getString(hmi.common.resources.R.string.pa_action_dialog_popup_size_large));
        } else {
            menuItem2.setListItemType(TYPE_RADIO);
            menuItem2.setRadio1Type(EditMenuItem.RADIO_TYPE_TEXT_WITH_RADIO);
            menuItem2.setRadio2Type(EditMenuItem.RADIO_TYPE_TEXT_WITH_RADIO);
            menuItem2.setRadio3Type(EditMenuItem.RADIO_TYPE_TEXT_WITH_RADIO);
            menuItem2.setRadio1Name(context.getString(hmi.common.resources.R.string.pa_action_dialog_popup_size_off));
            menuItem2.setRadio2Name(context.getString(hmi.common.resources.R.string.pa_action_dialog_popup_size_small));
            menuItem2.setRadio3Name(context.getString(hmi.common.resources.R.string.pa_action_dialog_popup_size_large));
        }

        menuItems.add(menuItem2);

        EditMenuItem editMenuDelete = new EditMenuItem(
                hmi.common.resources.R.string.pa_text_edit_profile_list_item_delete_profile);
        editMenuDelete.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_DELETE_PROFILE);
        menuItems.add(editMenuDelete);

        EditMenuItem editMenuInfo = new EditMenuItem(
                hmi.common.resources.R.string.pa_text_edit_profile_list_item_profile_info);
        editMenuInfo.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_PROFILE_INFO);
        editMenuInfo.setNavDrawable(hmi.common.resources.R.drawable.ic_info_56);
        menuItems.add(editMenuInfo);

        EditMenuItem editMenuTutorial = new EditMenuItem(
                hmi.common.resources.R.string.pa_button_text_tutorial);
        editMenuTutorial.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_TUTORIAL);
        menuItems.add(editMenuTutorial);

        EditMenuItem editMenuVehicleSettings = new EditMenuItem(
                hmi.common.resources.R.string.pa_text_edit_profile_list_item_vehicle_settings,
                false);
        editMenuVehicleSettings.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_VEHICLE_SETTINGS);
        menuItems.add(editMenuVehicleSettings);

        return menuItems;
    }

    /**
     * @brief Gets profile edit list g cherokee.
     * @param context : Instance of context
     * @param memorySeatAvailability : Memory seat availability
     * @return the profile edit list g cherokee
     */
    private static List<EditMenuItem> getProfileEditListGCherokee(Context context, boolean memorySeatAvailability) {
        List<EditMenuItem> menuItems = new ArrayList<>();
        EditMenuItem editMenuItem = new EditMenuItem(
                hmi.common.resources.R.string.pa_text_edit_profile_list_item_edit_name);
        editMenuItem.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_EDIT_NAME);
        menuItems.add(editMenuItem);

        EditMenuItem menuItemChangeAvatar =
                new EditMenuItem(hmi.common.resources.R.string.pa_text_edit_profile_list_item_change_avatar);
        menuItemChangeAvatar.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_CHANGE_AVATAR);
        menuItems.add(menuItemChangeAvatar);

        EditMenuItem menuItem1 = new EditMenuItem(
                hmi.common.resources.R.string.pa_text_edit_profile_list_item_memory_seat_new, false);
        menuItem1.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_MEMORY_SEAT);
        menuItem1.setListItemType(TYPE_RADIO);

        menuItem1.setRadio1Type(EditMenuItem.RADIO_TYPE_TEXT_WITH_RADIO);
        menuItem1.setRadio1Name(context.getString(hmi.common.resources
                .R.string.pa_memory_seat_action_btn_none_text));

        menuItem1.setRadio2Type(EditMenuItem.RADIO_TYPE_IMAGE_WITH_RADIO);
        menuItem1.setRadio2Drawable(hmi.common.resources.R.drawable.ic_memory_seat_large_1_64);

        menuItem1.setRadio3Type(EditMenuItem.RADIO_TYPE_IMAGE_WITH_RADIO);
        menuItem1.setRadio3Drawable(hmi.common.resources.R.drawable.ic_memory_seat_large_2_64);

        if (memorySeatAvailability) {
            menuItems.add(menuItem1);
        }

        EditMenuItem menuItem2 = new EditMenuItem(
                hmi.common.resources.R.string.pa_text_edit_profile_list_item_popup_size_new, false);
        menuItem2.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_POPUP_SIZE);
        menuItem2.setListItemType(TYPE_RADIO);
        menuItem2.setRadio1Type(EditMenuItem.RADIO_TYPE_TEXT_WITH_RADIO);
        menuItem2.setRadio2Type(EditMenuItem.RADIO_TYPE_TEXT_WITH_RADIO);
        menuItem2.setRadio3Type(EditMenuItem.RADIO_TYPE_TEXT_WITH_RADIO);
        menuItem2.setRadio1Name(context.getString(hmi.common.resources.R.string.pa_action_dialog_popup_size_off));
        menuItem2.setRadio2Name(context.getString(hmi.common.resources.R.string.pa_action_dialog_popup_size_small));
        menuItem2.setRadio3Name(context.getString(hmi.common.resources.R.string.pa_action_dialog_popup_size_large));
        menuItems.add(menuItem2);

        EditMenuItem editMenuVehicleSettings = new EditMenuItem(
                hmi.common.resources.R.string.pa_text_edit_profile_list_item_vehicle_settings,
                false);
        editMenuVehicleSettings.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_VEHICLE_SETTINGS);
        menuItems.add(editMenuVehicleSettings);

        EditMenuItem editMenuDelete = new EditMenuItem(
                hmi.common.resources.R.string.pa_text_edit_profile_list_item_delete_profile);
        editMenuDelete.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_DELETE_PROFILE);
        menuItems.add(editMenuDelete);

        EditMenuItem editMenuInfo = new EditMenuItem(
                hmi.common.resources.R.string.pa_text_edit_profile_list_item_profile_info);
        editMenuInfo.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_PROFILE_INFO);
        editMenuInfo.setNavDrawable(hmi.common.resources.R.drawable.ic_info_56);
        menuItems.add(editMenuInfo);

        EditMenuItem editMenuTutorial = new EditMenuItem(
                hmi.common.resources.R.string.pa_button_text_tutorial);
        editMenuTutorial.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_TUTORIAL);
        menuItems.add(editMenuTutorial);

        return menuItems;
    }

    /**
     * Gets profile edit list toro.
     *
     * @return the profile edit list toro
     */
    private static List<EditMenuItem> getProfileEditListToro() {
        List<EditMenuItem> menuItems = new ArrayList<>();
        EditMenuItem editMenuItem = new EditMenuItem(
                hmi.common.resources.R.string.pa_text_edit_profile_list_item_edit_name);
        editMenuItem.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_EDIT_NAME);
        menuItems.add(editMenuItem);

        EditMenuItem menuItemChangeAvatar =
                new EditMenuItem(hmi.common.resources.R.string.pa_text_edit_profile_list_item_change_avatar);
        menuItemChangeAvatar.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_CHANGE_AVATAR);
        menuItems.add(menuItemChangeAvatar);

        EditMenuItem editMenuPopUp = new EditMenuItem(
                hmi.common.resources.R.string.pa_text_edit_profile_list_item_popup_size_new, false);
        editMenuPopUp.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_POPUP_SIZE);
        menuItems.add(editMenuPopUp);

        EditMenuItem editMenuVehicleSettings = new EditMenuItem(
                hmi.common.resources.R.string.pa_text_edit_profile_list_item_vehicle_settings,
                false);
        editMenuVehicleSettings.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_VEHICLE_SETTINGS);
        menuItems.add(editMenuVehicleSettings);

        EditMenuItem editMenuDelete = new EditMenuItem(
                hmi.common.resources.R.string.pa_text_edit_profile_list_item_delete_profile);
        editMenuDelete.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_DELETE_PROFILE);
        menuItems.add(editMenuDelete);

        EditMenuItem editMenuInfo = new EditMenuItem(
                hmi.common.resources.R.string.pa_text_edit_profile_list_item_profile_info);
        editMenuInfo.setMenuHint(TEXT_EDIT_PROFILE_LIST_ITEM_PROFILE_INFO);
        editMenuInfo.setNavDrawable(hmi.common.resources.R.drawable.ic_info_56);
        menuItems.add(editMenuInfo);

        return menuItems;
    }
}
