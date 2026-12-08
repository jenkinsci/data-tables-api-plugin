package io.jenkins.plugins.datatables;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.annotation.JsonSerialize;

/**
 * Provides a configuration for the whole DataTable. This is merged with a default configuration in table.js.
 *
 * @author Andreas Pabst
 */
public class TableConfiguration {
    private static final String BUTTONS_OPTION = "buttons";
    private static final String STATE_SAVE_OPTION = "stateSave";

    private final Map<String, Object> configuration = new HashMap<>();
    private final List<Object> buttonDefinitions = new ArrayList<>();

    private boolean useResponsive = false;
    private boolean useColReorder = false;
    private boolean useButtons = false;
    private boolean useSelect = false;
    private boolean useStateSave = false;
    private boolean usePaging = true;
    private boolean useOptimalPageLength = false;

    /**
     * Make the table responsive, i.e. the columns wrap over to a child column.
     *
     * @return this {@link TableConfiguration} for chaining methods
     * @see <a
     *         href="https://datatables.net/extensions/responsive/">https://datatables.net/extensions/responsive/</a>
     */
    public TableConfiguration responsive() {
        configuration.put("responsive", true);
        useResponsive = true;
        return this;
    }

    /**
     * Returns whether the responsive extension was configured to be used.
     *
     * @return true, if the responsive extension should be used, false otherwise
     */
    public boolean isUseResponsive() {
        return useResponsive;
    }

    /**
     * Enable reordering of table columns.
     *
     * @return this {@link TableConfiguration} for chaining methods
     * @see <a
     *         href="https://datatables.net/extensions/colreorder/">https://datatables.net/extensions/colreorder/</a>
     */
    public TableConfiguration colReorder() {
        configuration.put("colReorder", true);
        useColReorder = true;
        return this;
    }

    /**
     * Returns whether column reordering was configured to be used.
     *
     * @return true, if column reordering should be used, false otherwise
     */
    public boolean isUseColReorder() {
        return useColReorder;
    }

    /**
     * Enable the default buttons.
     *
     * @return this {@link TableConfiguration} for chaining methods
     * @see <a href="https://datatables.net/extensions/buttons/">https://datatables.net/extensions/buttons/</a>
     */
    public TableConfiguration buttons() {
        configuration.put(BUTTONS_OPTION, true);
        useButtons = true;
        return this;
    }

    /**
     * Enable specific buttons.
     *
     * @param types
     *         List of buttons to use
     *
     * @return this {@link TableConfiguration} for chaining methods
     * @see <a
     *         href="https://datatables.net/extensions/buttons/built-in">https://datatables.net/extensions/buttons/built-in</a>
     */
    public TableConfiguration buttons(final String... types) {
        return addButtons(Arrays.asList(types));
    }

    /**
     * Enables a button that shows a list of all columns. The user can toggle the visibility of each column with this
     * list. The initial visibility of a column is defined by {@link TableColumn.ColumnBuilder#withVisible(boolean)}.
     * Use {@link #stateSave(String)} to remember the selected columns.
     *
     * @return this {@link TableConfiguration} for chaining methods
     * @see <a href="https://datatables.net/reference/button/colvis">DataTables colvis button</a>
     */
    public TableConfiguration columnVisibility() {
        return addColumnVisibility(Map.of());
    }

    /**
     * Enables a button that shows a list of the selected columns. The user can toggle the visibility of each of these
     * columns with this list. All other columns are not part of the list, e.g., a column that always should be shown.
     * Use {@link TableColumn.ColumnBuilder#withClassName(String...)} to add CSS classes to the columns that can be
     * used in the selector.
     *
     * @param columnSelector
     *         the selector of the columns that can be toggled, e.g. {@code ":not(.always-visible)"}
     *
     * @return this {@link TableConfiguration} for chaining methods
     * @see <a href="https://datatables.net/reference/button/colvis">DataTables colvis button</a>
     * @see <a href="https://datatables.net/reference/type/column-selector">DataTables column selector</a>
     */
    public TableConfiguration columnVisibility(final String columnSelector) {
        return addColumnVisibility(Map.of("columns", columnSelector));
    }

    private TableConfiguration addColumnVisibility(final Map<String, String> options) {
        Map<String, String> button = new LinkedHashMap<>();
        button.put("extend", "colvis");
        button.putAll(options);
        return addButtons(List.of(button));
    }

    private TableConfiguration addButtons(final List<?> buttons) {
        buttonDefinitions.addAll(buttons);
        configuration.put(BUTTONS_OPTION, buttonDefinitions);
        useButtons = true;
        return this;
    }

    /**
     * Returns whether buttons were configured to be used.
     *
     * @return true, if buttons should be used, false otherwise
     */
    public boolean isUseButtons() {
        return useButtons;
    }

    /**
     * Enable selection.
     *
     * @param selectStyle
     *         The {@link SelectStyle selection style}
     *
     * @return this {@link TableConfiguration} for chaining methods
     * @see <a
     *         href="https://datatables.net/reference/option/select">https://datatables.net/reference/option/select</a>
     */
    public TableConfiguration select(final SelectStyle selectStyle) {
        configuration.put("select", selectStyle.getStyle());
        useSelect = true;
        return this;
    }

    /**
     * Returns whether select is configured to be used.
     *
     * @return true, if select should be used, false otherwise
     */
    public boolean isUseSelect() {
        return useSelect;
    }

    /**
     * Enable saving of the table state.
     *
     * @return this {@link TableConfiguration} for chaining methods
     * @see <a
     *         href="https://datatables.net/reference/option/stateSave">https://datatables.net/reference/option/stateSave</a>
     */
    public TableConfiguration stateSave() {
        configuration.put(STATE_SAVE_OPTION, true);
        useStateSave = true;
        return this;
    }

    /**
     * Enable saving of the table state using the specified key. By default, DataTables stores the state using the
     * ID of the table and the URL of the page. So the state is not shared between pages that show the same table
     * with a different URL (e.g., the same table of different builds). With a custom key, the state is shared by all
     * tables that use the same key, and it does not expire. If the columns of the tables differ, then use
     * {@link TableColumn.ColumnBuilder#withName(String)} so that the state of the columns can be restored.
     *
     * @param key
     *         the key to store the state of the table in the local storage of the browser
     *
     * @return this {@link TableConfiguration} for chaining methods
     * @see <a
     *         href="https://datatables.net/reference/option/stateSave">https://datatables.net/reference/option/stateSave</a>
     */
    public TableConfiguration stateSave(final String key) {
        configuration.put("stateSaveKey", key);
        return stateSave();
    }

    /**
     * Returns whether stateSave is configured to be used.
     *
     * @return true, if stateSave should be used, false otherwise
     */
    public boolean isUseStateSave() {
        return useStateSave;
    }

    /**
     * Disable paging.
     *
     * @return this {@link TableConfiguration} for chaining methods
     * @see <a
     *         href="https://datatables.net/reference/option/paging">https://datatables.net/reference/option/paging</a>
     */
    public TableConfiguration noPaging() {
        configuration.put("paging", false);
        usePaging = false;
        return this;
    }

    /**
     * Returns whether paging is configured to be used.
     *
     * @return true, if paging should be used, false otherwise.
     */
    public boolean isUsePaging() {
        return usePaging;
    }

    /**
     * Enable the page length option "Optimal". This option is the first entry of the page length menu and is selected
     * by default. Its value is computed in the browser: the table shows as many rows as fit into the browser window
     * without scrolling the page. The other entries of the page length menu are 25, 50, and 100 rows. If the state
     * of the table is saved (see {@link #stateSave()}), then the selection of the option "Optimal" is saved as well, so
     * that the number of rows will be computed again for the next visit.
     *
     * @return this {@link TableConfiguration} for chaining methods
     */
    public TableConfiguration optimalPageLength() {
        configuration.put("optimalPageLength", true);
        useOptimalPageLength = true;
        return this;
    }

    /**
     * Returns whether the page length option "Optimal" is configured to be used.
     *
     * @return true, if the page length is computed from the size of the browser window, false otherwise
     */
    public boolean isUseOptimalPageLength() {
        return useOptimalPageLength;
    }

    /**
     * Get the configuration as JSON.
     *
     * @return a JSON Object with the configuration
     */
    public String getConfiguration() {
        return new ObjectMapper().writeValueAsString(configuration);
    }

    /**
     * Empty Object to be used when creating the configuration. By default, Jackson refuses to create empty JSON
     * objects, but this can be changed via the @{@link JsonSerialize} annotation.
     */
    @JsonSerialize
    private static class EmptyConfigObject {}

    /**
     * The possible values of the <a href="https://datatables.net/reference/option/select.style">select.style</a>
     * option, which is used for enabling the selection for datatables and setting its style (the default is
     * {@link #OS}.
     *
     * @author Florian Orendi
     */
    public enum SelectStyle {
        /**
         * Selection can only be performed via the API.
         */
        API("api"),

        /**
         * Only a single item can be selected, any other selected items will be automatically deselected when a new item
         * is selected.
         */
        SINGLE("single"),

        /**
         * Multiple items can be selected. Selection is performed by simply clicking on the items to be selected.
         */
        MULTI("multi"),

        /**
         * Operating System (OS) style selection. This is the most comprehensive option and provides complex behaviours
         * such as ctrl/cmd clicking to select / deselect individual items, shift clicking to select ranges and an
         * unmodified click to select a single item.
         */
        OS("os"),

        /**
         * A hybrid between the {@link #OS} style and {@link #MULTI}, allowing easy multi-row selection without
         * immediate de-selection when clicking on a row.
         */
        MULTI_SHIFT("multi+shift");

        private final String style;

        SelectStyle(final String style) {
            this.style = style;
        }

        public String getStyle() {
            return style;
        }
    }
}
