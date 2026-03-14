/**
 * @file        InfoModelManager.java
 * @brief       Manager class for info items
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Al Ameen M.
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.infomenu;

import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;

import java.util.ArrayList;
import java.util.List;

/**
 * The type Info model manager.
 */
public class InfoModelManager {

    /**
     * The Vehicle model.
     */
    private int mVehicleModel;
    /**
     * The Screen size.
     */
    private int mScreenSize;

    /**
     * Instantiates a new Info model manager.
     *
     * @param vehicleModel the vehicle model
     * @param screenSize   the screen size
     */
    public InfoModelManager(int vehicleModel, int screenSize) {
        this.mVehicleModel = vehicleModel;
        this.mScreenSize = screenSize;
    }

    /**
     * Gets models.
     *
     * @return the models
     */
    public List<InfoModel> getModels() {
        List<InfoModel> models = new ArrayList<>();
        if (mVehicleModel == PersonalAccountConstants.VehicleModel.TORO
                || mVehicleModel == PersonalAccountConstants.VehicleModel.STRADA) {
            models = getToroInfoModel();
        } else {
            models.addAll(getOtherInfoModel());
        }
        return models;
    }

    /**
     * Get other info model list.
     *
     * @return the list
     */
    private List<InfoModel> getOtherInfoModel() {
        List<InfoModel> mModels = new ArrayList<>();
        mModels.add(getScreenCustomInfo());
        mModels.add(getAppsInfo());
        mModels.add(getMediaInfo());
        mModels.add(getBluetoothInfo());
        if (mVehicleModel != PersonalAccountConstants.VehicleModel.DT25) {
            mModels.add(getNotificationInfo());
        }
        if (PersonalAccountServiceInterfaceManager.getInstance().getCloudConnectionStatus()) {
            mModels.add(getConnectedProfileInfo());
        }
        return mModels;
    }


    /**
     * Get toro info model list.
     *
     * @return the list
     */
    private List<InfoModel> getToroInfoModel() {
        List<InfoModel> mModels = new ArrayList<>();
        mModels.add(getScreenCustomInfo());
        mModels.add(getAppsInfo());
        mModels.add(getMediaInfo());
        mModels.add(getBluetoothInfo());
        mModels.add(getNotificationInfo());
        return mModels;
    }

    /**
     * Gets memory seat info.
     *
     * @return the memory seat info
     */
    private InfoModel getMemorySeatInfo() {
        InfoModel infoModel = new InfoModel();
        infoModel.setInfoTitle(hmi.common.resources.R.string.pa_title_profile_info_box1);
        if (isIconRequired()) {
            infoModel.setInfoDrawable(hmi.common.resources.R.drawable.ic_seat_0_56);
        }
        ArrayList<Integer> list = new ArrayList<>();
        list.add(hmi.common.resources.R.string.pa_title_profile_info_box1_item_1);
        list.add(hmi.common.resources.R.string.pa_title_profile_info_box1_item_2);
        infoModel.setInfoItems(list);
        return infoModel;
    }

    /**
     * Gets screen custom info.
     *
     * @return the screen custom info
     */
    private InfoModel getScreenCustomInfo() {
        InfoModel infoModel = new InfoModel();
        infoModel.setInfoTitle(hmi.common.resources.R.string.pa_title_profile_info_box2);
        if (isIconRequired()) {
            infoModel.setInfoDrawable(hmi.common.resources.R.drawable.ic_home_56);
        }
        ArrayList<Integer> list = new ArrayList<>();
        list.add(hmi.common.resources.R.string.pa_title_profile_info_box2_item_1);
        list.add(hmi.common.resources.R.string.pa_title_profile_info_box2_item_2);
        list.add(hmi.common.resources.R.string.pa_title_profile_info_box2_item_3);
        infoModel.setInfoItems(list);
        return infoModel;
    }

    /**
     * Gets apps info.
     *
     * @return the apps info
     */
    private InfoModel getAppsInfo() {
        InfoModel infoModel = new InfoModel();
        infoModel.setInfoTitle(hmi.common.resources.R.string.pa_title_profile_info_box3);
        if (isIconRequired()) {
            infoModel.setInfoDrawable(hmi.common.resources.R.drawable.ic_apps_56);
        }
        ArrayList<Integer> list = new ArrayList<>();
        list.add(hmi.common.resources.R.string.pa_title_profile_info_box3_item_1);
        list.add(hmi.common.resources.R.string.pa_title_profile_info_box3_item_2);

        infoModel.setInfoItems(list);
        return infoModel;
    }

    /**
     * Gets media info.
     *
     * @return the media info
     */
    private InfoModel getMediaInfo() {
        InfoModel infoModel = new InfoModel();
        infoModel.setInfoTitle(hmi.common.resources.R.string.pa_title_profile_info_box4);
        if (isIconRequired()) {
            infoModel.setInfoDrawable(hmi.common.resources.R.drawable.ic_music_56);
        }
        ArrayList<Integer> list = new ArrayList<>();
        list.add(hmi.common.resources.R.string.pa_title_profile_info_box4_item_1);
        list.add(hmi.common.resources.R.string.pa_title_profile_info_box4_item_2);
        list.add(hmi.common.resources.R.string.pa_title_profile_info_box4_item_3);
        infoModel.setInfoItems(list);
        return infoModel;
    }

    /**
     * Gets navigation info.
     *
     * @return the navigation info
     */
    private InfoModel getNavigationInfo() {
        InfoModel infoModel = new InfoModel();
        infoModel.setInfoTitle(hmi.common.resources.R.string.pa_title_profile_info_box5);
        if (isIconRequired()) {
            infoModel.setInfoDrawable(hmi.common.resources.R.drawable.ic_navigation_56);
        }
        ArrayList<Integer> list = new ArrayList<>();
        list.add(hmi.common.resources.R.string.pa_title_profile_info_box5_item_1);
        list.add(hmi.common.resources.R.string.pa_title_profile_info_box5_item_2);
        list.add(hmi.common.resources.R.string.pa_title_profile_info_box5_item_3);
        infoModel.setInfoItems(list);
        return infoModel;
    }

    /**
     * Gets connected profile info.
     *
     * @return the connected profile info
     */
    private InfoModel getConnectedProfileInfo() {
        InfoModel infoModel = new InfoModel();
        infoModel.setInfoTitle(hmi.common.resources.R.string.pa_title_connected_account);
        if (isIconRequired()) {
            infoModel.setInfoDrawable(hmi.common.resources.R.drawable.ic_cloud_56);
        }
        ArrayList<Integer> list = new ArrayList<>();
        list.add(hmi.common.resources.R.string.pa_title_connected_account_item_1);
        infoModel.setInfoItems(list);
        return infoModel;
    }

    /**
     * Gets bluetooth info.
     *
     * @return the bluetooth info
     */
    private InfoModel getBluetoothInfo() {
        InfoModel infoModel = new InfoModel();
        infoModel.setInfoTitle(hmi.common.resources.R.string.pa_title_profile_info_box7);
        if (isIconRequired()) {
            infoModel.setInfoDrawable(hmi.common.resources.R.drawable.ic_bluetooth_56);
        }
        ArrayList<Integer> list = new ArrayList<>();
        list.add(hmi.common.resources.R.string.pa_title_profile_info_box7_item_1);
        infoModel.setInfoItems(list);
        return infoModel;
    }

    /**
     * Gets notification info.
     *
     * @return the notification info
     */
    private InfoModel getNotificationInfo() {
        InfoModel infoModel = new InfoModel();
        infoModel.setInfoTitle(hmi.common.resources.R.string.pa_title_profile_info_box8);
        if (isIconRequired()) {
            infoModel.setInfoDrawable(hmi.common.resources.R.drawable.ic_notification_56);
        }
        ArrayList<Integer> list = new ArrayList<>();
        list.add(hmi.common.resources.R.string.pa_title_profile_info_box8_item_1);
        infoModel.setInfoItems(list);
        return infoModel;
    }

    /**
     * Is icon required boolean.
     *
     * @return the boolean
     */
    private boolean isIconRequired() {
        boolean isRequired = false;
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            isRequired = true;
        }
        return isRequired;
    }
}
