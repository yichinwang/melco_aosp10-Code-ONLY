/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.popupsampleappservice;

import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Point;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.view.View;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceLog;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupObserver;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupStatus;

import java.util.ArrayList;
import java.util.List;

import static com.mitsubishielectric.ahu.appservice.popupsampleappservice.PopupSampleAppServiceLog.SAMPLE_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.popupsampleappservice.SampleReceiver.BUTTON_ACTION;
import static com.mitsubishielectric.ahu.appservice.popupsampleappservice.SampleReceiver.BUTTON_NO;
import static com.mitsubishielectric.ahu.appservice.popupsampleappservice.SampleReceiver.BUTTON_UPDATE;
import static com.mitsubishielectric.ahu.appservice.popupsampleappservice.SampleReceiver.BUTTON_YES;

public class PopupSampleAppService extends Service {

    private SampleServiceConnecter mServiceConnecter;
    private ServiceLog mServiceLog;
    private int mReceiptNumber;
    private Context mContext;
    private int id = 0;

    /**
     * Lifecycle onCreate.
     */
    @Override
    public void onCreate() {
        super.onCreate();
        try {

            // Required if using logdog.
            MLog.initialize(SAMPLE_FUNCTION_ID, PopupSampleAppServiceLog.logMessageFormats);
            String className = PopupSampleAppService.class.getCanonicalName();
            mServiceLog = new ServiceLog(SAMPLE_FUNCTION_ID, className);
            mServiceLog.logOnCreate();

            mServiceConnecter = new SampleServiceConnecter(this, className, SAMPLE_FUNCTION_ID);

            // Should implement for using Extended FW.
            // register BroadcastReceiver of Extended Service Manager.
            mServiceConnecter.registerEsmBroadcastReceiver();
            mContext = this;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Lifecycle onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();

        // Should implement for using Extended FW.
        // unsubscribe to Vehicle Power Service.
        // unregister BroadcastReceiver of Extended Service Manager.
        mServiceLog.logOnDestroy();
        mServiceConnecter.disconnect();
    }

    /**
     * onStartCommand.
     * called from VehiclePowerService at coldboot or from ActiveManager at selfreboot.
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        mServiceLog.logOnStartCommand();
        super.onStartCommand(intent, flags, startId);
        try {

            // Should implement for using Extended FW.
            // connect to Extended FW Manager.
            // and should return START_STICKY.
            mServiceConnecter.connectToEsm(intent);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return START_STICKY;
    }

    /**
     * onBind().
     * Implementation that considers the operation when called before onStartCommand.
     *
     * @param intent The Intent that was used to bind to this service.
     */
    @Override
    public IBinder onBind(Intent intent) {
        mServiceLog.logOnBind();
        mServiceConnecter.connectToEsm(null);
        return mBinder;
    }

    /**
     * Define your application's IBinder.
     */
    private final IPopupSampleAppService.Stub mBinder = new IPopupSampleAppService.Stub() {
        @Override
        public void popup(String message, int showPriority, int displayTime) throws RemoteException {
            MLog.i(SAMPLE_FUNCTION_ID, PopupSampleAppServiceLog.LogID.POPUP_STRING, message);
            MLog.i(SAMPLE_FUNCTION_ID, PopupSampleAppServiceLog.LogID.POPUP_INTEGER, showPriority, displayTime);

            RemoteViews views = new RemoteViews(getPackageName(), R.layout.button_popup);
            views.setCharSequence(R.id.title, "setText", "Title");
            views.setCharSequence(R.id.message, "setText", message);

            // UpdateButton click action intent.
            // Client app need to create an intent by using PopupManager#createIntent() and register the intent by using PopupManager#registerIntent().
            // When Client app receives the intent, Client app can get receiptNumber of popup by using PopupManager#getReceiptNumber().
            final Intent onClickIntent1 = PopupManager.getInstance().createIntent();
            onClickIntent1.setClass(mContext, SampleReceiver.class);
            onClickIntent1.putExtra(BUTTON_ACTION, BUTTON_UPDATE);
            final PendingIntent onClickPendingIntent1 = PendingIntent.getBroadcast(mContext, id++,
                    onClickIntent1, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.btnUpdate, onClickPendingIntent1);

            // YesButton click action intent.
            // Client app need to create an intent by using PopupManager#createIntent() and register the intent by using PopupManager#registerIntent().
            // When Client app receives the intent, Client app can get receiptNumber of popup by using PopupManager#getReceiptNumber().
            final Intent onClickIntent2 = PopupManager.getInstance().createIntent();
            onClickIntent2.setClass(mContext, SampleReceiver.class);
            onClickIntent2.putExtra(BUTTON_ACTION, BUTTON_YES);
            final PendingIntent onClickPendingIntent2 = PendingIntent.getBroadcast(mContext, id++,
                    onClickIntent2, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.btnYes, onClickPendingIntent2);

            // NoButton click action intent.
            // Client app need to create an intent by using PopupManager#createIntent() and register the intent by using PopupManager#registerIntent().
            // When Client app receives the intent, Client app can get receiptNumber of popup by using PopupManager#getReceiptNumber().
            final Intent onClickIntent3 = PopupManager.getInstance().createIntent();
            onClickIntent3.setClass(mContext, SampleReceiver.class);
            onClickIntent3.putExtra(BUTTON_ACTION, BUTTON_NO);
            final PendingIntent onClickPendingIntent3 = PendingIntent.getBroadcast(mContext, id++,
                    onClickIntent3, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.btnNo, onClickPendingIntent3);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(showPriority)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setMinimumDisplayTime(1)
                    .setDisplayTime(displayTime)
                    .setContent(views)
                    .setUserOperation(true)
                    .setDisplayPosition(new Point(10, 10), true);

            Bundle colors = new Bundle();
            colors.putInt(String.valueOf(R.id.title), 0xffc0c0c0);  // Text color changes
            reqInfo.setTextColor(colors);

            Bundle visibility = new Bundle();
            visibility.putInt(String.valueOf(R.id.title), View.GONE);  // The title visibility changes to gone.
            visibility.putInt(String.valueOf(R.id.btnYes), View.GONE); // Button YES visibility changes to gone.
            visibility.putInt(String.valueOf(R.id.btnNo), View.GONE);  //  Button NO visibility changes to gone.
            reqInfo.setVisibility(visibility);

            Bundle images = new Bundle();
            Bitmap bmp_icon1 = BitmapFactory.decodeResource(getResources(), R.drawable.test);
            Bitmap bmp_icon2 = BitmapFactory.decodeResource(getResources(), R.drawable.test2);
            images.putParcelable(String.valueOf(R.id.image1), bmp_icon1); //Set the Image for ImageView1
            images.putParcelable(String.valueOf(R.id.image2), bmp_icon2); //Set the Image for ImageView2
            reqInfo.setDisplayImages(images);

            Bundle bg_images = new Bundle();
            Bitmap bmp_bg = BitmapFactory.decodeResource(getResources(), R.drawable.background);
            bg_images.putParcelable(String.valueOf(R.id.background), bmp_bg); //Set the background image of a layout
            reqInfo.setDisplayBackgroundImages(bg_images);

            PopupManager.getInstance().addObserver(mObserver);

            try {
                mReceiptNumber = PopupManager.getInstance().show(reqInfo, mListener);
                List<Intent> intentList = new ArrayList<Intent>();
                intentList.add(onClickIntent1);
                intentList.add(onClickIntent2);
                intentList.add(onClickIntent3);
                PopupManager.getInstance().registerIntent(intentList, mReceiptNumber);
            } catch (IllegalArgumentException e) {
                // Error handling
            } catch (RemoteException e) {
                // Error handling
            }
        }
    };

    private final IPopupObserver mObserver = new IPopupObserver.Stub() {
        @Override
        public void onChange(PopupStatus popupStatus) throws RemoteException {
            // Implement the procedure when popup display change notification is received.
        }
    };

    private final ExtPopupNotificationListener mListener = new ExtPopupNotificationListener() {
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            // Implement the procedure when popup state change notification is received.
        }
    };

}
