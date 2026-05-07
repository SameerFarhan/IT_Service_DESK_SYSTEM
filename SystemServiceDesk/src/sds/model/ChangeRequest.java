package sds.model;
import sds.enums.Priority;

public class ChangeRequest extends Ticket {
    public ChangeRequest(int id, String title, String desc, Priority p, Employee e) {
        super(id, title, desc, p, e);
    }
    public String getType() { return "Change Request"; }
}