package descriptors;

public class ParameterDescriptor extends BaseDescriptor<Descriptor> {

    private String mName;
    private String mType;

    public ParameterDescriptor(String name, String type) {
        super(name);
        mName = name;
        mType = type;
    }

    public String getName() {
        return mName;
    }

    public String getType() {
        return mType;
    }

    @Override
    public void addChild(Descriptor child) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int hashCode() {
        int hashCode = super.hashCode();
        hashCode = hashCode * 47 + mType.hashCode();
        return hashCode;
    }

    @Override
    public boolean equals(Object o) {
        if (false == o instanceof ParameterDescriptor) {
            return false;
        }
        if (!super.equals(o)) {
            return false;
        }
        ParameterDescriptor that = (ParameterDescriptor) o;
        return this.mType.equals(that.mType);
    }

    @Override
    public String toString() {
        return getType() + " " + getName();
    }
}
