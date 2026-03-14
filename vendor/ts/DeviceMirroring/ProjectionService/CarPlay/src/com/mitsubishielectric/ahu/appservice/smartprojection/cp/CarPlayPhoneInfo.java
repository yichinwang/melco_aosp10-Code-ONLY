/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayPhoneInfo.java
/// @brief    CarPlayPhoneInfo.
/// @details  CarPlayPhoneInfo.
/// @version 1.0
/// @author  shichuangkai
/// @date    2020-02-16
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2020-02-16           shichuangkai         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp;

import com.mitsubishielectric.ahu.appservice.smartprojection.ipod.IapController;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.iap2manager.CarPlayIap2Manager;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneStatus;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.CallListItem;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.CarPlayRecentInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.CarPlayRecentItem;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.CarPlayFavoriteInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.CarPlayFavoriteItem;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.RecentListItem;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.FavoriteListItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;
import java.text.SimpleDateFormat;
import java.util.TimeZone;
import java.util.Date;
import java.text.ParseException;
import android.os.SystemClock;

/**
 * The Manager of CarPlayPhoneInfo module, and be called by CarPlayIap2Manager.
 */
public class CarPlayPhoneInfo {
    private static final String TAG = "CarPlayPhoneInfo";
    // call type
    private static final int CALL_INIT_DESTINATION = 0;
    // call service
    private static final int CALL_SERVICE_TELEPHONY = 1;

    private static CarPlayPhoneInfo gInstance;

    private IapController mIapController;
    private CarPlayManager mCarPlayManager;

    private List<String> mIpcRecentPhoneNumberList;
    private List<RecentListItem> mWidgetRecentList;
    private List<FavoriteListItem> mWidgetFavoriteList;

    private List<CallListItem> mIpcRecentList;
    private List<CallListItem> mIpcFavoriteList;
    private boolean mIsFirstSendAfterConnection;

    private static final int CP_PHONE_CONTACT_TYPE_UNKNOWN  = 0;
    private static final int CP_PHONE_CONTACT_TYPE_HOME     = 1;
    private static final int CP_PHONE_CONTACT_TYPE_MOBILE   = 2;
    private static final int CP_PHONE_CONTACT_TYPE_WORK     = 3;
    private static final int CP_PHONE_CONTACT_TYPE_OTHER    = 7;

    private static final int CP_PHONE_CALL_TYPE_CONTACT  = 0;
    private static final int CP_PHONE_CALL_TYPE_FAVORITE = 1;

    private static final int UNIT_MSECOND = 1000;

    private static final int IPC_MAX_CALL_LIST_COUNT = 10;
    private static final int IPC_MAX_EVERY_CALL_LIST_COUNT = 4;
    private static final int TIMEGAP_TO_SEND_NEXT_COMMAND = 20;
    private static final int PHONE_IPC_CONNECTID = 1;
    /**
     * The construct of the class.
     */
    public CarPlayPhoneInfo(CarPlayManager manager) {
        mIapController = IapController.getInstance();

        mCarPlayManager = manager;
        mIpcRecentPhoneNumberList = new ArrayList<String>();
        mWidgetRecentList = new ArrayList<RecentListItem>();
        mWidgetFavoriteList = new ArrayList<FavoriteListItem>();
        mIpcRecentList = new ArrayList<CallListItem>();
        mIpcFavoriteList = new ArrayList<CallListItem>();
        mIsFirstSendAfterConnection = true;
    }

    public void onSessionDestoryed() {
        LogUtil.info(TAG,"onSessionDestoryed");
        mIsFirstSendAfterConnection = true;
    }

    /**
     * From iPhone, meaning recent list updated.
     */
    public void recentListUpdated(int deviceHandle, int count, PhoneStatus phoneStatus) {
        LogUtil.info(TAG, "recentListUpated count = " + count
            + " mIsFirstSendAfterConnection = " + mIsFirstSendAfterConnection);

        if (count > 0) {
            CarPlayRecentInfo recentInfo;
            try {
                recentInfo = mIapController.iap_GetCarPlayRecentList(deviceHandle, 0, count);
            } catch (Exception exception) {
                LogUtil.info(TAG, "get recentlist error");
                return;
            }
            mIpcRecentPhoneNumberList.clear();
            mWidgetRecentList.clear();
            mIpcRecentList.clear();
            List<CallListItem> ipcCallList = new ArrayList<CallListItem>();
            ArrayList<CarPlayRecentItem> recentList;
            try {
                recentList = recentInfo.getCarPlayRecentList();
            } catch (Exception exception) {
                LogUtil.info(TAG, "get recentInfo error");
                return;
            }

            for (int i = 0; i < recentList.size(); i++) {
                // LogUtil.info(TAG, "recentListUpdated phoneName = " + recentList.get(i).getName());
                // LogUtil.info(TAG, "recentListUpdated type = " + recentList.get(i).getType());

                CallListItem ipcCallListItem = new CallListItem();
                ipcCallListItem.setCallerId(recentList.get(i).getName());

                if (recentList.get(i).getType()
                    == CarPlayRecentItem.CP_PHONE_RECENT_ITEM_TYPE_INCOMING) {
                    ipcCallListItem.setCallType(
                        IpcManagerConstants.PhoneBrowsingCallListType.INCOMING_CALL);
                } else if (recentList.get(i).getType()
                    == CarPlayRecentItem.CP_PHONE_RECENT_ITEM_TYPE_OUTGOING) {
                    ipcCallListItem.setCallType(
                        IpcManagerConstants.PhoneBrowsingCallListType.OUT_GOING_CALL);
                } else if (recentList.get(i).getType()
                    == CarPlayRecentItem.CP_PHONE_RECENT_ITEM_TYPE_MISSED) {
                    ipcCallListItem.setCallType(
                        IpcManagerConstants.PhoneBrowsingCallListType.MISSED_CALL);
                }

                ipcCallList.add(ipcCallListItem);
                setRecentListForIpc(ipcCallListItem);
                mIpcRecentPhoneNumberList.add(i,recentList.get(i).getPhoneNumber());
                setRecentListForWidget(recentList.get(i));
                // LogUtil.info(TAG, "recentListUpdated CallerId = " + mIpcRecentPhoneNumberList.get(i));
            }

            if (mIsFirstSendAfterConnection) {
                notifyPhoneBrowsingOfClearBrowsing();
            }
            notifyPhoneBrowsingStatusInformation(phoneStatus, false, ipcCallList);
        } else {
            if (mIsFirstSendAfterConnection) {
                notifyPhoneBrowsingOfClearBrowsing();
            }
            mIpcRecentPhoneNumberList.clear();
            mWidgetRecentList.clear();
            mIpcRecentList.clear();
            List<CallListItem> ipcCallList = new ArrayList<CallListItem>();
            notifyPhoneBrowsingStatusInformation(phoneStatus, false, ipcCallList);
        }
    }

    /**
     * From iPhone, meaning favorite list updated.
     */
    public void favoriteListUpdated(int deviceHandle, int count, PhoneStatus phoneStatus) {
        LogUtil.info(TAG, "favoriteListUpdate count = " + count);

        if (count > 0) {
            CarPlayFavoriteInfo favoriteInfo;
            favoriteInfo = mIapController.iap_GetCarPlayFavoriteList(deviceHandle, 0, count);

            mWidgetFavoriteList.clear();
            mIpcFavoriteList.clear();
            List<CallListItem> ipcCallList = new ArrayList<CallListItem>();

            ArrayList<CarPlayFavoriteItem> favoriteList;

            try {
                favoriteList = favoriteInfo.getCarPlayFavoriteList();
            } catch (Exception exception) {
                LogUtil.info(TAG, "get favoriteInfo error");
                return;
            }

            for (int i = 0; i < favoriteList.size(); i++) {
                LogUtil.info(TAG, "favoriteListUpdate phoneName = " + favoriteList.get(i).getName());

                CallListItem ipcCallListItem = new CallListItem();
                ipcCallListItem.setCallerId(favoriteList.get(i).getName());
                ipcCallListItem.setCallType(IpcManagerConstants.PhoneBrowsingCallListType.FAVOURITE_CONTACT);
                ipcCallList.add(ipcCallListItem);
                setFavoriteListForIpc(ipcCallListItem);
                setFavoriteListForWidget(favoriteList.get(i));
            }
            if (mIsFirstSendAfterConnection) {
                notifyPhoneBrowsingOfClearBrowsing();
            }
            notifyPhoneBrowsingStatusInformation(phoneStatus, true, ipcCallList);
        } else {
            if (mIsFirstSendAfterConnection) {
                notifyPhoneBrowsingOfClearBrowsing();
            }
            mWidgetFavoriteList.clear();
            mIpcFavoriteList.clear();
            List<CallListItem> ipcCallList = new ArrayList<CallListItem>();
            notifyPhoneBrowsingStatusInformation(phoneStatus, true, ipcCallList);
        }
    }

    /**
     * Ipc Repetition state changed.
     */
    public void onIpcPhoneRepetitionChanged(boolean status,
        PhoneStatus phoneStatus) {
        LogUtil.info(TAG, "onIpcPhoneRepetitionChanged"
            + " recentlist size:" + mIpcRecentList.size()
            + " favorite size:" + mIpcFavoriteList.size());

        // callList
        List<CallListItem> ipcRecentList = new ArrayList<CallListItem>();
        ipcRecentList.addAll(mIpcRecentList);
        notifyPhoneBrowsingStatusInformation(phoneStatus, false, ipcRecentList);

        // favoriteList
        List<CallListItem> ipcFavoriteList = new ArrayList<CallListItem>();
        ipcFavoriteList.addAll(mIpcFavoriteList);
        notifyPhoneBrowsingStatusInformation(phoneStatus, true, ipcFavoriteList);
    }

    private void notifyPhoneBrowsingStatusInformation(PhoneStatus status,
            boolean isListFavourite, List<CallListItem> callList) {
        LogUtil.info(TAG,"notifyPhoneBrowsingStatusInformation isListFavourite: " + isListFavourite);
        int infoCode = IpcManagerConstants.PhoneBrowsingInfoCode.EMPTY_CALL_LIST;
        List<CallListItem> everyList = new ArrayList<CallListItem>();
        if (callList.size() == 0) {
            if (isListFavourite) {
                infoCode = IpcManagerConstants.PhoneBrowsingInfoCode.EMPTY_FAVOURITE_LIST;
            } else {
                infoCode = IpcManagerConstants.PhoneBrowsingInfoCode.EMPTY_CALL_LIST;
            }
            mCarPlayManager.notifyPhoneBrowsingStatusInformation(status, infoCode, everyList);
            return;
        }
        int listCount = (callList.size() > IPC_MAX_CALL_LIST_COUNT)
            ? IPC_MAX_CALL_LIST_COUNT : callList.size();
        int times = listCount / IPC_MAX_EVERY_CALL_LIST_COUNT;
        if ((listCount % IPC_MAX_EVERY_CALL_LIST_COUNT) != 0) {
            times += 1;
        }
        LogUtil.info(TAG,"notifyPhoneBrowsingStatusInformation times: " + times);
        int index = 0;
        while (times > 1) {
            int endIndex = (index + IPC_MAX_EVERY_CALL_LIST_COUNT) > listCount
                ? listCount : (index + IPC_MAX_EVERY_CALL_LIST_COUNT);
            everyList.clear();
            for (; index < endIndex; ++ index) {
                CallListItem item = (CallListItem)callList.get(index);
                everyList.add(item);
            }
            if (isListFavourite) {
                infoCode = IpcManagerConstants.PhoneBrowsingInfoCode.FULL_LIST_FAVOURITE;
            } else {
                infoCode = IpcManagerConstants.PhoneBrowsingInfoCode.FULL_LIST_LAST_CALL;
            }
            mCarPlayManager.notifyPhoneBrowsingStatusInformation(status, infoCode, everyList);
            --times;
        }
        everyList.clear();
        if (isListFavourite) {
            infoCode = IpcManagerConstants.PhoneBrowsingInfoCode.LAST_MULTIFRAME_FAVOURITE;
        } else {
            infoCode = IpcManagerConstants.PhoneBrowsingInfoCode.LAST_MULTI_FRAME_LAST_CALL;
        }
        if (times > 0) {
            for (; index < listCount; ++ index) {
                CallListItem item = (CallListItem)callList.get(index);
                everyList.add(item);
            }
        }
        mCarPlayManager.notifyPhoneBrowsingStatusInformation(status, infoCode, everyList);
    }

    private void notifyPhoneBrowsingOfClearBrowsing() {
        PhoneStatus phoneStatus = new PhoneStatus();
        if ((mCarPlayManager != null) && (phoneStatus != null)) {
            phoneStatus.setBatteryLevel(0);
            phoneStatus.setPowerSignal(0);
            phoneStatus.setFavourite(0);
            phoneStatus.setNetworkId(0);
            phoneStatus.setConnectedPhoneId(PHONE_IPC_CONNECTID);
            List<CallListItem> ipcCallList = new ArrayList<CallListItem>();
            mCarPlayManager.notifyPhoneBrowsingStatusInformation(
                phoneStatus, IpcManagerConstants.PhoneBrowsingInfoCode.CLEAR_BROWSING,
                ipcCallList);
            SystemClock.sleep(TIMEGAP_TO_SEND_NEXT_COMMAND);
            mIsFirstSendAfterConnection = false;
        }
    }

    /**
     * Get PhoneNumber Form RecentList.
     */
    public void startCpPhoneCallFromIpc(int vid, int type, int row, int currentDeviceHandle) {
        LogUtil.info(TAG, "startCpPhoneCallFromIpc row = " + row);
        // the number of row start from 1
        if (row > 0) {
            --row;
            LogUtil.info(TAG, "startCpPhoneCallFromIpc row = " + row);
            if (!mIpcRecentPhoneNumberList.isEmpty()) {
                String number = mIpcRecentPhoneNumberList.get(row);
                if (number != null) {
                    byte[] destinationId = number.getBytes();
                    int[] val = new int[]{CALL_INIT_DESTINATION, CALL_SERVICE_TELEPHONY};
                    // AddressBookId need not be set,just use destinationId instead at now
                    mIapController.iap_Call_InitiateCall(currentDeviceHandle, val, destinationId, destinationId);
                }
            }
        }
    }

    /*
     * Set Date Fomat HH:mm:ss YYYY/MM/DD.
     */
    private String setDateFomat(long duration) {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss yyyy/MM/dd");
        Date date;
        try {
            sdf.setTimeZone(TimeZone.getTimeZone("GMT+00:00"));
            date = sdf.parse(sdf.format(duration * UNIT_MSECOND));
            LogUtil.info(TAG, "WidgetCalldate = " + sdf.format(date));
            return sdf.format(date);
        } catch (ParseException exception) {
            exception.printStackTrace();
            return null;
        }
    }

    /*
     * set recent list for Widget.
     */
    private void setRecentListForWidget(CarPlayRecentItem item) {
        RecentListItem recentListItem = new RecentListItem();
        recentListItem.setContactName(item.getName());
        recentListItem.setContactNumber(item.getPhoneNumber());
        recentListItem.setCallDate(setDateFomat(item.getUnixTimestamp()));
        if (item.getOccurrences() == 1) {
            recentListItem.setCallDateTime(item.getDuration());
        } else {
            recentListItem.setCallDateTime(0);
        }
        recentListItem.setCallType(item.getType());
        recentListItem.setContactType(CP_PHONE_CONTACT_TYPE_OTHER);
        recentListItem.setCallLogCount(item.getOccurrences());
        mWidgetRecentList.add(recentListItem);
    }

    /*
     * set favorite list for Widget.
     */
    private void setFavoriteListForWidget(CarPlayFavoriteItem item) {
        FavoriteListItem favoriteListItem = new FavoriteListItem();
        favoriteListItem.setDisplayName(item.getName());
        favoriteListItem.setContactNumber(item.getPhoneNumber());
        favoriteListItem.setContactType(CP_PHONE_CONTACT_TYPE_OTHER);
        mWidgetFavoriteList.add(favoriteListItem);
    }

    /*
     * set recent list for Ipc.
     */
    private void setRecentListForIpc(CallListItem item) {
        CallListItem recentListItem = new CallListItem();
        recentListItem.setCallerId(item.getCallerId());
        recentListItem.setCallType(item.getCallType());
        mIpcRecentList.add(recentListItem);
    }

    /*
     * set favorite list for Ipc.
     */
    private void setFavoriteListForIpc(CallListItem item) {
        CallListItem favoriteListItem = new CallListItem();
        favoriteListItem.setCallerId(item.getCallerId());
        favoriteListItem.setCallType(item.getCallType());
        mIpcFavoriteList.add(favoriteListItem);
    }

    /*
     * get recent list for phone widget.
     */
    public List<RecentListItem> getCpRecentList() {
        return mWidgetRecentList;
    }

    /*
     * get favorite list for phone widget.
     */
    public List<FavoriteListItem> getCpFavoriteList() {
        return mWidgetFavoriteList;
    }

    /**
     * start phone call when touched in widget.
     * @param type call type.
     * @param row touched row in widget.
     * @param currentDeviceHandle handle.
     */
    public void startCpPhoneCallFromWidget(int type, int row, int currentDeviceHandle) {
        LogUtil.info(TAG, "startCpPhoneCallFromWidget type = " + type + " row = " + row);
        // the number of row start from 1
        if (type == CP_PHONE_CALL_TYPE_FAVORITE) {
            if (row > 0) {
                --row;
                if (!mWidgetFavoriteList.isEmpty()) {
                    String number = mWidgetFavoriteList.get(row).getContactNumber();
                    if (number != null) {
                        byte[] destinationId = number.getBytes();
                        int[] val = new int[]{CALL_INIT_DESTINATION, CALL_SERVICE_TELEPHONY};
                        // AddressBookId need not be set,just use destinationId instead at now
                        mIapController.iap_Call_InitiateCall(currentDeviceHandle, val, destinationId, destinationId);
                    }
                }
            }
        } else if (type == CP_PHONE_CALL_TYPE_CONTACT) {
            if (row > 0) {
                --row;
                if (!mWidgetRecentList.isEmpty()) {
                    String number = mWidgetRecentList.get(row).getContactNumber();
                    if (number != null) {
                        byte[] destinationId = number.getBytes();
                        int[] val = new int[]{CALL_INIT_DESTINATION, CALL_SERVICE_TELEPHONY};
                        // AddressBookId need not be set,just use destinationId instead at now
                        mIapController.iap_Call_InitiateCall(currentDeviceHandle, val, destinationId, destinationId);
                    }
                }
            }
        } else {
            LogUtil.info(TAG, "startCpPhoneCallFromWidget Unknown type");
        }

    }

    /**
     * start phone call when call Dailto API.
     * @param num phone num.
     * @param currentDeviceHandle handle.
     */
    public void startCpPhoneCallFromDailTo(String num, int currentDeviceHandle) {
        LogUtil.info(TAG, "startCpPhoneCallFromDailTo phone num = " + num);
        if (num != null) {
            byte[] destinationId = num.getBytes();
            int[] val = new int[]{CALL_INIT_DESTINATION, CALL_SERVICE_TELEPHONY};
            // AddressBookId need not be set,just use destinationId instead at now
            mIapController.iap_Call_InitiateCall(currentDeviceHandle, val, destinationId, destinationId);
        }
    }
}
