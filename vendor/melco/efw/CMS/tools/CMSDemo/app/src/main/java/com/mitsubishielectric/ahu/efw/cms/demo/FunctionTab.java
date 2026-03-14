package com.mitsubishielectric.ahu.efw.cms.demo;

import android.content.Intent;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.view.View;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.ArrayAdapter;

import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.LogCMS;

import static com.mitsubishielectric.ahu.efw.cms.demo.Constants.LogCatTags.TAG_DEMO;

import java.util.List;
import java.util.ArrayList;


public class FunctionTab extends AppCompatActivity{
    private static final LogCMS mLog = new LogCMS(
            FunctionTab.class.getSimpleName(),
            TAG_DEMO);

    private static final String TO_REMOVE = "to_remove";

    /** Items entered by the user is stored in this ArrayList variable */
    private ArrayList<String> mDevIdList = new ArrayList<String>();

    /** Declaring an ArrayAdapter to set items to ListView */
    private ArrayAdapter<String> mDevIdAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.function_tab);
        mDevIdAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item,
                mDevIdList);
    }

    /** Common button click event handler for FunctionTab Activity */
    public void FunctionTabClickHandler(View v) {

        ConnectionManagementServiceManager cmsManager =
                ConnectionManagementServiceManager.getInstance();

        switch (v.getId()) {
            case R.id.idStart:

                mLog.d("idStart onClick");
                final Spinner deviceId = findViewById(R.id.spDeviceid1);
                final Spinner actionId = findViewById(R.id.spAction);
                cmsManager.requestProjection(
                        Integer.parseInt(deviceId.getSelectedItem().toString()),
                        Integer.parseInt(
                                getResources().
                                getStringArray(
                                        R.
                                        array.
                                        settings_listofitems_values
                                )[actionId.getSelectedItemPosition()]),
                        null);

                break;
            case R.id.idMerge:

                mLog.d("idMerge onClick");
                final TextView edMAC = findViewById(R.id.editText);
                final Spinner deviceId3 = findViewById(R.id.spDeviceid3);
                cmsManager.mergeDevices(edMAC.getText().toString(),
                        Integer.parseInt(deviceId3.getSelectedItem().toString()));

                break;
            case R.id.idDel:

                mLog.d("idDel onClick");
                final Spinner deviceId2 = findViewById(R.id.spDeviceid2);
                cmsManager.remove(Integer.parseInt(deviceId2.getSelectedItem().toString()));

                break;
            case R.id.idMarkToRemove:
                mLog.d("idMarkToRemove onClick");
                final Spinner spinner = findViewById(R.id.spDeviceid2);
                int devID = Integer.parseInt(spinner.getSelectedItem().toString());
                cmsManager.setDeviceExtraData(devID, TO_REMOVE, Boolean.toString(true));

                break;
            case R.id.idGoToDeviceInfo:

                mLog.d("idGoToDeviceInfo onClick");
                Intent intent = new Intent(FunctionTab.this, MainActivity.class);
                startActivity(intent);

                break;
            case R.id.idUpdateDeviceID:

                mLog.d("idUpdateDeviceID onClick");
                List<DeviceInformation> devList = cmsManager.getDevices();

                mDevIdList.clear();

                final Spinner deviceId11 = findViewById(R.id.spDeviceid1);
                final Spinner deviceId12 = findViewById(R.id.spDeviceid2);
                final Spinner deviceId13 = findViewById(R.id.spDeviceid3);

                deviceId11.setAdapter(mDevIdAdapter);
                deviceId12.setAdapter(mDevIdAdapter);
                deviceId13.setAdapter(mDevIdAdapter);

                for (DeviceInformation dev : devList) {
                    String id = Integer.toString(dev.getId());

                    mDevIdList.add(id);

                }

                mDevIdAdapter.notifyDataSetChanged();

                break;
            case R.id.idUSBRollSwitch:
                mLog.d("idUSBRollSwitch onClick");
                final Spinner deviceIdSwitch = findViewById(R.id.spDeviceid2);
                cmsManager.setSwitchModeFlag(
                        Integer.parseInt(deviceIdSwitch.getSelectedItem().toString()));
                break;
            case View.NO_ID:

                break;
            default:

                break;
        }
    }

}
