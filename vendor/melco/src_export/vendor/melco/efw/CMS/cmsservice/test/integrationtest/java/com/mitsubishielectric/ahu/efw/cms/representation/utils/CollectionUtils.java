/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.representation.utils;

import java.util.List;

public class CollectionUtils {

    static public <T> T getLastItem(List<T> list){
        return list.get(list.size() - 1);
    }
}
