package com.mitsubishielectric.ahu.efw.cms.demo.adapters.device;

import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.cms.demo.R;

public class DeviceViewHolder extends RecyclerView.ViewHolder {
    private TextView mId;
    private TextView mName;
    private TextView mBt;
    private TextView mUsb;
    private TextView mConnection;
    private TextView mCapabilities;
    private TextView mLastActiveCap;

    DeviceViewHolder(View itemView) {
        super(itemView);

        mId = itemView.findViewById(R.id.device_id);
        mName = itemView.findViewById(R.id.name);
        mBt = itemView.findViewById(R.id.device_bt_name);
        mUsb = itemView.findViewById(R.id.usb_name);
        mConnection = itemView.findViewById(R.id.connection);
        mCapabilities = itemView.findViewById(R.id.capabilities);
        mLastActiveCap = itemView.findViewById(R.id.lastactivecapability);
    }

    public void setData(DeviceInformation info) {
        mId.setText(Integer.toString(info.getId()));
        mName.setText(info.getName());
        mBt.setText(info.getExtraData(Constants.DeviceInfoKey.BT_ADDRESS));
        String usbDevice
                = "serial: " + info.getExtraData(Constants.DeviceInfoKey.USB_ID)
                + ", bus: " + info.getExtraData(Constants.DeviceInfoKey.USB_BUSNUM)
                + ", dev: " + info.getExtraData(Constants.DeviceInfoKey.USB_DEVNUM);
        mUsb.setText(usbDevice);
        mConnection.setText(info.getConnected().toString());
        mCapabilities.setText(info.getCapabilities().toString());
        mLastActiveCap.setText(info.getLastActiveCapability());
    }
}
