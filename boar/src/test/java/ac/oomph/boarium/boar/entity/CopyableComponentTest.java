package ac.oomph.boarium.boar.entity;

import ac.boar.anticheat.entity.CopyableComponent;
import ac.boar.anticheat.entity.component.AABBShapeComponent;
import ac.boar.anticheat.entity.component.ActorRotationComponent;
import ac.boar.anticheat.entity.component.BoatPaddleComponent;
import ac.boar.anticheat.prediction.MovementSnapshotComponent;
import ac.boar.anticheat.util.math.Box;
import ac.boar.anticheat.util.math.Vec3;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

// Each component that MovementSnapshotComponent keeps copies every one of its fields, so a new field that copyFrom misses fails here.
class CopyableComponentTest {
    @Test
    void copiesEveryFieldOfTheSnapshotComponents() throws Exception {
        List<Class<?>> types = snapshotComponents();
        assertFalse(types.isEmpty());
        for (Class<?> type : types) {
            copiesEveryField(type);
        }
    }

    // Each component that BoatTicker's state for a boat takeover run keeps copies every one of its fields.
    @Test
    void copiesEveryFieldOfTheBoatTickStateComponents() throws Exception {
        List<Class<?>> types = new ArrayList<>();
        for (RecordComponent component : Class.forName("ac.boar.anticheat.prediction.vehicle.impl.BoatTicker$BoatTickState").getRecordComponents()) {
            if (CopyableComponent.class.isAssignableFrom(component.getType())) {
                types.add(component.getType());
            }
        }
        assertTrue(types.containsAll(List.of(AABBShapeComponent.class, ActorRotationComponent.class, BoatPaddleComponent.class)), types.toString());
        for (Class<?> type : types) {
            copiesEveryField(type);
        }
    }

    // The classes of the snapshot's fields that have the copy contract.
    private static List<Class<?>> snapshotComponents() {
        List<Class<?>> types = new ArrayList<>();
        for (Field field : MovementSnapshotComponent.class.getDeclaredFields()) {
            if (CopyableComponent.class.isAssignableFrom(field.getType())) {
                types.add(field.getType());
            }
        }
        return types;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void copiesEveryField(Class<?> type) throws Exception {
        List<Field> fields = fields(type);
        assertFalse(fields.isEmpty(), type + " has no fields");
        CopyableComponent source = (CopyableComponent) newInstance(type);
        for (int i = 0; i < fields.size(); i++) {
            fill(source, fields.get(i), i + 1, false);
        }

        CopyableComponent copy = source.copy();
        assertCopied(fields, source, copy);

        // copyFrom writes into the target's own final objects and keeps them, and replaces what the target held before.
        CopyableComponent target = (CopyableComponent) newInstance(type);
        Map<Field, Object> finals = new HashMap<>();
        for (Field field : fields) {
            if (Modifier.isFinal(field.getModifiers())) {
                finals.put(field, field.get(target));
            }
        }
        CopyableComponent other = (CopyableComponent) newInstance(type);
        for (int i = 0; i < fields.size(); i++) {
            fill(other, fields.get(i), i + 101, true);
        }
        target.copyFrom(other);
        target.copyFrom(source);
        assertCopied(fields, source, target);
        for (Map.Entry<Field, Object> entry : finals.entrySet()) {
            assertSame(entry.getValue(), entry.getKey().get(target), type.getSimpleName() + "." + entry.getKey().getName());
        }
    }

    private static List<Field> fields(Class<?> type) {
        List<Field> fields = new ArrayList<>();
        for (Field field : type.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers())) {
                field.setAccessible(true);
                fields.add(field);
            }
        }
        return fields;
    }

    private static Object newInstance(Class<?> type) throws Exception {
        Constructor<?> constructor = type.getDeclaredConstructor();
        constructor.setAccessible(true);
        return constructor.newInstance();
    }

    // Gives the field a value that differs from the other fields. The first fill differs from a new instance, and the second from the first.
    @SuppressWarnings("unchecked")
    private static void fill(Object component, Field field, int n, boolean second) throws Exception {
        Class<?> type = field.getType();
        if (type == float.class) {
            field.setFloat(component, n + 0.5F);
        } else if (type == int.class) {
            field.setInt(component, n * 3 + 1);
        } else if (type == long.class) {
            field.setLong(component, n * 5L + 2);
        } else if (type == boolean.class) {
            field.setBoolean(component, !second);
        } else if (type == Vec3.class) {
            field.set(component, new Vec3(n, n + 0.25F, n + 0.5F));
        } else if (type == Box.class) {
            field.set(component, box(n));
        } else if (isNested(field)) {
            List<Field> nested = fields(type);
            for (int i = 0; i < nested.size(); i++) {
                fill(field.get(component), nested.get(i), n * 10 + i, second);
            }
        } else if (Collection.class.isAssignableFrom(type) && Modifier.isFinal(field.getModifiers())) {
            Class<?> element = (Class<?>) ((ParameterizedType) field.getGenericType()).getActualTypeArguments()[0];
            Collection<Object> collection = (Collection<Object>) field.get(component);
            if (element == Box.class) {
                collection.add(box(n));
            } else if (element.isEnum()) {
                Object[] constants = element.getEnumConstants();
                collection.add(constants[(n + (second ? 1 : 0)) % constants.length]);
            } else {
                fail("No test value for the elements of " + field);
            }
        } else {
            fail("No test value for " + field);
        }
    }

    private static void assertCopied(List<Field> fields, Object source, Object copy) throws Exception {
        for (Field field : fields) {
            Object expected = field.get(source), actual = field.get(copy);
            String name = field.getDeclaringClass().getSimpleName() + "." + field.getName();
            assertEquals(describe(expected), describe(actual), name);
            if (expected instanceof Vec3 || expected instanceof Collection<?> || isNested(field)) {
                assertNotSame(expected, actual, name + " is shared");
            }
        }
    }

    // A value that equals the other's when the two hold the same numbers.
    private static Object describe(Object value) {
        if (value instanceof Vec3 vec) {
            return List.of(vec.x, vec.y, vec.z);
        }
        if (value instanceof Box box) {
            return List.of(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
        }
        if (value != null && value.getClass().getName().startsWith("ac.boar.") && value.getClass().getDeclaringClass() != null) {
            List<Object> fields = new ArrayList<>();
            for (Field field : fields(value.getClass())) {
                try {
                    fields.add(describe(field.get(value)));
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException(e);
                }
            }
            return fields;
        }
        if (value instanceof Collection<?> collection) {
            List<Object> elements = new ArrayList<>();
            for (Object element : collection) {
                elements.add(describe(element));
            }
            return elements;
        }
        return value;
    }

    // A final field that holds an object of a class nested in the component, such as a paddle of BoatPaddleComponent.
    private static boolean isNested(Field field) {
        return Modifier.isFinal(field.getModifiers()) && field.getType().getDeclaringClass() == field.getDeclaringClass();
    }

    private static Box box(int n) {
        return new Box(n, n, n, n + 1, n + 1.5F, n + 2);
    }
}
