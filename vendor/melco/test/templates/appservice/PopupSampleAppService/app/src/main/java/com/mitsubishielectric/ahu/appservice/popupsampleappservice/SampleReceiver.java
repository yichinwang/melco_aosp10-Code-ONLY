package com.mitsubishielectric.ahu.appservice.popupsampleappservice;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.RemoteException;
import android.view.View;

import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;

public class SampleReceiver extends BroadcastReceiver {

    public static final String BUTTON_ACTION = "ButtonAction";
    public static final String BUTTON_UPDATE = "ButtonUpdate";
    public static final String BUTTON_YES = "ButtonYes";
    public static final String BUTTON_NO = "ButtonNo";

    @Override
    public void onReceive(Context context, Intent intent) {

        String buttonValue = intent.getStringExtra(BUTTON_ACTION);
        int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
        if (buttonValue.equals(BUTTON_UPDATE)) {
            updatePopup(context, receiptNumber);
        } else {
            cancelPopup(receiptNumber);
        }
    }

    /**
     * Update popup
     */
    void updatePopup(Context context, int receiptNumber) {

        ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();

        Bundle strings = new Bundle();
        strings.putString(String.valueOf(R.id.message), "Update Message"); //Updated the Text of message
        strings.putString(String.valueOf(R.id.title), "Title Update");     //Updated the Text of Title
        updateInfo.setDisplayStrings(strings);

        Bundle images = new Bundle();
        Bitmap bmp_icon1 = BitmapFactory.decodeResource(context.getResources(), R.drawable.test);
        Bitmap bmp_icon2 = BitmapFactory.decodeResource(context.getResources(), R.drawable.test2);
        images.putParcelable(String.valueOf(R.id.image1), bmp_icon2); //Changed the Image of an ImageView1
        images.putParcelable(String.valueOf(R.id.image2), bmp_icon1); //Changed the Image of an ImageView2
        updateInfo.setDisplayImages(images);

        Bundle bg_images = new Bundle();
        Bitmap bmp_bg = BitmapFactory.decodeResource(context.getResources(), R.drawable.background_night);
        bg_images.putParcelable(String.valueOf(R.id.background), bmp_bg); //Changed the background image of a layout
        updateInfo.setDisplayBackgroundImages(bg_images);

        Bundle visibility = new Bundle();
        visibility.putInt(String.valueOf(R.id.title), View.VISIBLE);  // The title visibility changes to Visible.
        visibility.putInt(String.valueOf(R.id.btnUpdate), View.GONE); // UPDATE Button visibility changes to GONE.
        visibility.putInt(String.valueOf(R.id.btnYes), View.VISIBLE); // YEA Button visibility changes to VISIBLE.
        visibility.putInt(String.valueOf(R.id.btnNo), View.VISIBLE);  // NO Button visibility changes to VISIBLE.
        updateInfo.setVisibility(visibility);

        int[] ids = {R.id.btnYes, R.id.btnNo};
        updateInfo.setOperationEnabled(true);
        updateInfo.setOperationEnabledParts(ids); //Enabled the YES and NO Buttons

        Bundle colors = new Bundle();
        colors.putInt(String.valueOf(R.id.title), 0xffff0000);  // Text color changes for the title
        colors.putInt(String.valueOf(R.id.message), 0xffff00ff);// Text color changes for the message
        updateInfo.setTextColor(colors);

        try {
            boolean ret = PopupManager.getInstance().update(receiptNumber, updateInfo);
            if (ret == false) {
                // Error handling
            }
        } catch (IllegalArgumentException e) {
            // Error handling
        } catch (RemoteException e) {
            // Error handling
        }
    }

    /**
     * Cancel popup
     */
    void cancelPopup(int receiptNumber) {
        try {
            // If a cancel request is made immediately after a show request, the return value may be false.
            // This may be because the popup information stack has not yet been updated.
            // The cancel request should be made after onStateChanged is notified by the show request.
            boolean ret = PopupManager.getInstance().cancel(receiptNumber, true);
            if (ret == false) {
                // Error handling
            }
        } catch (RemoteException e) {
            // Error handling
        }
    }
}
