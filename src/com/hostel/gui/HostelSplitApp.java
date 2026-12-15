package com.hostel.gui;

import com.hostel.Main;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

/** Rabbit-themed Swing interface that sends the same inputs to the unchanged HostelSplit backend. */
public class HostelSplitApp extends JFrame {
    private static final Color CREAM=new Color(255,249,237), BROWN=new Color(92,66,54), PINK=new Color(244,190,190);
    private final CardLayout layout=new CardLayout(); private final JPanel root=new JPanel(layout);
    private JTextField days, expenseCount, lateDays; private int roommates;
    private final java.util.List<JTextField> names=new ArrayList<>();
    private final java.util.List<ExpenseRow> expenses=new ArrayList<>();
    private final java.util.List<MonthlyRow> dues=new ArrayList<>();

    public HostelSplitApp(){super("HostelSplit | Expense Tracker");setDefaultCloseOperation(EXIT_ON_CLOSE);setSize(1500,1000);setMinimumSize(new Dimension(1180,780));setLocationRelativeTo(null);root.add(welcome(),"welcome");root.add(setup(),"setup");add(root);}
    private JPanel welcome(){RabbitPanel p=new RabbitPanel();p.setLayout(new GridBagLayout());JPanel box=new JPanel();box.setOpaque(false);box.setLayout(new BoxLayout(box,BoxLayout.Y_AXIS));
        JLabel t=label("HostelSplit",52,true),s=label("A little less stress. A little more balance.",19,false),d=label("Your friendly hostel expense tracker",15,false);JButton b=button("Let's get started  →");b.setAlignmentX(.5f);b.addActionListener(e->layout.show(root,"setup"));
        box.add(Box.createVerticalStrut(240));box.add(t);box.add(Box.createVerticalStrut(8));box.add(s);box.add(Box.createVerticalStrut(8));box.add(d);box.add(Box.createVerticalStrut(25));box.add(b);p.add(box);return p;}
    private JPanel setup(){JPanel p=base();p.setLayout(new BorderLayout(15,15));JPanel head=new JPanel();head.setOpaque(false);head.setLayout(new BoxLayout(head,BoxLayout.Y_AXIS));head.add(label("Set up your expense tracker",30,true));head.add(label("First, tell us about your room and tracking period.",15,false));p.add(head,BorderLayout.NORTH);
        JPanel form=new JPanel(new GridBagLayout());form.setBackground(Color.WHITE);form.setBorder(new EmptyBorder(25,30,25,30));GridBagConstraints c=new GridBagConstraints();c.insets=new Insets(12,10,12,10);c.fill=GridBagConstraints.HORIZONTAL;
        JSpinner n=new JSpinner(new SpinnerNumberModel(3,1,30,1));days=new JTextField("30",12);expenseCount=new JTextField("3",12);field(form,c,0,"Number of roommates",n);field(form,c,1,"Number of days to track",days);field(form,c,2,"Number of expenses",expenseCount);
        JPanel center=new JPanel(new GridBagLayout());center.setOpaque(false);center.add(form);p.add(center,BorderLayout.CENTER);JButton next=button("Continue to details  →");next.addActionListener(e->{try{roommates=(Integer)n.getValue();if(Integer.parseInt(days.getText().trim())<=0||Integer.parseInt(expenseCount.getText().trim())<0)throw new NumberFormatException();details();layout.show(root,"details");}catch(Exception x){warn("Enter a positive number of days and a non-negative number of expenses.");}});JPanel south=transparent();south.add(next);p.add(south,BorderLayout.SOUTH);return p;}
    private void details(){names.clear();expenses.clear();dues.clear();JPanel p=base();p.setLayout(new BorderLayout(12,12));p.add(label("Enter roommate and expense details",28,true),BorderLayout.NORTH);JPanel all=new JPanel();all.setBackground(CREAM);all.setLayout(new BoxLayout(all,BoxLayout.Y_AXIS));
        JPanel np=section("Roommates");for(int i=0;i<roommates;i++){JTextField f=new JTextField(20);names.add(f);row(np,"Roommate "+(i+1),f);}all.add(np);all.add(Box.createVerticalStrut(10));
        JPanel ep=section("Expenses  ·  Existing backend accepts PAID expenses only");int ec=Integer.parseInt(expenseCount.getText().trim());for(int i=0;i<ec;i++){ExpenseRow r=new ExpenseRow();expenses.add(r);ep.add(r.panel);}if(ec==0)ep.add(new JLabel("No individual expenses added."));all.add(ep);all.add(Box.createVerticalStrut(10));
        JPanel lp=section("Late-payment penalty");lateDays=new JTextField("0",8);row(lp,"Number of late days",lateDays);all.add(lp);all.add(Box.createVerticalStrut(10));
        JPanel mp=section("Monthly dues for each roommate");for(int i=0;i<roommates;i++){MonthlyRow r=new MonthlyRow();dues.add(r);row(mp,"Roommate "+(i+1)+" (rent / mess / discount)",r.panel);}all.add(mp);
        JScrollPane sc=new JScrollPane(all);sc.setBorder(null);sc.getVerticalScrollBar().setUnitIncrement(16);p.add(sc,BorderLayout.CENTER);JButton back=button("← Back"),go=button("Calculate expenses  ✓");back.addActionListener(e->layout.show(root,"setup"));go.addActionListener(e->calculate());JPanel south=transparent();south.setLayout(new FlowLayout(FlowLayout.RIGHT));south.add(back);south.add(go);p.add(south,BorderLayout.SOUTH);replace("details",p);}
    private void calculate(){try{StringBuilder in=new StringBuilder().append(roommates).append('\n');for(JTextField f:names){if(f.getText().trim().isEmpty())throw new IllegalArgumentException("Enter every roommate name.");in.append(f.getText().trim()).append('\n');}in.append(days.getText().trim()).append('\n').append(expenses.size()).append('\n');
        for(ExpenseRow r:expenses){String a=r.amount.getText().trim(),payer=r.payer.getText().trim(),desc=r.description.getText().trim(),day=r.day.getText().trim();if(a.isEmpty()||payer.isEmpty()||desc.isEmpty()||day.isEmpty())throw new IllegalArgumentException("Complete every expense row, including the day number.");in.append("PAID:").append(a).append(':').append(payer).append(':').append(desc).append('\n').append(day).append('\n');}
        in.append(lateDays.getText().trim()).append('\n');for(MonthlyRow r:dues)in.append(r.rent.getText().trim()).append('\n').append(r.mess.getText().trim()).append('\n').append(r.discount.getText().trim()).append('\n');
        result("Calculating your expenses…",true);String data=in.toString();new SwingWorker<String,Void>(){protected String doInBackground()throws Exception{InputStream oldIn=System.in;PrintStream oldOut=System.out;ByteArrayOutputStream out=new ByteArrayOutputStream();try{System.setIn(new ByteArrayInputStream(data.getBytes(StandardCharsets.UTF_8)));System.setOut(new PrintStream(out,true,"UTF-8"));Main.main(new String[0]);return out.toString("UTF-8");}finally{System.setIn(oldIn);System.setOut(oldOut);}}protected void done(){try{result(get(),false);}catch(Exception ex){result("Calculation failed: "+ex.getMessage(),false);}}}.execute();
        }catch(Exception ex){warn(ex.getMessage()==null?"Please check the entered values.":ex.getMessage());}}
    private void result(String text,boolean loading){
        if(loading){JPanel wait=base();wait.setLayout(new GridBagLayout());wait.add(label("Calculating your expenses…",30,true));replace("result",wait);layout.show(root,"result");return;}
        JPanel report=new JPanel(new BorderLayout());report.setBackground(new Color(255,249,239));
        JPanel left=new JPanel(new BorderLayout());left.setPreferredSize(new Dimension(470,850));left.setBackground(CREAM);
        try{java.awt.image.BufferedImage art=ImageIO.read(HostelSplitApp.class.getResource("report_left_art.png"));JLabel artLabel=new JLabel(new ImageIcon(art.getScaledInstance(470,850,Image.SCALE_SMOOTH)));left.add(artLabel,BorderLayout.CENTER);}catch(Exception ex){left.add(label("HostelSplit\nSplit Expenses. Stay Fair!",34,true),BorderLayout.CENTER);}
        report.add(left,BorderLayout.WEST);
        JPanel right=new JPanel();right.setOpaque(false);right.setBorder(new EmptyBorder(22,22,18,28));right.setLayout(new BoxLayout(right,BoxLayout.Y_AXIS));
        right.add(reportSection("▥  Expense Summary",new Color(244,105,143)));
        JPanel summary=whitePanel();summary.setLayout(new GridLayout(3,1,5,5));
        summary.add(summaryRow("💰  Total Shared Expenses",amount(text,"Total shared expenses\\s+Rs\\.\\s*([0-9.]+)")));
        summary.add(summaryRow("⚖  Equal Share per Roommate",amount(text,"Equal share per roommate\\s+Rs\\.\\s*([0-9.]+)")));
        summary.add(summaryRow("◷  Late-Payment Penalty (Rs. 50/day)",amount(text,"Late-payment penalty \\(Rs\\. 50/day\\)\\s+Rs\\.\\s*([0-9.]+)")));
        right.add(summary);right.add(Box.createVerticalStrut(12));
        right.add(reportSection("♟  Roommate Monthly Dues",new Color(157,125,198)));
        String[] monthlyCols={"Roommate","Room Rent (Rs.)","Mess Fee (Rs.)","Discount (Rs.)","Monthly Due (Rs.)"};Object[][] monthlyData=new Object[dues.size()][5];
        for(int i=0;i<dues.size();i++){MonthlyRow d=dues.get(i);String nm=i<names.size()?names.get(i).getText().trim():"Roommate "+(i+1);monthlyData[i]=new Object[]{nm,fieldValue(d.rent),fieldValue(d.mess),fieldValue(d.discount),monthlyAmount(text,nm,d)};}
        right.add(reportTable(monthlyCols,monthlyData,new Color(222,207,239)));right.add(Box.createVerticalStrut(12));
        right.add(reportSection("🏆  Final Settlement",new Color(143,184,77)));
        java.util.List<Object[]> settlements=new ArrayList<>();java.util.regex.Matcher sm=java.util.regex.Pattern.compile("(?im)^\\s*(.+?)\\s+(RECEIVES|PAYS|SETTLED)\\s+([0-9.]+)\\s*$").matcher(text);
        while(sm.find())settlements.add(new Object[]{sm.group(1).trim(),sm.group(2).equalsIgnoreCase("RECEIVES")?"Should Receive":sm.group(2).equalsIgnoreCase("PAYS")?"Should Pay":"Settled","Rs. "+sm.group(3)});
        String[] settleCols={"Roommate","Status","Amount (Rs.)"};Object[][] settleData=settlements.toArray(new Object[0][]);JTable settleTable=styledTable(settleCols,settleData,new Color(220,235,205));
        for(int r=0;r<settleTable.getRowCount();r++){String status=String.valueOf(settleTable.getValueAt(r,1));settleTable.setValueAt(status,r,1);}
        right.add(new JScrollPane(settleTable));right.add(Box.createVerticalGlue());
        JPanel footer=new JPanel(new BorderLayout());footer.setOpaque(false);JLabel done=label("Settlement calculation completed successfully!  ♡",17,true);done.setForeground(new Color(125,75,53));footer.add(done,BorderLayout.EAST);
        JButton close=button("Close");close.setBackground(new Color(238,111,139));close.addActionListener(e->layout.show(root,"setup"));footer.add(close,BorderLayout.WEST);right.add(Box.createVerticalStrut(12));right.add(footer);
        report.add(right,BorderLayout.CENTER);replace("result",report);layout.show(root,"result");
    }
    private static String amount(String text,String regex){java.util.regex.Matcher m=java.util.regex.Pattern.compile(regex,java.util.regex.Pattern.CASE_INSENSITIVE).matcher(text);return m.find()?"Rs. "+m.group(1):"Rs. 0.00";}
    private static String fieldValue(JTextField f){String v=f.getText().trim();return v.isEmpty()?"-":v;}
    private static String monthlyAmount(String text,String name,MonthlyRow d){java.util.regex.Matcher m=java.util.regex.Pattern.compile(java.util.regex.Pattern.quote(name)+"'s monthly due: Rs\\. ([0-9.]+)",java.util.regex.Pattern.CASE_INSENSITIVE).matcher(text);if(m.find())return m.group(1);try{return String.format(java.util.Locale.US,"%.2f",Double.parseDouble(d.rent.getText())+Double.parseDouble(d.mess.getText())-Double.parseDouble(d.discount.getText()));}catch(Exception e){return "-";}}
    private static JPanel reportSection(String title,Color color){JPanel p=new JPanel(new BorderLayout());p.setBackground(color);p.setBorder(new CompoundBorder(new LineBorder(color.darker(),1,true),new EmptyBorder(10,15,10,15)));JLabel l=new JLabel(title);l.setForeground(Color.WHITE);l.setFont(new Font("SansSerif",Font.BOLD,23));p.add(l);p.setMaximumSize(new Dimension(Integer.MAX_VALUE,54));return p;}
    private static JPanel whitePanel(){JPanel p=new JPanel();p.setBackground(new Color(255,253,250));p.setBorder(new LineBorder(new Color(239,213,216),1,true));p.setMaximumSize(new Dimension(Integer.MAX_VALUE,155));return p;}
    private static JPanel summaryRow(String name,String value){JPanel r=new JPanel(new BorderLayout(12,4));r.setBackground(new Color(255,253,250));r.setBorder(new EmptyBorder(7,16,7,16));JLabel l=new JLabel(name);l.setFont(new Font("SansSerif",Font.PLAIN,17));l.setForeground(new Color(65,39,67));JLabel v=new JLabel(value,SwingConstants.CENTER);v.setOpaque(true);v.setBackground(new Color(255,222,229));v.setForeground(new Color(65,39,67));v.setFont(new Font("SansSerif",Font.BOLD,18));v.setBorder(new EmptyBorder(5,12,5,12));r.add(l,BorderLayout.CENTER);r.add(v,BorderLayout.EAST);return r;}
    private static JScrollPane reportTable(String[] cols,Object[][] data,Color header){return new JScrollPane(styledTable(cols,data,header));}
    private static JTable styledTable(String[] cols,Object[][] data,Color header){JTable t=new JTable(data,cols);t.setRowHeight(36);t.setFont(new Font("SansSerif",Font.PLAIN,16));t.setForeground(new Color(47,31,61));t.setGridColor(new Color(193,174,207));t.setShowGrid(true);t.setFillsViewportHeight(true);t.getTableHeader().setFont(new Font("SansSerif",Font.BOLD,15));t.getTableHeader().setBackground(header);t.getTableHeader().setForeground(new Color(55,36,67));t.getTableHeader().setReorderingAllowed(false);return t;}
    private void replace(String key,JPanel p){for(Component c:root.getComponents())if(key.equals(c.getName()))root.remove(c);p.setName(key);root.add(p,key);root.revalidate();root.repaint();}
    private static JPanel base(){JPanel p=new PatternPanel();p.setBorder(new EmptyBorder(24,28,24,28));return p;}private static JPanel transparent(){JPanel p=new JPanel();p.setOpaque(false);return p;}
    private static JLabel label(String s,int size,boolean bold){JLabel l=new JLabel(s);l.setFont(new Font(bold?"Serif":"SansSerif",bold?Font.BOLD:Font.PLAIN,size));l.setForeground(BROWN);l.setAlignmentX(.5f);return l;}
    private static JButton button(String s){JButton b=new JButton(s);b.setFont(new Font("SansSerif",Font.BOLD,15));b.setForeground(Color.WHITE);b.setBackground(new Color(151,111,91));b.setFocusPainted(false);b.setBorder(new EmptyBorder(12,22,12,22));return b;}
    private static JPanel section(String s){JPanel p=new JPanel();p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));p.setBackground(Color.WHITE);p.setBorder(new CompoundBorder(new LineBorder(new Color(232,215,197),1,true),new EmptyBorder(13,16,13,16)));JLabel l=new JLabel(s);l.setFont(new Font("SansSerif",Font.BOLD,16));l.setForeground(BROWN);p.add(l);p.add(Box.createVerticalStrut(7));return p;}
    private static void row(JPanel p,String s,Component f){JPanel r=new JPanel(new FlowLayout(FlowLayout.LEFT,8,4));r.setBackground(Color.WHITE);JLabel l=new JLabel(s);l.setPreferredSize(new Dimension(275,26));l.setForeground(BROWN);r.add(l);r.add(f);r.setAlignmentX(Component.LEFT_ALIGNMENT);p.add(r);}
    private static void field(JPanel p,GridBagConstraints c,int y,String s,Component f){c.gridx=0;c.gridy=y;c.weightx=0;p.add(new JLabel(s),c);c.gridx=1;c.weightx=1;p.add(f,c);}private static void warn(String s){JOptionPane.showMessageDialog(null,s,"Please check your input",JOptionPane.WARNING_MESSAGE);}
    private static class ExpenseRow{JPanel panel=new JPanel(new FlowLayout(FlowLayout.LEFT,6,3));JTextField amount=new JTextField(7),payer=new JTextField(9),description=new JTextField(12),day=new JTextField(4);ExpenseRow(){panel.setBackground(Color.WHITE);panel.add(new JLabel("PAID"));panel.add(new JLabel("Amount ₹"));panel.add(amount);panel.add(new JLabel("Paid by"));panel.add(payer);panel.add(new JLabel("Description"));panel.add(description);panel.add(new JLabel("Day #"));panel.add(day);}}
    private static class MonthlyRow{JPanel panel=new JPanel(new FlowLayout(FlowLayout.LEFT,5,2));JTextField rent=new JTextField(6),mess=new JTextField(6),discount=new JTextField(6);MonthlyRow(){panel.setBackground(Color.WHITE);panel.add(new JLabel("Rent ₹"));panel.add(rent);panel.add(new JLabel("Mess ₹"));panel.add(mess);panel.add(new JLabel("Discount ₹"));panel.add(discount);}}
    private static BufferedImage wallpaper(){try{return ImageIO.read(HostelSplitApp.class.getResource("rabbit_carrot_background.png"));}catch(Exception e){return null;}}
    private static final BufferedImage WALLPAPER=wallpaper();
    private static class PatternPanel extends JPanel{PatternPanel(){setBackground(CREAM);}protected void paintComponent(Graphics gr){super.paintComponent(gr);if(WALLPAPER!=null){Graphics2D bg=(Graphics2D)gr.create();bg.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);bg.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,0.28f));int tile=340;for(int yy=0;yy<getHeight();yy+=tile)for(int xx=0;xx<getWidth();xx+=tile)bg.drawImage(WALLPAPER,xx,yy,tile,tile,null);bg.dispose();}}}
    private static class RabbitPanel extends PatternPanel{RabbitPanel(){setBackground(CREAM);}protected void paintComponent(Graphics gr){super.paintComponent(gr);Graphics2D g=(Graphics2D)gr.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);int x=getWidth()/2,y=190;g.setColor(new Color(236,218,196));g.fillOval(x-100,y-65,200,170);g.fillOval(x-73,y-190,48,145);g.fillOval(x+25,y-190,48,145);g.setColor(PINK);g.fillOval(x-61,y-175,24,110);g.fillOval(x+37,y-175,24,110);g.setColor(new Color(250,245,234));g.fillOval(x-62,y-118,124,110);g.fillOval(x-62,y-32,124,100);g.setColor(BROWN);g.fillOval(x-29,y-80,9,12);g.fillOval(x+20,y-80,9,12);g.setColor(new Color(205,130,130));g.fillOval(x-8,y-58,16,12);g.setColor(new Color(244,174,91));g.fillOval(x+75,y+5,48,28);g.setColor(new Color(115,151,100));g.fillPolygon(new int[]{x+112,x+137,x+117},new int[]{y+8,y-5,y+19},3);g.dispose();}}
    public static void main(String[]args){SwingUtilities.invokeLater(()->new HostelSplitApp().setVisible(true));}
}
