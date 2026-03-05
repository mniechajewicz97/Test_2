import java.util.ArrayList;
import java.util.List;

public class Mother {
    private int id;
    private String name;
    private int age;
    private List<Newborn> newborns;

    public Mother(int id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.newborns = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }
    public List<Newborn> getNewborns() {
        return List.copyOf(newborns);
    }
    public void addNewborn(Newborn newborn) {
        this.newborns.add(newborn);
    }
}
