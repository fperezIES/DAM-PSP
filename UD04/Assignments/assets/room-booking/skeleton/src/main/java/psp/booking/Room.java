package psp.booking;

/**
 * A room of the school that can be booked. Javalin converts it to JSON with Jackson:
 * {"id":3,"name":"Computer lab B201","capacity":24,"computers":true}
 */
public record Room(long id, String name, int capacity, boolean computers) {
}
