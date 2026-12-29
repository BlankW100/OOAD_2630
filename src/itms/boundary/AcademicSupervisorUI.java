package itms.boundary;

import itms.control.ReportController;
import itms.control.Result;
import itms.entity.AcademicSupervisor;
import itms.entity.Company;
import itms.entity.CompanySupervisor;
import itms.entity.DataStore;
import itms.entity.Opportunity;
import itms.entity.Placement;
import itms.entity.ReportStatus;
import itms.entity.Student;
import itms.entity.WeeklyReport;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/**
 * &lt;&lt;boundary&gt;&gt; Academic supervisor dashboard (Role 3). Shows only the
 * placements assigned to this supervisor, their weekly reports, and controls
 * to review reports and record the company supervisor.
 */
public class AcademicSupervisorUI extends JFrame {

    private final DataStore store;
    private final AcademicSupervisor supervisor;
    private final ReportController controller;

    private DefaultTableModel placementModel;
    private JTable placementTable;
    private DefaultTableModel reportModel;

    public AcademicSupervisorUI(DataStore store, AcademicSupervisor supervisor) {
        this.store = store;
        this.supervisor = supervisor;
        this.controller = new ReportController(store);

        setTitle("ITMS — Academic Supervisor Dashboard: " + supervisor.getName());
        setSize(1200, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);

        refreshPlacements();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        header.add(new JLabel("<html><b>" + supervisor.getName() + "</b> &nbsp; ("
                + supervisor.getDepartment() + ")</html>"), BorderLayout.WEST);
        JButton back = new JButton("Back to Role Selection");
        back.addActionListener(e -> {
            dispose();
            new RoleSelectionUI(store).setVisible(true);
        });
        header.add(back, BorderLayout.EAST);
        return header;
    }

    private JSplitPane buildBody() {
        // Left: placements assigned to this supervisor.
        placementModel = new StudentUI.ReadOnlyTableModel(
                new String[]{"Placement", "Student", "Company", "Opportunity",
                        "Company Supervisor", "Pending Reports"});
        placementTable = new JTable(placementModel);
        placementTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel left = new JPanel(new BorderLayout());
        left.setBorder(BorderFactory.createTitledBorder("My placements"));
        left.add(new JScrollPane(placementTable), BorderLayout.CENTER);
        left.add(buildRecordSupervisorPanel(), BorderLayout.SOUTH);

        // Right: reports of the selected placement + review controls.
        reportModel = new StudentUI.ReadOnlyTableModel(
                new String[]{"Report", "Week", "Status", "Summary", "Feedback"});
        JTable reportTable = new JTable(reportModel);
        reportTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel right = new JPanel(new BorderLayout());
        right.setBorder(BorderFactory.createTitledBorder("Weekly reports"));
        JPanel reports = new JPanel(new BorderLayout());
        reports.add(new JScrollPane(reportTable), BorderLayout.CENTER);
        reports.add(StudentUI.buildReportDetail(reportTable), BorderLayout.SOUTH);
        right.add(reports, BorderLayout.CENTER);
        right.add(buildReviewPanel(reportTable), BorderLayout.SOUTH);

        placementTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                refreshReports(selectedPlacementId());
            }
        });

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setDividerLocation(600);
        return split;
    }

    private JPanel buildRecordSupervisorPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setBorder(BorderFactory.createTitledBorder(
                "Record company supervisor (an existing account is reused if the email matches)"));
        JTextField name = new JTextField(14);
        JTextField email = new JTextField(18);
        JPanel fields = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fields.add(new JLabel("Name:")); fields.add(name);
        fields.add(new JLabel("Email:")); fields.add(email);
        panel.add(fields);
        JButton record = new JButton("Record for Selected Placement");
        record.addActionListener(e -> {
            String placementId = selectedPlacementId();
            if (placementId == null) {
                showInfo("Select a placement first.");
                return;
            }
            Result result = controller.recordCompanySupervisor(supervisor.getUserId(),
                    placementId, name.getText(), email.getText());
            showResult(result);
            if (result.isSuccess()) {
                name.setText("");
                email.setText("");
            }
            refreshPlacements();
        });
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(record);
        panel.add(actions);
        return panel;
    }

    private JPanel buildReviewPanel(JTable reportTable) {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setBorder(BorderFactory.createTitledBorder("Review selected report"));
        JTextField feedback = new JTextField(34);
        JPanel fields = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fields.add(new JLabel("Feedback:"));
        fields.add(feedback);
        panel.add(fields);
        JButton reviewed = new JButton("Mark Reviewed");
        reviewed.addActionListener(e -> review(reportTable, ReportStatus.REVIEWED, feedback));
        JButton revision = new JButton("Request Revision");
        revision.addActionListener(e -> review(reportTable, ReportStatus.REVISION_REQUIRED, feedback));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(reviewed);
        actions.add(revision);
        JButton pending = new JButton("Mark Pending");
        pending.addActionListener(e -> review(reportTable, ReportStatus.PENDING, feedback));
        actions.add(pending);
        panel.add(actions);
        return panel;
    }

    private void review(JTable reportTable, ReportStatus status, JTextField feedback) {
        int row = reportTable.getSelectedRow();
        if (row < 0) {
            showInfo("Select a report first.");
            return;
        }
        String reportId = (String) reportModel.getValueAt(row, 0);
        Result result = controller.reviewReport(supervisor.getUserId(), reportId,
                status, feedback.getText());
        showResult(result);
        if (result.isSuccess()) {
            feedback.setText("");
        }
        refreshPlacements(); // pending count changes; keeps the same placement selected
        for (int i = 0; i < reportModel.getRowCount(); i++) {
            if (reportId.equals(reportModel.getValueAt(i, 0))) {
                reportTable.setRowSelectionInterval(i, i);
            }
        }
    }

    // ---- Refresh -----------------------------------------------------------

    private void refreshPlacements() {
        String selected = selectedPlacementId();
        placementModel.setRowCount(0);
        for (Placement p : controller.getSupervisedPlacements(supervisor.getUserId())) {
            Student s = store.findStudent(p.getStudentId());
            Opportunity o = store.findOpportunity(p.getOpportunityId());
            Company c = store.findCompany(p.getCompanyId());
            CompanySupervisor cs = store.findCompanySupervisor(p.getCompanySupervisorId());
            placementModel.addRow(new Object[]{p.getPlacementId(),
                    s == null ? p.getStudentId() : s.getName(),
                    c == null ? p.getCompanyId() : c.getName(),
                    o == null ? p.getOpportunityId() : o.getPosition(),
                    cs == null ? "Not assigned" : cs.getName(),
                    controller.countPendingReports(supervisor.getUserId(), p.getPlacementId())});
            if (p.getPlacementId().equals(selected)) {
                int row = placementModel.getRowCount() - 1;
                placementTable.setRowSelectionInterval(row, row);
            }
        }
    }

    private void refreshReports(String placementId) {
        reportModel.setRowCount(0);
        if (placementId == null) {
            return;
        }
        for (WeeklyReport r : controller.getReports(supervisor.getUserId(), placementId)) {
            reportModel.addRow(new Object[]{r.getReportId(), r.getWeekNumber(),
                    r.getStatus().getLabel(), r.getActivitySummary(), r.getFeedback()});
        }
    }

    private String selectedPlacementId() {
        int row = placementTable.getSelectedRow();
        return row < 0 ? null : (String) placementModel.getValueAt(row, 0);
    }

    // ---- Helpers -----------------------------------------------------------

    private void showResult(Result result) {
        JOptionPane.showMessageDialog(this, result.getMessage(),
                result.isSuccess() ? "Success" : "Not allowed",
                result.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Notice", JOptionPane.INFORMATION_MESSAGE);
    }
}
