package descriptors;

public class ClassDescriptor extends BaseDescriptor<MethodDescriptor> {

    private final String mName;

    public ClassDescriptor(String name) {
        super(name);
        mName = name;
    }

    public String getName() {
        return mName;
    }
}
