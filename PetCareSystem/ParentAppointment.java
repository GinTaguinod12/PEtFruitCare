// Parent Class
public class ParentAppointment {
    protected User user;
    protected String date;
    protected String time;

    public ParentAppointment(User user, String date, String time) {
        this.user = user;
        this.date = date;
        this.time = time;
    }

    public void displayConfirmation() {
        System.out.println("=== General Appointment ===");
        System.out.println("Name: " + user.getName());
        System.out.println("Date: " + date);
        System.out.println("Time: " + time);
    }
}