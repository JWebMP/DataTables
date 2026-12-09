package com.jwebmp.plugins.datatable;

import com.jwebmp.core.Page;
import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.core.base.html.Script;
import com.jwebmp.core.base.html.TableCell;
import com.jwebmp.core.base.html.TableRow;
import com.jwebmp.plugins.datatable.enumerations.DataTableSorts;
import com.jwebmp.plugins.datatable.enumerations.DataTableThemes;
import com.jwebmp.plugins.datatable.enumerations.DataTablesSelectStyles;
import com.jwebmp.plugins.datatable.options.DataTableColumnOptions;
import com.jwebmp.plugins.datatable.options.DataTablesSearchOptions;
import com.jwebmp.plugins.datatable.options.DataTablesSelectOptions;
import com.jwebmp.testing.BrowserFixture;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Writes the page the headless-browser specs in {@code src/test/browser} drive in Chrome (run them with
 * {@code node ../../testlib/browser/run.mjs .} after this test).
 * <p>
 * The DataTables plugin only exists as a generated Angular component, whose class file starts with the import block that
 * {@link DataTable#renderBeforeClass()} renders, takes the table markup from the component template and calls
 * {@code new DataTable('#id', {...dtOptions})} with the {@code dtOptions} literal the component declares. The fixture
 * therefore contains, for every table, exactly that markup ({@code toString}), the import block as one {@code <script type="module">}
 * and that options literal, as the plugin renders them. The spec resolves the bare module names the way the Angular build does,
 * from the packages the plugin declares with its {@code @TsDependency} at their declared versions, and creates the tables.
 */
class DataTableBrowserFixtureTest {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    /** A table with an id and rows, as an application declares one. */
    @NgComponent("datatable-browser-fixture")
    public static class FixtureTable extends DataTable<TableRow<?>, FixtureTable> {
        FixtureTable(String id) {
            super(id, DataTableTestSupport.header());
            setTheme(DataTableThemes.DataTables);
        }
    }

    /** A column definition, as an application declares one. */
    static class Column extends DataTableColumnOptions<Column> {
        Column(int target) {
            super(null, target);
        }
    }

    private static FixtureTable table(String id, String[]... rows) {
        FixtureTable table = new FixtureTable(id);
        for (String[] row : rows) {
            table.getBodyGroup().add(new TableRow<>().add(new TableCell<>(row[0])).add(new TableCell<>(row[1])));
        }
        return table;
    }

    private static String[][] scores() {
        return new String[][] {{"Alpha", "3"}, {"Bravo", "1"}, {"Charlie", "2"}, {"Delta", "10"}};
    }

    /** The {@code dtOptions} object literal of the generated component class. */
    private static JsonNode optionsOf(String typeScript) {
        String marker = "private dtOptions :any = ";
        int start = typeScript.indexOf(marker);
        assertTrue(start >= 0, "no dtOptions field in:\n" + typeScript);
        int open = typeScript.indexOf('{', start);
        int depth = 0;
        for (int i = open; i < typeScript.length(); i++) {
            char c = typeScript.charAt(i);
            if (c == '{') {
                depth++;
            } else if (c == '}' && --depth == 0) {
                return MAPPER.readTree(typeScript.substring(open, i + 1));
            }
        }
        throw new AssertionError("unterminated dtOptions in:\n" + typeScript);
    }

    @Test
    @DisplayName("Tables with defaults, empty, searched, ordered, selectable and with buttons, for the browser")
    void tablesFixture() throws Exception {
        Map<String, FixtureTable> tables = new LinkedHashMap<>();
        tables.put("basic", table("basic", scores()));
        tables.put("ordered", table("ordered", scores()));
        tables.get("ordered").getOptions().addOrder(1, DataTableSorts.Desc);
        tables.get("ordered").getOptions().setPageLength(2).setLengthChange(false);
        tables.put("empty", table("empty"));
        tables.put("searched", table("searched", scores()));
        tables.get("searched").getOptions().setSearch(new DataTablesSearchOptions<>().setSearch("Bravo"));
        tables.put("nomatch", table("nomatch", scores()));
        tables.get("nomatch").getOptions().setSearch(new DataTablesSearchOptions<>().setSearch("no-such-row"));
        tables.put("minimal", table("minimal", scores()));
        tables.get("minimal").getOptions().setSearching(false).setOrdering(false).setPaging(false).setInfo(false);
        tables.put("columns", table("columns", scores()));
        tables.get("columns").getOptions().getColumns().add(new Column(1).setVisible(false));
        tables.get("columns").getOptions().getColumns().add(new Column(0).setOrderable(false));
        tables.put("selectable", table("selectable", scores()));
        tables.get("selectable").getOptions().setSelect(new DataTablesSelectOptions<>().setStyle(DataTablesSelectStyles.Multi));
        tables.put("buttons", table("buttons", scores()));
        tables.get("buttons").addCopyButton(null).addCsvButton("custom-csv");
        tables.get("buttons").getOptions().setDom(List.of("B", "f", "r", "t", "i", "p"));
        write("datatables-tables", tables);
    }

    @Test
    @DisplayName("The default Bootstrap theme table, for the browser")
    void bootstrapFixture() throws Exception {
        Map<String, FixtureTable> tables = new LinkedHashMap<>();
        tables.put("bootstrap", table("bootstrap", scores()));
        tables.get("bootstrap").setTheme(DataTableThemes.Bootstrap);
        tables.get("bootstrap").getOptions().addOrder(1, DataTableSorts.Desc);
        write("datatables-bootstrap", tables);
    }

    private static void write(String name, Map<String, FixtureTable> tables) throws Exception {

        Page<?> page = new Page<>();
        page.getOptions().setDynamicRender(false);
        page.getOptions().setTitle("DataTables");
        DivSimple<?> body = new DivSimple<>();
        StringBuilder script = new StringBuilder("window.tableOptions = {");
        boolean first = true;
        String imports = null;
        for (Map.Entry<String, FixtureTable> e : tables.entrySet()) {
            FixtureTable table = e.getValue();
            String ts = DataTableTestSupport.renderTs(table);
            String markup = DataTableTestSupport.renderMarkup(table);
            assertTrue(markup.contains("id=\"" + e.getKey() + "\""), markup);
            body.add(table);
            script.append(first ? "" : ",").append('"').append(e.getKey()).append("\":").append(optionsOf(ts));
            first = false;
            String blockOfThisTable = table.renderBeforeClass();
            if (imports == null) {
                imports = blockOfThisTable;
            }
            assertEquals(imports, blockOfThisTable, "every table of one theme imports the same modules");
        }
        script.append("};");
        page.getBody().add(body);
        page.getBody().add(new Script<>().setText(script.toString()));

        Map<String, String> dependencies = new TreeMap<>();
        for (Class<?> configurator : List.of(DataTablePageConfigurator.class, Class.forName("com.jwebmp.plugins.jquery.JQueryPageConfigurator"))) {
            for (TsDependency d : configurator.getAnnotationsByType(TsDependency.class)) {
                dependencies.put(d.value(), d.version());
            }
        }
        assertEquals("^2.3.8", dependencies.get("datatables.net-dt"));
        assertEquals("^2.3.8", dependencies.get("datatables.net-bs5"));

        String html = page.toString(true);
        assertTrue(html.indexOf("</head>") > 0 && html.indexOf("</head>") < html.indexOf("<body"), "head must precede the body: " + html);
        // the Angular build bundles these imports; the browser spec resolves them with an import map and runs this block as a module
        String module = "<script type=\"module\" id=\"plugin-imports\">\n" + imports + "window.DataTable = DataTable;\nwindow.dataTablesReady = true;\n</script>\n";
        html = html.replace("</body>", module + "</body>");
        BrowserFixture.write(name, html, dependencies);
    }
}
