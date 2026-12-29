package itms.boundary;

import itms.control.PlacementController;
import itms.control.Result;
import itms.entity.AcademicSupervisor;
import itms.entity.Application;
import itms.entity.Company;
import itms.entity.Coordinator;
import itms.entity.DataStore;
import itms.entity.Opportunity;
import itms.entity.Placement;
import itms.entity.Student;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/**
 * &lt;&lt;boundary&gt;&gt; Coordinator dashboard (Role 2). Pure UI over
 * {@link PlacementController}.
 */
public class CoordinatorUI extends JFrame {

    private final DataStore store;
    private final Coordinator coordinator;
    private final PlacementController controller;

    private DefaultTableModel companyModel;
    private DefaultTableModel opportunityModel;
    private DefaultTableModel applicationModel;
    private DefaultTableModel placementModel;

    public CoordinatorUI(DataStore store, Coordinator coordinator) {
        this.store = store;
        this.coordinator = coordinator;
        this.controller = new PlacementController(store);

        setTitle("ITMS — Coordinator Dashboard: " + coordinator.getName());
        setSize(960, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        add(buildHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Companies", buildCompaniesTab());
        tabs.addTab("Opportunities", buildOpportunitiesTab());
        tabs.addTab("Applications", buildApplicationsTab());
        tabs.addTab("Assign Supervisor", buildAssignTab());
        tabs.addTab("Summary", buildSummaryTab());
        add(tabs, BorderLayout.CENTER);

        refreshAll();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        header.add(new JLabel("<html><b>" + coordinator.getName()
                + "</b> &nbsp; (Industrial Training Coordinator)</html>"), BorderLayout.WEST);
        JButton back = new JButton("Back to Role Selection");
        back.addActionListener(e -> {
            dispose();
            new RoleSelectionUI(store).setVisible(true);
        });
        header.add(back, BorderLayout.EAST);
        return header;
    }

    // ---- Companies ---------------------------------------------------------

    private JPanel buildCompaniesTab() {
        JPanel panel = new JPanel(new BorderLayout());
        companyModel = readOnly(new String[]{"ID", "Name", "Address", "Industry"});
        JTable table = new JTable(companyModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setBorder(BorderFactory.createTitledBorder(
                "Create a company, or select a row to edit it"));
        JTextField name = new JTextField(12);
        JTextField address = new JTextField(12);
        JTextField industry = new JTextField(10);
        form.add(new JLabel("Name:")); form.add(name);
        form.add(new JLabel("Address:")); form.add(address);
        form.add(new JLabel("Industry:")); form.add(industry);
        JButton create = new JButton("Create");
        create.addActionListener(e -> {
            Result result = controller.createCompany(name.getText(), address.getText(),
                    industry.getText());
            showResult(result);
            if (result.isSuccess()) {
                name.setText(""); address.setText(""); industry.setText("");
                refreshAll();
            }
        });
        JButton save = new JButton("Save Changes");
        save.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                showInfo("Select a company to edit first.");
                return;
            }
            Result result = controller.updateCompany((String) companyModel.getValueAt(row, 0),
                    name.getText(), address.getText(), industry.getText());
            showResult(result);
            if (result.isSuccess()) {
                name.setText(""); address.setText(""); industry.setText("");
                refreshAll();
            }
        });
        // Selecting a row loads it into the form for editing.
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                name.setText((String) companyModel.getValueAt(row, 1));
                address.setText((String) companyModel.getValueAt(row, 2));
                industry.setText((String) companyModel.getValueAt(row, 3));
            }
        });
        form.add(create);
        form.add(save);
        panel.add(form, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshCompanies() {
        companyModel.setRowCount(0);
        for (Company c : controller.getCompanies()) {
            companyModel.addRow(new Object[]{c.getCompanyId(), c.getName(), c.getAddress(), c.getIndustry()});
        }
    }

    // ---- Opportunities -----------------------------------------------------

    private JComboBox<String> opportunityCompanyBox;

    private JPanel buildOpportunitiesTab() {
        JPanel panel = new JPanel(new BorderLayout());
        opportunityModel = readOnly(new String[]{"ID", "Company", "Position", "Capacity", "Remaining"});
        JTable table = new JTable(opportunityModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setBorder(BorderFactory.createTitledBorder(
                "Create an opportunity, or select a row to edit it"));
        opportunityCompanyBox = new JComboBox<>();
        JTextField position = new JTextField(14);
        JSpinner capacity = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));
        form.add(new JLabel("Company:")); form.add(opportunityCompanyBox);
        form.add(new JLabel("Position:")); form.add(position);
        form.add(new JLabel("Capacity:")); form.add(capacity);
        JButton create = new JButton("Create");
        create.addActionListener(e -> {
            String companyId = extractId((String) opportunityCompanyBox.getSelectedItem());
            Result result = controller.createOpportunity(companyId, position.getText(),
                    (Integer) capacity.getValue());
            showResult(result);
            if (result.isSuccess()) {
                position.setText("");
                refreshAll();
            }
        });
        JButton save = new JButton("Save Changes");
        save.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                showInfo("Select an opportunity to edit first.");
                return;
            }
            Result result = controller.updateOpportunity(
                    (String) opportunityModel.getValueAt(row, 0),
                    extractId((String) opportunityCompanyBox.getSelectedItem()),
                    position.getText(), (Integer) capacity.getValue());
            showResult(result);
            if (result.isSuccess()) {
                position.setText("");
                refreshAll();
            }
        });
        // Selecting a row loads it into the form for editing.
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                Opportunity o = store.findOpportunity((String) opportunityModel.getValueAt(row, 0));
                Company c = store.findCompany(o.getCompanyId());
                opportunityCompanyBox.setSelectedItem(companyItem(c));
                position.setText(o.getPosition());
                capacity.setValue(o.getCapacity());
            }
        });
        form.add(create);
        form.add(save);
        panel.add(form, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshOpportunities() {
        opportunityModel.setRowCount(0);
        for (Opportunity o : controller.getOpportunities()) {
            Company c = store.findCompany(o.getCompanyId());
            opportunityModel.addRow(new Object[]{o.getOpportunityId(),
                    c == null ? o.getCompanyId() : c.getName(), o.getPosition(),
                    o.getCapacity(), store.remainingSlots(o)});
        }
        if (opportunityCompanyBox != null) {
            opportunityCompanyBox.removeAllItems();
            for (Company c : controller.getCompanies()) {
                opportunityCompanyBox.addItem(companyItem(c));
            }
        }
    }

    // ---- Applications (approve / reject) ----------------------------------

    private JPanel buildApplicationsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        applicationModel = readOnly(new String[]{"App ID", "Student", "Opportunity", "Status"});
        JTable table = new JTable(applicationModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton approve = new JButton("Approve Selected");
        approve.addActionListener(e -> actOnApplication(table, true));
        JButton reject = new JButton("Reject Selected");
        reject.addActionListener(e -> actOnApplication(table, false));
        actions.add(approve);
        actions.add(reject);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private void actOnApplication(JTable table, boolean approve) {
        int row = table.getSelectedRow();
        if (row < 0) {
            showInfo("Select an application first.");
            return;
        }
        String appId = (String) applicationModel.getValueAt(row, 0);
        Result result = approve ? controller.approveApplication(appId)
                : controller.rejectApplication(appId);
        showResult(result);
        refreshAll();
    }

    private void refreshApplications() {
        applicationModel.setRowCount(0);
        for (Application a : controller.getApplications()) {
            Student s = store.findStudent(a.getStudentId());
            Opportunity o = store.findOpportunity(a.getOpportunityId());
            applicationModel.addRow(new Object[]{a.getApplicationId(),
                    s == null ? a.getStudentId() : s.getName(),
                    o == null ? a.getOpportunityId() : o.getPosition(),
                    a.getStatus().getLabel()});
        }
    }

    // ---- Assign academic supervisor ---------------------------------------

    private JComboBox<String> placementBox;
    private JComboBox<String> supervisorBox;

    private JPanel buildAssignTab() {
        JPanel panel = new JPanel(new BorderLayout());
        placementModel = readOnly(new String[]{
                "Placement", "Student", "Opportunity", "Academic Supervisor", "Company Supervisor"});
        panel.add(new JScrollPane(new JTable(placementModel)), BorderLayout.CENTER);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setBorder(BorderFactory.createTitledBorder("Assign academic supervisor to a placement"));
        placementBox = new JComboBox<>();
        supervisorBox = new JComboBox<>();
        form.add(new JLabel("Placement:")); form.add(placementBox);
        form.add(new JLabel("Supervisor:")); form.add(supervisorBox);
        JButton assign = new JButton("Assign");
        assign.addActionListener(e -> {
            String placementId = extractId((String) placementBox.getSelectedItem());
            String supervisorId = extractId((String) supervisorBox.getSelectedItem());
            if (placementId == null || supervisorId == null) {
                showInfo("Select both a placement and a supervisor.");
                return;
            }
            showResult(controller.assignAcademicSupervisor(placementId, supervisorId));
            refreshPlacements();
        });
        form.add(assign);
        panel.add(form, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshPlacements() {
        placementModel.setRowCount(0);
        for (Placement p : controller.getPlacements()) {
            Student s = store.findStudent(p.getStudentId());
            Opportunity o = store.findOpportunity(p.getOpportunityId());
            AcademicSupervisor a = store.findAcademicSupervisor(p.getAcademicSupervisorId());
            placementModel.addRow(new Object[]{p.getPlacementId(),
                    s == null ? p.getStudentId() : s.getName(),
                    o == null ? p.getOpportunityId() : o.getPosition(),
                    a == null ? "— none —" : a.getName(),
                    p.hasCompanySupervisor() ? p.getCompanySupervisorId() : "— none —"});
        }
        if (placementBox != null) {
            placementBox.removeAllItems();
            for (Placement p : controller.getPlacements()) {
                Student s = store.findStudent(p.getStudentId());
                placementBox.addItem(p.getPlacementId() + " - "
                        + (s == null ? p.getStudentId() : s.getName()));
            }
            supervisorBox.removeAllItems();
            for (AcademicSupervisor a : controller.getAcademicSupervisors()) {
                supervisorBox.addItem(a.getUserId() + " - " + a.getName());
            }
        }
    }

    // ---- Summary dashboard -------------------------------------------------

    private JPanel summaryPanel;

    private JPanel buildSummaryTab() {
        summaryPanel = new JPanel(new GridLayout(0, 1, 4, 4));
        summaryPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        JButton refresh = new JButton("Refresh Summary");
        refresh.addActionListener(e -> refreshSummary());
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(summaryPanel, BorderLayout.CENTER);
        wrapper.add(refresh, BorderLayout.SOUTH);
        return wrapper;
    }

    private void refreshSummary() {
        PlacementController.Summary s = controller.buildSummary();
        summaryPanel.removeAll();
        summaryPanel.add(bold("Coordinator Summary Dashboard"));
        summaryPanel.add(new JLabel("Total applications: " + s.totalApplications
                + "  (Pending " + s.pending + ", Approved " + s.approved
                + ", Rejected " + s.rejected + ", Cancelled " + s.cancelled + ")"));
        summaryPanel.add(new JLabel("Approved placements: " + s.approvedPlacements));
        summaryPanel.add(new JLabel("Reviewed weekly reports: " + s.reviewedReports));
        summaryPanel.add(new JLabel("Submitted final evaluations: " + s.submittedEvaluations));
        summaryPanel.revalidate();
        summaryPanel.repaint();
    }

    // ---- Helpers -----------------------------------------------------------

    private void refreshAll() {
        refreshCompanies();
        refreshOpportunities();
        refreshApplications();
        refreshPlacements();
        refreshSummary();
    }

    private static JLabel bold(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(label.getFont().getStyle() | java.awt.Font.BOLD, 14f));
        return label;
    }

    private static String companyItem(Company company) {
        return company.getCompanyId() + " - " + company.getName();
    }

    /** Extracts the leading id from a "ID - label" combo item. */
    private static String extractId(String comboItem) {
        if (comboItem == null) {
            return null;
        }
        int dash = comboItem.indexOf(" - ");
        return dash < 0 ? comboItem : comboItem.substring(0, dash);
    }

    private static DefaultTableModel readOnly(String[] columns) {
        return new StudentUI.ReadOnlyTableModel(columns);
    }

    private void showResult(Result result) {
        JOptionPane.showMessageDialog(this, result.getMessage(),
                result.isSuccess() ? "Success" : "Not allowed",
                result.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Notice", JOptionPane.INFORMATION_MESSAGE);
    }
}
