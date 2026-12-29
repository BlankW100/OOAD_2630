package itms;

import itms.boundary.RoleSelectionUI;
import itms.entity.DataStore;

import javax.swing.SwingUtilities;

/**
 * Entry point. Loads sample data into a shared {@link DataStore} and launches
 * the {@link RoleSelectionUI} on the Swing Event Dispatch Thread.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        DataStore store = new DataStore();
        store.seedSampleData();
        SwingUtilities.invokeLater(() -> new RoleSelectionUI(store).setVisible(true));
    }
}
