/*

 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.manageshortcuts;


import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.ShortcutResourceCleaner;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.ShortcutType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.restore.ItemSaver;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.restore.RestorableItem;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.restore.SaveStateException;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.restore.ShortcutRestorer;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.customview.R1FrameLayout;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.customview.R1ImageView;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.common.ShortcutCommon;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com) 03.05.2019
 */
class ManageShortcutsAdapter extends RecyclerView.Adapter<ManageShortcutsAdapter.ViewHolder> {

    public static final String TAG = ManageShortcutsAdapter.class.getSimpleName();

    private final List<Shortcut> mShortcuts;
    private final ShortcutResourceCleaner mShortcutResourceCleaner;
    private final ShortcutRestorer mShortcutRestorer;
    private final ShortcutCommon mShortcutCommon;
    private final Map<Integer, RestorableItem> mIdToDeletedShortcut;
    private final List<Shortcut> mAndroidTemporaryRemovedShortcuts;
    private final WidgetSize mWidgetSize;
    private final List<Shortcut> mOriginalShortcuts;
    private final Listener mListener;
    private final String mWidgetId;
    private final ItemSaver mItemSaver;
    private boolean mIsCarInMotion;
    private final View.OnDragListener mOnDragListener;
    private boolean mLoadingStateEnabled;

    ManageShortcutsAdapter(ShortcutCommon shortcutCommon, List<Shortcut> shortcuts,
                           ShortcutResourceCleaner shortcutResourceCleaner,
                           ShortcutRestorer shortcutRestorer,
                           WidgetSize widgetSize, String widgetId, ItemSaver itemSaver,
                           View.OnDragListener onDragListener, Listener listener) {
        GLog.d(TAG, "ManageShortcutsAdapter()");
        mShortcutCommon = shortcutCommon;
        mShortcuts = shortcuts;
        mShortcutResourceCleaner = shortcutResourceCleaner;
        mShortcutRestorer = shortcutRestorer;
        mOriginalShortcuts = mShortcuts.stream()
                .map(Shortcut::clone)
                .collect(Collectors.toList());
        mIdToDeletedShortcut = new HashMap<>();
        mAndroidTemporaryRemovedShortcuts = new ArrayList<>();
        mOnDragListener = onDragListener;
        mWidgetSize = widgetSize;
        mWidgetId = widgetId;
        mItemSaver = itemSaver;
        mListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int position) {
        GLog.d(TAG, "onCreateViewHolder()");
        View view = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.item_manage_shortcut, viewGroup, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder viewHolder, int position) {
        Optional<Shortcut> optionalShortcut = mShortcutCommon
                .findShortcutForPosition(mShortcuts, position);

        if (optionalShortcut.isPresent()) {
            // remove the background of the root to prevent overlapping with the background of
            // the shortcut
            viewHolder.itemView.setBackgroundResource(0);
            viewHolder.mShortcutContainer.setVisibility(View.VISIBLE);
            viewHolder.mShortcutContainerOverlap.setVisibility(View.VISIBLE);
            viewHolder.mShortcutContainerOverlap.setLongClickable(true);
            viewHolder.mShortcutIconPlus.setVisibility(View.GONE);
            viewHolder.mLoadingText.setVisibility(View.GONE);
            viewHolder.mRemoveShortcutButton.setVisibility(View.VISIBLE);
            viewHolder.mRemoveShortcutButton.setEnabled(!mIsCarInMotion);
            viewHolder.mRemoveShortcutButton.setOnDisabledStateClickListener(v -> {
                GLog.d(TAG, "remove button click; disabled state; position = "
                        + viewHolder.getAdapterPosition());
                mListener.onDisabledButtonClicked();
            });
            Shortcut shortcut = optionalShortcut.get();
            viewHolder.mRemoveShortcutButton.setOnClickListener(v -> {
                        GLog.d(TAG, "remove button click; position = "
                                + viewHolder.getAdapterPosition());
                        boolean shortcutPresentInSaved = mOriginalShortcuts.stream()
                                .anyMatch(shortcut1 -> shortcut1.getId() == shortcut.getId());
                        if (shortcutPresentInSaved) {
                            //TODO add support of android shortcut
                            if (shortcut.getShortcutType() == ShortcutType.CUSTOM_SHORTCUT.mType) {
                                int shortcutId = shortcut.getId();
                                GLog.d(TAG, "remove button click; shortcutPresentInSaved; " +
                                        "shortcutId = " + shortcutId);
                                try {
                                    RestorableItem restorableItem = mItemSaver.saveState(shortcut.getId());
                                    mIdToDeletedShortcut.put(shortcutId, restorableItem);
                                } catch (SaveStateException e) {
                                    GLog.d(TAG, "Failed to save shortcut state: " + e.getMessage());
                                }
                            }
                            if (shortcut.getShortcutType() == ShortcutType.ANDROID_SHORTCUT.mType) {
                                int shortcutId = shortcut.getId();
                                GLog.d(TAG, "remove button click; shortcutPresentInSaved; " +
                                        "shortcutId = " + shortcutId);
                                mAndroidTemporaryRemovedShortcuts.add(shortcut);
                            }
                        }
                        mShortcutCommon.removeShortcutAndNotifyItemChanged(shortcut.getId(),
                                mShortcuts, ManageShortcutsAdapter.this);
                        // make it available again for adding
                        mShortcutResourceCleaner.clean(shortcut);
                        mShortcutCommon.updateShortcutsAndSave(mWidgetId, mShortcuts);
                    }
            );
            mShortcutCommon.selectShortcutView(shortcut, viewHolder.mShortcutContainer,
                    mIsCarInMotion);

            if (mLoadingStateEnabled) {
                viewHolder.itemView.setBackgroundResource(
                        hmi.common.resources.R.drawable.app_grp_bt_1_bg);
                viewHolder.mShortcutContainer.setVisibility(View.GONE);
                viewHolder.mShortcutContainerOverlap.setVisibility(View.GONE);
                viewHolder.mShortcutContainerOverlap.setLongClickable(false);
                viewHolder.mShortcutIconPlus.setVisibility(View.GONE);
                viewHolder.mLoadingText.setVisibility(View.VISIBLE);
                viewHolder.mRemoveShortcutButton.setVisibility(View.GONE);
            }
        } else {
            viewHolder.itemView.setBackgroundResource(
                    hmi.common.resources.R.drawable.app_grp_bt_1_bg);
            viewHolder.mShortcutContainer.setVisibility(View.GONE);
            viewHolder.mShortcutContainerOverlap.setVisibility(View.VISIBLE);
            viewHolder.mShortcutContainerOverlap.setOnClickListener(v ->
                    mListener.onAddShortcutClicked(viewHolder.getAdapterPosition())
            );
            viewHolder.mShortcutContainerOverlap.setLongClickable(false);
            viewHolder.mShortcutIconPlus.setVisibility(View.VISIBLE);
            viewHolder.mLoadingText.setVisibility(View.GONE);
            viewHolder.mRemoveShortcutButton.setVisibility(View.GONE);
        }
        viewHolder.mShortcutContainerOverlap.setOnDisabledStateClickListener(v -> {
            GLog.d(TAG, "shortcut click, disabled state; position = "
                    + viewHolder.getAdapterPosition());
            mListener.onDisabledButtonClicked();
        });
        viewHolder.mShortcutContainerOverlap.setOnDisabledLongClickListener(v -> {
            GLog.d(TAG, "shortcut long click, disabled state; position = "
                    + viewHolder.getAdapterPosition());
            mListener.onDisabledLongButtonClicked();
            return true;
        });
        viewHolder.itemView.setEnabled(!mIsCarInMotion);
        viewHolder.mShortcutContainerOverlap.setEnabled(!mIsCarInMotion);
        if (viewHolder.mRelativeContainer != null) {
            viewHolder.mRelativeContainer.setEnabled(!mIsCarInMotion);
            viewHolder.mShortcutContainer.setEnabled(!mIsCarInMotion);
        }
    }

    @Override
    public int getItemCount() {
        int result = mWidgetSize == WidgetSize.H100_W33 || mWidgetSize == WidgetSize.H50_W50 ?
                mShortcutCommon.getSmallShortcutsCount() :
                mShortcutCommon.getDefaultShortcutsCount();
        return result;
    }

    @Override
    public int getItemViewType(int position) {
        return mShortcutCommon
                .findShortcutForPosition(mShortcuts, position)
                .map(Shortcut::getId)
                .orElse(0);
    }

    List<Shortcut> getShortcuts() {
        GLog.d(TAG, "getShortcuts(); mShortcuts = " + mShortcuts);
        return mShortcuts;
    }

    void setIsCarInMotion(boolean isCarInMotion) {
        String logString = String.format(Locale.US, "setIsCarInMotion(%b)", isCarInMotion);
        GLog.d(TAG, logString);

        if (isCarInMotion != mIsCarInMotion) {
            mIsCarInMotion = isCarInMotion;
        }
    }

    void swapShortcuts(int currentPosition, int targetPosition) {
        String logString = String.format(Locale.US, "swapShortcuts(%d, %d)",
                currentPosition, targetPosition);
        GLog.d(TAG, logString);

        if (currentPosition == targetPosition) {
            return;
        }

        Optional<Shortcut> currentShortcutOptional = mShortcuts.stream()
                .filter(shortcut -> shortcut.getPosition() == currentPosition)
                .findFirst();
        Optional<Shortcut> targetShortcutOptional = mShortcuts.stream()
                .filter(shortcut -> shortcut.getPosition() == targetPosition)
                .findFirst();
        currentShortcutOptional.ifPresent(shortcut -> shortcut.setPosition(targetPosition));
        targetShortcutOptional.ifPresent(shortcut -> shortcut.setPosition(currentPosition));

        notifyItemMoved(currentPosition, targetPosition);
        if (targetPosition > currentPosition) {
            notifyItemMoved(targetPosition - 1, currentPosition);
        } else {
            notifyItemMoved(targetPosition + 1, currentPosition);
        }
    }

    /**
     * Moves shortcut from currentShortcutPosition to targetShortcutPosition.
     * Shifts any subsequent elements to the left (subtracts one from their indices)
     */
    void moveShortcut(int currentPosition, int targetPosition) {
        String logString = String.format(Locale.US, "moveShortcut(%d, %d)",
                currentPosition, targetPosition);
        GLog.d(TAG, logString);

        Optional<Shortcut> currentShortcutOptional = mShortcuts.stream()
                .filter(shortcut -> shortcut.getPosition() == currentPosition)
                .findFirst();
        if (currentShortcutOptional.isPresent()) {
            if (currentPosition < targetPosition) {
                mShortcuts.stream()
                        .filter(shortcut -> (shortcut.getPosition() > currentPosition
                                && shortcut.getPosition() <= targetPosition))
                        .forEach(shortcut -> shortcut.setPosition(shortcut.getPosition() - 1));
            } else {
                mShortcuts.stream()
                        .filter(shortcut -> (shortcut.getPosition() >= targetPosition
                                && shortcut.getPosition() < currentPosition))
                        .forEach(shortcut -> shortcut.setPosition(shortcut.getPosition() + 1));
            }

            currentShortcutOptional.get().setPosition(targetPosition);
        }
        notifyItemMoved(currentPosition, targetPosition);
    }

    void cancelChanges() {
        GLog.d(TAG, "cancelChanges()");
        // new list is used to prevent concurrent modification exception
        Stream<Shortcut> unsavedShortcutsStream = new ArrayList<>(mShortcuts).stream();
        // remove added non saved
        unsavedShortcutsStream
                .filter(unsavedShortcut ->
                        mOriginalShortcuts.stream().noneMatch(savedShortcut ->
                                unsavedShortcut.getId() == savedShortcut.getId()))
                .forEach(shortcut -> {
                    mShortcuts.remove(shortcut);
                    mShortcutResourceCleaner.clean(shortcut);
                });

        // recover position
        mShortcuts.forEach(unsavedShortcut -> mOriginalShortcuts.stream()
                .filter(shortcut -> unsavedShortcut.getId() == shortcut.getId()).findFirst()
                .ifPresent(shortcut -> unsavedShortcut.setPosition(shortcut.getPosition())));

        // recover removed non saved
        List<Shortcut> restoredShortcuts = mShortcutRestorer.restoreShortcuts(
                mIdToDeletedShortcut.values(), mOriginalShortcuts);
        mShortcuts.addAll(restoredShortcuts);
        restoreAndroidShortcuts();
    }

    private void restoreAndroidShortcuts() {
        List<Shortcut> unsavedShortcuts = new ArrayList<Shortcut>(
                mAndroidTemporaryRemovedShortcuts);
        mAndroidTemporaryRemovedShortcuts.forEach(unsavedShortcut -> mShortcuts.stream()
                .filter(shortcut -> unsavedShortcut.getId() == shortcut.getId()).findFirst()
                .ifPresent(unsavedShortcuts::remove));
        mShortcuts.addAll(unsavedShortcuts);
        mAndroidTemporaryRemovedShortcuts.clear();
    }

    public void setLoadingStateEnabled(boolean enabled) {
        GLog.d(TAG, String.format(Locale.US,
                "setLoadingStateEnabled(); old state [%b], new state [%b]",
                mLoadingStateEnabled, enabled));
        mLoadingStateEnabled = enabled;
    }

    public void setLoadingStateEnabledAfterRemove(boolean enabled) {
        GLog.d(TAG, String.format(Locale.US,
                "setLoadingStateEnabledAfterRemove(); old state [%b], new state [%b]",
                mLoadingStateEnabled, enabled));
        if (mLoadingStateEnabled != enabled) {
            mLoadingStateEnabled = enabled;
            notifyDataSetChanged();
        }
    }

    public void onRemoveShortcut(int id) {
        GLog.d(TAG, "onRemoveShortcut(); id" + id);
        mShortcutCommon.removeShortcutAndNotifyItemChanged(id, mShortcuts, this);
        mOriginalShortcuts.removeIf(shortcut -> shortcut.getId() == id);
        mIdToDeletedShortcut.remove(id);
    }

    interface Listener {
        void onDisabledButtonClicked();

        void onAddShortcutClicked(int shortcutPosition);

        void onDisabledLongButtonClicked();

        void onLongClick(View view);
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        final FrameLayout mShortcutContainer;
        final R1FrameLayout mShortcutContainerOverlap;
        final R1ImageView mShortcutIconPlus;
        final R1ImageView mRemoveShortcutButton;
        final View mLoadingText;
        final View mRelativeContainer;

        ViewHolder(final View itemView) {
            super(itemView);
            mShortcutContainer = itemView.findViewById(R.id.shortcut_container);
            mShortcutContainerOverlap = itemView.findViewById(R.id.shortcut_container_overlap);
            mShortcutIconPlus = itemView.findViewById(R.id.shortcut_icon_plus);
            mRemoveShortcutButton = itemView.findViewById(R.id.remove_shortcut_button);
            mLoadingText = itemView.findViewById(R.id.loading_text);
            mRelativeContainer = itemView.findViewById(R.id.relative_layout_shortcut_container);

            mShortcutContainerOverlap.setOnLongClickListener(v -> {
                mListener.onLongClick(itemView);
                return true;
            });

            itemView.setOnDragListener((dropView, event) -> {
                Object myLocalState = event.getLocalState();
                if (myLocalState == null) {
                    GLog.d(TAG, "onDrag() is invoked from a different activity");
                    return false;
                }
                return mOnDragListener.onDrag(dropView, event);
            });
        }
    }
}