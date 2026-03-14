package com.mitsubishielectric.ahu.efw.cms.demo.testcases.usbevents;

import static android.content.Context.BIND_AUTO_CREATE;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.cms.cmstestapp.PersistentListenerService;
import com.mitsubishielectric.ahu.efw.cms.cmstestapp.IPersistentListenerService;
import com.mitsubishielectric.ahu.efw.cms.demo.R;


public class UsbEventsFragment extends Fragment {

    private TextView mUsbEvent;

    private ServiceConnection mPersistentServiceConnector = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            IPersistentListenerService listener = IPersistentListenerService.Stub
                    .asInterface(iBinder);
            String events = "Error";
            try {
                events = String.join("\n", listener.getUsbEvents());
            } catch (RemoteException e) {
                e.printStackTrace();
            }
            mUsbEvent.setText(events);
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {

        }
    };

    public UsbEventsFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_usb_events, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        mUsbEvent = view.findViewById(R.id.usb_events_fragment_list_of_event);
        Intent ps = new Intent();
        ps.setClassName(PersistentListenerService.class.getPackage().getName(),
                PersistentListenerService.class.getSimpleName());
        Context ctx = view.getContext();
        ps.setClass(ctx, PersistentListenerService.class);
        ctx.bindService(ps, mPersistentServiceConnector, BIND_AUTO_CREATE);
    }
}
