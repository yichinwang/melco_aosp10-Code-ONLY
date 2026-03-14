/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.externalinputkeyservicetestapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import com.mitsubishielectric.ahu.efw.extinpkeytestapp3.R;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import java.util.ArrayList;

public class KeysAdapter extends ArrayAdapter<KeyPriorityPair> {

    private Context mContext;
    private final ArrayList<KeyPriorityPair> mAddedKeysList;

    public ArrayList<KeyPriorityPair> getAddedKeysList() {
        return mAddedKeysList;
    }

    public KeysAdapter(Context context, int resource, ArrayList<KeyPriorityPair> keysList) {
        super(context, resource, keysList);
        mContext = context;
        mAddedKeysList = keysList;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        KeyPriorityPair kpair = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.added_item, null);
        }
        ((TextView) convertView.findViewById(R.id.addedKeyNameText))
                .setText(String.valueOf(kpair.getKeyCode()));
        ((TextView) convertView.findViewById(R.id.addedKeyPrioText))
                .setText(String.valueOf(kpair.getKeyPrio()));
        return convertView;
    }
}
