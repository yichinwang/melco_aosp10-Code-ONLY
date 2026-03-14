package com.mitsubishielectric.ahu.efw.cms.demo.testcases.mediahubInformation;

import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.cms.demo.R;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubInfoResult;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubPortGroupInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubPortInformation;

public class MediaHubInformation extends Fragment {

    LayoutInflater mInflater;

    public MediaHubInformation() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        mInflater = inflater;
        return inflater.inflate(R.layout.fragment_media_hub_info_result, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        MediaHubInfoResult descriptors = ConnectionManagementServiceManager
                .getInstance()
                .getMediaHubInformation();

        TextView textView = view.findViewById(R.id.text_view_id);
        if (descriptors != null) {
            textView.append("ErrorCode: " + descriptors.getErrorCode() + '\n');
            textView.append("IsExpectedHub: " + descriptors.isExpectedHub() + '\n');
            textView.append("ExpectedVendorId: " + descriptors.getExpectedVendorId() + '\n');
            textView.append("ExpectedProductId: " + descriptors.getExpectedProductId() + '\n');
            textView.append("ActualVendorId: " + descriptors.getActualVendorId() + '\n');
            textView.append("ActualProductId: " + descriptors.getActualProductId() + '\n');
            textView.append("getGroups: \n");
            for (int groupCnt = 0; groupCnt < descriptors.getGroups().size(); groupCnt++){
                textView.append("   " + groupCnt + '\n');
                MediaHubPortGroupInformation groupInfo = descriptors.getGroups().get(groupCnt);
                textView.append("   GroupNumber: " + groupInfo.getGroupNumber() + '\n');
                textView.append("   getPorts: \n");
                for (int portCnt = 0; portCnt < groupInfo.getPorts().size(); portCnt++){
                    MediaHubPortInformation portInfo = groupInfo.getPorts().get(portCnt);
                    textView.append("       " + portCnt + '\n');
                    textView.append("       IsExpectedPort: " + portInfo.isExpected() + '\n');
                    textView.append("       IsActualPort: " + portInfo.isActual() + '\n');
                    textView.append("       PortNumber: " + portInfo.getPortNumber() + '\n');
                    textView.append("       PortLocation: " + portInfo.getLocation() + '\n');
                }
            }
        } else {
            textView.append("Error: MediaHubInformation is null");
        }
    }
}
