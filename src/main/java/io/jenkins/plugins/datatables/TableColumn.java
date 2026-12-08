package io.jenkins.plugins.datatables;

import static j2html.TagCreator.div;
import static j2html.TagCreator.join;

import edu.umd.cs.findbugs.annotations.CheckForNull;
import io.jenkins.plugins.util.JenkinsFacade;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.jenkins.ui.symbol.SymbolRequest.Builder;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

/**
 * Provides a model for table columns that are rendered with JQuery DataTables. The model consists of the following
 * parts:
 *
 * <ul>
 *   <li>header label</li>
 *   <li>header CSS class</li>
 *   <li>column definition</li>
 *   <li>responsive priority</li>
 *   <li>tooltip</li>
 * </ul>
 *
 * @author Ullrich Hafner
 */
public class TableColumn {
    /**
     * Renders an expandable details-column with the specified text.
     *
     * @param detailsText
     *         the text to show if the column has been expanded.
     *
     * @return the HTML div to create the details column
     */
    public static String renderDetailsColumn(final String detailsText) {
        return renderDetailsColumn(detailsText, new JenkinsFacade());
    }

    /**
     * Renders an expandable details-column with the specified text.
     *
     * @param detailsText
     *         the text to show if the column has been expanded.
     * @param jenkinsFacade
     *         facade for Jenkins API calls to get symbols
     *
     * @return the HTML div to create the details column
     */
    public static String renderDetailsColumn(final String detailsText, final JenkinsFacade jenkinsFacade) {
        return div().withClass("details-control")
                .attr("data-description", detailsText)
                .with(join(symbol("add", "open", jenkinsFacade), symbol("remove", "close", jenkinsFacade)))
                .render();
    }

    private static String symbol(final String imageName, final String cssId, final JenkinsFacade jenkins) {
        return jenkins.getSymbol(new Builder()
                .withName(imageName + "-circle-outline")
                .withPluginName("ionicons-api")
                .withClasses("details-icon details-icon-" + cssId)
                .build());
    }

    private final String headerLabel;
    private final String definition;

    private ColumnCss headerClass = ColumnCss.NONE;
    private int width = 1;

    private TableColumn(final String definition, final String headerLabel, final ColumnCss headerClass) {
        this.headerLabel = headerLabel;
        this.definition = definition;
        this.headerClass = headerClass;
    }

    /**
     * Creates a simple column: it maps the specified property of the row entity to the column value.
     *
     * @param headerLabel
     *         the label of the column header
     * @param dataPropertyName
     *         the property to extract from the entity, it will be shown as column value
     *
     * @deprecated Use {@link ColumnBuilder}
     */
    @Deprecated
    public TableColumn(final String headerLabel, final String dataPropertyName) {
        this.headerLabel = headerLabel;
        definition = String.format("{" + "  \"data\": \"%s\"," + "  \"defaultContent\": \"\"" + "}", dataPropertyName);
    }

    /**
     * Creates a complex column: it maps the specified property of the row entity to the display and sort attributes of
     * the column. The property {@code dataPropertyName} must be of type {@link DetailedCell}.
     *
     * @param headerLabel
     *         the label of the column header
     * @param dataPropertyName
     *         the property to extract from the entity, it will be shown as column value
     * @param columnDataType
     *         JQuery DataTables data type of the column
     *
     * @deprecated Use {@link ColumnBuilder}
     */
    @Deprecated
    public TableColumn(final String headerLabel, final String dataPropertyName, final String columnDataType) {
        this.headerLabel = headerLabel;
        definition = String.format(
                "{"
                        + "  \"type\": \"%s\","
                        + "  \"data\": \"%s\","
                        + "  \"defaultContent\": \"\","
                        + "  \"render\": {"
                        + "     \"_\": \"display\","
                        + "     \"sort\": \"sort\""
                        + "  }"
                        + "}",
                columnDataType, dataPropertyName);
    }

    /**
     * Sets the CSS class for the column {@code <th>} tag. Multiple classes need to be separated using a space.
     *
     * @param headerClass
     *         the CSS class(es) for the {@code <th>} tag
     *
     * @return this column
     * @deprecated Use {@link ColumnBuilder}
     */
    @Deprecated
    public TableColumn setHeaderClass(final ColumnCss headerClass) {
        this.headerClass = headerClass;

        return this;
    }

    /**
     * Not supported anymore.
     *
     * @param width
     *         the width
     *
     * @return this column
     * @see ColumnBuilder#withResponsivePriority(int)
     * @deprecated it makes more sense to let DataTables decide which columns to show
     */
    @Deprecated
    public TableColumn setWidth(final int width) {
        this.width = width;

        return this;
    }

    public String getHeaderLabel() {
        return headerLabel;
    }

    public String getHeaderClass() {
        return headerClass.toString();
    }

    /**
     * Returns the width of the column.
     *
     * @return the width
     * @deprecated it makes more sense to let DataTables decide which columns to show
     */
    @Deprecated
    public int getWidth() {
        return width;
    }

    public String getDefinition() {
        return definition;
    }

    /**
     * Builder for {@link TableColumn} instances.
     */
    public static class ColumnBuilder {
        private static final int DEFAULT_PRIORITY = 10_000;

        @CheckForNull
        private String header;

        @CheckForNull
        private String propertyKey;

        private ColumnType type = ColumnType.STRING;
        private int responsivePriority = DEFAULT_PRIORITY; // default priority of datatables
        private ColumnCss headerCssClass = ColumnCss.NONE; // No specific class
        private boolean isDetailedCellEnabled = false; // disabled by default
        private boolean isVisible = true; // visible by default
        private String name = StringUtils.EMPTY; // no name by default
        private final List<String> classNames = new ArrayList<>();

        /**
         * Sets the data type of the column.
         *
         * @param columnType
         *         type of the column
         *
         * @return this
         * @see <a href="https://datatables.net/reference/option/columns.type">DataTables columns types API
         *         Reference</a>
         */
        public ColumnBuilder withType(final ColumnType columnType) {
            this.type = columnType;
            switch (columnType) {
                case NUMBER:
                case HTML_NUMBER:
                case FORMATTED_NUMBER:
                case FORMATTED_HTML_NUMBER:
                    withHeaderClass(ColumnCss.NUMBER);
                    break;
                default:
                // no special handling
            }
            return this;
        }

        /**
         * Sets the key of the JSON property in the corresponding row entities that should be shown in this column.
         *
         * @param dataPropertyKey
         *         name of the property in the corresponding row entity that should be shown in this column
         *
         * @return this
         */
        public ColumnBuilder withDataPropertyKey(final String dataPropertyKey) {
            this.propertyKey = dataPropertyKey;

            return this;
        }

        /**
         * Sets the priority of this column. This priority will be evaluated when the table is created with the
         * {@link TableConfiguration#responsive() responsive} option enabled. In this case the columns will
         * automatically hide columns in a table so that the table fits horizontally into the space given to it. If not
         * set, the DataTables default of {@link #DEFAULT_PRIORITY} will be used.
         *
         * @param priority
         *         the priority of this column
         *
         * @return this column
         * @see <a href="https://datatables.net/extensions/responsive/priority">DataTables Responsive API
         *         Reference</a>
         */
        public ColumnBuilder withResponsivePriority(final int priority) {
            if (priority < 0) {
                throw new IllegalArgumentException("Responsive priority " + priority + " must be a positive value");
            }

            this.responsivePriority = priority;

            return this;
        }

        /**
         * Sets the label of the header for this column. This header will be used as text in the {@code <th>} tag of the
         * corresponding table.
         *
         * @param headerLabel
         *         label of the column
         *
         * @return this
         */
        public ColumnBuilder withHeaderLabel(final String headerLabel) {
            this.header = headerLabel;

            return this;
        }

        /**
         * Sets the CSS class for the column {@code <th>} tag.
         *
         * @param headerClass
         *         the CSS class(es) for the {@code <th>} tag
         *
         * @return this column
         */
        public ColumnBuilder withHeaderClass(final ColumnCss headerClass) {
            this.headerCssClass = headerClass;

            return this;
        }

        /**
         * Enables the rendering of cells that use the {@link DetailedCell} format. Such cells can use different
         * properties to sort and display the cell values.
         *
         * @return this column
         */
        public ColumnBuilder withDetailedCell() {
            this.isDetailedCellEnabled = true;

            return this;
        }

        /**
         * Disables the rendering of cells with the {@link DetailedCell} format. A cell then simply contains a value.
         *
         * @return this column
         */
        public ColumnBuilder withPlainValueCell() {
            this.isDetailedCellEnabled = false;

            return this;
        }

        /**
         * Sets the initial visibility of this column. A hidden column can be shown by the user if the table provides a
         * button to toggle the visibility of the columns (see {@link TableConfiguration#columnVisibility()}). In
         * contrast to {@link ColumnCss#HIDDEN}, a hidden column remains sortable.
         *
         * @param visible
         *         determines whether the column is initially visible
         *
         * @return this column
         * @see <a href="https://datatables.net/reference/option/columns.visible">DataTables columns.visible API
         *         Reference</a>
         */
        public ColumnBuilder withVisible(final boolean visible) {
            this.isVisible = visible;

            return this;
        }

        /**
         * Sets the name of this column. If the state of the table is saved (see
         * {@link TableConfiguration#stateSave()}), then the name is used to restore the state of the column (e.g., the
         * visibility) even if the columns of the table have been changed, reordered, added, or removed.
         *
         * @param columnName
         *         the unique name of this column
         *
         * @return this column
         * @see <a href="https://datatables.net/reference/option/columns.name">DataTables columns.name API
         *         Reference</a>
         */
        public ColumnBuilder withName(final String columnName) {
            this.name = columnName;

            return this;
        }

        /**
         * Adds the specified CSS classes to all cells of this column (header and body). These classes can be used to
         * select columns, e.g., to define the columns that can be toggled by the column visibility button (see
         * {@link TableConfiguration#columnVisibility(String)}).
         *
         * @param cssClasses
         *         the CSS classes to add
         *
         * @return this column
         * @see <a href="https://datatables.net/reference/option/columns.className">DataTables columns.className API
         *         Reference</a>
         */
        public ColumnBuilder withClassName(final String... cssClasses) {
            classNames.addAll(Arrays.asList(cssClasses));

            return this;
        }

        /**
         * Creates a new {@link TableColumn} based on the specified builder configuration.
         *
         * @return the created {@link TableColumn}
         * @throws IllegalArgumentException
         *         if the configuration is invalid
         */
        public TableColumn build() {
            if (StringUtils.isBlank(header)) {
                throw new IllegalArgumentException("Empty header label, see #withHeaderLabel");
            }
            return new TableColumn(createDefinition(), header, headerCssClass);
        }

        private String createDefinition() {
            ObjectMapper mapper = new ObjectMapper();
            ObjectNode columnDefinition = mapper.createObjectNode();
            if (propertyKey == null) {
                throw new IllegalArgumentException("No 'dataPropertyKey' defined, see #withDataPropertyKey");
            }
            columnDefinition.put("data", propertyKey);
            columnDefinition.put("type", type.dataTablesType);
            if (responsivePriority != DEFAULT_PRIORITY) { // optional property
                columnDefinition.put("responsivePriority", responsivePriority);
            }
            if (isDetailedCellEnabled) {
                ObjectNode detailedRenderer = mapper.createObjectNode();
                detailedRenderer.put("_", "display");
                detailedRenderer.put("sort", "sort");
                columnDefinition.set("render", detailedRenderer);
            }
            if (!isVisible) { // optional property
                columnDefinition.put("visible", false);
            }
            if (StringUtils.isNotBlank(name)) { // optional property
                columnDefinition.put("name", name);
            }
            if (!classNames.isEmpty()) { // optional property
                columnDefinition.put("className", createClassName());
            }
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(columnDefinition);
        }

        /**
         * Creates the CSS classes of the cells. The class name of the column definition overrides the class name that
         * is set in table.js for the header classes {@link ColumnCss#NUMBER} and {@link ColumnCss#PERCENTAGE}. So the
         * alignment of these columns needs to be part of the class name as well.
         *
         * @return the CSS classes, separated by a space
         */
        private String createClassName() {
            List<String> cssClasses = new ArrayList<>(classNames);
            if (headerCssClass == ColumnCss.NUMBER || headerCssClass == ColumnCss.PERCENTAGE) {
                cssClasses.add(ColumnCss.NUMBER.toString());
            }
            return String.join(" ", cssClasses);
        }
    }

    /**
     * Supported DataTables column types. When operating in client-side processing mode, DataTables can process the data
     * used for the display in each cell in a manner suitable for the action being performed. For example, HTML tags
     * will be removed from the strings used for filter matching, while sort formatting may remove currency symbols to
     * allow currency values to be sorted numerically. The formatting action performed to normalise the data, so it can
     * be ordered and searched depends upon the column's type.
     */
    public enum ColumnType {
        /** Date or time values. */
        DATE("date"),
        /** Numbers will be shown right aligned, and use a simple number sorting. */
        NUMBER("num"),
        /**
         * Numbers will be shown right aligned, and use a simple number sorting. May contain HTML tags also in the
         * data.
         */
        HTML_NUMBER("html-num"),
        /**
         * Formatted numbers will be shown right aligned, and use numeric sorting of formatted numbers. Numbers which
         * are formatted with thousands separators, currency symbols or a percentage indicator will be sorted
         * numerically automatically by DataTables.
         */
        FORMATTED_NUMBER("num-fmt"),
        /**
         * Formatted numbers will be shown right aligned, and use numeric sorting of formatted numbers. Numbers which
         * are formatted with thousands separators, currency symbols or a percentage indicator will be sorted
         * numerically automatically by DataTables. May contain HTML tags also in the data.
         */
        FORMATTED_HTML_NUMBER("html-num-fmt"),
        /**
         * Fall back type if the data in the column does not match the requirements for the other data types (above).
         */
        STRING("string");

        private final String dataTablesType;

        ColumnType(final String dataTablesType) {
            this.dataTablesType = dataTablesType;
        }

        @Override
        public String toString() {
            return dataTablesType;
        }
    }

    /**
     * Supported CSS classes that will enable special handling or rendering for table columns. Some of them will be
     * mapped in the JS initialization (see "table.js").
     */
    public enum ColumnCss {
        /** No special rendering, the display property will be shown as such. */
        NONE(""),
        /**
         * Dates will be shown using Luxon. The display value will be a human friendly relative time like "two weeks
         * ago", rather than an absolute time. A tooltip is available that shows the absolute time.
         */
        DATE("date"),
        /**
         * Percentages (values in the interval [0,1]) will be rendered correctly as a percentage using the native JS
         * locale sensitive rendering.
         */
        PERCENTAGE("percentage"),
        /**
         * Numbers will be shown right aligned, so they can be compared more easily.
         */
        NUMBER("text-end"),
        /** Disables sorting of the column. Rendering is the same as with {@code NONE}. */
        NO_SORT("nosort"),
        /** Hides the column for view. It still exists and responds to searching */
        HIDDEN("hidden");

        private final String cssClass;

        ColumnCss(final String cssClass) {
            this.cssClass = cssClass;
        }

        @Override
        public String toString() {
            return cssClass;
        }
    }
}
