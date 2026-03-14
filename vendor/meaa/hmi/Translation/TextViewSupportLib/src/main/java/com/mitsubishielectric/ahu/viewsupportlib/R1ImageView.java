/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.viewsupportlib;

import android.content.Context;
import androidx.annotation.NonNull;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import android.widget.RemoteViews;

//import com.mitsubishielectric.fw.hmi.resources.DrawableArrays;
//import com.mitsubishielectric.fw.hmi.resources.ResourceManager;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
@RemoteViews.RemoteView
public class R1ImageView extends ImageView implements R1ThemeEntity {

    private final Map<String, String> mValues = new HashMap<>();

    public R1ImageView(Context context) {
        super(context);
    }

    public R1ImageView(Context context, AttributeSet attrs) {
        super(context, attrs);
        parseAttributes(attrs);
    }

    public R1ImageView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
//        parseAttributes(attrs);
    }

    public R1ImageView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
//        parseAttributes(attrs);
    }

    @Override
    public final void updateResources() {
//        R1ThemeEntity.super.updateResources();
//        String mSrcDrawableId = values().get(R1Attrs.ATTR_SRC_DRAWABLE_ID);
//        if (!TextUtils.isEmpty(mSrcDrawableId)) {
//            setImageDrawable(ResourceManager.getDrawable(getContext(), mSrcDrawableId));
//        }
    }

    @Override
    public final void parseAttributes(AttributeSet attrs) {
//        R1ThemeEntity.super.parseAttributes(attrs);
//
//
//        if (attrs != null) {
//            for (int i = 0; i < attrs.getAttributeCount(); i++) {
//                String attrName = attrs.getAttributeName(i);
//                switch (attrName) {
//                    case R1Attrs.ATTR_SRC_DRAWABLE_ID:
//                        int attrSrcValue = attrs.getAttributeIntValue(i, -1);
//                        String[] drawableSrcIds = DrawableArrays.SRCDRAWABLEID_ARRAY;
//                        if (attrSrcValue != -1 && drawableSrcIds != null) {
//                            String resourceName = drawableSrcIds[attrSrcValue];
//                            values().put(R1Attrs.ATTR_SRC_DRAWABLE_ID, resourceName);
//                            setImageDrawable(ResourceManager.getDrawable(getContext(), resourceName));
//                        }
//                        break;
//                }
//            }
//        }
    }

    @NonNull
    @Override
    public final View view() {
        return this;
    }

    @NonNull
    @Override
    public final Map<String, String> values() {
        return mValues;
    }
}
