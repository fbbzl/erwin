package org.fz.erwin.lang;

import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.reflect.TypeUtils;

import java.lang.reflect.GenericArrayType;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;

/**
 * @author fengbinbin
 * @version 1.0
 * @since 2026/2/6 22:35
 */

@UtilityClass
public class Generics
{

    @SuppressWarnings("unchecked")
    public <C> Class<C> getGenericSuperType(Class<?> currentClass, Class<?> superClass, int genericIndex)
    {
        if (currentClass == null) return null;
        Class<?> type = currentClass;
        SuperTypeContext context = null;
        for (int depth = 0; depth < 256; depth++) {
            // Reading generic interfaces can fail if an unrelated optional type is missing.
            Type genericParent;
            try {
                genericParent = type.getGenericSuperclass();
            } catch (TypeNotPresentException e) {
                return null;
            }

            if (genericParent == null) return null;
            type = type.getSuperclass();
            if (genericParent instanceof ParameterizedType parameterized) {
                context = new SuperTypeContext(parameterized, context);
            }
            if (type != superClass) continue;

            TypeVariable<?>[] parameters = type.getTypeParameters();
            if (genericIndex < 0 || genericIndex >= parameters.length) return null;
            return (Class<C>) resolveClass(parameters[genericIndex], context);
        }

        throw new IllegalStateException("Class hierarchy too deep or cyclic for " + currentClass);
    }

    private Class<?> resolveClass(Type type, SuperTypeContext context)
    {
        return switch (type) {
            case GenericArrayType array -> {
                Class<?> component = resolveClass(array.getGenericComponentType(), context);
                yield component == null ? null : component.arrayType();
            }
            case TypeVariable<?> variable -> resolveVariable(variable, context);
            default -> TypeUtils.getRawType(type, null);
        };
    }

    private Class<?> resolveVariable(TypeVariable<?> variable, SuperTypeContext context)
    {
        for (SuperTypeContext current = context; current != null; current = current.previous()) {
            Type argument = findArgument(current.type(), variable);
            if (argument != null) {
                // An argument uses the child scope, including variables the parent also binds.
                return resolveClass(argument, current.previous());
            }
        }

        Type bound = variable.getBounds()[0]; // An unbounded variable has the implicit bound Object.
        return bound == Object.class ? null : resolveClass(bound, context);
    }

    private Type findArgument(ParameterizedType type, TypeVariable<?> variable)
    {
        Class<?> rawType = TypeUtils.getRawType(type, null);
        if (rawType.equals(variable.getGenericDeclaration())) {
            int index = ArrayUtils.indexOf(rawType.getTypeParameters(), variable);
            return type.getActualTypeArguments()[index];
        }
        if (type.getOwnerType() instanceof ParameterizedType owner) return findArgument(owner, variable);
        return null;
    }

    private record SuperTypeContext(ParameterizedType type, SuperTypeContext previous) {
    }
}
