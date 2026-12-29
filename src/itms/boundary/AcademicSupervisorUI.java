package itms.boundary;

import itms.control.ReportController;
import itms.control.Result;
import itms.entity.AcademicSupervisor;
import itms.entity.CompanySupervisor;
import itms.entity.DataStore;
import itms.entity.Opportunity;
import itms.entity.Placement;
import itms.entity.ReportStatus;
import itms.entity.Student;
import itms.entity.WeeklyReport;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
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
    private DefaultTableModel reportModel;
    private JComboBox<String> companySupervisorBox;

    public AcademicSupervisorUI(DataStore store, AcademicSupervisor supervisor) {
        this.store = store;
        this.supervisor = supervisor;
        this.controller = new ReportController(store);

        setTitle("ITMS — Academic Supervisor Dashboard: " + supervisor.getName());
        setSize(880, 560);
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
                new String[]{"Placement", "Student", "Opportunity", "Company Supervisor"});
        JTable placementTable = new JTable(placementModel);
        placementTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel left = new JPanel(new BorderLayout());
        left.setBorder(BorderFactory.createTitledBorder("My placements"));
        left.add(new JScrollPane(placementTable), BorderLayout.CENTER);
        left.add(buildRecordSupervisorPanel(placementTable), BorderLayout.SOUTH);

        // Right: reports of the selected placement + review controls.
        reportModel = new StudentUI.ReadOnlyTableModel(
                new String[]{"Report", "Week", "Status", "Summary", "Feedback"});
        JTable reportTable = new JTable(reportModel);
        reportTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel right = new JPanel(new BorderLayout());
        right.setBorder(BorderFactory.createTitledBorder("Weekly reports"));
        right.add(new JScrollPane(reportTable), BorderLayout.CENTER);
        right.add(buildReviewPanel(reportTable), BorderLayout.SOUTH);

        placementTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                refreshReports(selectedPlacementId(placementTable));
            }
        });

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setDividerLocation(380);
        return split;
    }

    private JPanel buildRecordSupervisorPanel(JTable placementTable) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Record company supervisor"));
        companySupervisorBox = new JComboBox<>();
        for (CompanySupervisor c : controller.getCompanySupervisors()) {
            companySupervisorBox.addItem(c.getUserId() + " - " + c.getName());
        }
        panel.add(companySupervisorBox);
        JButton record = new JButton("Record for Selected Placement");
        record.addActionListener(e -> {
            String placementId = selectedPlacementId(placementTable);
            if (placementId == null) {
                showInfo("Select a placement first.");
                return;
            }
            String supervisorId = extractId((String) companySupervisorBox.getSelectedItem());
            showResult(controller.recordCompanySupervisor(placementId, supervisorId));
            refreshPlacements();
        });
        panel.add(record);
        return panel;
    }

    private JPanel buildReviewPanel(JTable reportTable) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Review selected report"));
        JTextField feedback = new JTextField(22);
        panel.add(new JLabel("Feedback:"));
        panel.add(feedback);
        JButton reviewed = new JButton("Mark Reviewed");
        reviewed.addActionListener(e -> review(reportTable, ReportStatus.REVIEWED, feedback));
        JButton revision = new JButton("Request Revision");
        revision.addActionListener(e -> review(reportTable, ReportStatus.REVISION_REQUIRED, feedback));
        panel.add(reviewed);
        panel.add(revision);
        return panel;
    }

    private void review(JTable reportTable, ReportStatus status, JTextField feedback) {
        int row = reportTable.getSelectedRow();
        if (row < 0) {
            showInfo("Select a report first.");
            return;
        }
        String reportId = (String) reportModel.getValueAt(row, 0);
        Result result = controller.reviewReport(reportId, status, feedback.getText());
        showResult(result);
        if (result.isSuccess()) {
            feedback.setText("");
        }
        // keep same placement selected
        refreshReportsForCurrent(reportTable);
    }

    // ---- Refresh -----------------------------------------------------------

    private void refreshPlacements() {
        placementModel.setRowCount(0);
        for (Placement p : controller.getSupervisedPlacements(supervisor.getUserId())) {
            Student s = store.findStudent(p.getStudentId());
            Opportunity o = store.findOpportunity(p.getOpportunityId());
            CompanySupervisor cs = store.findCompanySupervisor(p.getCompanySupervisorId());
            placementModel.addRow(new Object[]{p.getPlacementId(),
                    s == null ? p.getStudentId() : s.getName(),
                    o == null ? p.getOpportunityId() : o.getPosition(),
                    cs == null ? "— none —" : cs.getName()});
        }
    }

    private void refreshReports(String placementId) {
        reportModel.setRowCount(0);
        if (placementId == null) {
            return;
        }
        for (WeeklyReport r : controller.getReports(placementId)) {
            reportModel.addRow(new Object[]{r.getReportId(), r.getWeekNumber(),
                    r.getStatus().getLabel(), r.getActivitySummary(), r.getFeedback()});
        }
    }

    private String currentPlacementId;

    private void refreshReportsForCurrent(JTable reportTable) {
        refreshReports(currentPlacementId);
    }

    private String selectedPlacementId(JTable placementTable) {
        int row = placementTable.getSelectedRow();
        if (row < 0) {
            return null;
        }
        currentPlacementId = (String) placementModel.getValueAt(row, 0);
        return currentPlacementId;
    }

    // ---- Helpers -----------------------------------------------------------

    private static String extractId(String comboItem) {
        if (comboItem == null) {
            return null;
        }
        int dash = comboItem.indexOf(" - ");
        return dash < 0 ? comboItem : comboItem.substring(0, dash);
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
