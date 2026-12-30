public class PopularitySort {
    // Sort a copy so the original menu links stay intact.
    static MenuList.Item[] rank(MenuList menu, OrderQueue completed) {
        int size=0;
        for (MenuList.Item p=menu.head; p!=null; p=p.next) size++;
        MenuList.Item[] items=new MenuList.Item[size];
        int i=0;
        for (MenuList.Item p=menu.head; p!=null; p=p.next) {
            items[i++]=p;
            p.sold=0;
        }
        for (OrderQueue.Order o=completed.front; o!=null; o=o.next)
            for (MenuList.Item item:items)
                if (item.id==o.itemId) item.sold+=o.quantity;

        // Stable insertion sort, highest quantity first.
        for (i=1; i<size; i++) {
            MenuList.Item key=items[i];
            int j=i-1;
            while (j>=0 && items[j].sold<key.sold) {
                items[j+1]=items[j];
                j--;
            }
            items[j+1]=key;
        }
        return items;
    }
}
