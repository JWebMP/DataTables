package com.jwebmp.plugins.datatable;

import com.jwebmp.plugins.datatable.enumerations.DataTableSorts;
import com.jwebmp.plugins.datatable.search.DataTableSearchColumnCriteria;
import com.jwebmp.plugins.datatable.search.DataTableSearchOrderByCriteria;
import com.jwebmp.plugins.datatable.search.DataTableSearchRequest;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Reads the parameters that DataTables sends for server side processing, in the form the servlet request map hands
 * them over ({@code columns[0][search][value]}, {@code order[0][dir]}).
 */
class DataTableSearchRequestTest {

    private static Map<String, String[]> params(String... keyValues) {
        Map<String, String[]> map = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put(keyValues[i], new String[] {keyValues[i + 1]});
        }
        return map;
    }

    @Test
    void readsPagingDrawAndGlobalSearch() {
        DataTableSearchRequest<?> request = new DataTableSearchRequest<>();

        request.fromRequestMap(params(
                "draw", "7", "start", "20", "length", "10", "search[value]", "alpha", "search[regex]", "true"));

        assertEquals(7, request.getDraw());
        assertEquals(20, request.getStart());
        assertEquals(10, request.getLength());
        assertEquals("alpha", request.getSearchValue());
        assertTrue(request.getSearchRegex());
    }

    @Test
    void readsTheColumnCriteriaAndNumbersThemByPosition() {
        DataTableSearchRequest<?> request = new DataTableSearchRequest<>();

        request.fromRequestMap(params(
                "columns[0][name]", "name",
                "columns[0][searchable]", "true",
                "columns[0][orderable]", "false",
                "columns[1][search][value]", "x",
                "columns[1][search][regex]", "true"));

        assertEquals(2, request.getColumns().size());
        DataTableSearchColumnCriteria<?> first = request.getColumns().get(0);
        assertEquals("name", first.getName());
        assertTrue(first.getSearchable());
        assertFalse(first.getOrderable());
        assertEquals(0, first.getColumnNumber());
        DataTableSearchColumnCriteria<?> second = request.getColumns().get(1);
        assertEquals("x", second.getSearchValue());
        assertTrue(second.getSearchRegex());
        assertEquals(1, second.getColumnNumber());
    }

    @Test
    void columnsBeyondTheNinthAreRead() {
        DataTableSearchRequest<?> request = new DataTableSearchRequest<>();

        request.fromRequestMap(params("columns[9][name]", "nine", "columns[10][name]", "ten", "columns[12][search][value]", "q"));

        assertEquals(3, request.getColumns().size());
        assertEquals("ten", request.getColumns().get(10).getName());
        assertEquals(10, request.getColumns().get(10).getColumnNumber());
        assertEquals("q", request.getColumns().get(12).getSearchValue());
    }

    @Test
    void readsTheOrderCriteria() {
        DataTableSearchRequest<?> request = new DataTableSearchRequest<>();

        request.fromRequestMap(params("order[0][column]", "2", "order[0][dir]", "desc", "order[1][column]", "0", "order[1][dir]", "asc"));

        assertEquals(2, request.getOrderBys().size());
        DataTableSearchOrderByCriteria<?> first = request.getOrderBys().get(0);
        assertEquals(2, first.getColumnNumber());
        assertEquals(DataTableSorts.Desc, first.getDirection());
        assertEquals(DataTableSorts.Asc, request.getOrderBys().get(1).getDirection());
    }

    @Test
    void anUnknownDirectionIsLeftUnset() {
        DataTableSearchRequest<?> request = new DataTableSearchRequest<>();

        request.fromRequestMap(params("order[0][column]", "1", "order[0][dir]", "sideways"));

        assertNull(request.getOrderBys().get(0).getDirection());
    }

    @Test
    void nullValuesAndUnrelatedKeysAreIgnored() {
        DataTableSearchRequest<?> request = new DataTableSearchRequest<>();
        Map<String, String[]> map = params("c", "ignored", "unrelated", "1", "draw", "3");
        map.put("start", null);

        request.fromRequestMap(map);

        assertEquals(3, request.getDraw());
        assertNull(request.getStart());
        assertTrue(request.getColumns().isEmpty());
        assertTrue(request.getOrderBys().isEmpty());
    }

    @Test
    void aNonNumericPagingValueIsRejected() {
        DataTableSearchRequest<?> request = new DataTableSearchRequest<>();

        assertThrows(NumberFormatException.class, () -> request.fromRequestMap(params("length", "ten")));
    }

    @Test
    void criteriaAreEqualWhenTheyDescribeTheSameColumn() {
        DataTableSearchColumnCriteria<?> a = new DataTableSearchColumnCriteria<>().setColumnNumber(3);
        DataTableSearchColumnCriteria<?> b = new DataTableSearchColumnCriteria<>().setColumnNumber(3);
        DataTableSearchColumnCriteria<?> c = new DataTableSearchColumnCriteria<>().setColumnNumber(4);

        assertEquals(a, a);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
        assertNotEquals(a, 3);

        DataTableSearchOrderByCriteria<?> x = new DataTableSearchOrderByCriteria<>().setColumnNumber(1);
        assertEquals(x, new DataTableSearchOrderByCriteria<>().setColumnNumber(1));
        assertNotEquals(x, new DataTableSearchOrderByCriteria<>().setColumnNumber(2));
    }
}
