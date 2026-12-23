import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class MarksManagement extends JFrame {
    private final Color BG = new Color(17,19,35), SIDEBAR = new Color(13,15,29), PANEL = new Color(31,34,55),
        PANEL_ALT = new Color(39,43,67), TEXT = new Color(242,244,255), MUTED = new Color(164,171,198),
        PURPLE = new Color(105,76,220), BLUE = new Color(39,145,210), GREEN = new Color(43,170,120),
        RED = new Color(220,65,82), BORDER = new Color(58,63,91);

    private JTable subjectsTable;
    private DefaultTableModel tableModel;
    private JComboBox<StudentOption> studentBox;
    private JTextField searchField;
    private JLabel totalLabel, averageLabel, highestLabel;

    private static final String[] ASSESSMENTS = {"Mid Semester Exam I", "Lab Performance", "CLA 1", "CLA 2", "CLA 3"};
    private static final String[] DB_COLUMNS = {"mid_conducted", "lab_conducted", "cla1_conducted", "cla2_conducted", "cla3_conducted"};
    private static final double[] CONDUCTED_MAX = {25, 50, 10, 10, 10};
    private static final double[] CONVERTED_MAX = {20, 15, 5, 5, 5};

    public MarksManagement() {
        setTitle("EduTrack | Marks Management");
        setSize(1400, 800); setMinimumSize(new Dimension(1050, 650)); setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); setLayout(new BorderLayout()); getContentPane().setBackground(BG);
        add(createHeader(), BorderLayout.NORTH); add(createMainPanel(), BorderLayout.CENTER);
        loadStudents(); refreshData("");
    }

    private JPanel createHeader() {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); p.setBackground(SIDEBAR); p.setBorder(new EmptyBorder(22,30,22,30));
        JLabel title = new JLabel("Marks Management"); title.setFont(new Font("SansSerif",Font.BOLD,27)); title.setForeground(TEXT);
        JLabel sub = new JLabel("View subject-wise results and manage internal assessment marks"); sub.setFont(new Font("SansSerif",Font.PLAIN,13)); sub.setForeground(MUTED);
        p.add(title); p.add(Box.createVerticalStrut(7)); p.add(sub); return p;
    }

    private JPanel createMainPanel() {
        JPanel main = new JPanel(new BorderLayout(14,16)); main.setBackground(BG); main.setBorder(new EmptyBorder(22,28,22,28));
        JPanel top = new JPanel(new BorderLayout(12,8)); top.setOpaque(false);
        JLabel heading = new JLabel("Internal Mark Details"); heading.setFont(new Font("SansSerif",Font.BOLD,22)); heading.setForeground(TEXT);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0)); controls.setOpaque(false);
        studentBox = new JComboBox<>(); styleCombo(studentBox); studentBox.setPreferredSize(new Dimension(260,40));
        searchField = new JTextField(13); styleField(searchField); searchField.setPreferredSize(new Dimension(170,40));
        JButton search = button("Search",PURPLE), refresh = button("Refresh",BLUE), add = button("+ Add Marks",GREEN), delete = button("Delete Marks",RED);
        search.addActionListener(e -> refreshData(searchField.getText().trim())); searchField.addActionListener(e -> refreshData(searchField.getText().trim()));
        refresh.addActionListener(e -> { searchField.setText(""); refreshData(""); });
        studentBox.addActionListener(e -> refreshData(searchField == null ? "" : searchField.getText().trim()));
        add.addActionListener(e -> addMarksForSubject()); delete.addActionListener(e -> deleteSelectedMarks());
        controls.add(new JLabel("Student:")); controls.add(studentBox); controls.add(searchField); controls.add(search); controls.add(refresh); controls.add(add); controls.add(delete);
        for (Component c: controls.getComponents()) if (c instanceof JLabel) ((JLabel)c).setForeground(TEXT);
        top.add(heading,BorderLayout.WEST); top.add(controls,BorderLayout.EAST);

        String[] cols = {"Subject Code","Subject Description","Marks Obtained","Max. Marks"};
        tableModel = new DefaultTableModel(cols,0) { public boolean isCellEditable(int r,int c){return false;} };
        subjectsTable = new JTable(tableModel); subjectsTable.setRowHeight(48); subjectsTable.setFont(new Font("SansSerif",Font.PLAIN,14));
        subjectsTable.setForeground(TEXT); subjectsTable.setBackground(PANEL); subjectsTable.setSelectionBackground(PURPLE); subjectsTable.setSelectionForeground(Color.WHITE);
        subjectsTable.setGridColor(BORDER); subjectsTable.setShowGrid(true); subjectsTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] widths={190,650,220,170}; for(int i=0;i<widths.length;i++) subjectsTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        subjectsTable.getTableHeader().setFont(new Font("SansSerif",Font.BOLD,14)); subjectsTable.getTableHeader().setBackground(PANEL_ALT);
        subjectsTable.getTableHeader().setForeground(TEXT); subjectsTable.getTableHeader().setPreferredSize(new Dimension(0,44)); subjectsTable.getTableHeader().setReorderingAllowed(false);
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable t,Object v,boolean s,boolean f,int r,int c){
                Component x=super.getTableCellRendererComponent(t,v,s,f,r,c); x.setBackground(s?PURPLE:PANEL); x.setForeground(s?Color.WHITE:TEXT);
                setBorder(new EmptyBorder(0,10,0,10)); if(c>=2)setHorizontalAlignment(SwingConstants.RIGHT); else setHorizontalAlignment(SwingConstants.LEFT); return x;
            }};
        for(int i=0;i<4;i++) subjectsTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        subjectsTable.addMouseListener(new java.awt.event.MouseAdapter(){public void mouseClicked(java.awt.event.MouseEvent e){openSelectedSubject();}});
        subjectsTable.getInputMap().put(KeyStroke.getKeyStroke("ENTER"),"openSubject"); subjectsTable.getActionMap().put("openSubject",new AbstractAction(){public void actionPerformed(java.awt.event.ActionEvent e){openSelectedSubject();}});
        JScrollPane scroll=new JScrollPane(subjectsTable); scroll.setBorder(BorderFactory.createLineBorder(BORDER)); scroll.getViewport().setBackground(PANEL);
        JPanel bottom=new JPanel(new GridLayout(1,3,12,0)); bottom.setOpaque(false);
        totalLabel=valueLabel(); averageLabel=valueLabel(); highestLabel=valueLabel();
        bottom.add(summaryCard("Subjects with marks",totalLabel,PURPLE)); bottom.add(summaryCard("Average percentage",averageLabel,BLUE)); bottom.add(summaryCard("Highest percentage",highestLabel,GREEN));
        main.add(top,BorderLayout.NORTH); main.add(scroll,BorderLayout.CENTER); main.add(bottom,BorderLayout.SOUTH); return main;
    }

    private void loadStudents(){
        studentBox.removeAllItems(); String sql="SELECT student_id,registration_number,full_name FROM students ORDER BY full_name";
        try(Connection c=DBConnection.getConnection()) { if(c==null){error("Database connection failed.");return;} try(Statement s=c.createStatement();ResultSet r=s.executeQuery(sql)){
            while(r.next()) studentBox.addItem(new StudentOption(r.getInt(1),r.getString(2),r.getString(3)));
        }} catch(Exception e){error("Unable to load students: "+e.getMessage());}
    }

    private void refreshData(String keyword){
        if(tableModel==null)return; tableModel.setRowCount(0); StudentOption st=(StudentOption)studentBox.getSelectedItem();
        if(st==null){updateSummary();return;}
        String sql="SELECT c.course_code,c.course_name,m.mark_id,m.mid_conducted,m.lab_conducted,m.cla1_conducted,m.cla2_conducted,m.cla3_conducted,m.obtained_marks " +
            "FROM courses c LEFT JOIN marks m ON m.subject_name=c.course_name AND m.student_id=? " +
            "WHERE c.course_code LIKE ? OR c.course_name LIKE ? ORDER BY c.course_code";
        try(Connection c=DBConnection.getConnection()) {if(c==null){error("Database connection failed.");return;} try(PreparedStatement p=c.prepareStatement(sql)){
            p.setInt(1,st.id); String q="%"+keyword+"%"; p.setString(2,q);p.setString(3,q);
            try(ResultSet r=p.executeQuery()){while(r.next()){
                Object markId=r.getObject("mark_id"); double total=0;
                if(markId!=null) { for(int i=0;i<5;i++) total+=convert(r.getDouble(DB_COLUMNS[i]),CONDUCTED_MAX[i],CONVERTED_MAX[i]); if(total==0) total=r.getDouble("obtained_marks"); }
                tableModel.addRow(new Object[]{r.getString("course_code"),r.getString("course_name"),fmt(total),"50.00"});
            }}
        }}catch(Exception e){error("Unable to load subjects: "+e.getMessage());}
        updateSummary();
    }

    private void updateSummary(){
        int count=0;double sum=0,high=0; for(int i=0;i<tableModel.getRowCount();i++){
            double val=Double.parseDouble(tableModel.getValueAt(i,2).toString()); if(val>0){count++;double pct=val/50*100;sum+=pct;high=Math.max(high,pct);}}
        totalLabel.setText(String.valueOf(count)); averageLabel.setText(count==0?"0.00%":String.format("%.2f%%",sum/count)); highestLabel.setText(String.format("%.2f%%",high));
    }

    private void openSelectedSubject(){int row=subjectsTable.getSelectedRow();if(row<0){error("Please select a subject first.");return;} showAssessmentDialog(row);}
    private void addMarksForSubject(){int row=subjectsTable.getSelectedRow();if(row<0){error("Select a subject from the list first, then click Add Marks.");return;}showAssessmentDialog(row);}

    private void showAssessmentDialog(int row){
        StudentOption student=(StudentOption)studentBox.getSelectedItem(); if(student==null)return;
        String code=tableModel.getValueAt(row,0).toString(), subject=tableModel.getValueAt(row,1).toString();
        int markId=findMarkId(student.id,subject); double[] vals=markId<0?new double[5]:loadValues(markId);
        JTextField[] fields=new JTextField[5]; JLabel[] converted=new JLabel[5];
        JPanel content=new JPanel(new BorderLayout(8,10));content.setBackground(PANEL);content.setBorder(new EmptyBorder(14,16,14,16));
        JLabel title=new JLabel(code+"  |  "+subject);title.setForeground(TEXT);title.setFont(new Font("SansSerif",Font.BOLD,17));content.add(title,BorderLayout.NORTH);
        JPanel grid=new JPanel(new GridLayout(6,3,9,8));grid.setBackground(PANEL);
        String[] heads={"Name","Mark Secured (Conducted)","Mark Secured (Converted)"};for(String h:heads){JLabel l=new JLabel(h);l.setForeground(new Color(80,220,160));l.setFont(new Font("SansSerif",Font.BOLD,12));grid.add(l);}
        for(int i=0;i<5;i++){
            JLabel name=new JLabel(ASSESSMENTS[i]);name.setForeground(TEXT);grid.add(name);
            fields[i]=new JTextField(fmt(vals[i])+" / "+fmt(CONDUCTED_MAX[i]));styleField(fields[i]);grid.add(fields[i]);
            converted[i]=new JLabel(fmt(convert(vals[i],CONDUCTED_MAX[i],CONVERTED_MAX[i]))+" / "+fmt(CONVERTED_MAX[i]));converted[i].setForeground(new Color(80,220,160));grid.add(converted[i]);
            final int k=i;fields[i].getDocument().addDocumentListener(new DocumentListener(){private void calc(){try{double n=parseConducted(fields[k].getText());converted[k].setText(fmt(convert(n,CONDUCTED_MAX[k],CONVERTED_MAX[k]))+" / "+fmt(CONVERTED_MAX[k]));}catch(Exception ex){converted[k].setText("Invalid mark");}}public void insertUpdate(DocumentEvent e){calc();}public void removeUpdate(DocumentEvent e){calc();}public void changedUpdate(DocumentEvent e){calc();}});
        }
        content.add(grid,BorderLayout.CENTER);
        JLabel totalLabel=new JLabel("Total Converted: "+fmt(sumConverted(vals))+" / 50.00");totalLabel.setForeground(new Color(80,220,160));totalLabel.setFont(new Font("SansSerif",Font.BOLD,14));content.add(totalLabel,BorderLayout.SOUTH);
        for(JTextField f:fields)f.getDocument().addDocumentListener(new DocumentListener(){private void calc(){try{double sum=0;for(int j=0;j<5;j++)sum+=convert(parseConducted(fields[j].getText()),CONDUCTED_MAX[j],CONVERTED_MAX[j]);totalLabel.setText("Total Converted: "+fmt(sum)+" / 50.00");}catch(Exception ex){totalLabel.setText("Total Converted: — / 50.00");}}public void insertUpdate(DocumentEvent e){calc();}public void removeUpdate(DocumentEvent e){calc();}public void changedUpdate(DocumentEvent e){calc();}});
        int result=JOptionPane.showConfirmDialog(this,new JScrollPane(content),"Internal Mark Details",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);
        if(result!=JOptionPane.OK_OPTION)return;double[] newVals=new double[5];try{for(int i=0;i<5;i++){newVals[i]=parseConducted(fields[i].getText());if(newVals[i]<0||newVals[i]>CONDUCTED_MAX[i])throw new IllegalArgumentException(ASSESSMENTS[i]+" must be between 0 and "+CONDUCTED_MAX[i]);}}catch(Exception ex){error("Invalid marks: "+ex.getMessage());return;}
        saveAssessment(student.id,subject,markId,newVals);
    }

    private int findMarkId(int studentId,String subject){String sql="SELECT mark_id FROM marks WHERE student_id=? AND subject_name=? ORDER BY mark_id DESC LIMIT 1";try(Connection c=DBConnection.getConnection()){if(c==null)return -1;try(PreparedStatement p=c.prepareStatement(sql)){p.setInt(1,studentId);p.setString(2,subject);try(ResultSet r=p.executeQuery()){return r.next()?r.getInt(1):-1;}}}catch(Exception e){error("Unable to find marks: "+e.getMessage());return -1;}}
    private double[] loadValues(int id){double[] v=new double[5];String sql="SELECT mid_conducted,lab_conducted,cla1_conducted,cla2_conducted,cla3_conducted FROM marks WHERE mark_id=?";try(Connection c=DBConnection.getConnection()){if(c==null)return v;try(PreparedStatement p=c.prepareStatement(sql)){p.setInt(1,id);try(ResultSet r=p.executeQuery()){if(r.next())for(int i=0;i<5;i++)v[i]=r.getDouble(DB_COLUMNS[i]);}}}catch(Exception e){error("Unable to load marks: "+e.getMessage());}return v;}
    private void saveAssessment(int studentId,String subject,int id,double[] v){double total=sumConverted(v);String sql=id<0?
        "INSERT INTO marks(student_id,subject_name,total_marks,obtained_marks,mid_conducted,lab_conducted,cla1_conducted,cla2_conducted,cla3_conducted,exam_date) VALUES(?,?,50,?,?,?,?,?,?,?)":
        "UPDATE marks SET total_marks=50,obtained_marks=?,mid_conducted=?,lab_conducted=?,cla1_conducted=?,cla2_conducted=?,cla3_conducted=?,exam_date=? WHERE mark_id=?";
        try(Connection c=DBConnection.getConnection()){if(c==null){error("Database connection failed.");return;}try(PreparedStatement p=c.prepareStatement(sql)){
            if(id<0){p.setInt(1,studentId);p.setString(2,subject);p.setDouble(3,total);for(int i=0;i<5;i++)p.setDouble(4+i,v[i]);p.setDate(9,Date.valueOf(LocalDate.now()));}
            else{p.setDouble(1,total);for(int i=0;i<5;i++)p.setDouble(2+i,v[i]);p.setDate(7,Date.valueOf(LocalDate.now()));p.setInt(8,id);}p.executeUpdate();
        }JOptionPane.showMessageDialog(this,"Assessment marks saved.\nConverted total: "+fmt(total)+" / 50","EduTrack",JOptionPane.INFORMATION_MESSAGE);refreshData(searchField.getText().trim());
        }catch(Exception e){error("Unable to save marks: "+e.getMessage());}}

    private void deleteSelectedMarks(){int row=subjectsTable.getSelectedRow();if(row<0){error("Select a subject first.");return;}StudentOption st=(StudentOption)studentBox.getSelectedItem();if(st==null)return;String subject=tableModel.getValueAt(row,1).toString();int id=findMarkId(st.id,subject);if(id<0){error("There are no marks saved for this subject yet.");return;}if(JOptionPane.showConfirmDialog(this,"Delete marks for "+subject+"?","Confirm Delete",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement("DELETE FROM marks WHERE mark_id=?")){p.setInt(1,id);p.executeUpdate();refreshData(searchField.getText().trim());}catch(Exception e){error("Unable to delete marks: "+e.getMessage());}}

    private double parseConducted(String text){String t=text.trim();if(t.contains("/"))t=t.substring(0,t.indexOf('/')).trim();return t.isEmpty()?0:Double.parseDouble(t);}
    private double convert(double x,double a,double b){return a==0?0:x/a*b;} private double sumConverted(double[] v){double s=0;for(int i=0;i<5;i++)s+=convert(v[i],CONDUCTED_MAX[i],CONVERTED_MAX[i]);return s;} private String fmt(double n){return String.format("%.2f",n);}
    private JLabel valueLabel(){JLabel l=new JLabel("0");l.setFont(new Font("SansSerif",Font.BOLD,24));l.setForeground(TEXT);return l;}
    private JPanel summaryCard(String title,JLabel value,Color accent){JPanel p=new JPanel(new BorderLayout(5,8));p.setBackground(PANEL);p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,4,0,0,accent),new EmptyBorder(12,15,12,15)));JLabel h=new JLabel(title);h.setForeground(MUTED);p.add(h,BorderLayout.NORTH);p.add(value,BorderLayout.CENTER);return p;}
    private JButton button(String t,Color c){JButton b=new JButton(t);b.setFont(new Font("SansSerif",Font.BOLD,12));b.setForeground(Color.WHITE);b.setBackground(c);b.setFocusPainted(false);b.setBorderPainted(false);return b;}
    private void styleField(JTextField f){f.setFont(new Font("SansSerif",Font.PLAIN,13));f.setForeground(TEXT);f.setBackground(PANEL_ALT);f.setCaretColor(Color.WHITE);f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),new EmptyBorder(7,9,7,9)));}
    private void styleCombo(JComboBox<?> b){b.setBackground(PANEL_ALT);b.setForeground(TEXT);}
    private void error(String m){JOptionPane.showMessageDialog(this,m,"EduTrack",JOptionPane.ERROR_MESSAGE);}
    private static class StudentOption{int id;String reg,name;StudentOption(int i,String r,String n){id=i;reg=r;name=n;}public String toString(){return reg+" - "+name;}}
    public static void main(String[] args){SwingUtilities.invokeLater(()->new MarksManagement().setVisible(true));}
}
