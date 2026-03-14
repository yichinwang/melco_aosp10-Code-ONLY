/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.content;

import java.util.List;
import java.util.LinkedList;

public class IntentFilter {
    public List<String> mActions = new LinkedList();

    public IntentFilter() {
    }

    public IntentFilter(String action) {
        mActions.add(action);
    }

    public void addAction(String action) {
        if (!mActions.contains(action)) {
            mActions.add(action);
        }
    }
}