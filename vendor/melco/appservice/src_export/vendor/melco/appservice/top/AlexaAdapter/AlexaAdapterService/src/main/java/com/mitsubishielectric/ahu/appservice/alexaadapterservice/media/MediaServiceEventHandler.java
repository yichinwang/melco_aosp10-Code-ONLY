/**
 * @file        MediaServiceEventHandler.java
 * Class used to handle media related operations.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.media;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.os.SharedMemory;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.Controller;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaMediaListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.MediaMetadata;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterLog;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterServiceLogId;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants;

import java.lang.ref.WeakReference;
import java.util.List;

/**
 * Class used to handle media related operations.
 */
public class MediaServiceEventHandler extends Handler {

    /**
     * Variable to store week reference of AlexaAppNotification object
     */
    private final WeakReference<AlexaMediaNotification> mMediaNotificationWeakReference;

    /**
     * Constructor for the app event handler.
     * @param appManager : app notification manager.
     * @param looper : looper.
     */
    public MediaServiceEventHandler(AlexaMediaNotification appManager, Looper looper) {
        super(looper);
        mMediaNotificationWeakReference = new WeakReference<>(appManager);
    }

    /**
     * Method to handle the handler message object.
     * @param msg : message.
     */
    @Override
    public void handleMessage(@NonNull Message msg) {
        super.handleMessage(msg);
        AlexaMediaNotification notification = mMediaNotificationWeakReference.get();
        if (notification != null) {
            int broadcastCount = notification.beginBroadcast();
            try {
                for (int i = 0; i < broadcastCount; i++) {
                    IAlexaMediaListener alexaAppListener = notification.getBroadcastItem(i);
                    handleMessage(msg, alexaAppListener);
                }
            } catch (RemoteException e) {
                AlexaAdapterLog.getLogInstance()
                        .warn(AlexaAdapterServiceLogId.AAS_EXCEPTION_LOG, "RemoteException: ", e);
            } finally {
                notification.finishBroadcast();
            }
        }
    }

    /**
     * Method to handle the message.
     * @param msg : msg object.
     * @param notification : notification.
     */
    private void handleMessage(@NonNull Message msg,
                               IAlexaMediaListener notification) throws RemoteException {
        int messageType = msg.what;
        switch (messageType) {
            case Constants.AidlMediaNotifications.THUMB_DOWN_CHANGED :
                notification.onThumbDownChanged((Boolean) msg.obj);
                break;
            case Constants.AidlMediaNotifications.THUMB_UP_CHANGED :
                notification.onThumbUpChanged((Boolean) msg.obj);
                break;
            case Constants.AidlMediaNotifications.SHUFFLE_MODE_CHANGED :
                notification.onShuffleModeChanged((Boolean) msg.obj);
                break;
            case Constants.AidlMediaNotifications.LOOP_MODE_CHANGED :
                notification.onLoopModeChanged((Boolean) msg.obj);
                break;
            case Constants.AidlMediaNotifications.PLAY_STATE_CHANGED :
                notification.onPlayStateChanged((Integer) msg.obj);
                break;
            case Constants.AidlMediaNotifications.AUTH_STATE_CHANGED :
                notification.onAuthStateChanged((Boolean) msg.obj);
                break;
            case Constants.AidlMediaNotifications.CONTROLLER_CHANGED :
                List<Controller> controllers = (List<Controller>) msg.obj;
                notification.onControllerChanged(controllers);
                break;
            case Constants.AidlMediaNotifications.PLAYBACK_TIME_CHANGED :
                notification.onPlaybackTimeChanged((Long) msg.obj);
                break;
            case Constants.AidlMediaNotifications.ALBUM_COVER_ART_CHANGED :
                notification.onAlbumCoverArtChanged((SharedMemory) msg.obj);
                break;
            case Constants.AidlMediaNotifications.MSP_LOGO_CHANGED :
                Bundle bundle = msg.getData();
                SharedMemory day = bundle.getParcelable(Constants.ARGUMENT1);
                SharedMemory night = bundle.getParcelable(Constants.ARGUMENT2);
                notification.onMspLogoChanged(day, night);
                break;
            case Constants.AidlMediaNotifications.METADATA_CHANGED :
                notification.onMetadataChanged((MediaMetadata) msg.obj);
                break;
            default:
                AlexaAdapterLog.log("AppServiceEventHandler",
                        "AppServiceEventHandler handleMessage event not handled" + messageType);
                break;
        }
    }
}
