import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;

public class JsonDemo {

    record Room(long id, String name, int capacity, boolean computers) {
    }

    public static void main(String[] args) throws Exception {
        ObjectMapper json = new ObjectMapper();

        // Java -> JSON (serialization)
        Room lab = new Room(3, "Computer lab B201", 24, true);
        String text = json.writeValueAsString(lab);
        System.out.println(text);

        // JSON -> Java (deserialization)
        Room copy = json.readValue(text, Room.class);
        System.out.println(copy.name());

        // A JSON array -> List<Room>
        String array = "[" + text + ", {\"id\":5,\"name\":\"Meeting room C001\",\"capacity\":8,\"computers\":false}]";
        List<Room> rooms = json.readValue(array, new TypeReference<List<Room>>() { });
        System.out.println(rooms.size() + " rooms, the second one: " + rooms.get(1).name());

        // Without classes: a tree of nodes
        JsonNode root = json.readTree(array);
        System.out.println(root.get(1).get("capacity").asInt());
        System.out.println(root.path(7).path("name").asText("missing"));
    }
}
