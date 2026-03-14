/**
 * @file CloudInfoMenuManager.java
 * @brief cloud info manager class
 * @copyright COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Ashil.
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.cloudinfomenu;

import android.content.Context;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;

import java.util.ArrayList;
import java.util.List;

public class CloudInfoMenuManager {

    /**
     * VIEW type of the cloud item heading with image
     */
    public static final int VIEW_TYPE_HEADING = 0;

    /**
     * VIEW type of the cloud item content with image
     */
    public static final int VIEW_TYPE_CONTENT_WITH_IMAGE = 1;

    /**
     * VIEW type of the cloud item heading and content
     */
    public static final int VIEW_TYPE_HEADING_WITH_CONTENT = 2;

    private static final int VIEW_HEADING_PERSONALIZATION =
            hmi.common.resources.R.string.pa_cloud_info_personalization;

    private static final int VIEW_HEADING_PERSONALIZATION_ITEM_1 =
            hmi.common.resources.R.string.pa_cloud_info_personalization_item_1;

    private static final int VIEW_HEADING_APP_STORE =
            hmi.common.resources.R.string.pa_cloud_info_app_store;

    private static final int VIEW_HEADING_APP_STORE_ITEM_1 =
            hmi.common.resources.R.string.pa_cloud_info_app_store_item_1;

    private static final int VIEW_HEADING_MARKETPLACE =
            hmi.common.resources.R.string.pa_cloud_info_marketplace;

    private static final int VIEW_HEADING_MARKETPLACE_ITEM_1 =
            hmi.common.resources.R.string.pa_cloud_info_marketplace_item_1;

    private static final int VIEW_HEADING_CONNECTED_NAV =
            hmi.common.resources.R.string.pa_cloud_info_connected_navigation;

    private static final int VIEW_HEADING_CONNECTED_NAV_ITEM_1 =
            hmi.common.resources.R.string.pa_cloud_info_connected_navigation_item_1;

    private static final int VIEW_CONTENT_ACCOUNT_ITEM_1 =
            hmi.common.resources.R.string.pa_cloud_info_account_item_1;

    private static final int VIEW_CONTENT_LOCAL_ACCOUNT_ITEM_1 =
            hmi.common.resources.R.string.pa_cloud_info_local_profile_item_1;

    /**
     * Context instance
     */
    private Context mContext;

    /**
     * @brief Constructor
     * @param context instance of Context
     */
    public CloudInfoMenuManager(Context context) {
        mContext = context;
    }

    /**
     * @brief Method get cloud info items
     * @return List of CloudInfoModel
     */
    public List<CloudInfoModel> getInfoList() {
        List<CloudInfoModel> itemList = new ArrayList<>();
        itemList.add(getCloudAccountHeading());
        itemList.add(getLocalAccountHeading());
        itemList.add(getContentWithImageItem(VIEW_CONTENT_ACCOUNT_ITEM_1, true));
        itemList.add(getContentWithImageItem(VIEW_CONTENT_LOCAL_ACCOUNT_ITEM_1, false));

        CloudInfoModel personalizationModel = getHeadingWithContentItem(VIEW_HEADING_PERSONALIZATION,
                VIEW_HEADING_PERSONALIZATION_ITEM_1, true);
        itemList.add(personalizationModel);
        itemList.add(personalizationModel);

        itemList.add(getHeadingWithContentItem(VIEW_HEADING_APP_STORE,
                VIEW_HEADING_APP_STORE_ITEM_1, true));
        itemList.add(getHeadingWithContentItem(VIEW_HEADING_APP_STORE,
                VIEW_HEADING_APP_STORE_ITEM_1, false));

        itemList.add(getHeadingWithContentItem(VIEW_HEADING_MARKETPLACE,
                VIEW_HEADING_MARKETPLACE_ITEM_1, true));
        itemList.add(getHeadingWithContentItem(VIEW_HEADING_MARKETPLACE,
                VIEW_HEADING_MARKETPLACE_ITEM_1, false));

        itemList.add(getHeadingWithContentItem(VIEW_HEADING_CONNECTED_NAV,
                VIEW_HEADING_CONNECTED_NAV_ITEM_1, true));
        itemList.add(getHeadingWithContentItem(VIEW_HEADING_CONNECTED_NAV,
                VIEW_HEADING_CONNECTED_NAV_ITEM_1, false));

        return itemList;
    }

    /**
     * @brief Method to get heading Cloud
     * @return CloudInfoModel
     */
    private CloudInfoModel getCloudAccountHeading() {
        CloudInfoModel model = new CloudInfoModel();
        String content = mContext.getString(hmi.common.resources
                .R.string.pa_button_text_fca_account);
        String connectedText = mContext.getString(hmi.common.resources
                .R.string.pa_title_connected_account);
        String heading = "";
        int vehicleModel = PersonalAccountServiceInterfaceManager.getInstance().getVehicleModel();
        if (vehicleModel == PersonalAccountConstants.VehicleModel.DT25) {
            heading = connectedText;
        } else {
            heading = String.format(content, UiConstants.BRAND_NAME_FCA);

        }
        model.setHeading(heading);
        model.setShowCloudIcon(true);
        model.setViewType(VIEW_TYPE_HEADING);
        return model;
    }

    /**
     * @brief Method to get heading Local
     * @return CloudInfoModel
     */
    private CloudInfoModel getLocalAccountHeading() {
        CloudInfoModel model = new CloudInfoModel();
        String heading = mContext.getString(hmi.common.resources.R.string.pa_cloud_info_local_profile);
        model.setHeading(heading);
        model.setShowCloudIcon(false);
        model.setViewType(VIEW_TYPE_HEADING);
        return model;
    }

    /**
     * @brief Method to content with image item
     * @param content content resource id
     * @param showCloudIcon to show multiple icon
     * @return CloudInfoModel
     */
    private CloudInfoModel getContentWithImageItem(int content, boolean showCloudIcon) {
        CloudInfoModel model = new CloudInfoModel();
        String heading = mContext.getString(content);
        model.setContent(heading);
        model.setShowCloudIcon(showCloudIcon);
        model.setViewType(VIEW_TYPE_CONTENT_WITH_IMAGE);
        return model;
    }

    /**
     * @brief Method to get heading with content item
     * @param heading heading resource id
     * @param content content resource id
     * @param isGrey item disable or enabled
     * @return CloudInfoModel
     */
    private CloudInfoModel getHeadingWithContentItem(int heading, int content, boolean isGrey) {
        CloudInfoModel model = new CloudInfoModel();
        String mHeading = mContext.getString(heading);
        model.setHeading(mHeading);
        String mContent = mContext.getString(content);
        model.setContent(mContent);
        model.setViewEnabled(isGrey);
        model.setViewType(VIEW_TYPE_HEADING_WITH_CONTENT);
        return model;
    }

}
