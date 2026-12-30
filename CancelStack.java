public class CancelStack {
    OrderQueue.Order top;
    void push(OrderQueue.Order order) {
        order.next=top;
        top=order;
    }
    OrderQueue.Order pop() {
        OrderQueue.Order last=top;
        if (last!=null) {
            top=last.next;
            last.next=null;
        }
        return last;
    }
}
