/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.usbapi.adapter;

import android.content.Context;
import android.support.constraint.ConstraintLayout;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.cms.demo.R;
import com.mitsubishielectric.ahu.efw.lib.cms.IUsbPortChangeCallback;

import java.util.List;

public class UsbPortCallbackAdapter extends
        RecyclerView.Adapter<UsbPortCallbackAdapter.ViewHolder> {

    private List<IUsbPortChangeCallback> mCallbacksList;
    private LayoutInflater mInflater;
    private ItemClickListener mClickListener;

    public UsbPortCallbackAdapter(Context context, List<IUsbPortChangeCallback> callbacksList) {
        this.mInflater = LayoutInflater.from(context);
        this.mCallbacksList = callbacksList;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = mInflater.inflate(R.layout.item_usb_port_callback_rv, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        holder.bind(mCallbacksList.get(position));
    }

    @Override
    public int getItemCount() {
        return mCallbacksList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        TextView myTextView;
        ImageButton myRemoveCallbackButton;
        ConstraintLayout mConstraintLayout;

        ViewHolder(View itemView) {
            super(itemView);
            myTextView = itemView.findViewById(R.id.idCallbackHash);
            myRemoveCallbackButton = itemView.findViewById(R.id.idBtnRemoveCallback);
            mConstraintLayout = itemView.findViewById(R.id.idControlLayout);
            itemView.setOnClickListener(this);
        }

        public void bind(IUsbPortChangeCallback item) {
            myTextView.setText(String.valueOf(item.hashCode()));
            myRemoveCallbackButton.setOnClickListener(v -> {
                if (mClickListener != null) mClickListener.onRemoveButtonClick(item);
            });
        }

        @Override
        public void onClick(View view) {
            if (mClickListener != null) {
                mClickListener.onItemClick(view, getAdapterPosition());
            }
        }
    }

    public IUsbPortChangeCallback getItem(int id) {
        return mCallbacksList.get(id);
    }

    public void setClickListener(ItemClickListener itemClickListener) {
        this.mClickListener = itemClickListener;
    }

    public interface ItemClickListener {
        void onItemClick(View view, int position);

        void onRemoveButtonClick(IUsbPortChangeCallback iUsbPortChangeCallback);
    }
}

