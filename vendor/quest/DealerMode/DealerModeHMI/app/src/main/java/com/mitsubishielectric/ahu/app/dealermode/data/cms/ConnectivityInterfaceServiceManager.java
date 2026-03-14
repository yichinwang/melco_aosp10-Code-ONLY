/**
 * @file      ConnectivityInterfaceServiceManager.java
 * @brief     ConnectivityInterfaceServiceManager class provides interface
 *            between CMS service and dealermode application.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Elakiya
 */

package com.mitsubishielectric.ahu.app.dealermode.data.cms;

import static android.content.Context.MODE_PRIVATE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.SUCCESS_STATUS;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.dealermode.common.components.DealerModeProperty;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModeListItem;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModePropertyPool;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


/**
 * @brief ConnectivityInterfaceServiceManager class provides interface
 *        between CMS service and dealermode application.
 */
public class ConnectivityInterfaceServiceManager implements IConnectivityInterfaceServiceManager {

    /**
     * Member variable to hold the static instance of ConnectivityInterfaceServiceManager.
     */
    private static ConnectivityInterfaceServiceManager sConnectivityInterface;

    /**
     * Constant variable for shared preference file name.
     */
    private static final String MY_PREFS_NAME = "WIFI_CHANNELS";

    /**
     * Constant variable for shared preference stored value key name for channel.
     */
    private static final String MY_PREFS_KEY = "CHANNEL";

    /**
     * Constant variable for shared preference stored value key name for property Id.
     */
    private static final String MY_PREFS_PROPERTY_ID = "PROPERTY_ID";

    /**
     * Member variable to store the selected channel.
     */
    private int mSelectedChannel;

    /**
     * Member variable to store the selected property Id.
     */
    private int mSelectedPropertyId;

    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogerInstance;

    /**
     * Instance of DealerModePropertyPool.
     */
    private DealerModePropertyPool mDealerModePropertyPool;

    /**
     * Instance of DealerModeProperty.
     */
    private DealerModeProperty mChangedDealerModeId;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Variable for DefaultChannels list.
     */
    private int[] mDefaultChannels = {1, 6, 11, 36, 40, 44, 48, 149, 153, 157, 161, 165};

    /**
     * Variable for CommonChannels list.
     */
    private List<Integer> mCommonChannels;



    private IConnectionManagementServiceCallback mConnectionManagementServiceCallback = new
            IConnectionManagementServiceCallback.Stub() {
        @Override
        public void onFinish(int status) throws RemoteException {
            mLogerInstance.info(DealerModeLogIds.CONN_INT_SERVICE_MANGER_ONFINISH_CALLBACK_STATUS, status);
            String previousChannel = getSelectedChannel(mContext.getApplicationContext());
            int previousChannelPropertyId = getSelectedChannelPropertyId();
            if (status == SUCCESS_STATUS) {
                setSelectedChannel(mSelectedChannel, mSelectedPropertyId);
                } else {
                if (previousChannel.equals(DealerModeHmiConstants.DEFAULT_KEY)) {
                    updateData(DealerModeHmiConstants.DealerModeMainList
                                    .SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_DEFAULT,
                            String.valueOf(DealerModeHmiConstants.ToggleSelection.CHECKED));
                    updateData(mSelectedPropertyId, String.valueOf(DealerModeHmiConstants
                            .ToggleSelection.NOT_CHECKED));
                } else {
                    updateData(mSelectedPropertyId, String.valueOf(DealerModeHmiConstants
                            .ToggleSelection.NOT_CHECKED));
                    updateData(previousChannelPropertyId,
                            String.valueOf(DealerModeHmiConstants.ToggleSelection.CHECKED));
                }
            }
        }

        /**
         * @brief Called when need to set setProjectionChannel.
         * @param selectedChannel : int value to store in shared prefrence.
         * @param selectedPropertyId : egnmode propertyId of the selected channel.
         */
        private void setSelectedChannel(int selectedChannel, int selectedPropertyId) {
            SharedPreferences.Editor mEditor = mContext.getApplicationContext()
                    .getSharedPreferences(MY_PREFS_NAME, MODE_PRIVATE).edit();
            mEditor.putInt(MY_PREFS_KEY, selectedChannel);
            mEditor.putInt(MY_PREFS_PROPERTY_ID, selectedPropertyId);
            mEditor.apply();
            mLogerInstance.info(DealerModeLogIds.CONN_INT_SERVICE_MANGER_ONFINISH_CALLBACK_SAVED_IN_SP);
        }

        /**
         * @brief method to update Data to the property pool.
         * @param propertyId : property Id
         * @param propertyValue : property Value
         */
        private void updateData(int propertyId, String propertyValue) {
            List<DealerModeListItem> detailList = mDealerModePropertyPool
                    .getDealerModeDetailList();
            for (int i = 0; i < detailList.size(); i++) {
                if (detailList.get(i).getPropertyId() == propertyId) {
                    detailList.get(i).setPropertyValue(propertyValue);
                    break;
                }
            }
            mDealerModePropertyPool.setDealerModeDetailList(detailList);
            mChangedDealerModeId.setPropertyData(propertyId);
        }


    };

    /**
     * @brief Constructor of ConnectivityInterfaceServiceManager class.
     */
    public ConnectivityInterfaceServiceManager() {
        entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
        mDealerModePropertyPool = DealerModePropertyPool.getInstance();
        mCommonChannels = new ArrayList<>();

        //Get all observable properties for DealerMode front
        if (mDealerModePropertyPool != null) {
            mChangedDealerModeId = mDealerModePropertyPool.getObservable(DealerModeHmiConstants
                    .DealerModePropertyId.DEALER_MODE_CHANGED_ID);
        } else {
            mLogerInstance.info(DealerModeLogIds
                    .CMS_SERVICE_INTERFACE_MANAGER_PROPERTYPOOL_NOT_INITIALIZED);
        }
        exitLog();
    }

    /**
     * @brief Method to get static instance of ConnectivityInterfaceServiceManager.
     * @return ConnectivityInterfaceServiceManager : Instance of ConnectivityInterfaceServiceManager.
     */
    public static ConnectivityInterfaceServiceManager getInstance() {
        entryLog();
        exitLog();
        if (sConnectivityInterface == null) {
            sConnectivityInterface = new ConnectivityInterfaceServiceManager();
        }
        return sConnectivityInterface;
    }

    /**
     * @brief Called when need to set Context.
     * @param context : context of fragment.
     */
    public void setContext(Context context) {
        mContext = context;
    }

    /**
     * @brief Called to get Supported wifi channels.
     * @param value : int value to check.
     * @param state : boolean value to compare.
     * @return mCommonChannels : list of common wifi channels.
     */
    public List<Integer> getSupportedWiFiChannels(int value, boolean state) {
        int[] mWifiChannellist = ConnectionManagementServiceManager.getInstance()
                .getSupportedWiFiChannels(value, state);
        mLogerInstance.info(DealerModeLogIds
                        .CONN_INT_SERVICE_MANGER_GET_SUPPORTED_WIFI_CHANNELS_UNSORTED_FROM_SERVICE,
                Arrays.toString(mWifiChannellist));

        mCommonChannels.clear();
        for (int i = 0; i < mDefaultChannels.length; i++) {
            for (int j = 0; j < mWifiChannellist.length; j++) {
                if (mDefaultChannels[i] == mWifiChannellist[j]) {
                    mCommonChannels.add(mDefaultChannels[i]);
                }
            }
        }
        mLogerInstance.info(DealerModeLogIds
                        .CONN_INT_SERVICE_MANGER_GET_SUPPORTED_WIFI_CHANNELS_SORTED_COMMON_CHANNELS_SIZE,
                mCommonChannels.size());
        mLogerInstance.info(DealerModeLogIds
                        .CONN_INT_SERVICE_MANGER_GET_SUPPORTED_WIFI_CHANNELS_SORTED_COMMON_CHANNELS,
                mCommonChannels.toString());
        return new ArrayList<>(mCommonChannels);
    }

    /**
     * @brief Called to check is common.
     * @param value : int value to check.
     * @return isCommon : boolean value to check the requested value is
     *         common in both default and CMS provided channels.
     */
    public boolean isCommon(int value) {
        return mCommonChannels.contains(value);
    }


    /**
     * @brief Called to get selected Channel's propertyId.
     * @return  propertyId : integer value to return.
     */
    public int getSelectedChannelPropertyId() {
        SharedPreferences prefs = mContext.getApplicationContext().getSharedPreferences(MY_PREFS_NAME, MODE_PRIVATE);
        int propertyId = prefs.getInt(MY_PREFS_PROPERTY_ID, 0);
        mLogerInstance.info(DealerModeLogIds
                .CONN_INT_SERVICE_MANGER_GET_SELECTED_CHANNEL_PROPERTY_ID, propertyId);
        return propertyId;
    }

    /**
     * @brief Called when need to set setProjectionChannel.
     * @param channel : int value to store in shared prefrence.
     * @param propertyId : dealermode propertyId.
     */
    @Override
    public void setProjectionChannel(int channel, int propertyId) {
        mSelectedChannel = channel;
        mSelectedPropertyId = propertyId;
        ConnectionManagementServiceManager.getInstance()
                .setProjectionChannelForDebug(mSelectedChannel, mConnectionManagementServiceCallback);
        mLogerInstance.info(DealerModeLogIds
                .CONN_INT_SERVICE_MANGER_SET_PROJECTION_CHANNEL, mSelectedChannel);
    }

    /**
     * @brief Method to set binder of CMSService.
     * @param cmsServiceBinder : Binder instance of CMSService.
     */
    @Override
    public void setCmsBinder(IBinder cmsServiceBinder) {
        entryLog();
        if (cmsServiceBinder != null) {
            ConnectionManagementServiceManager.setBinder(cmsServiceBinder);
            mLogerInstance.debug(DealerModeLogIds
                    .CONN_INT_SERVICE_MANGER_BINDER_SET_SUCCESSFUL);
            getSupportedWiFiChannels(0, false);
        } else {
            mLogerInstance.warn(DealerModeLogIds
                    .DALER_MODE_CONNECTIVITYINTERFACEMANAGER_SET_CMSBINDERSERVICE_NULL);
        }
        exitLog();
    }


    /**
     * @brief Called to get selected Channels.
     * @brief  applicationContext : application context
     * @return  idName : string value to return.
     */

    @Override
    public String getSelectedChannel(Context applicationContext) {
        SharedPreferences prefs = applicationContext.getSharedPreferences(MY_PREFS_NAME, MODE_PRIVATE);
        int idName = prefs.getInt(MY_PREFS_KEY, 0);
        mLogerInstance.info(DealerModeLogIds
                .CONN_INT_SERVICE_MANGER_GET_SELECTED_CHANNEL, idName);
        return String.valueOf(idName);
    }

}
