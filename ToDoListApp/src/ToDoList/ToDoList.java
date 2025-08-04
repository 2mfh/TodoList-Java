/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package ToDoList;

import java.sql.Connection;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.DefaultListModel;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.JPopupMenu;
import javax.swing.JMenuItem;
// KODE UNTUK EXPORT PDF REPORT
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
//import untuk Flatlaf
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.FlatDarkLaf;
import javax.swing.UIManager;


public class ToDoList extends javax.swing.JFrame {
    private TaskDAO taskDAO;
    private DefaultListModel<String> todoListModel;
    private DefaultListModel<String> inProgressListModel;
    private DefaultListModel<String> doneListModel;
    private JPopupMenu contextMenu;
    private JMenuItem deleteMenuItem;
    private JMenuItem viewDetailsMenuItem;

    // Methode untuk export PDF
    private void exportToPDF() {
    try {
        // File chooser untuk memilih lokasi save
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save PDF Report");
        fileChooser.setFileFilter(new FileNameExtensionFilter("PDF Files", "pdf"));
        
        // Set default filename dengan timestamp
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
        String defaultFileName = "TodoList_Report_" + dateFormat.format(new Date()) + ".pdf";
        fileChooser.setSelectedFile(new java.io.File(defaultFileName));
        
        int userSelection = fileChooser.showSaveDialog(this);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            String filePath = fileChooser.getSelectedFile().getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".pdf")) {
                filePath += ".pdf";
            }
            
            generatePDFReport(filePath);
            JOptionPane.showMessageDialog(this, 
                "PDF Report berhasil disimpan di:\n" + filePath, 
                "Export Success", 
                JOptionPane.INFORMATION_MESSAGE);
        }
        
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, 
            "Error saat export PDF: " + e.getMessage(), 
            "Export Error", 
            JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    }
}

private void generatePDFReport(String filePath) throws DocumentException, IOException {
    // Buat dokumen PDF
    Document document = new Document(PageSize.A4);
    PdfWriter.getInstance(document, new FileOutputStream(filePath));
    
    document.open();
    
    // Font untuk dokumen
    Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLACK);
    Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, BaseColor.BLACK);
    Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.BLACK);
    Font smallFont = FontFactory.getFont(FontFactory.HELVETICA, 8, BaseColor.GRAY);
    
    // Header dokumen
    Paragraph title = new Paragraph("TO-DO LIST REPORT", titleFont);
    title.setAlignment(Element.ALIGN_CENTER);
    title.setSpacingAfter(10);
    document.add(title);
    
    // Tanggal generate
    SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMMM yyyy, HH:mm:ss");
    Paragraph dateGenerated = new Paragraph("Generated on: " + dateFormat.format(new Date()), smallFont);
    dateGenerated.setAlignment(Element.ALIGN_CENTER);
    dateGenerated.setSpacingAfter(20);
    document.add(dateGenerated);
    
    // Summary
    addSummarySection(document, headerFont, normalFont);
    
    // Tabel untuk setiap status
    addTaskSection(document, "TO DO", "To Do", headerFont, normalFont, BaseColor.ORANGE);
    addTaskSection(document, "IN PROGRESS", "In Progress", headerFont, normalFont, BaseColor.BLUE);
    addTaskSection(document, "DONE", "Done", headerFont, normalFont, BaseColor.GREEN);
    
    document.close();
}

private void addSummarySection(Document document, Font headerFont, Font normalFont) throws DocumentException {
    // Hitung summary
    List<Task> allTasks = taskDAO.getAllTasks();
    int todoCount = 0, progressCount = 0, doneCount = 0;
    
    for (Task task : allTasks) {
        switch (task.getStatus()) {
            case "To Do": todoCount++; break;
            case "In Progress": progressCount++; break;
            case "Done": doneCount++; break;
        }
    }
    
    // Summary section
    Paragraph summaryHeader = new Paragraph("SUMMARY", headerFont);
    summaryHeader.setSpacingBefore(10);
    summaryHeader.setSpacingAfter(10);
    document.add(summaryHeader);
    
    PdfPTable summaryTable = new PdfPTable(4);
    summaryTable.setWidthPercentage(100);
    summaryTable.setSpacingAfter(20);
    
    // Header summary table
    addTableCell(summaryTable, "Status", headerFont, BaseColor.LIGHT_GRAY);
    addTableCell(summaryTable, "Count", headerFont, BaseColor.LIGHT_GRAY);
    addTableCell(summaryTable, "Percentage", headerFont, BaseColor.LIGHT_GRAY);
    addTableCell(summaryTable, "Progress", headerFont, BaseColor.LIGHT_GRAY);
    
    int total = allTasks.size();
    
    // TO DO row
    addTableCell(summaryTable, "To Do", normalFont, BaseColor.WHITE);
    addTableCell(summaryTable, String.valueOf(todoCount), normalFont, BaseColor.WHITE);
    addTableCell(summaryTable, String.format("%.1f%%", total > 0 ? (todoCount * 100.0 / total) : 0), normalFont, BaseColor.WHITE);
    addTableCell(summaryTable, generateProgressBar(todoCount, total), normalFont, BaseColor.WHITE);
    
    // IN PROGRESS row
    addTableCell(summaryTable, "In Progress", normalFont, BaseColor.WHITE);
    addTableCell(summaryTable, String.valueOf(progressCount), normalFont, BaseColor.WHITE);
    addTableCell(summaryTable, String.format("%.1f%%", total > 0 ? (progressCount * 100.0 / total) : 0), normalFont, BaseColor.WHITE);
    addTableCell(summaryTable, generateProgressBar(progressCount, total), normalFont, BaseColor.WHITE);
    
    // DONE row
    addTableCell(summaryTable, "Done", normalFont, BaseColor.WHITE);
    addTableCell(summaryTable, String.valueOf(doneCount), normalFont, BaseColor.WHITE);
    addTableCell(summaryTable, String.format("%.1f%%", total > 0 ? (doneCount * 100.0 / total) : 0), normalFont, BaseColor.WHITE);
    addTableCell(summaryTable, generateProgressBar(doneCount, total), normalFont, BaseColor.WHITE);
    
    // TOTAL row
    addTableCell(summaryTable, "TOTAL", headerFont, BaseColor.LIGHT_GRAY);
    addTableCell(summaryTable, String.valueOf(total), headerFont, BaseColor.LIGHT_GRAY);
    addTableCell(summaryTable, "100%", headerFont, BaseColor.LIGHT_GRAY);
    addTableCell(summaryTable, "████████████", headerFont, BaseColor.LIGHT_GRAY);
    
    document.add(summaryTable);
}

private void addTaskSection(Document document, String sectionTitle, String status, Font headerFont, Font normalFont, BaseColor headerColor) throws DocumentException {
    List<Task> tasks = taskDAO.getTasksByStatus(status);
    
    // Section header
    Paragraph sectionHeader = new Paragraph(sectionTitle + " (" + tasks.size() + " tasks)", headerFont);
    sectionHeader.setSpacingBefore(15);
    sectionHeader.setSpacingAfter(10);
    document.add(sectionHeader);
    
    if (tasks.isEmpty()) {
        Paragraph noTasks = new Paragraph("No tasks in this category.", normalFont);
        noTasks.setSpacingAfter(10);
        document.add(noTasks);
        return;
    }
    
    // Tabel tasks
    PdfPTable table = new PdfPTable(4);
    table.setWidthPercentage(100);
    table.setWidths(new float[]{3, 5, 2, 2});
    table.setSpacingAfter(15);
    
    // Header tabel
    addTableCell(table, "Title", headerFont, headerColor);
    addTableCell(table, "Description", headerFont, headerColor);
    addTableCell(table, "Due Date", headerFont, headerColor);
    addTableCell(table, "Created", headerFont, headerColor);
    
    // Data tasks
    SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
    for (Task task : tasks) {
        addTableCell(table, task.getTitle(), normalFont, BaseColor.WHITE);
        addTableCell(table, task.getDescription() != null ? task.getDescription() : "No description", normalFont, BaseColor.WHITE);
        addTableCell(table, task.getDueDate() != null ? dateFormat.format(task.getDueDate()) : "No due date", normalFont, BaseColor.WHITE);
        addTableCell(table, task.getCreatedAt() != null ? dateFormat.format(task.getCreatedAt()) : "Unknown", normalFont, BaseColor.WHITE);
    }
    
    document.add(table);
}

private void addTableCell(PdfPTable table, String text, Font font, BaseColor backgroundColor) {
    PdfPCell cell = new PdfPCell(new Phrase(text, font));
    cell.setBackgroundColor(backgroundColor);
    cell.setPadding(8);
    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
    table.addCell(cell);
}

private String generateProgressBar(int value, int total) {
    if (total == 0) return "";
    
    int barLength = 12;
    int filledLength = (int) Math.round((double) value / total * barLength);
    
    StringBuilder bar = new StringBuilder();
    for (int i = 0; i < filledLength; i++) {
        bar.append("█");
    }
    for (int i = filledLength; i < barLength; i++) {
        bar.append("░");
    }
    
    return bar.toString();
}

    
    public ToDoList() {
        initComponents();
        initializeApplication();

        
//        // --- kode ini untuk tes koneksi database ---
//        Connection conn = DatabaseConnection.getConnection();
//        if (conn != null) {
//            System.out.println("Koneksi berhasil diuji dari ToDoList.java!");
//            DatabaseConnection.closeConnection(conn);
//        } else {
//            System.err.println("Koneksi gagal diuji dari ToDoList.java.");
//        }
//        // ---------------------------------------------------------
    }
    private void initializeApplication() {
        // Inisialisasi DAO
        taskDAO = new TaskDAO();
        
        // Inisialisasi list models
        todoListModel = new DefaultListModel<>();
        inProgressListModel = new DefaultListModel<>();
        doneListModel = new DefaultListModel<>();
        
        // Set models ke JList
        listToDo.setModel(todoListModel);
        listInProgress.setModel(inProgressListModel);
        listDone.setModel(doneListModel);
        
        // Setup event handlers
        setupEventHandlers();
        
        // Load data awal
        refreshAllLists();
        
         setupUIStyles();
    }
    private void setupEventHandlers() {
        // Event handler untuk double-click pada listToDo
        listToDo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editSelectedTask("To Do");
                }
            }
        });
        
        // Event handler untuk double-click pada listInProgress
        listInProgress.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editSelectedTask("In Progress");
                }
            }
        });
        
        // Event handler untuk double-click pada listDone
        listDone.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editSelectedTask("Done");
                }
            }
        });
        
         // Buat context menu
        createContextMenu();
        
        // Tambahkan context menu ke semua JList
        listToDo.setComponentPopupMenu(contextMenu);
        listInProgress.setComponentPopupMenu(contextMenu);
        listDone.setComponentPopupMenu(contextMenu);
        
        
    }

    private void addNewTask() {
        TaskDialog dialog = new TaskDialog(this, true);
        dialog.setVisible(true);
        
        if (dialog.isSaved()) {
            refreshAllLists();
            JOptionPane.showMessageDialog(this, "Task berhasil ditambahkan!", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void editSelectedTask(String status) {
        javax.swing.JList<String> selectedList;
        DefaultListModel<String> selectedModel;
        
        // Tentukan list mana yang dipilih
        switch (status) {
            case "To Do":
                selectedList = listToDo;
                selectedModel = todoListModel;
                break;
            case "In Progress":
                selectedList = listInProgress;
                selectedModel = inProgressListModel;
                break;
            case "Done":
                selectedList = listDone;
                selectedModel = doneListModel;
                break;
            default:
                return;
        }
        
        int selectedIndex = selectedList.getSelectedIndex();
        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(this, "Pilih task yang ingin diedit!", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Ambil task berdasarkan title (ini cara sederhana, bisa dioptimalkan dengan menyimpan ID)
        String selectedTitle = selectedModel.getElementAt(selectedIndex);
        List<Task> tasks = taskDAO.getTasksByStatus(status);
        
        Task selectedTask = null;
        for (Task task : tasks) {
            if (task.getTitle().equals(selectedTitle)) {
                selectedTask = task;
                break;
            }
        }
        
        if (selectedTask != null) {
            TaskDialog dialog = new TaskDialog(this, true, selectedTask);
            dialog.setVisible(true);
            
            if (dialog.isSaved()) {
                refreshAllLists();
                JOptionPane.showMessageDialog(this, "Task berhasil diupdate!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void refreshAllLists() {
        // Clear semua list models
        todoListModel.clear();
        inProgressListModel.clear();
        doneListModel.clear();
        
        try {
            // Load tasks untuk setiap status
            List<Task> todoTasks = taskDAO.getTasksByStatus("To Do");
            for (Task task : todoTasks) {
                todoListModel.addElement(task.getTitle());
            }
            
            List<Task> inProgressTasks = taskDAO.getTasksByStatus("In Progress");
            for (Task task : inProgressTasks) {
                inProgressListModel.addElement(task.getTitle());
            }
            
            List<Task> doneTasks = taskDAO.getTasksByStatus("Done");
            for (Task task : doneTasks) {
                doneListModel.addElement(task.getTitle());
            }
            
            System.out.println("Data refreshed successfully!");
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

//    Context Menu
private void createContextMenu() {
    contextMenu = new JPopupMenu();
    
    viewDetailsMenuItem = new JMenuItem("View Details");
    deleteMenuItem = new JMenuItem("Delete Task");
    
    viewDetailsMenuItem.addActionListener(e -> viewTaskDetails());
    deleteMenuItem.addActionListener(e -> deleteSelectedTask());
    
    contextMenu.add(viewDetailsMenuItem);
    contextMenu.addSeparator();
    contextMenu.add(deleteMenuItem);
}

private void deleteSelectedTask() {
    // Tentukan list mana yang sedang dipilih
    javax.swing.JList<String> selectedList = null;
    DefaultListModel<String> selectedModel = null;
    String status = "";
    
    if (listToDo.getSelectedIndex() != -1) {
        selectedList = listToDo;
        selectedModel = todoListModel;
        status = "To Do";
    } else if (listInProgress.getSelectedIndex() != -1) {
        selectedList = listInProgress;
        selectedModel = inProgressListModel;
        status = "In Progress";
    } else if (listDone.getSelectedIndex() != -1) {
        selectedList = listDone;
        selectedModel = doneListModel;
        status = "Done";
    }
    
    if (selectedList == null || selectedList.getSelectedIndex() == -1) {
        JOptionPane.showMessageDialog(this, "Pilih task yang ingin dihapus!", "No Selection", JOptionPane.WARNING_MESSAGE);
        return;
    }
    
    // Konfirmasi delete
    int confirm = JOptionPane.showConfirmDialog(this, 
        "Apakah Anda yakin ingin menghapus task ini?", 
        "Confirm Delete", 
        JOptionPane.YES_NO_OPTION);
    
    if (confirm == JOptionPane.YES_OPTION) {
        String selectedTitle = selectedModel.getElementAt(selectedList.getSelectedIndex());
        
        // Cari task berdasarkan title dan status
        List<Task> tasks = taskDAO.getTasksByStatus(status);
        Task taskToDelete = null;
        
        for (Task task : tasks) {
            if (task.getTitle().equals(selectedTitle)) {
                taskToDelete = task;
                break;
            }
        }
        
        if (taskToDelete != null) {
            boolean success = taskDAO.deleteTask(taskToDelete.getId());
            if (success) {
                refreshAllLists();
                JOptionPane.showMessageDialog(this, "Task berhasil dihapus!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus task!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

private void viewTaskDetails() {
    // Tentukan list mana yang sedang dipilih
    javax.swing.JList<String> selectedList = null;
    DefaultListModel<String> selectedModel = null;
    String status = "";
    
    if (listToDo.getSelectedIndex() != -1) {
        selectedList = listToDo;
        selectedModel = todoListModel;
        status = "To Do";
    } else if (listInProgress.getSelectedIndex() != -1) {
        selectedList = listInProgress;
        selectedModel = inProgressListModel;
        status = "In Progress";
    } else if (listDone.getSelectedIndex() != -1) {
        selectedList = listDone;
        selectedModel = doneListModel;
        status = "Done";
    }
    
    if (selectedList == null || selectedList.getSelectedIndex() == -1) {
        JOptionPane.showMessageDialog(this, "Pilih task untuk melihat detail!", "No Selection", JOptionPane.WARNING_MESSAGE);
        return;
    }
    
    String selectedTitle = selectedModel.getElementAt(selectedList.getSelectedIndex());
    
    // Cari task berdasarkan title dan status
    List<Task> tasks = taskDAO.getTasksByStatus(status);
    Task selectedTask = null;
    
    for (Task task : tasks) {
        if (task.getTitle().equals(selectedTitle)) {
            selectedTask = task;
            break;
        }
    }
    
    if (selectedTask != null) {
        showTaskDetails(selectedTask);
    }
}

private void showTaskDetails(Task task) {
    StringBuilder details = new StringBuilder();
    details.append("Title: ").append(task.getTitle()).append("\n\n");
    details.append("Description: ").append(task.getDescription() != null ? task.getDescription() : "No description").append("\n\n");
    details.append("Status: ").append(task.getStatus()).append("\n\n");
    details.append("Due Date: ").append(task.getDueDate() != null ? task.getDueDate().toString() : "No due date").append("\n\n");
    details.append("Created: ").append(task.getCreatedAt() != null ? task.getCreatedAt().toString() : "Unknown").append("\n");
    details.append("Updated: ").append(task.getUpdatedAt() != null ? task.getUpdatedAt().toString() : "Unknown");
    
    JOptionPane.showMessageDialog(this, details.toString(), "Task Details", JOptionPane.INFORMATION_MESSAGE);
}



    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jToolBar1 = new javax.swing.JToolBar();
        btnAddTask = new javax.swing.JButton();
        jSeparator1 = new javax.swing.JToolBar.Separator();
        btnRefresh = new javax.swing.JButton();
        btnExportPDF = new javax.swing.JButton();
        mainPanel = new javax.swing.JPanel();
        panelToDo = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        listToDo = new javax.swing.JList<>();
        panelInProgress = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        listInProgress = new javax.swing.JList<>();
        panelDone = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        listDone = new javax.swing.JList<>();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu2 = new javax.swing.JMenu();
        jMenuItem1 = new javax.swing.JMenuItem();
        jMenuItem2 = new javax.swing.JMenuItem();
        jMenu3 = new javax.swing.JMenu();
        jMenuItem3 = new javax.swing.JMenuItem();
        jMenu1 = new javax.swing.JMenu();
        jMenuItem4 = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("To-Do List Application");
        setBackground(new java.awt.Color(102, 255, 102));
        setForeground(java.awt.Color.darkGray);
        setPreferredSize(new java.awt.Dimension(1000, 700));

        jToolBar1.setBackground(new java.awt.Color(204, 204, 204));
        jToolBar1.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED, new java.awt.Color(153, 255, 255), new java.awt.Color(153, 153, 153), null, null));
        jToolBar1.setFloatable(true);
        jToolBar1.setForeground(new java.awt.Color(255, 153, 204));
        jToolBar1.setRollover(true);

        btnAddTask.setBackground(new java.awt.Color(204, 204, 204));
        btnAddTask.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        btnAddTask.setText("Add Task");
        btnAddTask.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnAddTask.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        btnAddTask.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddTaskActionPerformed(evt);
            }
        });
        jToolBar1.add(btnAddTask);

        jSeparator1.setBackground(new java.awt.Color(153, 204, 255));
        jToolBar1.add(jSeparator1);

        btnRefresh.setBackground(new java.awt.Color(204, 204, 204));
        btnRefresh.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        btnRefresh.setText("Refresh");
        btnRefresh.setFocusable(false);
        btnRefresh.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnRefresh.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });
        jToolBar1.add(btnRefresh);

        btnExportPDF.setBackground(new java.awt.Color(204, 204, 204));
        btnExportPDF.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        btnExportPDF.setText("Export PDF");
        btnExportPDF.setFocusable(false);
        btnExportPDF.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnExportPDF.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        btnExportPDF.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportPDFActionPerformed(evt);
            }
        });
        jToolBar1.add(btnExportPDF);

        mainPanel.setBackground(new java.awt.Color(204, 204, 204));
        mainPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        mainPanel.setLayout(new java.awt.GridLayout(1, 3, 12, 12));

        panelToDo.setBackground(new java.awt.Color(255, 0, 0));
        panelToDo.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        panelToDo.setPreferredSize(new java.awt.Dimension(200, 300));
        panelToDo.setLayout(new java.awt.BorderLayout());

        jLabel1.setBackground(new java.awt.Color(255, 51, 51));
        jLabel1.setFont(new java.awt.Font("Dialog", 1, 18)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("TO DO");
        jLabel1.setToolTipText("");
        jLabel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jLabel1.setOpaque(true);
        panelToDo.add(jLabel1, java.awt.BorderLayout.PAGE_START);

        jScrollPane1.setOpaque(false);

        listToDo.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        listToDo.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        listToDo.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        listToDo.setSelectionBackground(new java.awt.Color(51, 0, 0));
        listToDo.setSelectionForeground(new java.awt.Color(255, 0, 0));
        jScrollPane1.setViewportView(listToDo);

        panelToDo.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        mainPanel.add(panelToDo);

        panelInProgress.setBackground(new java.awt.Color(0, 0, 255));
        panelInProgress.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        panelInProgress.setLayout(new java.awt.BorderLayout());

        jLabel2.setBackground(new java.awt.Color(51, 51, 255));
        jLabel2.setFont(new java.awt.Font("Dialog", 1, 18)); // NOI18N
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("IN PROGRESS");
        jLabel2.setToolTipText("");
        jLabel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jLabel2.setOpaque(true);
        panelInProgress.add(jLabel2, java.awt.BorderLayout.PAGE_START);

        listInProgress.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        listInProgress.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        listInProgress.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        listInProgress.setSelectionBackground(new java.awt.Color(0, 0, 51));
        listInProgress.setSelectionForeground(new java.awt.Color(0, 0, 255));
        jScrollPane2.setViewportView(listInProgress);

        panelInProgress.add(jScrollPane2, java.awt.BorderLayout.CENTER);

        mainPanel.add(panelInProgress);
        panelInProgress.getAccessibleContext().setAccessibleParent(mainPanel);

        panelDone.setBackground(new java.awt.Color(0, 255, 0));
        panelDone.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        panelDone.setLayout(new java.awt.BorderLayout());

        jLabel3.setBackground(new java.awt.Color(51, 255, 51));
        jLabel3.setFont(new java.awt.Font("Dialog", 1, 18)); // NOI18N
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("DONE");
        jLabel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jLabel3.setOpaque(true);
        panelDone.add(jLabel3, java.awt.BorderLayout.PAGE_START);

        listDone.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        listDone.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        listDone.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        listDone.setSelectionBackground(new java.awt.Color(0, 51, 0));
        listDone.setSelectionForeground(new java.awt.Color(0, 255, 0));
        jScrollPane3.setViewportView(listDone);

        panelDone.add(jScrollPane3, java.awt.BorderLayout.CENTER);

        mainPanel.add(panelDone);

        jMenuBar1.setBackground(new java.awt.Color(51, 51, 51));

        jMenu2.setText("File");

        jMenuItem1.setText("New Task");
        jMenuItem1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem1ActionPerformed(evt);
            }
        });
        jMenu2.add(jMenuItem1);

        jMenuItem2.setText("Exit");
        jMenu2.add(jMenuItem2);

        jMenuBar1.add(jMenu2);

        jMenu3.setText("Edit");

        jMenuItem3.setText("Refresh");
        jMenu3.add(jMenuItem3);

        jMenuBar1.add(jMenu3);

        jMenu1.setText("Help");

        jMenuItem4.setText("About");
        jMenu1.add(jMenuItem4);

        jMenuBar1.add(jMenu1);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(mainPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 861, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jToolBar1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(120, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jToolBar1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(mainPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 531, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(83, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jMenuItem1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem1ActionPerformed
        addNewTask();
    }//GEN-LAST:event_jMenuItem1ActionPerformed

    private void btnAddTaskActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddTaskActionPerformed
        addNewTask();
    }//GEN-LAST:event_btnAddTaskActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        refreshAllLists();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnExportPDFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportPDFActionPerformed
        exportToPDF();
    }//GEN-LAST:event_btnExportPDFActionPerformed

    /**
     * @param args the command line arguments
     */
    
        
    
     public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(ToDoList.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ToDoList.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ToDoList.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ToDoList.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ToDoList().setVisible(true);
            }
        });
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddTask;
    private javax.swing.JButton btnExportPDF;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenu jMenu3;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JMenuItem jMenuItem1;
    private javax.swing.JMenuItem jMenuItem2;
    private javax.swing.JMenuItem jMenuItem3;
    private javax.swing.JMenuItem jMenuItem4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JToolBar.Separator jSeparator1;
    private javax.swing.JToolBar jToolBar1;
    private javax.swing.JList<String> listDone;
    private javax.swing.JList<String> listInProgress;
    private javax.swing.JList<String> listToDo;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JPanel panelDone;
    private javax.swing.JPanel panelInProgress;
    private javax.swing.JPanel panelToDo;
    // End of variables declaration//GEN-END:variables

    private void setupUIStyles() {
        try {
        UIManager.setLookAndFeel(new FlatLightLaf());
        SwingUtilities.updateComponentTreeUI(this);
        setupModernPanelStyles();
        setupModernButtonStyles();
    } catch (Exception e) {
        System.err.println("Error setting FlatLaf: " + e.getMessage());
    }       
} 

private void setupModernPanelStyles() {
    panelToDo.putClientProperty("FlatLaf.style", "background: #FFF3CD; border: 2,2,2,2,#FFC107");
    panelInProgress.putClientProperty("FlatLaf.style", "background: #D1ECF1; border: 2,2,2,2,#17A2B8");
    panelDone.putClientProperty("FlatLaf.style", "background: #D4EDDA; border: 2,2,2,2,#28A745");
} 

private void setupModernButtonStyles() {
    btnAddTask.putClientProperty("FlatLaf.style", 
        "background: #007BFF; foreground: #FFFFFF; borderWidth: 0; arc: 8");

    btnRefresh.putClientProperty("FlatLaf.style", 
        "background: #6C757D; foreground: #FFFFFF; borderWidth: 0; arc: 8");

    btnExportPDF.putClientProperty("FlatLaf.style", 
        "background: #DC3545; foreground: #FFFFFF; borderWidth: 0; arc: 8");
}
}
