package com.jwebmp.plugins.datatable;

import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependencies;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.plugins.PluginInformation;
import com.jwebmp.core.services.IPageConfigurator;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.*;

/**
 * What the plugin contributes to an application and the licence notice that has to accompany it: every npm package is
 * declared on the 2.x line, is listed in NOTICE with its licence, and the commercial SearchPanes packages say that a
 * separate licence is required.
 */
class DataTablePageConfiguratorTest {

    private static final Class<?> CONFIGURATOR = DataTablePageConfigurator.class;

    private static Map<String, TsDependency> declared() {
        Map<String, TsDependency> dependencies = new TreeMap<>();
        TsDependency[] all = CONFIGURATOR.isAnnotationPresent(TsDependencies.class)
                ? CONFIGURATOR.getAnnotation(TsDependencies.class).value()
                : CONFIGURATOR.getAnnotationsByType(TsDependency.class);
        for (TsDependency dependency : all) {
            dependencies.put(dependency.value(), dependency);
        }
        return dependencies;
    }

    private static String noticeLineOf(String notice, String name) {
        return notice.lines()
                .filter(l -> l.trim().startsWith(name + " - "))
                .findFirst()
                .orElseThrow(() -> new AssertionError(name + " is not listed in NOTICE"));
    }

    @Test
    void declaresTheCoreExtensionsAndExportLibraries() {
        Map<String, TsDependency> declared = declared();

        // 3 core builds + datetime + buttons + jszip + pdfmake + 13 extensions in each of the two theme families
        assertEquals(33, declared.size());
        assertTrue(declared.containsKey("datatables.net"));
        assertTrue(declared.containsKey("jszip"));
        assertTrue(declared.containsKey("pdfmake"));
    }

    @Test
    void everyPackageIsPinnedToACaretRange() {
        declared().forEach((name, dependency) -> {
            String version = dependency.version();
            assertTrue(version.matches("\\^\\d+\\.\\d+\\.\\d+"), name + " must be a caret range, was " + version);
        });
    }

    @Test
    void onlyTheThreeCoreBuildsCarryAnOverride() {
        List<String> overridden = declared().values().stream()
                .filter(TsDependency::overrides)
                .map(TsDependency::value)
                .sorted()
                .toList();

        assertEquals(List.of("datatables.net", "datatables.net-bs5", "datatables.net-dt"), overridden);
    }

    @Test
    void everyDeclaredPackageIsListedInTheNoticeWithItsLicence() throws Exception {
        String notice = Files.readString(Path.of("NOTICE"));

        for (String name : declared().keySet()) {
            String line = noticeLineOf(notice, name);
            assertTrue(line.contains(" - MIT - ")
                            || line.contains("SEE LICENSE IN License.txt")
                            || line.contains("(MIT OR GPL-3.0-or-later)"),
                    "unexpected licence for " + name + ": " + line);
        }
    }

    @Test
    void theNoticeListsNothingThatIsNotDeclared() throws Exception {
        String notice = Files.readString(Path.of("NOTICE"));
        List<String> listed = notice.lines()
                .filter(l -> l.startsWith("  ") && l.contains(" - ") && !l.startsWith("   "))
                .map(l -> l.trim().split(" - ")[0])
                .filter(n -> !n.contains(" "))
                .toList();

        assertEquals(declared().keySet().stream().sorted().toList(), listed.stream().sorted().toList());
    }

    @Test
    void searchPanesIsMarkedAsNeedingAPaidLicence() throws Exception {
        String notice = Files.readString(Path.of("NOTICE"));

        for (String name : List.of("datatables.net-searchpanes-bs5", "datatables.net-searchpanes-dt")) {
            assertTrue(noticeLineOf(notice, name).contains("SEE LICENSE IN License.txt"), name);
        }
        String statement = notice.substring(notice.indexOf("DataTables SearchPanes requires a paid licence"));
        for (String name : List.of("datatables.net-searchpanes-bs5", "datatables.net-searchpanes-dt")) {
            assertTrue(statement.contains(name), name + " must be named in the paid licence statement");
        }
        assertTrue(notice.contains("DataTables SearchPanes requires a paid licence"));
        assertTrue(notice.contains("licensed separately"));
        assertTrue(notice.contains("Apache License"));
    }

    @Test
    void jszipIsRecordedAsDualLicensedAndTakenUnderMit() throws Exception {
        String notice = Files.readString(Path.of("NOTICE"));

        assertTrue(noticeLineOf(notice, "jszip").contains("(MIT OR GPL-3.0-or-later)"));
        assertTrue(notice.contains("take it under the MIT") || notice.contains("under the MIT"));
    }

    @Test
    void thePluginInformationDescribesTheDeclaredLine() {
        PluginInformation info = CONFIGURATOR.getAnnotation(PluginInformation.class);

        assertEquals("data-tables", info.pluginUniqueName());
        assertEquals("2.3.8", info.pluginVersion());
        assertEquals(declared().get("datatables.net").version(), "^" + info.pluginVersion());
        assertEquals("com.jwebmp.plugins.datatable", info.pluginModuleName());
    }

    @Test
    void isProvidedToTheModuleSystemAsAPageConfigurator() {
        var provided = CONFIGURATOR.getModule().getDescriptor().provides().stream()
                .filter(p -> p.service().equals(IPageConfigurator.class.getName()))
                .flatMap(p -> p.providers().stream())
                .toList();

        assertEquals(List.of(CONFIGURATOR.getName()), provided);
        assertTrue(new DataTablePageConfigurator().enabled());
    }
}
