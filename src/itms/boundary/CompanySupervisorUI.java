package itms.boundary;

import itms.control.EvaluationController;
import itms.control.Result;
import itms.entity.CompanySupervisor;
import itms.entity.DataStore;
import itms.entity.FinalEvaluation;
import itms.entity.Opportunity;
import itms.entity.Placement;
import itms.entity.Student;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;

/**
 * &lt;&lt;boundary&gt;&gt; Company supervisor dashboard (Role 4). Lists the interns
 * assigned to this supervisor and provides the one-time final evaluation form.
 */
public class CompanySupervisorUI extends JFrame {

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final DataStore store;
    private final CompanySupervisor supervisor;
    private final EvaluationController controller;

    private DefaultTableModel placementModel;
    private JTable placementTable;

    private JSpinner workSpinner;
    private JSpinner professionalismSpinner;
    private JSpinner communicationSpinner;
    private JTextField commentField;
    private JLabel evaluationLabel;

    public CompanySupervisorUI(DataStore store, CompanySupervisor supervisor) {
        this.store = store;
        this.supervisor = supervisor;
        this.controller = new EvaluationController(store);

        setTitle("ITMS — Company Supervisor Dashboard: " + supervisor.getName());
        setSize(820, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);

        refreshPlacements();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        header.add(new JLabel("<html><b>" + supervisor.getName()
                + "</b> &nbsp; (Company Supervisor, " + supervisor.getCompanyId() + ")</html>"),
                BorderLayout.WEST);
        JButton back = new JButton("Back to Role Selection");
        back.addActionListener(e -> {
            dispose();
            new RoleSelectionUI(store).setVisible(true);
        });
        header.add(back, BorderLayout.EAST);
        return header;
    }

    private JPanel buildBody() {
        JPanel panel = new JPanel(new BorderLayout());

        placementModel = new StudentUI.ReadOnlyTableModel(
                new String[]{"Placement", "Student", "Position", "Evaluated?"});
        placementTable = new JTable(placementModel);
        placementTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        placementTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showExistingEvaluation();
            }
        });
        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createTitledBorder("My assigned interns"));
        top.add(new JScrollPane(placementTable), BorderLayout.CENTER);
        panel.add(top, BorderLayout.CENTER);

        panel.add(buildEvaluationPanel(), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildEvaluationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Final evaluation (scores 1–5)"));

        JPanel form = new JPanel(new GridLayout(2, 4, 8, 4));
        workSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 5, 1));
        professionalismSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 5, 1));
        communicationSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 5, 1));
        commentField = new JTextField(20);
        form.add(new JLabel("Work Performance:")); form.add(workSpinner);
        form.add(new JLabel("Professionalism:")); form.add(professionalismSpinner);
        form.add(new JLabel("Communication:")); form.add(communicationSpinner);
        form.add(new JLabel("Comment:")); form.add(commentField);
        panel.add(form, BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout());
        evaluationLabel = new JLabel(" ");
        evaluationLabel.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        south.add(evaluationLabel, BorderLayout.CENTER);
        JButton submit = new JButton("Submit Final Evaluation");
        submit.addActionListener(e -> submitEvaluation());
        south.add(submit, BorderLayout.EAST);
        panel.add(south, BorderLayout.SOUTH);
        return panel;
    }

    // ---- Actions -----------------------------------------------------------

    private void submitEvaluation() {
        String placementId = selectedPlacementId();
        if (placementId == null) {
            showInfo("Select an assigned intern first.");
            return;
        }
        Result result = controller.submitEvaluation(
                supervisor.getUserId(), placementId,
                (Integer) workSpinner.getValue(),
                (Integer) professionalismSpinner.getValue(),
                (Integer) communicationSpinner.getValue(),
                commentField.getText());
        showResult(result);
        if (result.isSuccess()) {
            commentField.setText("");
        }
        refreshPlacements();
        showExistingEvaluation();
    }

    private void showExistingEvaluation() {
        String placementId = selectedPlacementId();
        if (placementId == null) {
            evaluationLabel.setText(" ");
            return;
        }
        FinalEvaluation eval = controller.getEvaluation(placementId);
        if (eval == null) {
            evaluationLabel.setText("No evaluation yet for this placement.");
        } else {
            evaluationLabel.setText("<html>Submitted " + eval.getSubmittedAt().format(TS)
                    + " — Work " + eval.getWorkPerformance()
                    + ", Professionalism " + eval.getProfessionalism()
                    + ", Communication " + eval.getCommunication()
                    + " (avg " + String.format("%.1f", eval.getAverageScore()) + ")<br>Comment: "
                    + eval.getComment() + "</html>");
        }
    }

    // ---- Refresh -----------------------------------------------------------

    private void refreshPlacements() {
        placementModel.setRowCount(0);
        for (Placement p : controller.getAssignedPlacements(supervisor.getUserId())) {
            Student s = store.findStudent(p.getStudentId());
            Opportunity o = store.findOpportunity(p.getOpportunityId());
            placementModel.addRow(new Object[]{p.getPlacementId(),
                    s == null ? p.getStudentId() : s.getName(),
                    o == null ? p.getOpportunityId() : o.getPosition(),
                    controller.hasEvaluation(p.getPlacementId()) ? "Yes" : "No"});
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
