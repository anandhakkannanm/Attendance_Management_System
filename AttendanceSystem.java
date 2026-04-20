import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

// ================= MAIN CLASS =================
public class AttendanceSystem extends JFrame {

    public AttendanceSystem() {
        setTitle("Attendance Management System");
        setSize(400, 300);
        setLayout(new GridLayout(4, 1, 10, 10));

        JButton addBtn = new JButton("Add Student");
        JButton markBtn = new JButton("Mark Attendance");
        JButton viewBtn = new JButton("View Attendance");
        JButton manageBtn = new JButton("Manage Student");

        add(addBtn);
        add(markBtn);
        add(viewBtn);
        add(manageBtn);

        addBtn.addActionListener(e -> new AddStudent());
        markBtn.addActionListener(e -> new MarkAttendance());
        viewBtn.addActionListener(e -> new ViewAttendance());
        manageBtn.addActionListener(e -> new ManageStudent());

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    public static void main(String[] args) {
        new AttendanceSystem();
    }
}

// ================= DATABASE =================
class DBConnection {

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/attendance_db",
                "root",
                "dbms"
            );
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}

// ================= ADD STUDENT =================
class AddStudent extends JFrame {
    JTextField id, name, dept;

    AddStudent() {
        setTitle("Add Student");
        setSize(300, 200);
        setLayout(new GridLayout(4, 2));

        id = new JTextField();
        name = new JTextField();
        dept = new JTextField();

        JButton save = new JButton("Save");

        add(new JLabel("ID"));
        add(id);
        add(new JLabel("Name"));
        add(name);
        add(new JLabel("Dept"));
        add(dept);
        add(new JLabel(""));
        add(save);

        save.addActionListener(e -> saveStudent());

        setVisible(true);
    }

    void saveStudent() {
        try {
            Connection con = DBConnection.getConnection();
            String sql = "INSERT INTO students VALUES (?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, Integer.parseInt(id.getText()));
            ps.setString(2, name.getText());
            ps.setString(3, dept.getText());

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Added!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}

// ================= MARK ATTENDANCE =================
class MarkAttendance extends JFrame {
    JTextField id;

    MarkAttendance() {
        setTitle("Mark Attendance");
        setSize(300, 150);
        setLayout(new GridLayout(3, 2));

        id = new JTextField();
        JButton present = new JButton("Present");
        JButton absent = new JButton("Absent");

        add(new JLabel("Student ID"));
        add(id);
        add(present);
        add(absent);

        present.addActionListener(e -> mark("Present"));
        absent.addActionListener(e -> mark("Absent"));

        setVisible(true);
    }

    void mark(String status) {
        try {
            Connection con = DBConnection.getConnection();
            String sql = "INSERT INTO attendance (student_id, date, status) VALUES (?, CURDATE(), ?)";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, Integer.parseInt(id.getText()));
            ps.setString(2, status);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Marked " + status);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}

// ================= VIEW ATTENDANCE =================
class ViewAttendance extends JFrame {

    ViewAttendance() {
        setTitle("View Attendance");
        setSize(500, 300);

        String[] col = {"ID", "Name", "Date", "Status"};
        Vector<Vector<String>> data = new Vector<>();

        try {
            Connection con = DBConnection.getConnection();
            String sql = "SELECT s.id, s.name, a.date, a.status FROM students s JOIN attendance a ON s.id=a.student_id";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(rs.getString(1));
                row.add(rs.getString(2));
                row.add(rs.getString(3));
                row.add(rs.getString(4));
                data.add(row);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        JTable table = new JTable(data, new Vector<>(java.util.List.of(col)));
        add(new JScrollPane(table));

        setVisible(true);
    }
}

// ================= MANAGE STUDENT =================
class ManageStudent extends JFrame {
    JTextField id, name, dept;

    ManageStudent() {
        setTitle("Manage Student");
        setSize(300, 250);
        setLayout(new GridLayout(5, 2));

        id = new JTextField();
        name = new JTextField();
        dept = new JTextField();

        JButton load = new JButton("Load");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");

        add(new JLabel("ID"));
        add(id);
        add(load);
        add(new JLabel(""));
        add(new JLabel("Name"));
        add(name);
        add(new JLabel("Dept"));
        add(dept);
        add(update);
        add(delete);

        load.addActionListener(e -> load());
        update.addActionListener(e -> update());
        delete.addActionListener(e -> delete());

        setVisible(true);
    }

    void load() {
        try {
            Connection con = DBConnection.getConnection();
            String sql = "SELECT * FROM students WHERE id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(id.getText()));

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                name.setText(rs.getString("name"));
                dept.setText(rs.getString("department"));
            } else {
                JOptionPane.showMessageDialog(this, "Not Found");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    void update() {
        try {
            Connection con = DBConnection.getConnection();
            String sql = "UPDATE students SET name=?, department=? WHERE id=?";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, name.getText());
            ps.setString(2, dept.getText());
            ps.setInt(3, Integer.parseInt(id.getText()));

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Updated!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    void delete() {
        try {
            Connection con = DBConnection.getConnection();

            // delete attendance first
            PreparedStatement ps1 = con.prepareStatement("DELETE FROM attendance WHERE student_id=?");
            ps1.setInt(1, Integer.parseInt(id.getText()));
            ps1.executeUpdate();

            // delete student
            PreparedStatement ps2 = con.prepareStatement("DELETE FROM students WHERE id=?");
            ps2.setInt(1, Integer.parseInt(id.getText()));
            ps2.executeUpdate();

            JOptionPane.showMessageDialog(this, "Deleted!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}