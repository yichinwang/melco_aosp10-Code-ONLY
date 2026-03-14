package descriptors;

import java.util.List;

public interface Descriptor<T extends Descriptor> {
    String getName();

    int getCollisionIndex();

    void setCollisionIndex(int index);

    List<T> getChildren();

    void addChild(T child);
}
