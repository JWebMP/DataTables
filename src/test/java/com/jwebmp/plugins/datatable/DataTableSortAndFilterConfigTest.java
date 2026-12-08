package com.jwebmp.plugins.datatable;

import com.jwebmp.plugins.datatable.DataTableTestSupport.BootstrapTable;
import com.jwebmp.plugins.datatable.DataTableTestSupport.DefaultThemeTable;
import com.jwebmp.plugins.datatable.enumerations.DataTableSorts;
import com.jwebmp.plugins.datatable.options.DataTablesSearchOptions;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The sort and filter configuration that reaches the browser, for the table that is created with it and for both
 * themes. The values are what DataTables 2.x evaluates: {@code order: [[1,"desc"]]} sorts by the second column
 * descending and {@code search.search} filters the rows, an unmatched term leaves no rows.
 */
class DataTableSortAndFilterConfigTest {
    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    @Test
    void sortIsRenderedAsInitialOrderInTheComponentOptions() throws Exception {
        for (var table : new DataTable<?, ?>[] {
            DataTableTestSupport.withRows(new BootstrapTable()), DataTableTestSupport.withRows(new DefaultThemeTable())
        }) {
            table.getOptions().setOrdering(true).addOrder(1, DataTableSorts.Desc).addOrder(0, DataTableSorts.Asc);

            JsonNode options = optionsOf(DataTableTestSupport.renderTs(table));

            assertTrue(options.get("ordering").asBoolean());
            JsonNode order = options.get("order");
            assertEquals(2, order.size());
            assertEquals(1, order.get(0).get(0).asInt());
            assertEquals("desc", order.get(0).get(1).asString());
            assertEquals(0, order.get(1).get(0).asInt());
            assertEquals("asc", order.get(1).get(1).asString());
        }
    }

    @Test
    void anEmptyOrderKeepsTheSuppliedRowOrder() throws Exception {
        BootstrapTable table = DataTableTestSupport.withRows(new BootstrapTable());
        table.getOptions().setOrder(List.of());

        JsonNode options = optionsOf(DataTableTestSupport.renderTs(table));

        assertTrue(options.has("order"));
        assertEquals(0, options.get("order").size());
    }

    @Test
    void aSearchTermWithNoMatchingRowIsRenderedAsTheInitialFilter() throws Exception {
        BootstrapTable table = DataTableTestSupport.withRows(new BootstrapTable());
        table.getOptions()
                .setSearching(true)
                .setSearch(new DataTablesSearchOptions<>().setSearch("no-such-row").setCaseInsensitive(true));

        JsonNode options = optionsOf(DataTableTestSupport.renderTs(table));

        assertTrue(options.get("searching").asBoolean());
        assertEquals("no-such-row", options.get("search").get("search").asString());
        assertTrue(options.get("search").get("caseInsensitive").asBoolean());

        // DataTables filters the rows of the markup; none of them contains the term, so no row remains
        String markup = DataTableTestSupport.renderMarkup(table);
        for (String name : new String[] {"Alpha", "Bravo", "Charlie"}) {
            assertTrue(markup.contains(name), markup);
        }
        assertFalse(markup.toLowerCase().contains("no-such-row"), "the term matches none of the rendered rows");
    }

    @Test
    void aMatchingSearchTermIsRenderedTheSameWay() throws Exception {
        BootstrapTable table = DataTableTestSupport.withRows(new BootstrapTable());
        table.getOptions().setSearching(true).setSearch(new DataTablesSearchOptions<>().setSearch("Bravo"));

        assertEquals("Bravo", optionsOf(DataTableTestSupport.renderTs(table)).get("search").get("search").asString());
        assertTrue(DataTableTestSupport.renderMarkup(table).contains("Bravo"));
    }

    @Test
    void markupCarriesTheHeaderAndRowsThatDataTablesSortsAndFilters() {
        BootstrapTable table = DataTableTestSupport.withRows(new BootstrapTable());
        String markup = DataTableTestSupport.renderMarkup(table);

        assertTrue(markup.contains("#datatable"), "the table reference the component initialises: " + markup);
        assertTrue(markup.contains("<thead"), markup);
        assertTrue(markup.contains("<th"), markup);
        assertTrue(markup.contains("Name") && markup.contains("Score"), markup);
        assertTrue(markup.contains("<tbody"), markup);
        assertEquals(6, markup.split("<td", -1).length - 1, "three rows of two cells");
    }

    @Test
    void sortAndFilterAreAbsentUntilConfigured() throws Exception {
        JsonNode options = optionsOf(DataTableTestSupport.renderTs(new BootstrapTable()));
        assertFalse(options.has("order"));
        assertFalse(options.has("search"));
    }

    @Test
    void addOrderReturnsTheOptionsForChaining() {
        var options = new BootstrapTable().getOptions();
        assertSame(options, options.addOrder(0, DataTableSorts.Asc));
        assertSame(options, options.setOrder(null));
        assertNull(options.getOrder());
    }

    /**
     * Reads the {@code dtOptions} object literal out of the generated component class.
     */
    private static JsonNode optionsOf(String typeScript) throws Exception {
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
}
