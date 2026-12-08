package com.jwebmp.plugins.datatable;

import com.jwebmp.plugins.datatable.DataTableTestSupport.BootstrapTable;
import com.jwebmp.plugins.datatable.DataTableTestSupport.DefaultThemeTable;
import com.jwebmp.plugins.datatable.enumerations.DataTableThemes;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The theme dependent output of the generated component TypeScript.
 */
class DataTableThemeOutputTest {
    private static final int EXTENSION_COUNT = 13;

    @Test
    void bootstrapIsTheDefaultTheme() {
        assertSame(DataTableThemes.Bootstrap, new BootstrapTable().getTheme());
    }

    @Test
    void bootstrapOutputImportsOnlyTheBs5Family() {
        String ts = DataTableTestSupport.renderTs(new BootstrapTable());
        Set<String> sources = DataTableTestSupport.importSources(ts);

        assertTrue(ts.contains("import DataTable from 'datatables.net-bs5';"), ts);
        assertEquals(EXTENSION_COUNT, count(sources, "-bs5"), "one -bs5 import per extension");
        assertTrue(sources.contains("datatables.net-buttons-bs5"));
        assertTrue(sources.contains("datatables.net-buttons/js/buttons.html5.mjs"));
        assertTrue(sources.contains("datatables.net-datetime"));
        assertEquals(0, count(sources, "-dt"), "no default theme import in the bootstrap output");
        assertFalse(sources.contains("datatables.net-dt"));
    }

    @Test
    void defaultThemeOutputImportsOnlyTheDtFamily() {
        String ts = DataTableTestSupport.renderTs(new DefaultThemeTable());
        Set<String> sources = DataTableTestSupport.importSources(ts);

        assertTrue(ts.contains("import DataTable from 'datatables.net-dt';"), ts);
        assertEquals(EXTENSION_COUNT, count(sources, "-dt"), "one -dt import per extension");
        assertTrue(sources.contains("datatables.net-buttons-dt"));
        assertTrue(sources.contains("datatables.net-buttons/js/buttons.print.mjs"));
        assertEquals(0, count(sources, "-bs5"), "no Bootstrap import in the default theme output");
        assertFalse(sources.contains("datatables.net-bs5"));
    }

    /**
     * The extension imports used to be {@code @NgImportReference(direct = true)}, which the component renderer turns
     * into {@code import {datatables.net-autofill-bs5} from '';} and the TypeScript compiler cannot parse.
     */
    @Test
    void sideEffectImportsAreWellFormed() {
        for (var table : new DataTable<?, ?>[] {new BootstrapTable(), new DefaultThemeTable()}) {
            String ts = DataTableTestSupport.renderTs(table);
            assertFalse(ts.contains("from ''"), "empty module specifier in " + table.getTheme());
            assertFalse(ts.matches("(?s).*import \\{[^}\\n]*[./-][^}\\n]*\\} from.*"), "package name used as a binding");
            assertTrue(ts.contains("import 'datatables.net-autofill-" + table.getTheme().getNpmSuffix() + "';"), ts);
        }
    }

    @Test
    void sideEffectImportsFollowTheCoreImport() {
        for (var table : new DataTable<?, ?>[] {new BootstrapTable(), new DefaultThemeTable()}) {
            String ts = DataTableTestSupport.renderTs(table);
            int core = ts.indexOf("import DataTable from 'datatables.net-" + table.getTheme().getNpmSuffix());
            int extension = ts.indexOf("import 'datatables.net-autofill-");
            assertTrue(core >= 0 && extension > core, "extensions must register after the core is loaded");
            assertTrue(ts.indexOf("@Component(") > ts.lastIndexOf("import "), "imports precede the component");
        }
    }

    @Test
    void themeSelectionReturnsTheTableForChaining() {
        BootstrapTable table = new BootstrapTable();
        BootstrapTable returned = table.setTheme(DataTableThemes.DataTables);
        assertSame(table, returned);
        assertEquals(DataTableThemes.DataTables, table.getTheme());
        assertSame(table, table.setTheme(DataTableThemes.Bootstrap));
    }

    // ---- negative cases -------------------------------------------------------------------------------------

    @Test
    void themesWithoutAnNpmBuildAreRejectedAndTheSelectionIsKept() {
        BootstrapTable table = new BootstrapTable();
        for (DataTableThemes unsupported : new DataTableThemes[] {DataTableThemes.Bootstrap4, DataTableThemes.JQueryUI}) {
            var failure = assertThrows(IllegalArgumentException.class, () -> table.setTheme(unsupported));
            assertTrue(failure.getMessage().contains(unsupported.toString()), failure.getMessage());
        }
        assertEquals(DataTableThemes.Bootstrap, table.getTheme());
        assertTrue(DataTableTestSupport.renderTs(table).contains("datatables.net-bs5"));
    }

    @Test
    void aNullThemeIsRejected() {
        BootstrapTable table = new BootstrapTable();
        assertThrows(NullPointerException.class, () -> table.setTheme(null));
        assertEquals(DataTableThemes.Bootstrap, table.getTheme());
    }

    @Test
    void onlyTheSupportedThemesHaveAnNpmSuffix() {
        assertEquals("bs5", DataTableThemes.Bootstrap.getNpmSuffix());
        assertEquals("dt", DataTableThemes.DataTables.getNpmSuffix());
        assertNull(DataTableThemes.Bootstrap4.getNpmSuffix());
        assertNull(DataTableThemes.JQueryUI.getNpmSuffix());
    }

    private static long count(Set<String> sources, String suffix) {
        return sources.stream()
                .filter(source -> source.startsWith("datatables.net-") && !source.contains("/"))
                .filter(source -> source.endsWith(suffix) && !source.equals("datatables.net" + suffix))
                .collect(Collectors.toSet())
                .size();
    }
}
