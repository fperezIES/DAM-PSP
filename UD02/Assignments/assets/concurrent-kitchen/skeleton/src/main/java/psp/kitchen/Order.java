package psp.kitchen;

/**
 * An order prepared by a cook.
 *
 * @param id   unique number of the order
 * @param dish name of the dish, for example "Burger"
 * @param cook name of the cook that prepared it
 */
public record Order(int id, String dish, String cook) {

    @Override
    public String toString() {
        return "#" + id + " " + dish;
    }
}
