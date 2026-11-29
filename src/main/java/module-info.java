import com.guicedee.client.services.config.IGuiceScanModuleInclusions;
import com.jwebmp.core.services.IPageConfigurator;
import com.jwebmp.plugins.datatable.DataTablePageConfigurator;
import com.jwebmp.plugins.datatable.implementations.DataTablesInclusionModule;

module com.jwebmp.plugins.datatable {
    exports com.jwebmp.plugins.datatable;
    exports com.jwebmp.plugins.datatable.options;
    exports com.jwebmp.plugins.datatable.options.buttons;
    exports com.jwebmp.plugins.datatable.options.responsive;
    exports com.jwebmp.plugins.datatable.enumerations;
    exports com.jwebmp.plugins.datatable.search;
    exports com.jwebmp.plugins.datatable.options.searchpanes;

    requires org.apache.commons.lang3;
    requires transitive com.jwebmp.core.base.angular.client;
    requires com.jwebmp.client;
    requires com.jwebmp.core;
    requires com.jwebmp.plugins.jquery;
    requires com.guicedee.jsonrepresentation;

    provides IPageConfigurator with
            DataTablePageConfigurator;
    provides IGuiceScanModuleInclusions with
            DataTablesInclusionModule;

    opens com.jwebmp.plugins.datatable to
            tools.jackson.databind,
            com.jwebmp.core,
            com.google.guice,
            com.jwebmp.core.angular;
    opens com.jwebmp.plugins.datatable.enumerations to
            tools.jackson.databind,
            com.jwebmp.core,
            com.google.guice;
    opens com.jwebmp.plugins.datatable.options to
            tools.jackson.databind,
            com.jwebmp.core,
            com.google.guice;
    opens com.jwebmp.plugins.datatable.options.buttons to
            tools.jackson.databind,
            com.jwebmp.core,
            com.google.guice;
    opens com.jwebmp.plugins.datatable.options.responsive to
            tools.jackson.databind,
            com.jwebmp.core,
            com.google.guice;
    opens com.jwebmp.plugins.datatable.search to
            tools.jackson.databind,
            com.jwebmp.core,
            com.google.guice;
    opens com.jwebmp.plugins.datatable.options.searchpanes to
            tools.jackson.databind,
            com.google.guice,
            com.jwebmp.core;
    opens com.jwebmp.plugins.datatable.implementations to
            com.google.guice;
}
