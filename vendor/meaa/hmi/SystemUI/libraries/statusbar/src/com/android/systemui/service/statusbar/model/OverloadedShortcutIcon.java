/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 *
 */

package com.android.systemui.service.statusbar.model;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import androidx.annotation.NonNull;
import android.text.TextUtils;

import com.android.systemui.R;
import com.android.systemui.service.statusbar.utils.GraphicUtils;
import com.android.systemui.service.statusbar.utils.Utils;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONStringer;

import java.util.Objects;

/**
 * Created by Oleksandr Strelchuk (oleksandr.strelchuk@globallogic.com)
 */
public final class OverloadedShortcutIcon {
    private static final String TAG = OverloadedShortcutIcon.class.getSimpleName();

    private static final int TYPE_BITMAP = 1 << 1;
    private static final int TYPE_RESOURCE = 1 << 2;

    private static final String KEY_TYPE = "json_icon_type";
    private static final String KEY_TARGET_ID = "json_target_id";
    private static final String KEY_PACKAGE_NAME = "json_package_name";
    private static final String KEY_ICON_RES_NAME = "json_icon_res_name";
    private static final String KEY_BITMAP_STRING = "json_bitmap_string";
    private static final String KEY_IS_FAVORITES_ICON = "json_is_favorites";

    private final int mIconType;
    private final int mShortcutSize;
    private final String mShortcutTargetId;
    private final boolean mIsFavoritesIcon;

    private String mIconPackageName;
    private String mIconResName;

    private Bitmap mBitmap;
    private String mBitmapBase64String;

    private final Context mContext;

    private OverloadedShortcutIcon(Context context, int iconType, String shortcutTargetId,
            boolean isFavoritesIcon) {
        mContext = context;
        mIconType = iconType;
        mShortcutTargetId = shortcutTargetId;
        mShortcutSize = mContext.getResources().getDimensionPixelSize(R.dimen.expanded_item_image_size);
        mIsFavoritesIcon = isFavoritesIcon;
    }

    public static OverloadedShortcutIcon createWithResource(@NonNull Context context,
                                                            @NonNull String shortcutTargetId,
                                                            @NonNull String iconPackageName,
                                                            int iconResId,
                                                            boolean isFavoritesIcon) {
        Objects.requireNonNull(context);
        Objects.requireNonNull(shortcutTargetId);
        Objects.requireNonNull(iconPackageName);

        final OverloadedShortcutIcon osi =
                new OverloadedShortcutIcon(context, TYPE_RESOURCE, shortcutTargetId, isFavoritesIcon);
        final String iconResName = Utils.getResourceNameById(context, iconPackageName, iconResId);
        osi.mIconPackageName = iconPackageName;
        osi.mIconResName = iconResName;
        return osi;
    }

    public static OverloadedShortcutIcon createWithBitmap(@NonNull Context context,
                                                          @NonNull String shortcutTargetId,
                                                          @NonNull Bitmap bitmap,
                                                          boolean isFavoritesIcon) {
        Objects.requireNonNull(context);
        Objects.requireNonNull(shortcutTargetId);
        Objects.requireNonNull(bitmap);


        final OverloadedShortcutIcon osi =
                new OverloadedShortcutIcon(context, TYPE_BITMAP, shortcutTargetId, isFavoritesIcon);
        final Bitmap result = GraphicUtils.getScaledDownBitmap(bitmap, osi.mShortcutSize, false);
        if (Utils.isShortcutIconSupportRoundTransformation(shortcutTargetId)) {
            GLog.d(TAG, "creating RoundedBitmap for shortcutTargetId = " + shortcutTargetId);
            osi.mBitmap = createRoundedBitmap(context, result, osi.mShortcutSize);
        } else {
            GLog.d(TAG, "creating SizedBitmap for shortcutTargetId = " + shortcutTargetId);
            osi.mBitmap = createSizedBitmap(context, result, osi.mShortcutSize);
        }
        return osi;
    }

    public String getShortcutTargetId() {
        return mShortcutTargetId;
    }

    public Icon loadIcon() {
        if (mIconType == TYPE_RESOURCE) {
                return DefaultIconProvider.getInstance().getDefaultIcon(
                        mContext, mShortcutTargetId,  mIconPackageName, mIconResName, mIsFavoritesIcon);
        } else if (mIconType == TYPE_BITMAP) {
            final Bitmap bitmap = mBitmap;
            if (bitmap != null) {
                return Icon.createWithBitmap(bitmap);
            }
        }

        return null;
    }

    private Icon createIconFromResource(Resources resources, int resId) {
        // icon could be large, so instead of loading it we try
        // to directly load it in desired size.
        Bitmap bitmap = GraphicUtils
                .decodeSampledBitmapFromResource(resources, resId, mShortcutSize, mShortcutSize);
        bitmap = createRoundedBitmap(mContext, bitmap, mShortcutSize);
        return Icon.createWithBitmap(bitmap);
    }

    private static Bitmap createSizedBitmap(Context context, Bitmap bitmap, int defSize) {
        if (bitmap != null) {
            final Drawable drawable = GraphicUtils.createBitmapDrawable(context.getResources(), bitmap);
            bitmap.recycle();
            bitmap = GraphicUtils.createBitmapFromDrawable(drawable, defSize, defSize);
            return bitmap;
        }

        return null;
    }

    private static Bitmap createRoundedBitmap(Context context, Bitmap bitmap, int defSize) {
        if (bitmap != null) {
            final Drawable drawable = GraphicUtils
                    .createRoundedBitmapDrawable(context.getResources(), bitmap);
            bitmap.recycle();
            bitmap = GraphicUtils.createBitmapFromDrawable(drawable, defSize, defSize);
            return bitmap;
        }

        return null;
    }

    public String toJSONString() {
        final JSONStringer jsonStringer = new JSONStringer();
        try {
            jsonStringer.object()
                    .key(KEY_TYPE).value(mIconType)
                    .key(KEY_TARGET_ID).value(mShortcutTargetId)
                    .key(KEY_IS_FAVORITES_ICON).value(mIsFavoritesIcon);

            if (mIconType == TYPE_RESOURCE) {
                jsonStringer
                        .key(KEY_PACKAGE_NAME).value(mIconPackageName)
                        .key(KEY_ICON_RES_NAME).value(mIconResName);
            } else if (mIconType == TYPE_BITMAP) {
                if (TextUtils.isEmpty(mBitmapBase64String)) {
                    mBitmapBase64String = GraphicUtils.BitmapToString(mBitmap);
                }
                jsonStringer.key(KEY_BITMAP_STRING).value(mBitmapBase64String);
            }
            jsonStringer.endObject();
        } catch (JSONException e) {
            GLog.w(TAG, "toJSONString: error while creating the string", e);
        }

        return jsonStringer.toString();
    }

    public static OverloadedShortcutIcon createFromJSONString(Context context, String jsonString) {
        OverloadedShortcutIcon overloadedShortcutIcon = null;
        if (!TextUtils.isEmpty(jsonString)) {
            try {
                final JSONObject jsonObject = new JSONObject(jsonString);
                final String shortcutTargetId = jsonObject.getString(KEY_TARGET_ID);
                final int iconType = jsonObject.getInt(KEY_TYPE);
                final boolean isFavoritesIcon = jsonObject.getBoolean(KEY_IS_FAVORITES_ICON);
                if (iconType == TYPE_RESOURCE) {
                    final String iconPackageName = jsonObject.getString(KEY_PACKAGE_NAME);
                    final String iconResName = jsonObject.getString(KEY_ICON_RES_NAME);
                    final int resId = Utils
                            .getResourceIdByName(context, iconPackageName, iconResName, "drawable");
                        overloadedShortcutIcon = OverloadedShortcutIcon
                                .createWithResource(context, shortcutTargetId,
                                        iconPackageName, resId, isFavoritesIcon);
                } else if (iconType == TYPE_BITMAP) {
                    final String bitmapBase64String = jsonObject.getString(KEY_BITMAP_STRING);
                    final Bitmap bitmap = GraphicUtils.StringToBitmap(bitmapBase64String);
                    if (bitmap != null) {
                        overloadedShortcutIcon = OverloadedShortcutIcon
                                .createWithBitmap(context, shortcutTargetId, bitmap, isFavoritesIcon);
                    }
                }

            } catch (JSONException | AssertionError error) {
                GLog.w(TAG, "createFromJSONString: error while parsing the string", error);
            }
        }

        return overloadedShortcutIcon;
    }

    public boolean isFavoritesIcon() {
        return mIsFavoritesIcon;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        OverloadedShortcutIcon that = (OverloadedShortcutIcon) o;
        return mIconType == that.mIconType &&
                mShortcutTargetId.equals(that.mShortcutTargetId) &&
                mIsFavoritesIcon == that.mIsFavoritesIcon;
    }

    @Override
    public int hashCode() {
        return Objects.hash(mIconType, mShortcutTargetId, mIconPackageName, mIsFavoritesIcon);
    }

    @Override
    public String toString() {
        return "OverloadedShortcutIcon{" +
                "mIconType=" + mIconType +
                ", mShortcutTargetId='" + mShortcutTargetId + '\'' +
                ", mIsFavoritesIcon=" + mIsFavoritesIcon +
                '}';
    }
}
