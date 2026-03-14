/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appdrawer.adapters;

import android.content.ClipData;
import android.content.Context;
import android.os.Handler;
import android.os.RemoteException;
import android.view.DragEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.appdrawer.R;
import com.mitsubishielectric.ahu.appdrawer.dragandrop.AppDragShadow;
import com.mitsubishielectric.ahu.appdrawer.dragandrop.DragAndDropLocalState;
import com.mitsubishielectric.ahu.appdrawer.dragandrop.DragHelper;
import com.mitsubishielectric.ahu.appdrawer.listeners.AdapterItemClickListener;
import com.mitsubishielectric.ahu.appdrawer.togglebutton.FeatureLevel;
import com.mitsubishielectric.ahu.appdrawer.togglebutton.FeatureToggleController;
import com.mitsubishielectric.ahu.appdrawer.togglebutton.FeatureType;
import com.mitsubishielectric.ahu.hmi.common.ddpopup.DDPopupServiceManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Constants;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;
import com.mitsubishielectric.ahu.lib.commonappdrawer.adapters.BaseIteratorAdapter;
import com.mitsubishielectric.ahu.lib.commonappdrawer.controllers.IteratorConfig;
import com.mitsubishielectric.ahu.lib.commonappdrawer.utils.ApplicationIconBinder;
import com.mitsubishielectric.ahu.lib.commonappdrawer.utils.AudioManager;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_NAME_TOGGLE_WILDCARD;

public class PageAdapter extends BaseIteratorAdapter<PageAdapter.ViewHolder> {

    private static final String TAG = PageAdapter.class.getSimpleName();

    public enum AdapterType {
        ALLAPPS,
        FAVORITES,
        RECENTS,
        CATEGORY
    }

    private final AdapterType mAdapterType;

    private static final String APP_FAVORITE_ITEM_MIME_TYPE = "meaa/app_favorite_item";
    private static final String APP_ICON_BACKGROUND_NAME_SUFFIX = "_bg";
    private boolean mIsSevenInchDisplay;
    private static final int INVALID = -1;

    private final List<R1LApplication> mData = new ArrayList<>();
    private final List<R1LApplication> mUnfilteredData = new ArrayList<>();
    private Handler mUiHandler;
    private final FeatureToggleController mToggleButtonController;
    private AdapterItemClickListener mClickListener;

    private boolean mReorganization = false;
    private boolean mIsCarInMotion;
    private AppDragShadow mDragShadow;
    private DragHelper mDragHelper;
    private WeakReference<View> mDraggedView;
    private final ApplicationIconBinder mIconBinder;
    private int mIconPadding;
    private DDPopupServiceManager mDDPopupServiceManager;
    private final FeatureToggleController.StatusListener mToggleStatusListener = featureType -> {
        String logString = String.format(Locale.US, "onFeatureLevelChanged(%s)", featureType);
        GLog.d(TAG, logString);

        for (int i = 0; i < mData.size(); i++) {
            R1LApplication application = mData.get(i);
            if (application.getUniqueName().equals(featureType.getPackageName())) {
                final int finalI = i;

                logString += " NotifyItemChanged: " + finalI;
                GLog.d(TAG, logString);
                mUiHandler.post(() -> notifyItemChanged(finalI));
                return;
            }
        }
    };

    private boolean mDelayedShowPopup;
    private DDPopupServiceManager.OnDDPopupServiceReadyListener onDDPopupServiceListener =
            () -> {
                if (mDelayedShowPopup) {
                    mDelayedShowPopup = false;
                    try {
                        GLog.d(TAG, "Show dd");
                        mDDPopupServiceManager.showDDPopup(PageAdapter.class.getName());
                    } catch (RemoteException e) {
                        GLog.d(TAG, "Could not show dd popup, RemoteException");
                    }
                }
            };

    public void onCarInMotionStateChanged(boolean isCarInMotion) {
        mIsCarInMotion = isCarInMotion;
        if (isCarInMotion) {
            cancelDragEvent();
        }
    }

    public PageAdapter(Handler handler, AdapterType adapterType) {
        mUiHandler = handler;
        mAdapterType = adapterType;
        mUnfilteredData.addAll(mData);
        mIconBinder = new ApplicationIconBinder();
        mToggleButtonController = FeatureToggleController.getInstance();
        mDDPopupServiceManager = DDPopupServiceManager.getInstance();
    }

    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
        FeatureToggleController.getInstance().subscribeStatusListener(mToggleStatusListener);
        mIconPadding = recyclerView.getResources().getDimensionPixelSize(
                R.dimen.app_grid_item_icon_padding);
    }

    @Override
    public void onDetachedFromRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onDetachedFromRecyclerView(recyclerView);
        FeatureToggleController.getInstance().unsubscribeStatusListener(mToggleStatusListener);
    }

    /**
     * Swaps two items in the list and saves into database
     *
     * @param fromPosition from position
     * @param toPosition   to position
     */
    public void swapItems(View v, int fromPosition, int toPosition) {
        String logString = String.format(
                Locale.US, "swapItems(%d, %d)", fromPosition, toPosition);
        GLog.d(TAG, logString);

        if (fromPosition == toPosition) {
            return;
        }
        String from = mData.get(fromPosition).getPackageName();
        String to = mData.get(toPosition).getPackageName();
        mUiHandler.postDelayed(() -> {
                    try {
                        mClickListener.swapFavorites(from, to);
                    } catch (RemoteException e) {
                        GLog.d(TAG, "Remote exception in swapItems()");
                    }
                },
                v.getContext().getResources().getInteger(android.R.integer.config_longAnimTime));
        Collections.swap(mData, fromPosition, toPosition);
        notifyItemMoved(fromPosition, toPosition);
        if (fromPosition < toPosition) {
            notifyItemMoved(toPosition - 1, fromPosition);
        } else {
            notifyItemMoved(toPosition + 1, fromPosition);
        }
        updateItemIteratorData();
    }

    /**
     * Moves an item in the list from one position to another and saves into database.
     * When x < y: Moving x->y shifts all items in range (x+1,y) one position backward (i-1)
     * When x > y: Moving x->y shifts all items in range (y,x-1) one position forward (i+1)
     *
     * @param fromPosition from where
     * @param toPosition   to where
     */
    public void moveItem(View v, int fromPosition, int toPosition) {
        String logString = String.format(Locale.US, "moveItem(%d, %d)", fromPosition, toPosition);
        GLog.d(TAG, logString);
        if (fromPosition == toPosition) {
            return;
        }
        String from = mData.get(fromPosition).getPackageName();
        String to = mData.get(toPosition).getPackageName();
        mUiHandler.postDelayed(() -> {
                    try {
                        mClickListener.moveFavorite(
                                from, to);
                    } catch (RemoteException e) {
                        GLog.d(TAG, "Remote exception in moveItem()");
                    }
                },
                v.getContext().getResources().getInteger(android.R.integer.config_longAnimTime));
        R1LApplication application = mData.remove(fromPosition);
        mData.add(toPosition, application);
        notifyItemMoved(fromPosition, toPosition);
        updateItemIteratorData();
    }

    public void setDragHelper(final DragHelper dragHelper) {
        GLog.d(TAG, "setDragHelper(): " + dragHelper);

        mDragHelper = dragHelper;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        String displayType = parent.getContext().getString(R.string.display_type);
        mIsSevenInchDisplay = Constants.DISPLAY_TYPE_7_INCH.equals(displayType);
        FrameLayout supportFrameLayout = new FrameLayout(parent.getContext());
        supportFrameLayout.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        View view;
        if (mAdapterType == AdapterType.FAVORITES || mAdapterType == AdapterType.RECENTS) {
            view = LayoutInflater.from(parent.getContext()).inflate(
                    R.layout.favorite_app_grid_item, supportFrameLayout, false);
        } else {
            view = LayoutInflater.from(supportFrameLayout.getContext()).inflate(
                    R.layout.app_grid_item, supportFrameLayout, false);
        }
        supportFrameLayout.addView(view);
        return new ViewHolder(supportFrameLayout);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        R1LApplication app = mData.get(position);
        holder.appLabel.setText(app.getLabel());
        Context context = holder.rootView.getContext();

        mIconBinder.setApplicationIcon(context, holder.appIcon, app);
        setItemViewBackground(position, holder);

        holder.favoriteButton.setSelected(app.isFavorite());
        if ((app.isEnabled() && (app.isDisabledByOta() || app.isDisabledByAppManager()))
                || app.isDisabledByTBM() || app.isDisabledByAntiTheft()) {
            holder.rootView.setEnabled(false);
        } else if (isToggleButton(app)) {
            FeatureType featureType = mToggleButtonController.getFeatureType(app.getPackageName());
            if (mToggleButtonController.isFeatureEnabled(featureType)) {
                GLog.i(TAG, "onBindViewHolder: toggle button name = " + app.getPackageName());
                holder.appIcon.setImageLevel(featureType.getCurrentLevel().getInt());
                holder.rootView.setEnabled(true);
            } else {
                holder.appIcon.setImageLevel(FeatureLevel.INACTIVE.getInt());
                holder.rootView.setEnabled(false);
            }
        } else {
            holder.rootView.setEnabled(app.isEnabled());
        }

        if (app.isEnabled() && app.isDisabledByCarInMotion()) {
            GLog.d(TAG, "Disabled item while vehicle is in motion clicked: " + app);
            holder.rootView.setEnabled(false);
        }
        holder.itemView.setSoundEffectsEnabled(holder.rootView.isEnabled());
    }
    @Override
    protected void setItemViewFocusedBackground(int itemPosition, ViewHolder holder) {
        holder.rootView.setBackground(holder.itemView.getContext().getResources().getDrawable(
                hmi.common.resources.R.drawable.app_grp_bt_1_bg_focused, holder.itemView.getContext().getTheme()));
    }

    @Override
    protected void setItemViewDefaultBackground(int itemPosition, ViewHolder holder) {
        R1LApplication app = mData.get(itemPosition);
        if (mIsSevenInchDisplay) {
            if (!app.isSecondPartyApp()) {
                holder.appIcon.setPadding(mIconPadding, mIconPadding, mIconPadding, mIconPadding);
                holder.appIcon.setBackground(holder.itemView.getContext().getResources().getDrawable(
                        hmi.common.resources.R.drawable.apps_icon_default_bg, holder.itemView.getContext().getTheme()));
            } else {
                //don't setup background for 2nd party apps
                holder.appIcon.setPadding(0, 0, 0, 0);
                holder.appIcon.setBackground(null);
            }
        } else {
            holder.rootView.setBackground(holder.itemView.getContext().getResources().getDrawable(
                    hmi.common.resources.R.drawable.app_grp_bt_3_bg, holder.itemView.getContext().getTheme()));
            holder.appIcon.setPadding(mIconPadding, mIconPadding, mIconPadding, mIconPadding);
        }
    }


    @Override
    public int getItemCount() {
        int result = mData.size();

        String logString = String.format(Locale.US, "getItemCount() => %d", result);
        GLog.d(TAG, logString);

        return result;
    }

    public R1LApplication getItem(int position) {
        R1LApplication result = mData.get(position);

        String logString = String.format(Locale.US, "getItem(%d) => %s", position, result);
        GLog.d(TAG, logString);

        return result;
    }

    private boolean isToggleButton(R1LApplication app) {
        return app.getPackageName().startsWith(PACKAGE_NAME_TOGGLE_WILDCARD);
    }

    private void removeApp(R1LApplication app) {
        String logString = String.format(Locale.US, "removeApp(%s)", app);
        GLog.d(TAG, logString);

        for (int position = 0; position < mData.size(); position++) {
            if (mData.get(position).equals(app)) {
                String logSuccess = String.format(Locale.US, "removeApp(%s) at position %d",
                        app, position);
                GLog.d(TAG, logSuccess);

                if (mDraggedView != null && mDraggedView.get() != null) {
                    mDraggedView.get().cancelDragAndDrop();
                }
                mData.remove(position);
                notifyItemRemoved(position);
                notifyDataSetChanged();
                break;
            }
        }
    }

    private void insertApp(R1LApplication app, int position) {
        String logSuccess = String.format(Locale.US, "insertApp(%s) at position %d",
                app, position);
        GLog.d(TAG, logSuccess);
        mData.add(position, app);
        notifyItemInserted(position);
        notifyDataSetChanged();
    }

    private void updateItemIteratorData() {
        if (mItemIteratorController == null) {
            GLog.d(TAG, "updateItemIteratorData mItemIteratorController = null");
            return;
        }
        mItemIteratorController.setItemIteratorConfig(IteratorConfig.createCommonIteratorConfig(
                mData, FeatureToggleController.getInstance(),
                mItemIteratorController.getCurrentMaxColumns()));
    }

    public final void updateDataSet(List<R1LApplication> newList, R1LApplication lastItem) {
        String logString = String.format(Locale.US, "updateDataSet(%s)", newList);
        GLog.d(TAG, logString);
        int currentSize = mData.size();
        int newSize = newList.size();

        if (lastItem == null) {
            mData.clear();
            mData.addAll(newList);
            notifyDataSetChanged();
        } else {
            int newPosition = newList.indexOf(lastItem);
            if (newSize - currentSize == 1) {
                if (newPosition != -1) {
                    insertApp(lastItem, newPosition);
                }
            } else if (newSize - currentSize == -1) {
                removeApp(lastItem);
            } else {
                if (newPosition == -1 || mData.indexOf(lastItem) == -1) {
                    mData.clear();
                    mData.addAll(newList);
                    notifyDataSetChanged();
                } else if (newPosition == mData.indexOf(lastItem)) {
                    mData.remove(newPosition);
                    mData.add(newPosition, lastItem);
                    notifyItemChanged(mData.indexOf(lastItem));
                } else {
                    int fromPosition = mData.indexOf(lastItem);
                    if (newPosition >= mData.size()) {
                        return;
                    }
                    R1LApplication application = mData.remove(fromPosition);
                    mData.add(newPosition, application);
                    notifyItemMoved(fromPosition, newPosition);
                }
            }
        }
        updateItemIteratorData();
    }

    public void setClickListener(AdapterItemClickListener itemClickListener) {
        String logString = String.format(Locale.US, "setClickListener(%s)", itemClickListener);
        GLog.d(TAG, logString);

        mClickListener = itemClickListener;
    }

    public void enableReorganization(boolean enable) {
        String logString = String.format(Locale.US, "enableReorganization(%b)", enable);
        GLog.d(TAG, logString);

        mReorganization = enable;
    }

    public void sortData(Comparator<R1LApplication> sortAlphabetically) {
        String logString = String.format(Locale.US, "sortData(%s)", sortAlphabetically);
        GLog.d(TAG, logString);

        mData.sort(sortAlphabetically);
        notifyDataSetChanged();
        mUnfilteredData.clear();
        mUnfilteredData.addAll(mData);
        updateItemIteratorData();
        if (mItemIteratorController != null) {
            mItemIteratorController.unSelectAndUnsubscribe();
        }
    }

    public int filterData(Predicate<R1LApplication> filter) {
        String logString = String.format(Locale.US, "filterData(%s)", filter);
        GLog.d(TAG, logString);

        List<R1LApplication> collect = mUnfilteredData.stream().filter(filter).collect(Collectors.toList());
        mData.clear();
        mData.addAll(collect);
        notifyDataSetChanged();
        return mData.size();
    }

    @SuppressWarnings("FieldCanBeLocal")
    class ViewHolder extends RecyclerView.ViewHolder {
        private final String VH_TAG = ViewHolder.class.getSimpleName();

        TextView appLabel;
        ImageView appIcon;
        ImageView favoriteButton;
        View rootView;

        private final View.OnClickListener onClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int position = getAdapterPosition();
                GLog.i(TAG, "onClick position=" + position);
                if (position == INVALID) {
                    GLog.i(TAG, "Click position is invalid");
                    return;
                }
                R1LApplication app = null;
                try {
                    app = mData.get(position);
                } catch (ArrayIndexOutOfBoundsException e) {
                    GLog.d(TAG, "ArrayIndexOutOfBounds exception in onClick()");
                }
                if (app != null && isToggleButton(app)) {
                    if (mToggleButtonController == null) {
                        GLog.d(TAG, "onClick(): mToggleButtonController == null");
                        return;
                    }
                    if (mToggleButtonController.isFeatureEnabled(app.getPackageName())) {
                        String packageName = app.getPackageName();
                        mToggleButtonController.switchFeatureLevel(packageName);
                    } else {
                        AudioManager.getInstance().playRejectionTone(TAG);
                    }
                } else {
                    if (mClickListener != null) {
                        try {
                            mClickListener.onItemClick(view, position);
                        } catch (RemoteException e) {
                            GLog.d(TAG, "Remote exception in onClick()");
                        }
                    }
                }
            }
        };

        private final View.OnLongClickListener onLongClickListener = new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                int position = getAdapterPosition();
                GLog.d(TAG, "onLongClick() position = " + position);

                if (!mIsCarInMotion) {
                    final ClipData.Item item = new ClipData.Item(String.valueOf(position));
                    final String[] mimeType = new String[]{APP_FAVORITE_ITEM_MIME_TYPE};
                    final ClipData appClipData = new ClipData(mData.get(position).getLabel(), mimeType, item);

                    mDragShadow = new AppDragShadow(view);
                    mDraggedView = new WeakReference<>(rootView);
                    DragAndDropLocalState localState = new DragAndDropLocalState(itemView, position);
                    itemView.setAlpha(0F);
                    boolean isDragStarted = itemView.startDragAndDrop(appClipData, mDragShadow, localState, 0);
                    GLog.d(TAG, "onLongClick() position = " + position + "; isDragStarted: " + isDragStarted);
                    if (!isDragStarted) {
                        itemView.setAlpha(1F);
                        mDraggedView.clear();
                    }
                } else {
                    showDdcPopup(view.getContext());
                }
                return true;
            }
        };

        ViewHolder(final View itemView) {
            super(itemView);
            rootView = itemView.findViewById(R.id.app_grid_root);
            appLabel = itemView.findViewById(R.id.app_grid_item_label);
            appIcon = itemView.findViewById(R.id.app_grid_item_icon);
            favoriteButton = itemView.findViewById(R.id.app_grid_item_favorite);
            favoriteButton.setOnClickListener(v -> {
                GLog.d(VH_TAG, "onFavoriteClicked()");

                if (mClickListener != null) {
                    try {
                        mClickListener.onFavoriteClick(v, getAdapterPosition(), appIcon.getDrawable());
                    } catch (RemoteException e) {
                        GLog.d(TAG, "Remote exception in ViewHolder()");
                    }
                }
            });
            itemView.setOnClickListener(onClickListener);
            if (mReorganization) {
                itemView.setOnLongClickListener(onLongClickListener);
                itemView.setOnDragListener((dropView, event) -> {
                    Object myLocalState = event.getLocalState();
                    if (myLocalState == null) {
                        GLog.d(TAG, "onDrag() is invoked from a different activity");
                        return false;
                    }
                    if (!(myLocalState instanceof DragAndDropLocalState)) {
                        GLog.d(TAG, "onDrag() is invoked not with " +
                                "instance of DragAndDropLocalState");
                        return false;
                    }
                    DragAndDropLocalState dragLocalState = (DragAndDropLocalState) myLocalState;
                    View dragView = dragLocalState.getItemView();
                    int dragPosition = dragLocalState.getPosition();
                    if (mIsCarInMotion && getAdapterPosition() == dragPosition) {
                        showDdcPopup(dropView.getContext());
                        dragView.setAlpha(1F);
                        return false;
                    }
                    if (mDragHelper == null) {
                        return false;
                    }

                    int action = event.getAction();
                    switch (action) {
                        case DragEvent.ACTION_DRAG_STARTED:
                            mDragHelper.dragStart(dragView);
                            break;
                        case DragEvent.ACTION_DRAG_ENTERED:
                            mDragShadow.setDragShadowState(true);
                            dragView.updateDragShadow(mDragShadow);
                            break;
                        case DragEvent.ACTION_DRAG_EXITED:
                            mDragShadow.setDragShadowState(false);
                            dragView.updateDragShadow(mDragShadow);
                            break;
                        case DragEvent.ACTION_DRAG_ENDED:
                            mDragHelper.dragEnd(dragView, event.getResult());
                            mDraggedView.clear();
                            break;
                        case DragEvent.ACTION_DROP:
                            mDragHelper.dragDrop(dragView, dragPosition, dropView, event);
                            mDraggedView.clear();
                            break;
                        default:
                            break;
                    }

                    return true;
                });
            }
        }
    }

    public void showDdcPopup(Context context) {
        GLog.d(TAG, "showPopupCarInMotion() called");
        AudioManager.getInstance().playRejectionToneForced(TAG);
        try {
            int result = mDDPopupServiceManager.showDDPopup(PageAdapter.class.getName());
            if (result == DDPopupServiceManager.SERVICE_NOT_READY) {
                mDelayedShowPopup = true;
                mDDPopupServiceManager.init(context);
                mDDPopupServiceManager.addDDPopupServiceReadyListener(onDDPopupServiceListener);
            }
        } catch (RemoteException w) {
            GLog.w(TAG, "Unable to showDriverDistractionPopup");
        }
    }

    public void cancelDragEvent() {
        if (mDraggedView != null && mDraggedView.get() != null) {
            mDraggedView.get().cancelDragAndDrop();
        }
    }
}
