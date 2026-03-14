/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.widget;

import android.os.Handler;
import android.os.Message;
import android.annotation.NonNull;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;

public class RemoteViewsAdapter extends BaseAdapter implements Handler.Callback {

    @Override
    public boolean handleMessage(@NonNull Message msg) {
        return false;
    }

    public interface RemoteAdapterConnectionCallback {
        boolean onRemoteAdapterConnected();
        void onRemoteAdapterDisconnected();
        void deferNotifyDataSetChanged();
        void setRemoteViewsAdapter(Intent intent, boolean isAsync);
    }

    public View getView(int position, View convertView, ViewGroup parent)
    {
        return null;
    }
}