package net.hfstack.rallyguard.campaign;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** 2026-12-31: calls into optional mods (Create and its add-ons) by name, so none of them is a dependency. Lookups are cached. */
final class Reflect {
    private static final Map<String, Method> METHODS = new ConcurrentHashMap<>();
    private static final Map<String, Field> FIELDS = new ConcurrentHashMap<>();

    private Reflect() {
    }

    static Class<?> type(String name) {
        try {
            return Class.forName(name);
        } catch (ClassNotFoundException | LinkageError e) {
            throw new IllegalStateException(name, e);
        }
    }

    static Object call(Object target, String name, Object... args) {
        return invoke(target.getClass(), target, name, args);
    }

    static Object callStatic(Class<?> type, String name, Object... args) {
        return invoke(type, null, name, args);
    }

    private static Object invoke(Class<?> type, Object target, String name, Object[] args) {
        StringBuilder key = new StringBuilder(type.getName()).append('#').append(name);
        for (Object a : args) key.append(',').append(a == null ? "null" : a.getClass().getName());
        Method m = METHODS.computeIfAbsent(key.toString(), k -> {
            Method found = find(type, name, args, target == null);
            if (found == null) throw new IllegalStateException("no " + k);
            found.setAccessible(true);
            return found;
        });
        try {
            return m.invoke(target, args);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(key.toString(), e.getCause() == null ? e : e.getCause());
        }
    }

    private static Method find(Class<?> type, String name, Object[] args, boolean isStatic) {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) if (fits(m, name, args, isStatic)) return m;
        }
        for (Method m : type.getMethods()) if (fits(m, name, args, isStatic)) return m; // interface methods
        return null;
    }

    private static boolean fits(Method m, String name, Object[] args, boolean isStatic) {
        if (!m.getName().equals(name) || m.getParameterCount() != args.length || Modifier.isStatic(m.getModifiers()) != isStatic || m.isBridge()) return false;
        Class<?>[] want = m.getParameterTypes();
        for (int i = 0; i < want.length; i++) {
            if (args[i] == null ? want[i].isPrimitive() : !boxed(want[i]).isInstance(args[i])) return false;
        }
        return true;
    }

    private static Class<?> boxed(Class<?> c) {
        if (!c.isPrimitive()) return c;
        return c == boolean.class ? Boolean.class : c == int.class ? Integer.class : c == float.class ? Float.class : c == double.class ? Double.class
                : c == long.class ? Long.class : c == byte.class ? Byte.class : c == short.class ? Short.class : Character.class;
    }

    static void set(Object target, String name, Object value) {
        get(target, name); // finds and opens it
        try {
            FIELDS.get(target.getClass().getName() + '#' + name).set(target, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    static Object get(Object target, String name) {
        Field f = FIELDS.computeIfAbsent(target.getClass().getName() + '#' + name, k -> {
            for (Class<?> c = target.getClass(); c != null; c = c.getSuperclass()) {
                for (Field x : c.getDeclaredFields()) {
                    if (!x.getName().equals(name)) continue;
                    x.setAccessible(true);
                    return x;
                }
            }
            throw new IllegalStateException("no " + k);
        });
        try {
            return f.get(target);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Whether the object's class, or one it extends or implements, has this simple name. */
    static boolean is(Object o, String simpleName) {
        for (Class<?> c = o == null ? null : o.getClass(); c != null; c = c.getSuperclass()) {
            if (c.getSimpleName().equals(simpleName) || faces(c, simpleName)) return true;
        }
        return false;
    }

    private static boolean faces(Class<?> c, String simpleName) {
        for (Class<?> i : c.getInterfaces()) if (i.getSimpleName().equals(simpleName) || faces(i, simpleName)) return true;
        return false;
    }
}
