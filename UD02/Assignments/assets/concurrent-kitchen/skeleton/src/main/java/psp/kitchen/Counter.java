package psp.kitchen;

/**
 * The counter where cooks leave the orders and customers pick them up.
 * It can hold a limited number of orders.
 */
public interface Counter {

    /** Leaves an order on the counter. Waits while the counter is full. */
    void placeOrder(Order order) throws InterruptedException;

    /** Takes the oldest order of the counter. Waits while the counter is empty. */
    Order pickUpOrder() throws InterruptedException;

    /** Number of orders on the counter now. */
    int size();
}
