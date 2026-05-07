package sds.model;
import sds.enums.Priority;

public class Problem extends Ticket {
    public Problem(int id, String title, String desc, Priority p, Employee e) {
        super(id, title, desc, p, e);
    }
    public String getType() { return "Problem"; }
}