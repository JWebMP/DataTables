package com.jwebmp.plugins.datatable;

import com.jwebmp.plugins.datatable.DataTableTestSupport.BootstrapTable;
import com.jwebmp.plugins.datatable.options.DataTableColumnOptions;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DataTables reads the {@code columns} option by position and the {@code columnDefs} option by {@code targets}. A column that names
 * its target must therefore be rendered as a column definition: inside {@code columns} DataTables ignores the target and applies the
 * definition to the column at that position (verified against DataTables 2.3.8 in Chrome by the browser specs).
 */
class DataTableColumnDefinitionsTest {

    static class Column extends DataTableColumnOptions<Column> {
        Column(int target) {
            super(null, target);
        }

        Column(String name) {
            super(null, name);
        }
    }

    private static JsonNode options(BootstrapTable table) {
        return JsonMapper.builder().build().readTree(table.getOptions().toJson());
    }

    @Test
    void aColumnThatNamesItsTargetIsRenderedAsAColumnDefinition() {
        BootstrapTable table = new BootstrapTable();
        table.getOptions().getColumns().add(new Column(1).setVisible(false));
        table.getOptions().getColumns().add(new Column(0).setOrderable(false));

        JsonNode options = options(table);

        assertFalse(options.has("columns"), options.toString());
        assertEquals(2, options.get("columnDefs").size());
        assertEquals(1, options.get("columnDefs").get(0).get("targets").asInt());
        assertFalse(options.get("columnDefs").get(0).get("visible").asBoolean(true));
        assertEquals(0, options.get("columnDefs").get(1).get("targets").asInt());
    }

    @Test
    void aColumnWithoutATargetStaysInTheColumnsThatDataTablesReadsByPosition() {
        BootstrapTable table = new BootstrapTable();
        table.getOptions().getColumns().add(new Column("name").setTitle("Name"));
        table.getOptions().getColumns().add(new Column(1).setVisible(false));

        JsonNode options = options(table);

        assertEquals(1, options.get("columns").size());
        assertEquals("Name", options.get("columns").get(0).get("title").asString());
        assertFalse(options.get("columns").get(0).has("targets"));
        assertEquals(1, options.get("columnDefs").size());
    }

    @Test
    void noColumnsRenderNeitherOption() {
        JsonNode options = options(new BootstrapTable());

        assertFalse(options.has("columns"));
        assertFalse(options.has("columnDefs"));
    }
}
