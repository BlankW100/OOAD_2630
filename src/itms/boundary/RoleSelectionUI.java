package itms.boundary;

import itms.entity.AcademicSupervisor;
import itms.entity.CompanySupervisor;
import itms.entity.Coordinator;
import itms.entity.DataStore;
import itms.entity.Student;
import itms.entity.User;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;

/**
 * &lt;&lt;boundary&gt;&gt; Entry screen (Role 1 owned, shared). Lists every sample
 * account for all four roles; selecting one opens that role's dashboard.
 * No password/authentication — per spec, selection is enough.
 */
public class RoleSelectionUI extends JFrame {

    private final DataStore store;

    public RoleSelectionUI(DataStore store) {
        this.store = store;

        setTitle("ITMS — Role Selection");
        setSize(520, 460);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel title = new JLabel("Industrial Training Management System");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        title.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        add(title, BorderLayout.NORTH);

        DefaultListModel<User> model = new DefaultListModel<>();
        for (User u : store.getAllUsers()) {
            model.addElement(u);
        }
        JList<User> userList = new JList<>(model);
        userList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userList.setCellRenderer(new UserCellRenderer());
        userList.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        add(new JScrollPane(userList), BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout());
        JLabel hint = new JLabel("Select a sample account, then open the dashboard.");
        hint.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        south.add(hint, BorderLayout.WEST);
        JButton open = new JButton("Open Dashboard");
        open.addActionListener(e -> openDashboard(userList.getSelectedValue()));
        userList.addListSelectionListener(e -> {
            // double-ish UX: allow Enter / default button behaviour
        });
        south.add(open, BorderLayout.EAST);
        south.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 8));
        add(south, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(open);
    }

    /** Opens the matching dashboard using polymorphic dispatch on the account type. */
    private void openDashboard(User user) {
        if (user == null) {
            JOptionPane.showMessageDialog(this, "Please select an account first.",
                    "No selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFrame dashboard;
        if (user instanceof Student student) {
            dashboard = new StudentUI(store, student);
        } else if (user instanceof Coordinator coordinator) {
            dashboard = new CoordinatorUI(store, coordinator);
        } else if (user instanceof AcademicSupervisor supervisor) {
            dashboard = new AcademicSupervisorUI(store, supervisor);
        } else if (user instanceof CompanySupervisor supervisor) {
            dashboard = new CompanySupervisorUI(store, supervisor);
        } else {
            JOptionPane.showMessageDialog(this, "Unknown role.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        dispose();
        dashboard.setVisible(true);
    }

    /** Renders each account as "Role — Name (id)". */
    private static class UserCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof User u) {
                setText("[" + u.getRole() + "]  " + u.getName() + "  (" + u.getUserId() + ")");
            }
            return this;
        }
    }
}
