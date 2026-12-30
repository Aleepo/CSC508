public class OrderQueue {
    // Snapshot the name and price so later menu edits cannot change a bill.
    public static class Order {
        final int number, itemId, cents, quantity;
        final String customer, food;
        Order next;
        Order(int number,String customer,int itemId,String food,int cents,int quantity) {
            this.number=number;
            this.customer=customer;
            this.itemId=itemId;
            this.food=food;
            this.cents=cents;
            this.quantity=quantity;
        }
        long total() { return (long)cents*quantity; }
    }

    Order front, rear;
    void enqueue(Order order) {
        order.next=null;
        if (rear==null) front=order;
        else rear.next=order;
        rear=order;
    }
    Order dequeue() {
        Order first=front;
        if (first!=null) {
            front=first.next;
            if (front==null) rear=null;
            first.next=null;
        }
        return first;
    }
    // Remove one pending ticket without changing the order of the others.
    Order cancel(int number) {
        if (front==null) return null;
        if (front.number==number) return dequeue();
        for (Order p=front; p.next!=null; p=p.next) {
            if (p.next.number==number) {
                Order found=p.next;
                p.next=found.next;
                if (found==rear) rear=p;
                found.next=null;
                return found;
            }
        }
        return null;
    }
}
