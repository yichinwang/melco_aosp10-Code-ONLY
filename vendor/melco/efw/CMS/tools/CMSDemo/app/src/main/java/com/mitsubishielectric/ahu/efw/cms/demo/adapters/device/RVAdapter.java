package com.mitsubishielectric.ahu.efw.cms.demo.adapters.device;

import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.cms.demo.R;

import java.util.List;

public class RVAdapter extends RecyclerView.Adapter<DeviceViewHolder> {
    private List<DeviceInformation> mDevices;

    public RVAdapter(List<DeviceInformation> persons) {
        this.mDevices = persons;
    }

    @NonNull
    @Override
    public DeviceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item, parent, false);
        return new DeviceViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull DeviceViewHolder holder, int position) {
        DeviceInformation devInfo = mDevices.get(position);
        holder.setData(devInfo);
    }

    @Override
    public int getItemCount() {
        return mDevices.size();
    }

    public void updateList(List<DeviceInformation> list) {
        this.mDevices = list;
    }
}