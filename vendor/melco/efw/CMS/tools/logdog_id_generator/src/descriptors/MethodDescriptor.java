package descriptors;

import java.util.List;
import java.util.stream.Collectors;

public class MethodDescriptor extends BaseDescriptor<ParameterDescriptor> {

    public MethodDescriptor(String name) {
        super(name);
    }

    @Override
    public int hashCode() {
        int hash = super.hashCode();
        hash = hash * 47 + getChildren().hashCode();
        return hash;
    }

    @Override
    public boolean equals(Object o) {
        if (false == o instanceof MethodDescriptor) {
            return false;
        }
        if (!super.equals(o)) {
            return false;
        }
        List<ParameterDescriptor> thisChildren = getChildren();
        List<ParameterDescriptor> thatChildren = ((MethodDescriptor)o).getChildren();

        return thisChildren.equals(thatChildren);
    }

    @Override
    public String toString() {
        return getName() + "("
                + getChildren().stream()
                    .map(d -> d.toString())
                    .collect(Collectors.joining(","))
                + ")";
    }
}
