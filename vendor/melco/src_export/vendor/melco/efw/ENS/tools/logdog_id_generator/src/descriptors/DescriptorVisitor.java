package descriptors;

public class DescriptorVisitor {
    public void visitDescriptor(Descriptor<? extends Descriptor> descriptor) {
        if (descriptor instanceof EnumDescriptor) {
            visitEnum((EnumDescriptor) descriptor);

        } else if (descriptor instanceof EnumValueDescriptor) {
            visitEnumValue((EnumValueDescriptor) descriptor);

        } else if (descriptor instanceof ClassDescriptor) {
            visitClass((ClassDescriptor) descriptor);

        } else if (descriptor instanceof MethodDescriptor) {
            visitMethod((MethodDescriptor) descriptor);

        } else if (descriptor instanceof ParameterDescriptor) {
            visitParameter((ParameterDescriptor) descriptor);
        }
    }

    protected void visitChildren(Descriptor<? extends Descriptor> descriptor) {
        for (Descriptor child : descriptor.getChildren()) {
            visitDescriptor(child);
        }
    }

    protected void visitEnumValue(EnumValueDescriptor enumValueDescriptor) {
        visitChildren(enumValueDescriptor);
    }

    protected void visitEnum(EnumDescriptor enumDescriptor) {
        visitChildren(enumDescriptor);
    }

    protected void visitClass(ClassDescriptor classDescriptor) {
        visitChildren(classDescriptor);
    }

    protected void visitMethod(MethodDescriptor methodDescriptor) {
        visitChildren(methodDescriptor);
    }

    protected void visitParameter(ParameterDescriptor parameterDescriptor) {
        visitChildren(parameterDescriptor);
    }
}
