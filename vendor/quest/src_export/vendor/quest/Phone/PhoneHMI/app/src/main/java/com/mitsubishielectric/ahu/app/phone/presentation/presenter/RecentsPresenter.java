/**
 * @file        RecentsPresenter.java
 * @brief       Presenter class for recents.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Reshma C R
 */

package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.domain.model.IRecentsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.RecentsModel;
import com.mitsubishielectric.ahu.app.phone.presentation.view.ContactInfoFragment.IRecentListViewListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IRecentWidgetStatusListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IRecentsView;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.RecentData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @brief Presenter class used for the communication between RecentsPresenter and RecentsView.
 */
public class RecentsPresenter implements IRecentsPresenter, IRecentsModel.IStatusChange,
        IRecentsModel.IPersonalActStatusChange, IRecentsModel.IMissedCallAndDndAlertChange {

    /**
     * Constants for handling log message
     */
    private static final String LOG_MSG_RECENTS_VIEW_NULL = "Instance of RecentsView is null!";

    /**
     * Static instance of RecentsPresenter.
     */
    private static IRecentsPresenter sInstance = null;

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Model instance of recents.
     */
    private final IRecentsModel mRecentsModel;

    /**
     * List of IRecentsView.
     */
    private CopyOnWriteArrayList<IRecentsView> mRecentsViewList;

    /**
     * List of IRecentDownloadStatusListener.
     */
    private CopyOnWriteArrayList<IRecentWidgetStatusListener> mRecentWidgetStatusListeners;

    /**
     * Instance of IRecentListViewListener.
     */
    private IRecentListViewListener mRecentListViewListener = null;

    /**
     * Hashmap used for storing recent list with zero count.
     */
    private HashMap<String, Boolean> mZeroRecentListMap = new HashMap<>();

    /**
     * HashMap to store the Connection Map
     */
    private ConcurrentHashMap<String, Map<Integer, Integer>> mConnectionMap = new ConcurrentHashMap<>();

    /**
     * @brief Constructor used to set phone book model and phone book view objects.
     * @param context : reference to context
     */
    private RecentsPresenter(Context context) {
        mRecentsViewList = new CopyOnWriteArrayList<>();
        mRecentWidgetStatusListeners = new CopyOnWriteArrayList<>();
        mRecentsModel = RecentsModel.getInstance(context);
        //code smell fix
        setListener();
    }

    /**
     * @brief Method used to set listener.
     */
    private void setListener() {
        TraceLog.entryLog();
        mRecentsModel.setStatusChangeListener(this);
        mRecentsModel.setPersonalActStatusChangeListener(this);
        mRecentsModel.setMissedCallAlertAndDndListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for singleton class creation.
     * @param context : Represents to context
     */
    public static synchronized IRecentsPresenter getInstance(Context context) {
        TraceLog.entryLog();
        if (sInstance == null && context != null) {
            sInstance = new RecentsPresenter(context);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Instance already exist");
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Overridden function used to add listener of CallbackManager.
     */
    @Override
    public void addListener() {
        TraceLog.entryLog();
        mRecentsModel.addListener();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to remove listener of CallbackManager.
     */
    @Override
    public void removeListener() {
        TraceLog.entryLog();
        mRecentsModel.removeListener();
        TraceLog.exitLog();
    }

    /**
     * @brief The method is to add the view.
     * @param phoneBookView : View class reference.
     */
    @Override
    public void addView(IRecentsView phoneBookView) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_RP_ADD_VIEW);
        if (phoneBookView != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "IRecentsView is not null");
            mRecentsViewList.add(phoneBookView);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RP_AV_IRCNTS_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The method is to remove the view.
     * @param phoneBookView : View class object to be removed.
     */
    @Override
    public void removeView(IRecentsView phoneBookView) {
        TraceLog.entryLog();

        if (phoneBookView != null) {
            mRecentsViewList.remove(phoneBookView);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RP_RV_IRCNTS_VIEW_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used for getting the connection status of HFP profile.
     * @return int : Returns the HFP profile connection status.
     */
    @Override
    public int getConnectionStatus() {
        int connectionStatus;
        if (mRecentsModel != null) {
            connectionStatus = mRecentsModel.getActiveDeviceConnectionStatus();
        } else {
            connectionStatus = BluetoothProfile.STATE_DISCONNECTED;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ConnectionStatus" + connectionStatus);
        sLogUtility.info(PhoneHmiLogIds.RECENT_PRESENTER_GET_CONNECTION_STATUS, connectionStatus,
                "ConnectionStatus" + connectionStatus);
        return connectionStatus;
    }

    /**
     * @brief Method used for getting the recents list count.
     * @return int : Returns the recent list count.
     * @param deviceId : Device address.
     */
    @Override
    public int getRecentsListCount(String deviceId) {
        int recentsCount;
        if (mRecentsModel != null) {
            recentsCount = mRecentsModel.getRecentsListCount(deviceId);
        } else {
            recentsCount = PhoneHmiConstants.NO_CONTACTS_COUNT;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "recentsCount" + recentsCount);
        sLogUtility.info(PhoneHmiLogIds.RECENT_PRESENTER_GET_RECENTS_LIST_COUNT, recentsCount);
        return recentsCount;
    }

    /**
     * @brief Method used for getting the recents list count for 8.4.
     * @return int : Returns the recent list count.
     * @param deviceId : Device address.
     */
    @Override
    public int getRecentsListCountAfterPhoneChanged(String deviceId) {
        int recentsCount;
        if (mRecentsModel != null) {
            recentsCount = mRecentsModel.getRecentsListCountAfterPhoneChanged(deviceId);
        } else {
            recentsCount = PhoneHmiConstants.NO_CONTACTS_COUNT;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "recentsCount" + recentsCount);
        sLogUtility.info(PhoneHmiLogIds.RECENT_PRESENTER_GET_RECENTS_LIST_COUNT, recentsCount);
        return recentsCount;
    }

    /**
     * @brief Method invokes when connection status of the device is changed.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onPbapStateChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        /* Fix for CACDF-103413 */
        if (deviceData != null) {
            HashMap<Integer, Integer> profileStatusHashMap = deviceData.getProfileMap();
            Map<Integer, Integer> connectionMap = mConnectionMap.get(deviceData.getDeviceId());
            if (connectionMap != null && connectionMap.get(PhoneHmiConstants.KEY_PBAP_PROFILE) != null
                    && (connectionMap.get(PhoneHmiConstants.KEY_PBAP_PROFILE)
                    == profileStatusHashMap.get(PhoneHmiConstants.KEY_PBAP_PROFILE))) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "RP onPBAP SameConnectionStatus");
                sLogUtility.info(PhoneHmiLogIds.RP_OPSC_SAME_CONN_STATUS);
            } else {
                int pbapStatus = profileStatusHashMap.get(PhoneHmiConstants.KEY_PBAP_PROFILE);
                connectionMap = new HashMap<>();
                connectionMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, pbapStatus);
                mConnectionMap.put(deviceData.getDeviceId(), connectionMap);
                if (pbapStatus == BluetoothProfile.STATE_CONNECTED
                        || pbapStatus == BluetoothProfile.STATE_DISCONNECTED) {
                    mZeroRecentListMap.remove(deviceData.getDeviceId());
                }
                sLogUtility.info(PhoneHmiLogIds.RP_OPSC_DIFF_CONN_STATUS);
            }
            Iterator<IRecentsView> iterator = mRecentsViewList.iterator();
            while (iterator.hasNext()) {
                IRecentsView recentsView = iterator.next();
                if (recentsView != null) {
                    recentsView.onPbapStateChanged(deviceData);
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_RECENTS_VIEW_NULL);
                    sLogUtility.warn(PhoneHmiLogIds.RP_OPSC_IRCNTS_VIEW_INSTANCE_NULL);
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
            sLogUtility.warn(PhoneHmiLogIds.RP_OPSC_DEVICE_DATA_NULL);
        } /* Fix for CACDF-103413 */
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for handling the recents status change events.
     * @param deviceId : Represents the device id.
     * @param recentListSize : Size of the RecentsList.
     */
    @Override
    public void notifyRecentsListChanged(String deviceId, int recentListSize) {
        TraceLog.entryLog();
        Iterator<IRecentsView> iterator = mRecentsViewList.iterator();
        while (iterator.hasNext()) {
            IRecentsView recentsView = iterator.next();
            if (recentsView != null) {
                recentsView.notifyRecentsListChanged(deviceId, recentListSize);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.RP_NRLC_IRCNTS_VIEW_INSTANCE_NULL);
            }
        }

        // notify PhoneRecentWidgetFragment when recent status changes.
        for (IRecentWidgetStatusListener recentWidgetStatusListener : mRecentWidgetStatusListeners) {
            if (recentWidgetStatusListener != null) {
                recentWidgetStatusListener.notifyRecentsListChanged(deviceId, recentListSize);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.RP_NRLC_IRWSL_VIEW_INSTANCE_NULL);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when active phone change is received
     *        from Phone service.
     * @param deviceId : Device address.
     */
    @Override
    public void onActivePhoneChanged(String deviceId) {
        TraceLog.entryLog();
        Iterator<IRecentsView> iterator = mRecentsViewList.iterator();
        while (iterator.hasNext()) {
            IRecentsView recentsView = iterator.next();
            if (recentsView != null) {
                recentsView.onActivePhoneChanged(deviceId);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_RECENTS_VIEW_NULL);
                sLogUtility.warn(PhoneHmiLogIds.RP_OAPC_IRCNTS_VIEW_INSTANCE_NULL);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when active phone change is received
     *        during call is ongoing.
     * @param deviceId : Device address.
     */
    @Override
    public void notifyActivePhoneChangedOnCall(String deviceId) {
        TraceLog.entryLog();
        Iterator<IRecentsView> iterator = mRecentsViewList.iterator();
        while (iterator.hasNext()) {
            IRecentsView recentsView = iterator.next();
            if (recentsView != null) {
                recentsView.onActivePhoneChanged(deviceId);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_RECENTS_VIEW_NULL);
                sLogUtility.warn(PhoneHmiLogIds.RP_NAPCOC_IRCNTS_VIEW_INSTANCE_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when recent list count is zero.
     * @param deviceId : Represents the device id.
     */
    @Override
    public void notifyZeroRecentList(String deviceId) {
        TraceLog.entryLog();
        mZeroRecentListMap.put(deviceId, true); /* Fix for CACDF-103413 */
        Iterator<IRecentsView> iterator = mRecentsViewList.iterator();
        while (iterator.hasNext()) {
            IRecentsView recentsView = iterator.next();
            if (recentsView != null) {
                recentsView.notifyZeroRecentList(deviceId);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_RECENTS_VIEW_NULL);
                sLogUtility.warn(PhoneHmiLogIds.RP_NZRL_IRCNTS_VIEW_INSTANCE_NULL);
            }
        }
        // notify PhoneRecentWidgetFragment when recent status changes.
        for (IRecentWidgetStatusListener recentWidgetStatusListener : mRecentWidgetStatusListeners) {
            if (recentWidgetStatusListener != null) {
                recentWidgetStatusListener.notifyZeroRecentList(deviceId);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.RP_NZRL_IRWSL_VIEW_INSTANCE_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for loading fragment based on download data item click.
     */
    @Override
    public void onDownloadDataItemClick(String deviceId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for fetching the single recent entry detail based on index.
     * @param index : Index of the list item.
     * @param deviceId : Represents the device id.
     * @return RecentData : Instance of RecentData.
     */
    @Override
    public RecentData getRecentData(int index, String deviceId) {
        return mRecentsModel.getRecentData(index, deviceId);
    }

    /**
     * @brief Method used for fetching the single missed recent entry detail based on index.
     * @param index : Index of the list item.
     * @param deviceId : Represents the device id.
     * @return RecentData : Instance of RecentData.
     */
    @Override
    public RecentData getRecentMissedCallData(int index, String deviceId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRecentsModel.getRecentMissedCallData(index, deviceId);
    }

    /**
     * @brief Method used for fetching the single incoming recent entry detail based on index.
     * @param index : Index of the list item.
     * @param deviceId : Represents the device id.
     * @return RecentData : Instance of RecentData.
     */
    @Override
    public RecentData getRecentIncomingCallData(int index, String deviceId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRecentsModel.getRecentIncomingCallData(index, deviceId);
    }

    /**
     * @brief Method used for fetching the single incoming recent entry detail based on index.
     * @param index : Index of the list item.
     * @param deviceId : Represents the device id.
     * @return RecentData : Instance of RecentData.
     */
    @Override
    public RecentData getRecentOutGoingCallData(int index, String deviceId) {
        return mRecentsModel.getRecentOutgoingCallData(index, deviceId);
    }

    /**
     * @brief Method used to get the lastviewed screen id.
     * @return int: return lastviewed screen id.
     */
    @Override
    public int getLastViewedScreen() {
        int recentsLastViewedScreen = mRecentsModel.getLastViewedScreen();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Recents LastViewedScreenId : "
                + recentsLastViewedScreen);
        sLogUtility.info(PhoneHmiLogIds.RECENT_PRESENTER_GET_LAST_VIEWS_SCREEN,
                recentsLastViewedScreen);
        return recentsLastViewedScreen;
    }

    /**
     * @brief Method used to set the lastviewed screen id.
     * @param lastViewedScreenId : Lastviewed screen id.
     */
    @Override
    public void setLastViewedScreen(int lastViewedScreenId) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sLastViewedScreenId : "
                + lastViewedScreenId);
        sLogUtility.info(PhoneHmiLogIds.RECENT_PRESENTER_SET_LAST_VIEWS_SCREEN, lastViewedScreenId,
                "sLastViewedScreenId" + lastViewedScreenId);

        mRecentsModel.setLastViewedScreen(lastViewedScreenId);
    }

    /**
     * @breif Method used to load Contact info fragment.
     * @param screenId : id of the corresponding screen
     * @param bundle : bundle to store the contact details.
     */
    @Override
    public void changeScreen(int screenId, Bundle bundle) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screenId " + screenId);
        sLogUtility.info(PhoneHmiLogIds.RECENT_PRESENTER_CHANGE_SCREEN_SCREEN_ID, screenId,
                "screenId" + screenId);
        Iterator<IRecentsView> iterator = mRecentsViewList.iterator();
        while (iterator.hasNext()) {
            IRecentsView recentsView = iterator.next();
            if (recentsView != null) {
                recentsView.changeScreen(screenId, bundle);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_RECENTS_VIEW_NULL);
                sLogUtility.warn(PhoneHmiLogIds.RP_CS_IRCNTS_VIEW_INSTANCE_NULL);
            }
        }
        TraceLog.entryLog();
    }

    /**
     * @breif Method used to exit the contact info screen.
     */
    @Override
    public void exitContactInfoScreen(int position, String deviceId) {
        TraceLog.entryLog();
        Iterator<IRecentsView> iterator = mRecentsViewList.iterator();
        while (iterator.hasNext()) {
            IRecentsView recentsView = iterator.next();
            if (recentsView != null) {
                recentsView.replaceContactInfoScreen(position, deviceId);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_RECENTS_VIEW_NULL);
                sLogUtility.warn(PhoneHmiLogIds.RP_ECIS_IRCNTS_VIEW_INSTANCE_NULL);
            }
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method to set active phone when missed call notification is clicked
     * @param deviceId :  represents the device id.
     */
    @Override
    public void setActivePhoneOnMissedCall(String deviceId) {
        TraceLog.entryLog();
        if (mRecentsModel != null) {
            mRecentsModel.setActivePhoneOnMissedCall(deviceId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when active phone change is changed
     *        during call.
     * @param deviceId : Device address.
     */
    @Override
    public void setActivePhoneOnCall(String deviceId) {
        TraceLog.entryLog();
        mRecentsModel.setActivePhoneOnCall(deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for getting the market Type.
     * @return int : Returns the type of market.
     */
    public int getMarketArea() {
        TraceLog.entryLog();
        int marketType = mRecentsModel.getMarketArea();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "marketType: "
                + marketType);
        sLogUtility.info(PhoneHmiLogIds.RECENT_PRESENTER_GET_MARKET_AREA_MARKET_TYPE, marketType,
                "marketType: " + marketType);
        TraceLog.exitLog();
        return marketType;
    }

    /**
     * @brief Method to add favorite contact to the device.
     * @param favoriteContactData : Details of the contact.
     * @return boolean : TRUE if add favorite possible, FALSE if max count reached
     */
    @Override
    public boolean addFavoriteContact(FavoriteContactData favoriteContactData) {
        return mRecentsModel.addFavoriteContact(favoriteContactData);
    }

    /**
     * @brief Method to remove favorite contact of the device.
     * @param favoriteContactData : Details of the contact.
     */
    @Override
    public void removeFavoriteContact(FavoriteContactData favoriteContactData) {
        mRecentsModel.removeFavoriteContact(favoriteContactData);
    }

    /**
     * @brief Method used for setting the single recent data detail based on index.
     * @param index : Index of the list item.
     * @param recentData : Instance of RecentData.
     * @param deviceId : Device address.
     */
    @Override
    public void setRecentData(int index, RecentData recentData, String deviceId) {
        mRecentsModel.setRecentData(index, recentData, deviceId);
    }

    /**
     * @brief Method used for checking whether the contact is already marked
     *        favorite for the device.
     * @param groupPosition : Group position of data.
     * @param childPosition : Child position of the contact.
     * @param deviceId : Device id of the connected phone.
     * @return boolean : Return True if contact already marked Favorite for
     *                   the given device else False
     */
    @Override
    public boolean checkIsFavoriteContact(int groupPosition, int childPosition, String deviceId) {
        return mRecentsModel.checkIsFavoriteContact(groupPosition, childPosition, deviceId);
    }

    /**
     * @brief Method used for update Recent contact data.
     * @param favoriteContactData :favorite contact data.
     * @param deviceId : Device address.
     * @param isFavorite : True if is favorite else false.
     */
    @Override
    public void updateRecentData(FavoriteContactData favoriteContactData, String deviceId, boolean isFavorite) {
        TraceLog.entryLog();
        mRecentsModel.updateRecentData(favoriteContactData, deviceId, isFavorite);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to trigger when user profile changes.
     * @param updateStatus : User profile changes status value.
     */
    @Override
    public void onPersonalAccountStatusChanged(int updateStatus) {
        TraceLog.entryLog();
        Iterator<IRecentsView> iterator = mRecentsViewList.iterator();
        while (iterator.hasNext()) {
            IRecentsView recentsView = iterator.next();
            if (recentsView != null) {
                recentsView.onPersonalAccountStatusChanged(updateStatus);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_RECENTS_VIEW_NULL);
                sLogUtility.warn(PhoneHmiLogIds.RP_OPASC_IRCNTS_VIEW_INSTANCE_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get emergency numbers.
     * @return List&lt;String&gt; : emergency number list.
     */
    @Override
    public List<String> getEmergencyNumbers() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRecentsModel.getEmergencyNumbers();
    }

    /**
     * @brief Method to get current hmi screen for status display.
     * @return int : Current screen id.
     */
    @Override
    public int getCurrentHmiScreen() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRecentsModel.getCurrentHmiScreen();
    }

    /**
     * @brief Method to set current hmi screen for status display.
     * @param screenId : Current screen id.
     */
    @Override
    public void setCurrentHmiScreen(int screenId) {
        TraceLog.entryLog();
        mRecentsModel.setCurrentHmiScreen(screenId);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to add recent list listener.
     * @param listener : listener of IRecentListViewListener
     */
    @Override
    public void addRecentListViewListener(IRecentListViewListener listener) {
        mRecentListViewListener = listener;
    }

    /**
     * @brief Overridden function used to remove recent list listener.
     */
    @Override
    public void removeRecentListViewListener() {
        mRecentListViewListener = null;
    }

    /**
     * @brief Overridden function used to set the display status of recent list.
     * @param status : display status of recent list.
     */
    @Override
    public void setRecentListFragmentDisplayStatus(boolean status) {
        if (mRecentListViewListener != null) {
            mRecentListViewListener.onDisplayRecentList(status);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_DISPLAY_STATUS_NULL);
        }
    }

    /** @brief Method to notify dnd status change.
     * @param status : represents the status.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyDndStatusChanged(boolean status, String deviceId) {
        TraceLog.entryLog();
        Iterator<IRecentsView> iterator = mRecentsViewList.iterator();
        while (iterator.hasNext()) {
            IRecentsView recentsView = iterator.next();
            if (recentsView != null) {
                recentsView.notifyDndStatusChanged(status, deviceId);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_RECENTS_VIEW_NULL);
                sLogUtility.warn(PhoneHmiLogIds.RP_NDSC_IRCNTS_VIEW_INSTANCE_NULL);
            }
        }
    }

    /**
     * @brief Method to notify missed call count on changed.
     * @param count : represents the missed call count.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyMissedCallCounterChanged(int count, String deviceId) {
        TraceLog.entryLog();
        Iterator<IRecentsView> iterator = mRecentsViewList.iterator();
        while (iterator.hasNext()) {
            IRecentsView recentsView = iterator.next();
            if (recentsView != null) {
                recentsView.notifyMissedCallCounterChanged(count, deviceId);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_RECENTS_VIEW_NULL);
                sLogUtility.warn(PhoneHmiLogIds.RP_NMCCC_IRCNTS_VIEW_INSTANCE_NULL);
            }
        }

    }

    /**
     * @brief Method to get current active phone connection status
     * @param deviceId : Active device id
     * @return int : Connection status
     */
    @Override
    public int getActivePhoneConnectionStatus(String deviceId) {
        int connectionStatus;
        if (mRecentsModel != null && deviceId != null) {
            connectionStatus = mRecentsModel.getActivePhoneConnectionStatus(deviceId);
        } else {
            connectionStatus = BluetoothProfile.STATE_DISCONNECTED;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ActivePhoneConnectionStatus" + connectionStatus);
        sLogUtility.info(PhoneHmiLogIds.RECENT_PRESENTER_GET_ACTIVE_PHONE_CONNECTION_STATUS, connectionStatus,
                "deviceId" + deviceId);
        return connectionStatus;
    }

    /**
     * @brief Function used to add listener of RecentsView in widgets.
     * @param recentWidgetStatusListener : View class reference.
     */
    @Override
    public void addWidgetRecentsViewListener(IRecentWidgetStatusListener recentWidgetStatusListener) {
        TraceLog.entryLog(); /* Fix for 111986 */
        if (mRecentWidgetStatusListeners != null && recentWidgetStatusListener != null
                && !mRecentWidgetStatusListeners.contains(recentWidgetStatusListener)) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, recentWidgetStatusListener.toString());
            sLogUtility.info(PhoneHmiLogIds.RP_ADD_WG_RCNT_VIEW_ADDED,
                    recentWidgetStatusListener.toString()); /* Fix for 111986 */
            mRecentWidgetStatusListeners.add(recentWidgetStatusListener);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RP_ADD_WG_RCNT_VIEW_LSTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to remove listener of RecentsView in widgets.
     * @param recentWidgetStatusListener : View class reference.
     */
    @Override
    public void removeWidgetRecentsListener(IRecentWidgetStatusListener recentWidgetStatusListener) {
        TraceLog.entryLog();
        if (mRecentWidgetStatusListeners != null) {
            mRecentWidgetStatusListeners.remove(recentWidgetStatusListener);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RP_REMOVE_WG_RCNT_VIEW_LSTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for checking whether the recents are already
     * @param deviceId : Device id of the connected phone.
     * @return boolean : Return true if recents are already downloaded, false otherwise.
     */
    @Override
    public boolean getRecentsDataDownloadStatus(String deviceId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRecentsModel.getRecentsDataDownloadStatus(deviceId);
    }

    /**
     * @brief Method to set recent call type.
     * @param type : represents the type call.
     */
    @Override
    public void setRecentListType(int type) {
        TraceLog.entryLog();
        mRecentsModel.setRecentListType(type);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get recent list call type
     * @return int : Recent list call type.
     */
    @Override
    public int getRecentListType() {
        return mRecentsModel.getRecentListType();
    }

    /**
     * @brief Method to return zero recent list map
     * @return HashMap : zero recent list map
     */
    @Override
    public HashMap<String, Boolean> getZeroListMap() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mZeroRecentListMap;
    }
}
