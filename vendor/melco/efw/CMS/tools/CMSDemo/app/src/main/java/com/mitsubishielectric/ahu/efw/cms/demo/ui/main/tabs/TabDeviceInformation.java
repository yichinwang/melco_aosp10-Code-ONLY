/*
 * COPYRIGHT (c) 2021. MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs;

import static com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.MainMenuTabIndex.DEVICE_INFORMATION;

import android.app.Dialog;
import android.content.Context;
import android.os.Handler;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.widget.Button;

import com.mitsubishielectric.ahu.efw.cms.demo.R;
import com.mitsubishielectric.ahu.efw.cms.demo.adapters.device.RVAdapter;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

import java.util.Collections;
import java.util.List;

public class TabDeviceInformation extends MainMenuTabItem {
    private static final int M_INDEX = DEVICE_INFORMATION.ordinal();

    private final RVAdapter mListAdapter = new RVAdapter(Collections.emptyList());
    private final Handler mHandler = new Handler();

    public static int getTabIndex() {
        return M_INDEX;
    }

    @Override
    public void prepareTabToShow(View view, Context context) {
        prepareGetDevices(view, context);
    }

    private void prepareGetDevices(View view, Context context) {
        final Button btGetDeviceInfo = view.findViewById(R.id.btnGetDevices);
        if (btGetDeviceInfo != null) {
            btGetDeviceInfo.setOnClickListener(arg0 -> {
                final Dialog dialog = new Dialog(context);
                dialog.setContentView(R.layout.dlg_get_devices);
                dialog.setTitle("Get devices");
                List<DeviceInformation> deviceInformationList =
                        ConnectionManagementServiceManager.getInstance().getDevices();

                updateDevicesList(dialog, context, deviceInformationList);

                Button cancelButton = dialog.findViewById(R.id.idCloseGetDevicesDialog);
                cancelButton.setOnClickListener(v -> dialog.dismiss());
                dialog.show();
            });
        }
    }

    public void updateDevicesList(Dialog dialog, Context context, List<DeviceInformation> list) {
        mHandler.post(() -> {
            RecyclerView rv = dialog.findViewById(R.id.rvGetDevices);
            rv.setHasFixedSize(true);
            LinearLayoutManager llm = new LinearLayoutManager(context);
            rv.setLayoutManager(llm);

            rv.setAdapter(mListAdapter);

            mListAdapter.updateList(list);
            mListAdapter.notifyDataSetChanged();
        });
    }
}