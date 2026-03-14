package com.mitsubishielectric.ahu.efw.cms.demo.testcases.wirelessAdaptersCurrentState;

import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo;
import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode;
import com.mitsubishielectric.ahu.efw.cms.demo.R;

import java.util.List;
import java.util.stream.Collectors;

public class WirelessAdaptersCurrentState extends Fragment {

    public WirelessAdaptersCurrentState() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_wireless_adapters_state,
                container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        WirelessModeInfo wirelessMode = ConnectionManagementServiceManager
                .getInstance().getWirelessMode();

        int permissions = wirelessMode.getPermissions();
        int enabled = wirelessMode.getEnabled();

        List<WirelessModeInfo.WirelessMode> modeList = WirelessMode.getModes(
                enabled & WirelessModeInfo.WirelessMode.MODE_ALL.getMask());
        List<WirelessModeInfo.WirelessMode> permissionsList = WirelessMode.getModes(
                permissions & WirelessModeInfo.WirelessMode.MODE_ALL.getMask());

        String modeString = modeList.stream().map(Object::toString)
                .collect(Collectors.joining(","));
        String permissionsString = permissionsList.stream().map(Object::toString)
                .collect(Collectors.joining(","));

        TextView modesStringView = view.findViewById(R.id.wireless_adapters_state_mode_list_text);
        modesStringView.setText(modeString);

        TextView modesPermissionsView = view
                .findViewById(R.id.wireless_adapters_state_perm_list_text);
        modesPermissionsView.setText(permissionsString);

        TextView enabledView = view.findViewById(R.id.wireless_adapters_state_enabled_text);
        enabledView.setText(Integer.toString(enabled));

        TextView permissionsView = view.findViewById(R.id.wireless_adapters_state_permissions_text);
        permissionsView.setText(Integer.toString(permissions));
    }
}
