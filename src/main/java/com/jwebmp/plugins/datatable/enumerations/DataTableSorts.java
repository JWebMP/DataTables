package com.jwebmp.plugins.datatable.enumerations;

public enum DataTableSorts {
    Asc,
    Desc;

    /**
     * Resolves a sort direction from its lower case DataTables value.
     *
     * @param value {@code asc} or {@code desc}
     * @return the matching direction, or {@code null} when the value is not recognised
     */
    public static DataTableSorts fromValue(String value) {
        for (DataTableSorts dataTableSorts : values()) {
            if (dataTableSorts.toString().equals(value)) {
                return dataTableSorts;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return name().toLowerCase();
    }
}
