package android.content;

import java.util.ArrayList;

public class IntentFilter {

    private final ArrayList<String> mActions;

    public IntentFilter(String action) {
        this();
        addAction(action);
    }

    public IntentFilter() {
        mActions = new ArrayList<>();
    }

    public void addAction(String action) {
        if (!mActions.contains(action)) {
            mActions.add(action.intern());
        }
    }

    public boolean hasAction(String action) {
        return mActions.contains(action);
    }

    public String getAction(int index) {
        return mActions.get(index);
    }

    public int countActions() {
        return mActions.size();
    }
}
