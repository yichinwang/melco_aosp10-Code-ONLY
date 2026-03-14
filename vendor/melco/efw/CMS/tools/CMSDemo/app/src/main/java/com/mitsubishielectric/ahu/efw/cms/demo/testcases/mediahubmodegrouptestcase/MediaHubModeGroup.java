package com.mitsubishielectric.ahu.efw.cms.demo.testcases.mediahubmodegrouptestcase;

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
import com.mitsubishielectric.ahu.efw.cms.demo.R;

public class MediaHubModeGroup extends Fragment implements View.OnClickListener {

    private TextView mResult;
    private EditText mGroupIdText;
    private EditText mGroupModeIdText;

    public MediaHubModeGroup() {
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_media_hub_groupmode, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mResult = view.findViewById(R.id.mediahub_mediahub_groupmode_text);
        mGroupIdText = view.findViewById(R.id.edit_group_id);
        mGroupModeIdText = view.findViewById(R.id.edit_group_mode_id);
        view.findViewById(R.id.set_mediahub_groupmode).setOnClickListener(this);
        view.findViewById(R.id.get_mediahub_groupmode).setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        switch (id) {
            case R.id.get_mediahub_groupmode:
                getModeGroup(Integer.parseInt(mGroupIdText.getText().toString()));
                break;
            case R.id.set_mediahub_groupmode:
                setModeGroup(Integer.parseInt(mGroupIdText.getText().toString()),
                        Integer.parseInt(mGroupModeIdText.getText().toString()));
                break;
            default:
        }
    }

    private void setModeGroup(int group, int group_mode) {
        ConnectionManagementServiceManager
                .getInstance().setUsbGroupMode(group, group_mode);
        mResult.setText("Group mode was set");
    }

    private void getModeGroup(int group) {
        int groupMode = -1;
        groupMode = ConnectionManagementServiceManager
                .getInstance().getUsbGroupMode(group);
        String res = "groupMode = " + groupMode;
        mResult.setText(res);
    }

}
