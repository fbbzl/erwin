package lang;

import org.fz.erwin.lang.Generics;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GenericsTest {

    @Test
    void resolvesParentWhenGenericInterfaceArgumentIsMissing() {
        Class<?> child = new TestClassLoader().defineChild("Ljava/lang/String;", true);

        assertEquals(String.class, Generics.getGenericSuperType(child, Base.class, 0));
    }

    @Test
    void returnsNullWhenGenericParentArgumentIsMissing() {
        Class<?> child = new TestClassLoader().defineChild("Llang/MissingOptionalClass;", false);

        assertNull(Generics.getGenericSuperType(child, Base.class, 0));
    }

    @Test
    void resolvesReorderedArgumentsAndParameterizedTypesAcrossLayers() {
        assertEquals(Integer.class, Generics.getGenericSuperType(Reordered.class, Pair.class, 0));
        assertEquals(List.class, Generics.getGenericSuperType(Reordered.class, Pair.class, 1));
        assertEquals(Integer.class, Generics.getGenericSuperType(Reordered.class, Middle.class, 1));
    }

    @Test
    void preservesTheOwnerBindingWhenTheSuperclassBindsThatVariableAgain() {
        assertEquals(String.class, Generics.getGenericSuperType(Owned.class, Owner.class, 0));
        assertEquals(Integer.class, Generics.getGenericSuperType(Owned.class, Owner.class, 1));
    }

    @Test
    void resolvesArrayComponentsUsingTheirBoundsOrConcreteBindings() {
        assertEquals(Number[][].class, Generics.getGenericSuperType(BoundedArray.class, Base.class, 0));
        assertEquals(Integer[][].class, Generics.getGenericSuperType(ConcreteArray.class, Base.class, 0));
        assertNull(Generics.getGenericSuperType(UnboundedArray.class, Base.class, 0));
        assertEquals(Number[][].class, Generics.getGenericSuperType(RawLeaf.class, Base.class, 0));
    }

    @Test
    void handlesRawTypesAndInvalidQueries() {
        assertNull(Generics.getGenericSuperType(null, Base.class, 0));
        assertNull(Generics.getGenericSuperType(Reordered.class, Pair.class, -1));
        assertNull(Generics.getGenericSuperType(Reordered.class, Pair.class, 2));
        assertNull(Generics.getGenericSuperType(Reordered.class, Base.class, 0));
        assertNull(Generics.getGenericSuperType(RawBase.class, Base.class, 0));
    }

    @Test
    void supportsExactly256SuperclassHops() {
        TestClassLoader loader = new TestClassLoader();
        Class<?> current = loader.defineChild("Ljava/lang/String;", false);
        for (int depth = 2; depth <= 256; depth++) {
            current = loader.defineClass("lang/Depth" + depth, Type.getInternalName(current), null, null);
        }
        assertEquals(String.class, Generics.getGenericSuperType(current, Base.class, 0));

        Class<?> tooDeep = loader.defineClass("lang/Depth257", Type.getInternalName(current), null, null);
        IllegalStateException failure = assertThrows(IllegalStateException.class,
                () -> Generics.getGenericSuperType(tooDeep, Base.class, 0));
        assertTrue(failure.getMessage().contains("lang.Depth257"));
    }

    public static class Base<T> {
    }

    public interface Marker<T> {
    }

    private static class Pair<A, B> {
    }

    private static class Middle<A, B> extends Pair<B, A> {
    }

    private static class Reordered extends Middle<List<String>, Integer> {
    }

    private static class Owner<T, U> {
        class Inner extends Owner<String, T> {
        }
    }

    private static class Owned extends Owner<Integer, Void>.Inner {
        Owned(Owner<Integer, Void> owner) {
            owner.super();
        }
    }

    private static class BoundedArray<T extends Number> extends Base<T[][]> {
    }

    private static class ConcreteArray extends BoundedArray<Integer> {
    }

    private static class UnboundedArray<T> extends Base<T[]> {
    }

    @SuppressWarnings("rawtypes")
    private static class RawBase extends Base {
    }

    @SuppressWarnings("rawtypes")
    private static class RawMiddle<T> extends BoundedArray {
    }

    private static class RawLeaf extends RawMiddle<String> {
    }

    private static class TestClassLoader extends ClassLoader {

        private Class<?> defineChild(String parentArgument, boolean implementMarker) {
            String base = Type.getInternalName(Base.class);
            String marker = Type.getInternalName(Marker.class);
            String signature = "L" + base + "<" + parentArgument + ">;";
            if (implementMarker) {
                signature += "L" + marker + "<Llang/MissingOptionalClass;>;";
            }

            return defineClass("lang/GeneratedChild", base, signature, implementMarker ? new String[]{marker} : null);
        }

        private Class<?> defineClass(String name, String base, String signature, String[] interfaces) {
            ClassWriter writer = new ClassWriter(0);
            writer.visit(Opcodes.V21, Opcodes.ACC_PUBLIC | Opcodes.ACC_SUPER, name, signature, base, interfaces);
            writer.visitEnd();
            byte[] bytes = writer.toByteArray();
            return defineClass(null, bytes, 0, bytes.length);
        }
    }
}
