package itms.boundary;

import itms.control.ApplicationController;
import itms.control.Result;
import itms.entity.Application;
import itms.entity.Company;
import itms.entity.DataStore;
import itms.entity.Opportunity;
import itms.entity.Placement;
import itms.entity.Student;
import itms.entity.WeeklyReport;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

/**
 * &lt;&lt;boundary&gt;&gt; Student dashboard (Role 1). Pure UI: it only reads/writes
 * through {@link ApplicationController} and never contains business rules.
 */
public class StudentUI extends JFrame {

    private final DataStore store;
    private final Student student;
    private final ApplicationController controller;

    private DefaultTableModel opportunityModel;
    private DefaultTableModel applicationModel;
    private DefaultTableModel reportModel;

    public StudentUI(DataStore store, Student student) {
        this.store = store;
        this.student = student;
        this.controller = new ApplicationController(store);

        setTitle("ITMS — Student Dashboard: " + student.getName());
        setSize(760, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        add(buildHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Browse & Apply", buildBrowseTab());
        tabs.addTab("My Applications", buildApplicationsTab());
        tabs.addTab("Weekly Reports", buildReportsTab());
        add(tabs, BorderLayout.CENTER);

        refreshOpportunities();
        refreshApplications();
        refreshReports();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        header.add(new JLabel("<html><b>" + student.getName() + "</b> &nbsp; ("
                + student.getStudentId() + ", " + student.getProgramme() + ")</html>"),
                BorderLayout.WEST);
        JButton back = new JButton("Back to Role Selection");
        back.addActionListener(e -> {
            dispose();
            new RoleSelectionUI(store).setVisible(true);
        });
        header.add(back, BorderLayout.EAST);
        return header;
    }

    // ---- Tab 1: browse & apply --------------------------------------------

    private JPanel buildBrowseTab() {
        JPanel panel = new JPanel(new BorderLayout());
        opportunityModel = new ReadOnlyTableModel(
                new String[]{"Opportunity ID", "Company", "Position", "Capacity", "Remaining"});
        JTable table = new JTable(opportunityModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton apply = new JButton("Apply to Selected Opportunity");
        apply.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                showError("Please select an opportunity first.");
                return;
            }
            String opportunityId = (String) opportunityModel.getValueAt(row, 0);
            Result result = controller.apply(student.getStudentId(), opportunityId);
            showResult(result);
            refreshOpportunities();
            refreshApplications();
        });
        actions.add(apply);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshOpportunities() {
        opportunityModel.setRowCount(0);
        for (Opportunity o : controller.getAvailableOpportunities()) {
            Company company = store.findCompany(o.getCompanyId());
            opportunityModel.addRow(new Object[]{
                    o.getOpportunityId(),
                    company == null ? o.getCompanyId() : company.getName(),
                    o.getPosition(),
                    o.getCapacity(),
                    store.remainingSlots(o)
            });
        }
    }

    // ---- Tab 2: my applications -------------------------------------------

    private JPanel buildApplicationsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        applicationModel = new ReadOnlyTableModel(
                new String[]{"Application ID", "Company", "Position", "Status"});
        panel.add(new JScrollPane(new JTable(applicationModel)), BorderLayout.CENTER);
        return panel;
    }

    private void refreshApplications() {
        applicationModel.setRowCount(0);
        for (Application a : controller.getApplicationsForStudent(student.getStudentId())) {
            Opportunity o = store.findOpportunity(a.getOpportunityId());
            Company c = o == null ? null : store.findCompany(o.getCompanyId());
            applicationModel.addRow(new Object[]{
                    a.getApplicationId(),
                    c == null ? "-" : c.getName(),
                    o == null ? a.getOpportunityId() : o.getPosition(),
                    a.getStatus().getLabel()
            });
        }
    }

    // ---- Tab 3: weekly reports --------------------------------------------

    private JPanel buildReportsTab() {
        JPanel panel = new JPanel(new BorderLayout());

        reportModel = new ReadOnlyTableModel(
                new String[]{"Report ID", "Week", "Status", "Summary", "Feedback"});
        JTable table = new JTable(reportModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel reports = new JPanel(new BorderLayout());
        reports.add(new JScrollPane(table), BorderLayout.CENTER);
        reports.add(buildReportDetail(table), BorderLayout.SOUTH);
        panel.add(reports, BorderLayout.CENTER);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setBorder(BorderFactory.createTitledBorder("Submit / resubmit a weekly report"));
        form.add(new JLabel("Week:"));
        JSpinner weekSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 52, 1));
        form.add(weekSpinner);
        form.add(new JLabel("Summary:"));
        JTextArea summary = new JTextArea(2, 30);
        form.add(new JScrollPane(summary));
        JButton submit = new JButton("Submit Report");
        submit.addActionListener(e -> {
            int week = (Integer) weekSpinner.getValue();
            Result result = controller.submitReport(student.getStudentId(), week, summary.getText());
            showResult(result);
            if (result.isSuccess()) {
                summary.setText("");
            }
            refreshReports();
        });
        form.add(submit);
        panel.add(form, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Read-only area showing the full summary and feedback of the row selected
     * in a report table (columns: report, week, status, summary, feedback).
     * Shared with {@link AcademicSupervisorUI}.
     */
    static JScrollPane buildReportDetail(JTable reportTable) {
        JTextArea detail = new JTextArea(6, 20);
        detail.setEditable(false);
        detail.setLineWrap(true);
        detail.setWrapStyleWord(true);
        reportTable.getSelectionModel().addListSelectionListener(e -> {
            int row = reportTable.getSelectedRow();
            if (row < 0 || row >= reportTable.getRowCount()) {
                detail.setText("");
                return;
            }
            detail.setText("Summary:\n" + reportTable.getValueAt(row, 3)
                    + "\n\nFeedback:\n" + reportTable.getValueAt(row, 4));
            detail.setCaretPosition(0);
        });
        JScrollPane scroll = new JScrollPane(detail);
        scroll.setBorder(BorderFactory.createTitledBorder("Selected report"));
        return scroll;
    }

    private void refreshReports() {
        reportModel.setRowCount(0);
        Placement placement = controller.getApprovedPlacement(student.getStudentId());
        if (placement == null) {
            return;
        }
        List<WeeklyReport> reports = controller.getReports(placement.getPlacementId());
        for (WeeklyReport r : reports) {
            reportModel.addRow(new Object[]{
                    r.getReportId(), r.getWeekNumber(), r.getStatus().getLabel(),
                    r.getActivitySummary(), r.getFeedback()
            });
        }
    }

    // ---- Shared UI helpers -------------------------------------------------

    private void showResult(Result result) {
        JOptionPane.showMessageDialog(this, result.getMessage(),
                result.isSuccess() ? "Success" : "Not allowed",
                result.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Notice", JOptionPane.WARNING_MESSAGE);
    }

    /** Table model with all cells non-editable (display only). */
    static class ReadOnlyTableModel extends DefaultTableModel {
        ReadOnlyTableModel(String[] columns) {
            super(columns, 0);
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    }
}
