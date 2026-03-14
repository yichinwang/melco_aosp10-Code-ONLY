/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.viewsupportlib;

import android.content.Context;
import androidx.annotation.CallSuper;
import androidx.annotation.NonNull;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;

//import com.mitsubishielectric.fw.hmi.resources.ColorArrays;
//import com.mitsubishielectric.fw.hmi.resources.DrawableArrays;
//import com.mitsubishielectric.fw.hmi.resources.ResourceManager;

import java.util.Map;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public interface R1ThemeEntity {

    /**
     * Applies new resources if theme has changed
     */
    @CallSuper
    default void updateResources() {
//        final View view = view();
//        final Context context = view.getContext();
//
//        String bgColorId = values().get(R1Attrs.ATTR_BG_COLOR_ID);
//        String bgDrawableId = values().get(R1Attrs.ATTR_BG_DRAWABLE_ID);
//
//        if (!TextUtils.isEmpty(bgColorId)) {
//            view.setBackgroundColor(ResourceManager.getColor(context, bgColorId));
//        }
//        if (!TextUtils.isEmpty(bgDrawableId)) {
//            view.setBackground(ResourceManager.getDrawable(context, bgDrawableId));
//        }
    }


    /**
     * Used for parsing attributes from ui component
     *
     * @param attrs
     */
    @CallSuper
    default void parseAttributes(AttributeSet attrs) {
//        if (attrs != null) {
//            for (int i = 0; i < attrs.getAttributeCount(); i++) {
//                String attrName = attrs.getAttributeName(i);
//                switch (attrName) {
//                    case R1Attrs.ATTR_BG_COLOR_ID:
//                        int attrColorIdValue = attrs.getAttributeIntValue(i, -1);
//                        String[] colorIdArray = ColorArrays.BACKGROUNDCOLORID_ARRAY;
//                        if (attrColorIdValue != -1 && colorIdArray != null) {
//                            String resourceName = colorIdArray[attrColorIdValue];
//                            Context context = view().getContext();
//                            values().put(R1Attrs.ATTR_BG_COLOR_ID, resourceName);
//                            view().setBackgroundColor(ResourceManager.getColor(context, resourceName));
//                        }
//                        break;
//                    case R1Attrs.ATTR_BG_DRAWABLE_ID:
//                        int attrDrawableValue = attrs.getAttributeIntValue(i, -1);
//                        String[] drawableIds = DrawableArrays.BACKGROUNDDRAWABLEID_ARRAY;
//                        if (attrDrawableValue != -1 && drawableIds != null) {
//                            String resourceName = drawableIds[attrDrawableValue];
//                            Context context = view().getContext();
//                            values().put(R1Attrs.ATTR_BG_DRAWABLE_ID, resourceName);
//                            view().setBackground(ResourceManager.getDrawable(context, resourceName));
//                        }
//                        break;
//                }
//            }
//        }
    }

    @NonNull
    View view();

    @NonNull
    Map<String, String> values();
}
