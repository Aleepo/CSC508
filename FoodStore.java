import java.io.*;
import java.nio.file.*;
import java.util.*;

public class FoodStore {
    MenuList menu=new MenuList();
    OrderQueue pending=new OrderQueue(), done=new OrderQueue();
    CancelStack cancelled=new CancelStack();
    int nextItem=1, nextOrder=1;

    void load(Path file) throws IOException {
        if (Files.notExists(file) || Files.size(file)==0) {
            menu.add(new MenuList.Item(nextItem++,"Teh Ais","Drink",200));
            menu.add(new MenuList.Item(nextItem++,"Mee Goreng","Food",450));
            menu.add(new MenuList.Item(nextItem++,"Nasi Lemak","Food",350));
            return;
        }
        List<String> lines=Files.readAllLines(file);
        String[] header=lines.get(0).split("\t");
        if (!header[0].equals("Campus1")) throw new IOException("Unknown data format");
        nextItem=Integer.parseInt(header[1]);
        nextOrder=Integer.parseInt(header[2]);
        for (int i=1; i<lines.size(); i++) {
            String[] a=lines.get(i).split("\t");
            int id=Integer.parseInt(a[1]);
            if (a[0].equals("M")) {
                menu.add(new MenuList.Item(id,a[2],a[3],Integer.parseInt(a[4])));
            } else {
                OrderQueue.Order o=new OrderQueue.Order(id,a[2],Integer.parseInt(a[3]),
                    a[4],Integer.parseInt(a[5]),Integer.parseInt(a[6]));
                switch(a[0]) {
                    case "P": pending.enqueue(o); break;
                    case "D": done.enqueue(o); break;
                    case "C": cancelled.push(o); break;
                    default: throw new IOException("Unknown record");
                }
            }
        }
    }

    void records(List<String> lines,String type,OrderQueue.Order first) {
        for (OrderQueue.Order o=first; o!=null; o=o.next)
            lines.add(type+"\t"+o.number+"\t"+o.customer+"\t"+o.itemId+"\t"+
                      o.food+"\t"+o.cents+"\t"+o.quantity);
    }

    void save(Path file) throws IOException {
        List<String> lines=new ArrayList<>();
        lines.add("Campus1\t"+nextItem+"\t"+nextOrder);
        // Reverse the two front-inserted structures before reloading.
        for (MenuList.Item p=menu.head; p!=null; p=p.next)
            lines.add("M\t"+p.id+"\t"+p.name+"\t"+p.category+"\t"+p.cents);
        Collections.reverse(lines.subList(1,lines.size()));
        records(lines,"P",pending.front);
        records(lines,"D",done.front);
        int start=lines.size();
        records(lines,"C",cancelled.top);
        Collections.reverse(lines.subList(start,lines.size()));
        Path temp=Files.createTempFile(file.toAbsolutePath().getParent(),"food",".tmp");
        Files.write(temp,lines);
        Files.move(temp,file,StandardCopyOption.REPLACE_EXISTING);
    }
}
