package com.jwebmp.plugins.datatable.options.searchpanes;

import com.jwebmp.core.htmlbuilder.javascript.JavaScriptPart;

public class DataTablesSearchPanesDTOptions<J extends DataTablesSearchPanesDTOptions<J>> extends JavaScriptPart<J> {
    private Boolean paging;
    private String pagingType;
    private Boolean search;

    /**
     * @return whether the pane tables page their rows
     */
    public Boolean getPaging() {
        return paging;
    }

    /**
     * Sets whether the pane tables page their rows.
     *
     * @param paging {@code true} to enable paging
     * @return this options object
     */
    @SuppressWarnings("unchecked")
    public J setPaging(Boolean paging) {
        this.paging = paging;
        return (J) this;
    }

    /**
     * @return the paging control type used by the pane tables
     */
    public String getPagingType() {
        return pagingType;
    }

    /**
     * Sets the paging control type used by the pane tables.
     *
     * @param pagingType the DataTables paging type
     * @return this options object
     */
    @SuppressWarnings("unchecked")
    public J setPagingType(String pagingType) {
        this.pagingType = pagingType;
        return (J) this;
    }

    /**
     * @return whether the pane tables have a search box
     */
    public Boolean getSearch() {
        return search;
    }

    /**
     * Sets whether the pane tables have a search box.
     *
     * @param search {@code true} to enable searching
     * @return this options object
     */
    @SuppressWarnings("unchecked")
    public J setSearch(Boolean search) {
        this.search = search;
        return (J) this;
    }
}
