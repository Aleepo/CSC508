public class MenuList {
    public static class Item {
        final int id;
        String name, category;
        int cents; long sold;
        Item next;
        Item(int id, String name, String category, int cents) {
            this.id=id;
            update(name,category,cents);
        }
        void update(String name, String category, int cents) {
            this.name=name;
            this.category=category;
            this.cents=cents;
        }
    }

    Item head;
    // Insert at the front of the singly linked list.
    void add(Item item) {
        item.next=head;
        head=item;
    }

    // Linear search also works when the menu is not sorted.
    Item search(String name) {
        for (Item p=head; p!=null; p=p.next)
            if (p.name.equalsIgnoreCase(name)) return p;
        return null;
    }

    void remove(Item item) {
        Item previous=null;
        for (Item p=head; p!=null; p=p.next) {
            if (p==item) {
                if (previous==null) head=p.next;
                else previous.next=p.next;
                return;
            }
            previous=p;
        }
    }
}
