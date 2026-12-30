import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.nio.file.*;
import java.util.Locale;

public class GUIMain {
    FoodStore data=new FoodStore();
    Path file=Paths.get("campus-food.txt").toAbsolutePath();
    JFrame frame=new JFrame("Campus Food Ordering");
    JTextField name=new JTextField(14), price=new JTextField(6), customer=new JTextField(14);
    JComboBox<String> category=new JComboBox<>(new String[]{"Food","Drink"});
    JSpinner qty=new JSpinner(new SpinnerNumberModel(1,1,99,1));
    JLabel summary=new JLabel(), status=new JLabel();
    JTable menu=table("ID","Menu item","Category","Price (RM)");
    JTable queue=table("Ticket","Customer","Item","Qty","Total (RM)","Status");
    JTable ranking=table("Rank","Menu item","Units served");
    JTabbedPane tabs=new JTabbedPane();

    JTable table(String... columns) {
        JTable t=new JTable(new DefaultTableModel(columns,0) {
            public boolean isCellEditable(int r,int c) { return false; }
        });
        t.setRowHeight(27);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setReorderingAllowed(false);
        t.setSelectionBackground(new Color(179,231,219));
        return t;
    }
    DefaultTableModel model(JTable t) { return (DefaultTableModel)t.getModel(); }
    JPanel row(Object... parts) {
        JPanel p=new JPanel(new FlowLayout(FlowLayout.LEFT,9,7));
        for (Object part:parts)
            p.add(part instanceof String ? new JLabel((String)part) : (Component)part);
        return p;
    }
    void page(String title,JPanel top,JTable t,JPanel bottom) {
        JPanel panel=new JPanel(new BorderLayout());
        panel.add(top,BorderLayout.NORTH);
        panel.add(new JScrollPane(t));
        panel.add(bottom,BorderLayout.SOUTH);
        tabs.addTab(title,panel);
    }
    JButton button(String label,Runnable action) {
        JButton b=new JButton(label);
        b.addActionListener(e -> {
            try { action.run(); }
            catch (IllegalArgumentException ex) { JOptionPane.showMessageDialog(frame,ex.getMessage()); }
        });
        return b;
    }
    String money(long cents) { return String.format(Locale.US,"%.2f",cents/100.0); }
    String input(JTextField field) {
        String s=field.getText().trim();
        if (s.isEmpty() || s.length()>40 || s.contains("\t"))
            throw new IllegalArgumentException("Enter a name of 1 to 40 characters without tabs.");
        return s;
    }
    MenuList.Item selected() {
        int r=menu.getSelectedRow();
        if (r<0) throw new IllegalArgumentException("Select a menu row first.");
        return data.menu.search((String)menu.getValueAt(r,1));
    }
    void edit(boolean adding) {
        String n=input(name), value=price.getText().trim();
        if (!value.matches("[0-9]{1,4}([.][0-9]{1,2})?") || Double.parseDouble(value)<=0)
            throw new IllegalArgumentException("Enter a price from 0.01 to 9999.99.");
        int cents=new java.math.BigDecimal(value).movePointRight(2).intValueExact();
        String cat=(String)category.getSelectedItem();
        MenuList.Item old=adding ? null : selected();
        MenuList.Item match=data.menu.search(n);
        if (match!=null && match!=old) throw new IllegalArgumentException("Name already used.");
        if (adding) data.menu.add(new MenuList.Item(data.nextItem++,n,cat,cents));
        else old.update(n,cat,cents);
        changed("Menu saved");
    }
    void find() {
        MenuList.Item match=data.menu.search(input(name));
        if (match==null) throw new IllegalArgumentException("No match. Enter the full menu name.");
        int r=0;
        for (MenuList.Item p=data.menu.head; p!=match; p=p.next) r++;
        menu.setRowSelectionInterval(r,r);
        menu.scrollRectToVisible(menu.getCellRect(r,0,true));
    }
    void order() {
        MenuList.Item item=selected();
        String who=input(customer);
        try { qty.commitEdit(); }
        catch (java.text.ParseException e) { throw new IllegalArgumentException("Quantity must be 1 to 99."); }
        int count=(Integer)qty.getValue();
        OrderQueue.Order ticket=new OrderQueue.Order(data.nextOrder++,who,item.id,item.name,item.cents,count);
        data.pending.enqueue(ticket);
        changed("Ticket #"+ticket.number+" placed   |   RM "+money(ticket.total()));
        tabs.setSelectedIndex(1);
    }
    void serve() {
        OrderQueue.Order first=data.pending.dequeue();
        if (first==null) throw new IllegalArgumentException("No pending orders.");
        data.done.enqueue(first);
        changed("Served #"+first.number);
    }
    void cancel() {
        int r=queue.getSelectedRow();
        if (r<0) throw new IllegalArgumentException("Select a pending ticket.");
        OrderQueue.Order o=data.pending.cancel((Integer)queue.getValueAt(r,0));
        if (o==null) throw new IllegalArgumentException("Only pending tickets can be cancelled.");
        data.cancelled.push(o);
        changed("Cancelled #"+o.number);
    }
    void undo() {
        OrderQueue.Order o=data.cancelled.pop();
        if (o==null) throw new IllegalArgumentException("No cancellations to undo.");
        data.pending.enqueue(o);
        changed("Restored #"+o.number+" at the back of the queue");
    }
    void tickets(OrderQueue.Order first,String state) {
        for (OrderQueue.Order o=first; o!=null; o=o.next)
            model(queue).addRow(new Object[]{o.number,o.customer,o.food,o.quantity,money(o.total()),state});
    }
    void refresh() {
        model(menu).setRowCount(0);
        for (MenuList.Item p=data.menu.head; p!=null; p=p.next)
            model(menu).addRow(new Object[]{p.id,p.name,p.category,money(p.cents)});
        model(queue).setRowCount(0);
        tickets(data.pending.front,"Pending");
        tickets(data.cancelled.top,"Cancelled");
        tickets(data.done.front,"Served");
        model(ranking).setRowCount(0);
        int rank=1;
        for (MenuList.Item p:PopularitySort.rank(data.menu,data.done))
            model(ranking).addRow(new Object[]{rank++,p.name,p.sold});
        long sales=0;
        int count=0;
        for (OrderQueue.Order o=data.done.front; o!=null; o=o.next) {
            sales+=o.total();
            count++;
        }
        summary.setText("Served tickets: "+count+"     |     Total sales: RM "+money(sales));
    }
    void changed(String message) {
        refresh();
        try {
            data.save(file);
            status.setText(message+"    |    Saved to "+file.getFileName());
        } catch (Exception e) {
            status.setText("Unsaved changes. Retry save before closing.");
            JOptionPane.showMessageDialog(frame,"Cannot save: "+e.getMessage());
        }
    }
    public void start() {
        try { data.load(file); }
        catch (Exception e) {
            JOptionPane.showMessageDialog(null,"Cannot read "+file+"\n"+e.getMessage());
            frame.dispose();
            return;
        }
        menu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && menu.getSelectedRow()>=0) {
                MenuList.Item item=selected();
                name.setText(item.name);
                price.setText(money(item.cents));
                category.setSelectedItem(item.category);
            }
        });
        JPanel form=new JPanel(new GridLayout(2,1));
        form.add(row("Item",name,"RM",price,category,button("Search by name",this::find)));
        form.add(row(button("Add",()->edit(true)),button("Update",()->edit(false)),
            button("Delete",()->{
                MenuList.Item p=selected();
                if (JOptionPane.showConfirmDialog(frame,"Remove "+p.name+" from the active menu?",
                    "Delete",JOptionPane.YES_NO_OPTION)==0) {
                    data.menu.remove(p);
                    changed("Item removed");
                }
            }),"Select a row to edit or order."));
        page("Menu & ordering",form,menu,row("Customer",customer,"Quantity",qty,button("Place order",this::order)));
        page("Cashier",row("Pending tickets appear first, in serving order."),queue,
            row(button("Serve next",this::serve),button("Cancel selected",this::cancel),
                button("Undo last cancellation",this::undo)));
        page("Popularity",row("Active menu ranked by quantity served"),ranking,row(summary));
        JLabel title=new JLabel("  Campus Food Ordering");
        title.setFont(new Font("SansSerif",Font.BOLD,23));
        title.setOpaque(true);
        title.setBackground(new Color(15,76,72));
        title.setForeground(Color.WHITE);
        title.setPreferredSize(new Dimension(800,58));
        frame.add(title,BorderLayout.NORTH);
        frame.add(tabs);
        frame.add(row(button("Retry save",()->changed("Saved")),status),BorderLayout.SOUTH);
        status.setToolTipText(file.toString());
        changed("Ready");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(()->new GUIMain().start());
    }
}
