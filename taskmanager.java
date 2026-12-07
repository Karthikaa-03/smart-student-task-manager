import javax.swing.*;
import java.awt.*;
import java.nio.file.*;
import java.io.IOException;

public class taskmanager extends JFrame {

    DefaultListModel<String> model = new DefaultListModel<>();
    JList<String> list = new JList<>(model);

    JLabel totalLabel = new JLabel();
    JLabel pendingLabel = new JLabel();
    JLabel completedLabel = new JLabel();

    String fileName = "tasks.txt";

    Color purple = new Color(91, 60, 190);
    Color background = new Color(245, 243, 255);

    taskmanager() {
        setTitle("Smart Student Task Manager");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(background);

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setBackground(purple);

        JLabel title = new JLabel("SMART STUDENT TASK MANAGER");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setHorizontalAlignment(JLabel.CENTER);

        JLabel subtitle = new JLabel("Organize Your Day, Achieve Your Goals");
        subtitle.setForeground(Color.WHITE);
        subtitle.setHorizontalAlignment(JLabel.CENTER);

        header.add(title);
        header.add(subtitle);

        JPanel dashboard = new JPanel(new GridLayout(1, 3, 15, 10));
        dashboard.setBackground(background);
        dashboard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        createCard(dashboard, totalLabel, "Total Tasks");
        createCard(dashboard, pendingLabel, "Pending Tasks");
        createCard(dashboard, completedLabel, "Completed Tasks");

        list.setFont(new Font("Arial", Font.PLAIN, 17));
        list.setFixedCellHeight(40);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setBackground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createTitledBorder("My Tasks"));

        JButton add = createButton("Add Task");
        JButton complete = createButton("Complete Task");
        JButton delete = createButton("Delete Task");

        JPanel buttons = new JPanel();
        buttons.setBackground(background);
        buttons.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        buttons.add(add);
        buttons.add(complete);
        buttons.add(delete);

        add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(background);
        center.add(dashboard, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        loadTasks();
        updateDashboard();

        add.addActionListener(e -> addTask());
        complete.addActionListener(e -> completeTask());
        delete.addActionListener(e -> deleteTask());

        setVisible(true);
    }

    void createCard(JPanel panel, JLabel label, String heading) {
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(purple, 2));

        JLabel title = new JLabel(heading);
        title.setHorizontalAlignment(JLabel.CENTER);

        label.setFont(new Font("Arial", Font.BOLD, 25));
        label.setForeground(purple);
        label.setHorizontalAlignment(JLabel.CENTER);

        card.add(title);
        card.add(label);
        panel.add(card);
    }

    JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(purple);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        return button;
    }

    void addTask() {
        String task = JOptionPane.showInputDialog(this, "Enter Your Task:");

        if (task != null && !task.trim().isEmpty()) {
            model.addElement("[PENDING] " + task.trim());
            saveTasks();
            updateDashboard();
        }
    }

    void completeTask() {
        int index = list.getSelectedIndex();

        if (index == -1) {
            JOptionPane.showMessageDialog(this, "Select a task!");
            return;
        }

        String task = model.getElementAt(index);

        if (task.startsWith("[PENDING]")) {
            model.set(index, task.replace("[PENDING]", "[COMPLETED]"));
            saveTasks();
            updateDashboard();
        }
    }

    void deleteTask() {
        int index = list.getSelectedIndex();

        if (index == -1) {
            JOptionPane.showMessageDialog(this, "Select a task!");
            return;
        }

        model.remove(index);
        saveTasks();
        updateDashboard();
    }

    void updateDashboard() {
        int pending = 0;
        int completed = 0;

        for (int i = 0; i < model.size(); i++) {
            if (model.getElementAt(i).startsWith("[PENDING]")) {
                pending++;
            } else {
                completed++;
            }
        }

        totalLabel.setText(String.valueOf(model.size()));
        pendingLabel.setText(String.valueOf(pending));
        completedLabel.setText(String.valueOf(completed));
    }

    void saveTasks() {
        try {
            java.util.ArrayList<String> tasks = new java.util.ArrayList<>();

            for (int i = 0; i < model.size(); i++) {
                tasks.add(model.getElementAt(i));
            }

            Files.write(Paths.get(fileName), tasks);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Save Error!");
        }
    }

    void loadTasks() {
        try {
            Path path = Paths.get(fileName);

            if (Files.exists(path)) {
                for (String task : Files.readAllLines(path)) {
                    model.addElement(task);
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Load Error!");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new taskmanager());
    }
}
