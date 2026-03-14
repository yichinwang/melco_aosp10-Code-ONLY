/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.util;

import java.util.HashMap;

public class SparseIntArray {
    private HashMap<Integer, Integer> myMap = new HashMap<>();

    public void put(int key, int variable) {
        myMap.put(key, variable);
    }
}
