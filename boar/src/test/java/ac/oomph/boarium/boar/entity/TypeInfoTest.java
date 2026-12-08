package ac.oomph.boarium.boar.entity;

import ac.boar.anticheat.entity.TypeInfo;
import ac.boar.anticheat.entity.component.ActorHeadInWaterFlagComponent;
import ac.boar.anticheat.entity.component.HorizontalCollisionFlagComponent;
import ac.boar.anticheat.entity.component.OnGroundFlagComponent;
import ac.boar.anticheat.entity.component.VerticalCollisionFlagComponent;
import ac.boar.anticheat.entity.component.WasInLavaFlagComponent;
import ac.boar.anticheat.entity.component.WasInWaterFlagComponent;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.JarURLConnection;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.jar.JarFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TypeInfoTest {
    private static final String COMPONENT_PACKAGE = "ac.boar.anticheat.entity.component";
    // The component classes that the tests define themselves.
    private static final int TEST_COMPONENT_CLASSES = 0;
    // Component classes load when Boar first uses them, so a class past the cap would fail during play. This headroom makes the build fail first.
    private static final int HEADROOM = 8;

    @Test
    void givesEachComponentClassItsOwnIndexWithRoomBelowTheCap() throws Exception {
        List<String> names = componentClassNames();
        assertTrue(names.contains(OnGroundFlagComponent.class.getName()), "found only " + names);
        Set<Integer> indexes = new HashSet<>();
        for (String name : names) {
            Class<?> type = Class.forName(name, true, TypeInfoTest.class.getClassLoader());
            Field field = type.getField("TYPE");
            assertTrue(Modifier.isStatic(field.getModifiers()), name + ".TYPE is not static");
            TypeInfo<?> info = assertInstanceOf(TypeInfo.class, field.get(null), name + ".TYPE");
            assertEquals(type.getSimpleName(), info.toString());
            assertTrue(indexes.add(info.index()), name + " shares its index");
            assertTrue(info.index() >= 0 && info.index() < TypeInfo.MAX_COUNT, name + " has index " + info.index());
        }
        int total = names.size() + TEST_COMPONENT_CLASSES;
        assertTrue(total <= TypeInfo.MAX_COUNT - HEADROOM, total + " component classes leave less than " + HEADROOM + " of the " + TypeInfo.MAX_COUNT + " type indexes");
    }

    @Test
    void refusesASecondIndexForAClass() {
        int index = HorizontalCollisionFlagComponent.TYPE.index();
        assertThrows(IllegalStateException.class, () -> TypeInfo.of(HorizontalCollisionFlagComponent.class));
        assertThrows(IllegalStateException.class, () -> TypeInfo.of(OnGroundFlagComponent.class));
        assertEquals(index, HorizontalCollisionFlagComponent.TYPE.index());
    }

    @Test
    void marksTheComponentsWithNoFields() {
        assertFalse(HorizontalCollisionFlagComponent.TYPE.isFlag());
        assertTrue(OnGroundFlagComponent.TYPE.isFlag());
        assertTrue(VerticalCollisionFlagComponent.TYPE.isFlag());
        assertTrue(WasInWaterFlagComponent.TYPE.isFlag());
        assertTrue(WasInLavaFlagComponent.TYPE.isFlag());
        assertTrue(ActorHeadInWaterFlagComponent.TYPE.isFlag());
    }

    // The top-level classes of the component package, from a folder or a jar on the class path.
    private static List<String> componentClassNames() throws IOException, URISyntaxException {
        String path = COMPONENT_PACKAGE.replace('.', '/');
        List<String> names = new ArrayList<>();
        for (URL url : Collections.list(TypeInfoTest.class.getClassLoader().getResources(path))) {
            if (url.getProtocol().equals("jar")) {
                JarURLConnection connection = (JarURLConnection) url.openConnection();
                connection.setUseCaches(false);
                try (JarFile jar = connection.getJarFile()) {
                    jar.stream().map(entry -> entry.getName())
                            .filter(entry -> entry.startsWith(path + "/") && entry.indexOf('/', path.length() + 1) < 0)
                            .forEach(entry -> addClassName(names, entry.substring(path.length() + 1)));
                }
            } else {
                String[] files = new File(url.toURI()).list();
                if (files != null) {
                    for (String file : files) {
                        addClassName(names, file);
                    }
                }
            }
        }
        return names;
    }

    private static void addClassName(List<String> names, String file) {
        if (file.endsWith(".class") && !file.contains("$")) {
            names.add(COMPONENT_PACKAGE + "." + file.substring(0, file.length() - ".class".length()));
        }
    }
}
