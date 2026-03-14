/**
 * @file       IpcManager.java
 * @brief      IpcManager provide the interface to the IPCMangerService
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Navaneeth K R
 */

package com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface;

import android.os.IBinder;
import android.os.RemoteException;

import androidx.annotation.NonNull;

import java.util.List;

/**
 * @breif Class to provide the interface for the IPC manager.
 */
public final class IpcManager {

    /**
     * Instance for the String Tag.
     */
    private static final String TAG = "IPCManager";

    /**
     * Instance for the String Null Message.
     */
    private static final String NULL_MSG = "Interface instance is NULL";

    /**
     * Instance for the String remote exception.
     */
    private static final String REMOTE_EXCEPT_MSG = "Remote Exception";

    /**
     * Instance for the IBinder.
     */
    private static IBinder sBinder = null;

    /**
     * Instance for IpcManager class.
     */
    private static IpcManager sInstance = null;

    /**
     * Instance for the Iipcmanagerserviceinterface interface..
     */
    private Iipcmanagerserviceinterface mInterface = null;

    /**
     * @brief Private constructor.
     *        Instance of this class can be obtained using only singleton pattern.
     * @param iBinder IBinder instance of the IpcMangerService
     */
    private IpcManager(@NonNull IBinder iBinder) {
        setInterface(iBinder);
    }

    /**
     * @breif Creates interface instance
     * @param iBinder IBinder instance of the IpcMangerService
     */
    private void setInterface(@NonNull IBinder iBinder) {
        mInterface = Iipcmanagerserviceinterface.Stub.asInterface(iBinder);
    }

    /**
     * @brief Static method. Saves IBinder instance for later use.
     * @param iBinder IBinder instance of the IpcMangerService
     */
    public static void setBinder(@NonNull IBinder iBinder) {
        sBinder = iBinder;
        synchronized (IpcManager.class) {
            if (sInstance != null) {
                sInstance.setInterface(iBinder);
            }
        }
    }

    /**
     * @brief Static method. Returns manager instance using singleton pattern.
     * @return ExtSrvManager instance
     */
    @NonNull
    public static IpcManager getInstance() {
        synchronized (IpcManager.class) {
            if (sInstance == null) {
                sInstance = new IpcManager(sBinder);
            }
        }
        return sInstance;
    }

    /**
     * @brief Implementation of AIDL interface for Compass related IPC communication
     * @param direction : direction contains compass direction status.
     */
    public void notifyCompassDirectionStatus(String direction) {
        try {
            if (mInterface != null) {
                mInterface.notifyCompassDirectionStatus(direction);
            }
        } catch (RemoteException e) {
            printExceptionLog(e);
        }
    }

    /**
     * @brief Implementation of AIDL interface for Audio related IPC communication
     * @param infoCode : infoCode contains the audio status.
     * @param utfText1 : utfText1 contains audio info 1.
     * @param utfText2 : utfText2 contains audio info 2.
     * @param utfText3 : utfText3 contains audio info 3.
     */
    public void notifyAudioStatus(int infoCode, String utfText1, String utfText2, String utfText3) {
        try {
            if (mInterface != null) {
                mInterface.notifyAudioStatus(infoCode, utfText1, utfText2, utfText3);
            }
        } catch (RemoteException e) {
            printExceptionLog(e);
        }
    }

    /**
     * @brief Implementation of AIDL interface for Phone related IPC communication
     * @param infoCode : infoCode contains the Phone status.
     * @param utfText1 : utfText1 contains Phone info 1.
     * @param utfText2 : utfText2 contains Phone info 2.
     * @param utfText3 : utfText3 contains Phone info 3.
     */
    public void notifyPhoneStatus(int infoCode, String utfText1, String utfText2, String utfText3) {
        try {
            if (mInterface != null) {
                mInterface.notifyPhoneStatus(infoCode, utfText1, utfText2, utfText3);
            }
        } catch (RemoteException e) {
            printExceptionLog(e);
        }
    }

    /**
     * Implementation of AIDL interface for Phone Browsing related IPC communication
     * @param infoCode : infoCode contains to PhoneBrowser status.
     * @param callList contains the last call list.
     */
    public void notifyPhoneBrowsingStatus(int infoCode, List<CallListItem> callList) {
        try {
            if (mInterface != null) {
                mInterface.notifyPhoneBrowsingStatus(infoCode, callList);
            }
        } catch (RemoteException e) {
            printExceptionLog(e);
        }
    }

    /**
     * @brief This interface received value from Navigation turn by turn.
     * @param infoCode : info code of navigation service.
     * @param textInformation : Name of the road/Street details.
     * @param turnByTurnInformation : contains TurnByTurn information such as Pictogram Id, unit etc.
     */
    public void notifyNavigationTurnByTurn(int infoCode, String textInformation,
                                           TurnByTurnInformation turnByTurnInformation) {
        try {
            if (mInterface != null) {
                mInterface.notifyNavigationTurnByTurn(infoCode, textInformation, turnByTurnInformation);
            }
        } catch (RemoteException e) {
            printExceptionLog(e);
        }
    }

    /**
     * @brief This interface received value from Navigation Lane Guidance Info.
     * @param laneGuidanceList : value for laneGuidance List
     */
    public void notifyLaneGuidanceInfo(boolean[] laneGuidanceList) {
        try {
            if (mInterface != null) {
                mInterface.notifyLaneGuidanceInfo(laneGuidanceList);
            }
        } catch (RemoteException e) {
            printExceptionLog(e);
        }
    }

    /**
     * @brief This interface received value from Navigation turn by turn.
     * @param phoneStatus : Current status of phone.
     * @param infoCode : infoCode contains to Phone.
     * @param utfText : utfText contains Phone info.
     */
    public void notifyPhoneStatusInformation(PhoneStatus phoneStatus, int infoCode, String utfText) {
        try {
            if (mInterface != null) {
                mInterface.notifyPhoneStatusInformation(phoneStatus, infoCode, utfText);
            }
        } catch (RemoteException e) {
            printExceptionLog(e);
        }
    }

    /**
     * @brief This interface received value from Navigation turn by turn.
     * @param phoneStatus : Current status of phone.
     * @param infoCode : infoCode contains to Phone.
     * @param callList contains the last call list.
     */
    public void notifyPhoneBrowsingStatusInformation(PhoneStatus phoneStatus, int infoCode,
                                                     List<CallListItem> callList) {
        try {
            if (mInterface != null) {
                mInterface.notifyPhoneBrowsingStatusInformation(phoneStatus, infoCode, callList);
            }
        } catch (RemoteException e) {
            printExceptionLog(e);
        }
    }

    /**
     * @brief This interface received value from Phone about phone information for vehicle line G.Cherokee.
     * @param phoneData1 : Phone data.
     * @param phoneData2 : Phone data.
     * @param phoneData3 : Phone data.
     */
    public void notifyPhoneInformation(PhoneData phoneData1, PhoneData phoneData2,
                                                   PhoneData phoneData3) {
        try {
            if (mInterface != null) {
                mInterface.notifyPhoneInformation(phoneData1, phoneData2, phoneData3);
            }
        } catch (RemoteException e) {
            printExceptionLog(e);
        }
    }

    /**
     * @brief This interface received value of meta data information.
     * @param infoCode : infoCode contains to meidia meta data status.
     * @param utfText1 : utfText1 contains media info 1.
     * @param utfText2 : utfText2 contains media info 2.
     * @param utfText3 : utfText3 contains media info 3.
     * @param metaDataInformation : Meta data.
     */
    public void notifyMetaDataInformation(int infoCode, String utfText1, String utfText2,
                                          String utfText3, MetaDataInformation metaDataInformation) {
        try {
            if (mInterface != null) {
                mInterface.notifyMetaDataInformation(infoCode, utfText1, utfText2, utfText3,
                        metaDataInformation);
            }
        } catch (RemoteException e) {
            printExceptionLog(e);
        }
    }

    /**
     * @brief This interface received value of meta data information.
     * @param metaDataInformation : Meta data.
     */
    public void notifyCurrentTimeMetaData(MetaDataInformation metaDataInformation) {
        try {
            if (mInterface != null) {
                mInterface.notifyCurrentTimeMetaData(metaDataInformation);
            }
        } catch (RemoteException e) {
            printExceptionLog(e);
        }
    }

    /**
     * @brief This interface received value of trafficAnnouncement meta data information.
     * @param metaDataInformation : Meta data.
     */
    public void notifyTrafficAnnouncementMetaData(MetaDataInformation metaDataInformation) {
        try {
            if (mInterface != null) {
                mInterface.notifyTrafficAnnouncementMetaData(metaDataInformation);
            }
        } catch (RemoteException e) {
            printExceptionLog(e);
        }
    }

    /**
     * @brief This interface receive value of phone popup setting.
     * @param phonePopupSetting : Value of phone popup setting whether it is Active or Not_Active.
     */
    public void notifyPhonePopupSetting(int phonePopupSetting) {
        try {
            if (mInterface != null) {
                mInterface.notifyPhonePopupSetting(phonePopupSetting);
            }
        } catch (RemoteException e) {
            printExceptionLog(e);
        }
    }


    /**
     * @brief This interface to subscribe the listener.
     * @param listener : Listener details.
     */
    public void subscribePhoneDisplay(IIpcDisplayListener listener) {
        try {
            if (mInterface != null) {
                mInterface.subscribePhoneDisplay(listener);
            }
        } catch (RemoteException e) {
            printExceptionLog(e);
        }
    }

    /**
     * @brief This interface to un subscribe the listener.
     * @param listener : Listener details.
     */
    public void unSubscribePhoneDisplay(IIpcDisplayListener listener) {
        try {
            if (mInterface != null) {
                mInterface.unSubscribePhoneDisplay(listener);
            }
        } catch (RemoteException e) {
            printExceptionLog(e);
        }
    }

    /**
     * @brief Method used to print exception log.
     * @param exception : exception object.
     */
    private void printExceptionLog(RemoteException exception) {
        exception.printStackTrace();
    }
}