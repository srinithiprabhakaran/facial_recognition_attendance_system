package ui;

import storage.DatabaseManager;
import storage.PendingAttendance;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Simple admin panel to review pending attendances and approve or reject them.
 */
public class AdminPanel extends JFrame {

    private final DatabaseManager db = DatabaseManager.getInstance();
    private final DefaultListModel<PendingAttendance> listModel = new DefaultListModel<>();
    private final JList<PendingAttendance> pendingList = new JList<>(listModel);
    private final JLabel imgLabel = new JLabel();
    private final JLabel infoLabel = new JLabel();

    public AdminPanel() {
        super("Admin - Pending Attendances");
        setSize(800, 480);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8,8));

        pendingList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        pendingList.setCellRenderer((list, value, index, isSelected, cellHasFocus) -> {
            String text = String.format("[%d] %s - conf=%.2f - %s", value.getId(), value.getName(), value.getConfidence() == null ? -1.0 : value.getConfidence(), value.getTimestamp());
            JLabel lbl = new JLabel(text);
            if (isSelected) lbl.setOpaque(true);
            return lbl;
        });

        pendingList.addListSelectionListener(e -> {
            PendingAttendance sel = pendingList.getSelectedValue();
            showDetails(sel);
        });

        JScrollPane listScroll = new JScrollPane(pendingList);
        listScroll.setPreferredSize(new Dimension(360, 400));

        JPanel right = new JPanel(new BorderLayout(6,6));
        imgLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imgLabel.setPreferredSize(new Dimension(360, 320));
        right.add(imgLabel, BorderLayout.CENTER);
        right.add(infoLabel, BorderLayout.SOUTH);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton approveBtn = new JButton("Approve");
        JButton rejectBtn = new JButton("Reject");
        JButton refreshBtn = new JButton("Refresh");
        bottom.add(refreshBtn);
        bottom.add(rejectBtn);
        bottom.add(approveBtn);

        add(listScroll, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        approveBtn.addActionListener(e -> approveSelected());
        rejectBtn.addActionListener(e -> rejectSelected());
        refreshBtn.addActionListener(e -> loadPending());

        // load pending items
        loadPending();
    }

    // No automatic approvals — admin must review pending entries

    private void loadPending() {
        listModel.clear();
        List<PendingAttendance> items = db.getPendingAttendances();
        for (PendingAttendance p : items) listModel.addElement(p);
        if (!listModel.isEmpty()) pendingList.setSelectedIndex(0);
        else showDetails(null);
    }

    private void showDetails(PendingAttendance p) {
        if (p == null) {
            imgLabel.setIcon(null);
            infoLabel.setText("No pending attendance selected");
            return;
        }
        // show image if available
        if (p.getFaceImage() != null) {
            try {
                BufferedImage img = ImageIO.read(new ByteArrayInputStream(p.getFaceImage()));
                if (img != null) {
                    Image scaled = img.getScaledInstance(imgLabel.getPreferredSize().width, imgLabel.getPreferredSize().height, Image.SCALE_SMOOTH);
                    imgLabel.setIcon(new ImageIcon(scaled));
                } else imgLabel.setIcon(null);
            } catch (Exception ex) {
                imgLabel.setIcon(null);
            }
        } else imgLabel.setIcon(null);

        String ts = p.getTimestamp() != null ? p.getTimestamp().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "-";
        String info = String.format("ID: %d | User: %s (%s) | Confidence: %.2f | Time: %s | Status: %s",
                p.getId(), p.getName(), p.getUserId(), p.getConfidence() == null ? -1.0 : p.getConfidence(), ts, p.getStatus());
        infoLabel.setText(info);
    }

    private void approveSelected() {
        PendingAttendance sel = pendingList.getSelectedValue();
        if (sel == null) return;
        if (db.approveAttendance(sel.getId())) {
            JOptionPane.showMessageDialog(this, "Approved attendance id=" + sel.getId());
            loadPending();
        } else JOptionPane.showMessageDialog(this, "Failed to approve attendance id=" + sel.getId());
    }

    private void rejectSelected() {
        PendingAttendance sel = pendingList.getSelectedValue();
        if (sel == null) return;
        if (db.rejectAttendance(sel.getId())) {
            JOptionPane.showMessageDialog(this, "Rejected attendance id=" + sel.getId());
            loadPending();
        } else JOptionPane.showMessageDialog(this, "Failed to reject attendance id=" + sel.getId());
    }

}
