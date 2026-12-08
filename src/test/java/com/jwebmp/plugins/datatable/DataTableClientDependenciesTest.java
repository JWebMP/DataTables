package com.jwebmp.plugins.datatable;

import com.jwebmp.plugins.datatable.DataTableTestSupport.BootstrapTable;
import com.jwebmp.plugins.datatable.DataTableTestSupport.DefaultThemeTable;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The npm dependencies of the generated Angular application, which must cover everything the generated component
 * imports for either theme (previously only {@code datatables.net}, {@code datatables.net-dt}, jszip and pdfmake were
 * declared while the component imported the {@code -bs5} family).
 */
class DataTableClientDependenciesTest {
    private static final List<String> EXTENSIONS = List.of(
            "autofill",
            "buttons",
            "colreorder",
            "fixedcolumns",
            "fixedheader",
            "responsive",
            "rowgroup",
            "rowreorder",
            "scroller",
            "searchbuilder",
            "searchpanes",
            "select",
            "staterestore");

    @Test
    void bootstrapOutputHasEveryImportedPackageDeclared() throws Exception {
        assertEveryImportIsDeclared(DataTableTestSupport.renderTs(new BootstrapTable()));
    }

    @Test
    void defaultThemeOutputHasEveryImportedPackageDeclared() throws Exception {
        assertEveryImportIsDeclared(DataTableTestSupport.renderTs(new DefaultThemeTable()));
    }

    private static void assertEveryImportIsDeclared(String typeScript) throws Exception {
        JsonNode dependencies = DataTableTestSupport.packageJson().get("dependencies");
        JsonNode devDependencies = DataTableTestSupport.packageJson().get("devDependencies");
        Set<String> undeclared = new TreeSet<>();
        for (String source : DataTableTestSupport.importSources(typeScript)) {
            if (source.startsWith(".")) {
                continue; // a project relative import
            }
            String name = DataTableTestSupport.packageOf(source);
            if (!dependencies.has(name) && !devDependencies.has(name)) {
                undeclared.add(name);
            }
        }
        assertEquals(Set.of(), undeclared, "imported by the generated component but not in package.json");
    }

    @Test
    void bothThemeFamiliesAreDeclaredWithTheirExtensions() throws Exception {
        JsonNode dependencies = DataTableTestSupport.packageJson().get("dependencies");
        for (String name : List.of("datatables.net", "datatables.net-bs5", "datatables.net-dt")) {
            assertTrue(dependencies.has(name), name + " is missing");
        }
        for (String suffix : List.of("bs5", "dt")) {
            for (String extension : EXTENSIONS) {
                String name = "datatables.net-" + extension + "-" + suffix;
                assertTrue(dependencies.has(name), name + " is missing");
            }
        }
        for (String name : List.of("datatables.net-buttons", "datatables.net-datetime", "jszip", "pdfmake")) {
            assertTrue(dependencies.has(name), name + " is missing");
        }
    }

    /**
     * The three theme builds must resolve to a single {@code datatables.net}. They are direct dependencies on the 2.x
     * line and carry an identical npm override, so an extension that asks for another range cannot add a second copy.
     * Verified with {@code npm install}: one {@code datatables.net@2.3.8} and no nested duplicate.
     */
    @Test
    void coreBuildsAreHeldOnTheSameLineAndOverridden() throws Exception {
        JsonNode manifest = DataTableTestSupport.packageJson();
        for (String name : List.of("datatables.net", "datatables.net-bs5", "datatables.net-dt")) {
            assertEquals("^2.3.8", manifest.get("dependencies").get(name).asString(), name);
            assertEquals("^2.3.8", manifest.get("overrides").get(name).asString(), name + " override");
        }
    }

    @Test
    void noDataTablesPackageIsUnpinned() throws Exception {
        JsonNode dependencies = DataTableTestSupport.packageJson().get("dependencies");
        int checked = 0;
        for (String name : dependencies.propertyNames()) {
            if (!name.startsWith("datatables.net")) {
                continue;
            }
            checked++;
            String range = dependencies.get(name).asString();
            assertFalse(range.isBlank() || "*".equals(range) || "latest".equals(range), name + " is unpinned");
            assertTrue(range.startsWith("^"), name + " must be a caret range, was " + range);
        }
        assertEquals(3 + 2 + 2 * EXTENSIONS.size(), checked);
    }

    /**
     * Extensions version independently of the core: the newest majors of these packages target DataTables 3
     * ({@code datatables.net-bs5@^3}) and would install a second core next to 2.x.
     */
    @Test
    void extensionsAreNotOnTheMajorsThatRequireDataTables3() throws Exception {
        JsonNode dependencies = DataTableTestSupport.packageJson().get("dependencies");
        assertEquals("^1.6.3", dependencies.get("datatables.net-datetime").asString());
        assertEquals("^3.2.6", dependencies.get("datatables.net-buttons-bs5").asString());
        assertEquals("^3.2.6", dependencies.get("datatables.net-buttons-dt").asString());
        assertEquals("^5.0.5", dependencies.get("datatables.net-fixedcolumns-bs5").asString());
        assertEquals("^4.0.6", dependencies.get("datatables.net-fixedheader-bs5").asString());
    }
}
