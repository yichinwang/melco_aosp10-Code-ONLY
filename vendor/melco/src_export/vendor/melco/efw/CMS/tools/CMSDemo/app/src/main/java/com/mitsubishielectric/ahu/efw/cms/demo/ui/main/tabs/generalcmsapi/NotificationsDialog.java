package com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.generalcmsapi;

import static android.content.Context.BIND_AUTO_CREATE;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.support.annotation.NonNull;
import android.support.v4.app.DialogFragment;
import android.text.method.ScrollingMovementMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.cms.cmstestapp.IPersistentListenerService;
import com.mitsubishielectric.ahu.efw.cms.cmstestapp.PersistentListenerService;
import com.mitsubishielectric.ahu.efw.cms.demo.R;

@SuppressLint("ValidFragment")
public class NotificationsDialog extends DialogFragment {
    private final Context mContext;
    private TextView mNotifications;
    private final ServiceConnection mServiceConnector = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            IPersistentListenerService listener = IPersistentListenerService.Stub
                    .asInterface(iBinder);

            String notifications = "Error";
            try {
                notifications = String.join("\n", listener.getNotifications());
            } catch (RemoteException e) {
                e.printStackTrace();
            }
            mNotifications.setText(notifications);
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
        }
    };

    public NotificationsDialog(Context context) {
        mContext = context;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        LayoutInflater inflater = LayoutInflater.from(mContext);
        final View view = inflater.inflate(R.layout.dlg_cms_notifications, null);

        Dialog dialog =
                new Dialog(mContext, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.setContentView(view);

        Button button = view.findViewById(R.id.idButtonClose);
        button.setOnClickListener(v -> dismiss());
        mNotifications = view.findViewById(R.id.cms_notifications);
        mNotifications.setMovementMethod(new ScrollingMovementMethod());

        bindToListener();

        return dialog;
    }

    private void bindToListener() {
        Intent ps = new Intent();
        ps.setClassName(PersistentListenerService.class.getPackage().getName(),
                PersistentListenerService.class.getSimpleName());
        ps.setClass(mContext, PersistentListenerService.class);
        mContext.bindService(ps, mServiceConnector, BIND_AUTO_CREATE);
    }
}


