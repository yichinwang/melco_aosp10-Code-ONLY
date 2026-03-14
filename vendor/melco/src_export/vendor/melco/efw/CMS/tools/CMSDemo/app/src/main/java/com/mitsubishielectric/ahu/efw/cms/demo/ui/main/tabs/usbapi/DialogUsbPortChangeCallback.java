/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.usbapi;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.support.annotation.NonNull;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.mitsubishielectric.ahu.efw.cms.demo.R;
import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.usbapi.adapter.UsbPortCallbackAdapter;
import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.usbapi.utils.Utils;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.IUsbPortChangeCallback;

import java.util.ArrayList;

public class DialogUsbPortChangeCallback extends Dialog implements
        UsbPortCallbackAdapter.ItemClickListener {

    private TextView mLogTextView;
    private TextView mActionStatusTextView;
    private TextView callbacksTitle;
    private RecyclerView mCallbacksRecyclerView;

    private final Context mContext;
    private ConnectionManagementServiceManager cmsManager;

    private UsbPortCallbackAdapter adapter;

    private ArrayList<IUsbPortChangeCallback> mIUsbPortChangeCallbacksList;

    public DialogUsbPortChangeCallback(@NonNull Context context) {
        super(context);

        mContext = context;
        if (context instanceof Activity) {
            setOwnerActivity((Activity) context);
        }
        prepareDialog();
    }

    private void prepareDialog() {
        this.setContentView(R.layout.dlg_usb_port_change_callback);
        this.setTitle(R.string.switch_wifi_mode);

        cmsManager = ConnectionManagementServiceManager.getInstance();
        mIUsbPortChangeCallbacksList = new ArrayList<>();

        setupUI();
        setupClickListeners();
    }

    private void setupUI() {
        mLogTextView = this.findViewById(R.id.idLog);
        mActionStatusTextView = this.findViewById(R.id.idStatusTextView);
        mCallbacksRecyclerView = this.findViewById(R.id.idCallbacksRv);
        callbacksTitle = this.findViewById(R.id.idCallbacksTitle);
        setActionStatus("Waiting for action", ActionStatusEnum.DEFAULT);
    }

    private void setupClickListeners() {
        Button registerUsbPortCallback = this.findViewById(R.id.idBtnRegisterUsbPortCallback);
        registerUsbPortCallback.setOnClickListener(v -> {
            registerUsbPortChangeCallback();
        });

        Button registerNullUsbPortCallback = this.findViewById(R.id.idBtnRegisterNullCallback);
        registerNullUsbPortCallback.setOnClickListener(v -> {
            registerNullCallback();
        });

        Button unregisterNullUsbPortCallback = this.findViewById(R.id.idBtnUnregisterNullCallback);
        unregisterNullUsbPortCallback.setOnClickListener(v -> {
            unregisterNullCallback();
        });

        Button unregisterWrongUsbPortCallback = this.findViewById(
                R.id.idBtnUnregisterWrongCallback);
        unregisterWrongUsbPortCallback.setOnClickListener(v -> {
            unregisterWrongCallback();
        });
    }

    @Override
    public void onItemClick(View view, int position) {
        Toast.makeText(mContext,
                "If you want unregister Callback: " + adapter.getItem(position).hashCode()
                        + ", please press to trash icon.", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onRemoveButtonClick(IUsbPortChangeCallback iUsbPortChangeCallback) {
        Toast.makeText(mContext, "Remove " + iUsbPortChangeCallback.hashCode(),
                Toast.LENGTH_SHORT).show();

        unregisterCallback(iUsbPortChangeCallback);
    }

    private void updateCallbacksRecyclerView() {
        mCallbacksRecyclerView.setLayoutManager(new LinearLayoutManager(mContext));
        adapter = new UsbPortCallbackAdapter(mContext, mIUsbPortChangeCallbacksList);
        adapter.setClickListener(this);
        mCallbacksRecyclerView.setAdapter(adapter);
    }

    private void showPositiveRegisterInfo(IUsbPortChangeCallback iUsbPortChangeCallback) {
        setActionStatus("UsbPortChangeCallback " + iUsbPortChangeCallback.hashCode()
                        + " successfully registered.",
                ActionStatusEnum.POSITIVE);
        mLogTextView.append(
                "\n" + Utils.getTimeStamp() + " - registerUsbPortChangeCallback "
                        + iUsbPortChangeCallback.hashCode() + " return TRUE");
        callbacksTitle.setText(
                "Registered Callbacks (" + mIUsbPortChangeCallbacksList.size() + "):");
    }

    private void showNegativeRegisterInfo(IUsbPortChangeCallback iUsbPortChangeCallback) {
        setActionStatus(
                "Error in UsbPortChangeCallback " + iUsbPortChangeCallback.hashCode()
                        + " registration.",
                ActionStatusEnum.NEGATIVE);
        mLogTextView.append(
                "\n" + Utils.getTimeStamp() + " - registerUsbPortChangeCallback "
                        + iUsbPortChangeCallback.hashCode() + " return FALSE");
    }

    private void showPositiveUnregisterInfo(IUsbPortChangeCallback iUsbPortChangeCallback) {
        setActionStatus("UsbPortChangeCallback successfully unregistered.",
                ActionStatusEnum.POSITIVE);
        if (iUsbPortChangeCallback != null) {
            mLogTextView.append(
                    "\n" + Utils.getTimeStamp() + " - unregisterUsbPortChangeCallback "
                            + iUsbPortChangeCallback.hashCode() + " return TRUE");
        } else {
            mLogTextView.append(
                    "\n" + Utils.getTimeStamp()
                            + " - unregisterUsbPortChangeCallback NULL return TRUE");
        }
        callbacksTitle.setText(
                "Registered Callbacks (" + mIUsbPortChangeCallbacksList.size() + "):");
    }

    private void showNegativeUnregisterInfo(IUsbPortChangeCallback iUsbPortChangeCallback) {
        setActionStatus("Error in UsbPortChangeCallback unregistration.",
                ActionStatusEnum.NEGATIVE);
        if (iUsbPortChangeCallback != null) {
            mLogTextView.append(
                    "\n" + Utils.getTimeStamp() + " - unregisterUsbPortChangeCallback "
                            + iUsbPortChangeCallback.hashCode() + " return FALSE");
        } else {
            mLogTextView.append(
                    "\n" + Utils.getTimeStamp()
                            + " - unregisterUsbPortChangeCallback NULL return FALSE");
        }
    }

    private void registerUsbPortChangeCallback() {
        IUsbPortChangeCallback iUsbPortChangeCallback = createUsbPortChangeCallback();

        if (cmsManager.registerUsbPortChangeCallback(iUsbPortChangeCallback)) {
            mIUsbPortChangeCallbacksList.add(iUsbPortChangeCallback);
            showPositiveRegisterInfo(iUsbPortChangeCallback);
            updateCallbacksRecyclerView();
        } else {
            showNegativeRegisterInfo(iUsbPortChangeCallback);
        }
    }

    private void registerNullCallback() {
        if (cmsManager.registerUsbPortChangeCallback(null)) {
            setActionStatus("UsbPortChangeCallback successfully registered.",
                    ActionStatusEnum.POSITIVE);
            mLogTextView.append(
                    "\n" + Utils.getTimeStamp() + " - registerUsbPortChangeCallback return TRUE");
        } else {
            setActionStatus("Error in UsbPortChangeCallback registration.",
                    ActionStatusEnum.NEGATIVE);
            mLogTextView.append(
                    "\n" + Utils.getTimeStamp() + " - registerUsbPortChangeCallback return FALSE");
        }
    }

    private void unregisterNullCallback() {
        unregisterCallback(null);
    }

    private void unregisterWrongCallback() {
        unregisterCallback(createUsbPortChangeCallback());
    }

    private void unregisterCallback(IUsbPortChangeCallback iUsbPortChangeCallback) {
        if (cmsManager.unregisterUsbPortChangeCallback(iUsbPortChangeCallback)) {
            mIUsbPortChangeCallbacksList.remove(iUsbPortChangeCallback);
            showPositiveUnregisterInfo(iUsbPortChangeCallback);
            updateCallbacksRecyclerView();
        } else {
            showNegativeUnregisterInfo(iUsbPortChangeCallback);
        }
    }

    private IUsbPortChangeCallback createUsbPortChangeCallback() {
        return new IUsbPortChangeCallback.Stub() {
            @Override
            public void onUSBPortUsageChange(String s, int i) {
                mLogTextView.post(new Runnable() {
                    @Override
                    public void run() {
                        mLogTextView.append(
                                "\n" + Utils.getTimeStamp() + " - onUSBPortUsageChange(usbID = " + s
                                        + ", USBPortUsage = " + i + ") Hash: " + this.hashCode());
                    }
                });
            }

            @Override
            public void onPowerPlugLoadChange(String s, float v) {
                mLogTextView.post(new Runnable() {
                    @Override
                    public void run() {
                        mLogTextView.append(
                                "\n" + Utils.getTimeStamp() + " - onPowerPlugLoadChange(usbID = "
                                        + s
                                        + ", powerLoad = " + v + ") Hash: " + this.hashCode());
                    }
                });
            }
        };
    }

    private void setActionStatus(String text, ActionStatusEnum status) {
        mActionStatusTextView.setText(text);
        switch (status) {
            case POSITIVE: {
                mActionStatusTextView.setTextColor(Color.GREEN);
                break;
            }
            case NEGATIVE: {
                mActionStatusTextView.setTextColor(Color.RED);
                break;
            }
            case DEFAULT: {
                mActionStatusTextView.setTextColor(Color.WHITE);
                break;
            }
        }
    }

    private enum ActionStatusEnum {
        POSITIVE,
        NEGATIVE,
        DEFAULT
    }
}