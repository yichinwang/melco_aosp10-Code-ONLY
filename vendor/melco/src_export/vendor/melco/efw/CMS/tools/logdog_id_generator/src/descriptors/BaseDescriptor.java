package descriptors;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public abstract class BaseDescriptor<T extends Descriptor> implements Descriptor<T> {

    public static final int COLLISION_START_INDEX = 1;
    private final List<T> mChildren = new ArrayList<>();

    private final String mName;
    private int mCollisionIndex = -1;

    protected BaseDescriptor(String name) {
        mName = name;
    }

    @Override
    public String getName() {
        return mName;
    }

    @Override
    public int getCollisionIndex() {
        return mCollisionIndex;
    }

    @Override
    public void setCollisionIndex(int index) {
        mCollisionIndex = index;
    }

    public void resolveCollisions() {
        ArrayList<Descriptor> children = new ArrayList<>(getChildren());
        children.sort(Comparator.comparing(Descriptor::getName));
        int index = COLLISION_START_INDEX;
        if (!children.isEmpty()) {
            Descriptor prev = children.get(0);
            String prevName = children.get(0).getName();
            for (int i = 1; i < children.size(); i++) {
                Descriptor descriptor = children.get(i);
                if (prevName != null && prevName.equals(descriptor.getName())) {
                    descriptor.setCollisionIndex(++index);
                } else {
                    if (index != COLLISION_START_INDEX) {
                        prev.setCollisionIndex(COLLISION_START_INDEX);
                    }
                    prevName = descriptor.getName();
                    prev = descriptor;
                    index = COLLISION_START_INDEX;
                }
            }
        }
    }

    @Override
    public List<T> getChildren() {
        return mChildren;
    }

    @Override
    public void addChild(T child) {
        mChildren.add(child);
    }

    @Override
    public int hashCode() {
        return mName.hashCode();
    }

    @Override
    public boolean equals(Object o) {
        if (false == o instanceof BaseDescriptor) {
            return false;
        }
        return mName.equals(((BaseDescriptor)o).mName);
    }

    @Override
    public String toString() {
        return "Name: " + mName + ", Children: " + mChildren.size();
    }
}
