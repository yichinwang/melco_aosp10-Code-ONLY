package com.mitsubishielectric.ahu.efw.cms.demo;

import android.content.Intent;
import android.hardware.usb.UsbDevice;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.LogCMS;

import static com.mitsubishielectric.ahu.efw.cms.demo.Constants.LogCatTags.TAG_DEMO;

import java.util.ArrayList;
import java.util.List;


public class TestLastCase extends AppCompatActivity {

    private static final LogCMS mLog = new LogCMS(
            TestLastCase.class.getSimpleName(),
            TAG_DEMO);
    private static final String cmsManagerClassSimpleName =
            ConnectionManagementServiceManager.class.getSimpleName();
    private ArrayList<String> DevIDlist = new ArrayList<String>();
    private ArrayList<String> listCapabilities = new ArrayList<String>();
    /** Declaring an ArrayAdapter to set items to ListView */
    private ArrayAdapter<String> DevIDadapter;
    private ArrayAdapter<String> adapterCaps;

    private final static String[] capabilities = {"invalid_flag","carplay","android_auto","carlife","usb_ipod","wifi_carplay","wifi_android_auto","wifi_carlife","bt_phone_dnd","bt_phone","bt_audio","wifi_ap"};

    private Spinner spDevID;
    private Spinner spCaps;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.test_last_case);
        DevIDadapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, DevIDlist);

        adapterCaps = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, listCapabilities);

        ConnectionManagementServiceManager cmsManager =
                ConnectionManagementServiceManager.getInstance();
        List<DeviceInformation> devicesList = cmsManager.getDevices();

        listCapabilities.clear();
        for(String cap : capabilities) {
            listCapabilities.add(cap);
        }

        spCaps = findViewById(R.id.spCapabilities);
        spCaps.setAdapter(adapterCaps);
        adapterCaps.notifyDataSetChanged();

        DevIDlist.clear();
        for(DeviceInformation di : devicesList ) {
            String val = Integer.toString(di.getId());
            DevIDlist.add(val);
        }
        spDevID = findViewById(R.id.spDeviceid);
        spDevID.setAdapter(DevIDadapter);

        DevIDadapter.notifyDataSetChanged();

    }

    /** Common button click event handler for TestLastCase Activity */
    public void TestLastCaseClickHandler(View v) {

        ConnectionManagementServiceManager cmsManager =
                ConnectionManagementServiceManager.getInstance();

        if (!DemoUtils.checkObjectLink(cmsManager,
                cmsManagerClassSimpleName,
                "Click Handler",
                mLog)) return;

        int devId = Integer.valueOf((String)spDevID.getSelectedItem());

        switch (v.getId()) {
            case R.id.btGetLastUsedDeviceId:

                mLog.d("btGetLastUsedDeviceId onClick");
                final TextView lbSelectedItem = findViewById(R.id.lbLastDeviceId);
                int val = cmsManager.getLastUsedDeviceId(spCaps.getSelectedItem().toString());
                lbSelectedItem.setText(String.valueOf(val));


                break;
            case R.id.btGetLastActiveCapability:

                mLog.d("btGetLastActiveCapability onClick");
                final TextView lbLastActiveCapability = findViewById(R.id.lbLastActiveCapability);
                String lastActivedCapability = cmsManager.getLastActivedCapability(devId);
                lbLastActiveCapability.setText(lastActivedCapability);

                break;
            case R.id.btClearLastUsedDeviceId:

                mLog.d("btClearLastUsedDeviceId onClick");
                final TextView lbClearLastUsed = findViewById(R.id.lbClearLastUsed);
                cmsManager.clearLastUsedDeviceId(spCaps.getSelectedItem().toString());
                lbClearLastUsed.setText("success");

                break;
            case R.id.btClearLastUsedCapability:

                mLog.d("btClearLastUsedCapability onClick");
                final TextView lbClearLastUsedCapability = findViewById(R.id.lbClearLastUsedCapability);
                cmsManager.clearLastActivedCapability(devId);


                break;
            case R.id.btGetUsbDeviceById:

                mLog.d("btGetUsbDeviceById onClick");
                final TextView lbGetUsbDeviceById = findViewById(R.id.lbGetUsbDeviceById);
                UsbDevice device = cmsManager.getUsbDeviceById(devId);
                lbGetUsbDeviceById.setText(device.getSerialNumber());

                break;
            case R.id.btClose:

                mLog.d("btClose onClick");
                Intent intent = new Intent(TestLastCase.this, MainActivity.class);
                startActivity(intent);

                break;
            case R.id.btSetCapability:

                mLog.d("btSetCapability onClick");
                String capabilityCap = spCaps.getSelectedItem().toString();
                cmsManager.setCapability(devId, capabilityCap);

                break;
            case R.id.btSetActCap:

                mLog.d("btSetActCap onClick");
                String capabilityActCap = spCaps.getSelectedItem().toString();
                cmsManager.getDeviceInformation(devId);

                break;
            case R.id.btDeleteUselessDevices:

                mLog.d("btDeleteUselessDevices onClick");
                cmsManager.setDeviceExtraData(1, Constants.DeviceInfoKey.BT_ADDRESS, null);
                cmsManager.setDeviceExtraData(2, Constants.DeviceInfoKey.BT_ADDRESS, null);
                cmsManager.setDeviceExtraData(3, Constants.DeviceInfoKey.BT_ADDRESS, null);
//                cmsManager.deleteUselessBtDevices();

                break;
            case View.NO_ID:

                break;
            default:

                break;
        }
    }

}
