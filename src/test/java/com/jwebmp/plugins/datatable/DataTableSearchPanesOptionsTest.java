package com.jwebmp.plugins.datatable;

import com.jwebmp.core.htmlbuilder.javascript.JavaScriptPart;
import com.jwebmp.plugins.datatable.options.DataTableColumnOptions;
import com.jwebmp.plugins.datatable.options.DataTableOptions;
import com.jwebmp.plugins.datatable.options.searchpanes.DataTablesSearchPanesDTOptions;
import com.jwebmp.plugins.datatable.options.searchpanes.DataTablesSearchPanesOptions;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The SearchPanes options that reach the browser, at table level and per column. SearchPanes is a DataTables Plus
 * extension, so this covers only the configuration that is handed to it.
 */
class DataTableSearchPanesOptionsTest {
    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private static JsonNode json(JavaScriptPart<?> options) throws Exception {
        return MAPPER.readTree(options.toJson());
    }

    @Test
    void tableLevelPanesAreAbsentUntilRequested() throws Exception {
        DataTableOptions<?> options = new DataTableOptions<>();

        assertNull(json(options).get("searchPanes"));
        assertNotNull(options.getSearchPanes());
        assertSame(options.getSearchPanes(), options.getSearchPanes());
    }

    @Test
    void panesOptionsAreRenderedUnderSearchPanes() throws Exception {
        DataTableOptions<?> options = new DataTableOptions<>();
        options.getSearchPanes()
                .setCascadePanes(true)
                .setClear(false)
                .setCollapse(true)
                .setColumns(List.of(0, 2))
                .setControls(false)
                .setInitCollapsed(true)
                .setOrderable(false)
                .setThreshold(0.5)
                .setViewCount(true)
                .setViewTotal(true)
                .setLayout("columns-2");

        JsonNode panes = json(options).get("searchPanes");

        assertTrue(panes.get("cascadePanes").asBoolean());
        assertFalse(panes.get("clear").asBoolean());
        assertTrue(panes.get("collapse").asBoolean());
        assertEquals(2, panes.get("columns").size());
        assertEquals(2, panes.get("columns").get(1).asInt());
        assertFalse(panes.get("controls").asBoolean());
        assertTrue(panes.get("initCollapsed").asBoolean());
        assertFalse(panes.get("orderable").asBoolean());
        assertEquals(0.5, panes.get("threshold").asDouble());
        assertTrue(panes.get("viewCount").asBoolean());
        assertTrue(panes.get("viewTotal").asBoolean());
        assertEquals("columns-2", panes.get("layout").asString());
    }

    @Test
    void settersChainOnTheOptionsTheyWereCalledOn() {
        DataTablesSearchPanesOptions<?> panes = new DataTablesSearchPanesOptions<>(new DataTableOptions<>());

        assertSame(panes, panes.setCascadePanes(true));
        assertSame(panes, panes.setThreshold(0.1));
        assertSame(panes, panes.setColumnCount(3));
        assertSame(panes, panes.setLayout("columns-1"));
    }

    @Test
    void columnCountIsRenderedAsTheColumnsLayout() throws Exception {
        DataTableOptions<?> options = new DataTableOptions<>();
        options.getSearchPanes().setColumnCount(4);

        assertEquals("columns-4", json(options).get("searchPanes").get("layout").asString());
        assertEquals("columns-4", options.getSearchPanes().getLayout());
    }

    @Test
    void theInnerDataTablesOptionsAreRenderedAsDtOpts() throws Exception {
        DataTableOptions<?> options = new DataTableOptions<>();
        DataTablesSearchPanesDTOptions<?> inner = new DataTablesSearchPanesDTOptions<>();
        assertSame(inner, inner.setPaging(true));
        inner.setPagingType("simple").setSearch(false);
        options.getSearchPanes().setDatatableOptions(inner);

        JsonNode dtOpts = json(options).get("searchPanes").get("dtOpts");

        assertTrue(dtOpts.get("paging").asBoolean());
        assertEquals("simple", dtOpts.get("pagingType").asString());
        assertFalse(dtOpts.get("search").asBoolean());
        assertSame(inner, options.getSearchPanes().getDatatableOptions());
        assertNull(json(new DataTablesSearchPanesDTOptions<>()).get("paging"));
    }

    @Test
    void deprecatedOptionsAreStillRenderedForOlderBuilds() throws Exception {
        DataTableOptions<?> options = new DataTableOptions<>();
        options.getSearchPanes().setHideCount(true).setEmptyMessage("none");

        JsonNode panes = json(options).get("searchPanes");

        assertTrue(panes.get("hideCount").asBoolean());
        assertEquals("none", panes.get("emptyMessage").asString());
    }

    @Test
    void aColumnCarriesItsOwnPanes() throws Exception {
        DataTableOptions<?> table = new DataTableOptions<>();
        DataTableColumnOptions<?> column = new DataTableColumnOptions<>(table, 1);
        column.getSearchPanes().setShow(true);

        JsonNode panes = json(column).get("searchPanes");

        assertTrue(panes.get("show").asBoolean());
        assertNull(json(table).get("searchPanes"));
    }
}
