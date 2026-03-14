/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.app.appdrawerservice.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.mitsubishielectric.ahu.app.appdrawerservice.R;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Constants;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;
import com.mitsubishielectric.ahu.lib.commonappdrawer.ServiceConnectionManager;
import com.mitsubishielectric.ahu.lib.commonappdrawer.ShortcutProjectionHelper;
import com.mitsubishielectric.ahu.lib.commonappdrawer.adapters.SimpleIteratorAdapter;
import com.mitsubishielectric.ahu.lib.commonappdrawer.controllers.ItemIteratorController;
import com.mitsubishielectric.ahu.lib.commonappdrawer.controllers.IteratorConfig;
import com.mitsubishielectric.ahu.lib.commonappdrawer.utils.ApplicationIconBinder;
import com.mitsubishielectric.ahu.lib.commonappdrawer.view.R1LinearLayout;


import java.util.List;
import java.util.Map;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

/*
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ShortcutPickerAdapter extends SimpleIteratorAdapter
        <ShortcutPickerAdapter.ChooseAppViewHolder> {
    private static final String TAG = ShortcutPickerAdapter.class.getSimpleName();
    private final Context mContext;
    private final List<R1LApplication> mApps;
    private final Map<Integer, String> mShortcutIdToAppUniqueName;
    private boolean mIsCarInMotion;
    private final ApplicationIconBinder mIconBinder;
    private final ShortcutProjectionHelper mShortcutProjectionHelper = new ShortcutProjectionHelper();
    private final ItemClickListener mClickListener;
    private final boolean mIsGridItemView;

    public ShortcutPickerAdapter(Context context, List<R1LApplication> apps,
                                 Map<Integer, String> shortcutIdToAppName,
                                 ItemClickListener clickListener) {
        mContext = context;
        mApps = apps;
        mShortcutIdToAppUniqueName = shortcutIdToAppName;
        mClickListener = clickListener;
        mIconBinder = new ApplicationIconBinder();
        String displayType = mContext.getString(R.string.display_type);
        mIsGridItemView = !(Constants.DISPLAY_TYPE_7_INCH.equals(displayType)
                || Constants.DISPLAY_TYPE_10_1_INCH_PORT.equals(displayType));
    }

    @NonNull
    @Override
    public ChooseAppViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View shortcutView = LayoutInflater.from(mContext).inflate(
                R.layout.shortcut_picker_layout_item, parent, false);
        return new ChooseAppViewHolder(shortcutView);
    }

    @Override
    public void onBindViewHolder(@NonNull ChooseAppViewHolder holder, int position) {
        R1LApplication app = mApps.get(position);
        setAppText(holder.name, app);
        boolean isItemEnabled = isItemEnabled(app);
        mIconBinder.setApplicationIcon(holder.itemView.getContext(), holder.icon, app);
        holder.setEnabled(isItemEnabled);
        if (isItemEnabled) {
            holder.rootView.setOnClickListener(view -> {
                GLog.d(TAG, "onChooseShortcutClick; position=" + holder.getAdapterPosition());
                mClickListener.onChooseShortcutClicked(holder.getAdapterPosition());
            });
        } else {
            holder.rootView.setOnDisabledStateClickListener(v -> {
                GLog.d(TAG, "onDisabledItemClick; position=" + holder.getAdapterPosition());
                mClickListener.onDisabledShortcutClicked(holder.getAdapterPosition());
            });
        }
    }

    protected void setItemViewDefaultBackground(View itemView) {
        itemView.setBackground(itemView.getContext().getResources().getDrawable(
                mIsGridItemView ?
                        hmi.common.resources.R.drawable.app_grp_bt_2_bg :
                        hmi.common.resources.R.drawable.app_grp_bt_1_bg,
                itemView.getContext().getTheme()));
    }


    private void setAppText(@NonNull TextView nameTextView, R1LApplication application) {
        boolean isProjection = mShortcutProjectionHelper.isProjectionShortcut(application);
        nameTextView.setText(isProjection ? application.getLabel() : application.getShortLabel());
    }

    @Override
    public int getItemCount() {
        return mApps.size();
    }

    public void onCarInMotionStateChanged(boolean isCarInMotion) {
        GLog.d(TAG, "onCarInMotionStateChanged() isCarInMotion = " + isCarInMotion);
        mIsCarInMotion = isCarInMotion;
        notifyDataSetChanged();
    }

    public boolean isItemEnabled(R1LApplication app) {
        return !mShortcutIdToAppUniqueName.containsValue(app.getUniqueName()) &&
                !mIsCarInMotion;
    }

    public interface ItemClickListener {
        void onChooseShortcutClicked(int position);

        void onDisabledShortcutClicked(int position);
    }

    static class ChooseAppViewHolder extends RecyclerView.ViewHolder {
        final TextView name;
        final ImageView icon;
        final R1LinearLayout rootView;

        ChooseAppViewHolder(View v) {
            super(v);
            name = v.findViewById(R.id.item_choose_label);
            icon = v.findViewById(R.id.item_choose_image);
            rootView = v.findViewById(R.id.shortcut_root);
        }

        void setEnabled(boolean isEnabled) {
            name.setEnabled(isEnabled);
            rootView.setEnabled(isEnabled);
            icon.setEnabled(isEnabled);
        }
    }
}
