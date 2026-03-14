package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.license.common;

/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.vehicle.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class LicenseAdapter extends RecyclerView.Adapter<LicenseAdapter.LicenseViewHolder> {
    private final List<String> mLicenseParts;

    /**
     * constructor
     */
    public LicenseAdapter(List<String> licenseParts) {
        if (licenseParts != null) {
            mLicenseParts = new ArrayList<>(licenseParts);
        } else {
            mLicenseParts = null;
        }
    }

    @NonNull
    @Override
    public LicenseAdapter.LicenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View view = layoutInflater.inflate(R.layout.item_license, parent, false);
        return new LicenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LicenseAdapter.LicenseViewHolder holder, int position) {
        if (mLicenseParts != null) {
            holder.mLicense.setText(mLicenseParts.get(position));
        }
    }

    @Override
    public int getItemCount() {
        int size = 0;
        if (mLicenseParts != null) {
            size = mLicenseParts.size();
        }
        return size;
    }

    class LicenseViewHolder extends RecyclerView.ViewHolder {
        final TextView mLicense;

        LicenseViewHolder(View itemView) {
            super(itemView);
            mLicense = itemView.findViewById(R.id.license);
        }
    }
}