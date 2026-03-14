package com.mitsubishielectric.ahu.efw.cms.demo.testcases.extradata;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.ON_STATUS_CHANGED_ERROR_CODE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.ON_STATUS_CHANGED_LINK_STATUS;

import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.cms.demo.R;

import java.util.List;

public class GetExtraData extends Fragment implements View.OnClickListener {

    private EditText mDeviceIDText;
    private TextView mResult;

    public GetExtraData() {
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_extra_data, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mResult = view.findViewById(R.id.device_extra_data_text);
        mDeviceIDText = view.findViewById(R.id.edit_device_id);
        view.findViewById(R.id.get_device_extra_data).setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        switch (id) {
            case R.id.get_device_extra_data:
                getDeviceExtraData(Integer.parseInt(mDeviceIDText.getText().toString()));
                break;
            default:
        }
    }

    private void getDeviceExtraData(int devId) {
        List<DeviceInformation> list =
                ConnectionManagementServiceManager.getInstance().getDevices();
        DeviceInformation device = list.stream().filter(
                dev -> dev.getId() == devId).findFirst().orElse(null);
        if (device == null) {
            mResult.setText("Unknown device");
        } else {
            String linkStatus =
                    ConnectionManagementServiceManager.getInstance().getDeviceInformation(
                            devId).getExtraData(ON_STATUS_CHANGED_LINK_STATUS);
            String errorCode =
                    ConnectionManagementServiceManager.getInstance().getDeviceInformation(
                            devId).getExtraData(ON_STATUS_CHANGED_ERROR_CODE);
            String res = "Link status: " + linkStatus + " Error code: " + errorCode;
            mResult.setText(res);
        }
    }

}
