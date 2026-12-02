package redactedrice.ptcgr.randomizer.gui.presets;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.File;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import redactedrice.ptcgr.randomizer.gui.common.SortableTableHelpers;
import redactedrice.ptcgr.randomizer.gui.presets.model.PresetsTableModel;

/** Preset configurations to load and apply in one step. */
public class PresetsPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final int SECTION_SCROLL_WIDTH = 1000;
    private static final int SECTION_SCROLL_HEIGHT = 360;

    private final File presetsDir;
    private final PresetsTableModel presetsModel;

    public PresetsPanel(File presetsDir) {
        this.presetsDir = presetsDir;
        presetsModel = new PresetsTableModel();
        createUi();
        refreshFromDisk();
    }

    public void refreshFromDisk() {
        presetsModel.setRows(PresetsDirectory.scan(presetsDir));
    }

    private void createUi() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JTable table = createPresetsTable();
        JPanel section = createSection("Presets", table);
        add(section, BorderLayout.CENTER);

        JButton applyButton = new JButton("Apply");
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonRow.add(applyButton);
        add(buttonRow, BorderLayout.SOUTH);
    }

    private JTable createPresetsTable() {
        JTable table = new JTable(presetsModel);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        table.setRowHeight(24);
        SortableTableHelpers.resizeColumnsFromHeaders(table, false);
        SortableTableHelpers.configureRowSorter(table, 0);
        return table;
    }

    private static JPanel createSection(String title, JTable table) {
        JPanel section = new JPanel(new GridBagLayout());
        section.setBorder(BorderFactory.createTitledBorder(title));

        GridBagConstraints tableConstraints = new GridBagConstraints();
        tableConstraints.gridx = 0;
        tableConstraints.gridy = 0;
        tableConstraints.weightx = 1;
        tableConstraints.weighty = 1;
        tableConstraints.fill = GridBagConstraints.BOTH;
        tableConstraints.insets = new Insets(0, 4, 4, 4);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(SECTION_SCROLL_WIDTH, SECTION_SCROLL_HEIGHT));
        section.add(scrollPane, tableConstraints);
        return section;
    }
}