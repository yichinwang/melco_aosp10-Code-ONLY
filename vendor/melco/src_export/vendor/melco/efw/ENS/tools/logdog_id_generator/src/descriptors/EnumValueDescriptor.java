package descriptors;

public class EnumValueDescriptor extends BaseDescriptor<Descriptor> {

    public EnumValueDescriptor(String name) {
        super(name);
    }

    @Override
    public void addChild(Descriptor child) {
        throw new UnsupportedOperationException();
    }
}
