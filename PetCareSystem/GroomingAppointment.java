import java.util.List;

public class GroomingAppointment extends Appointment {
    private List<String> groomingServices;

    public GroomingAppointment(User user, List<String> groomingServices, String date) {
        super(user, date, groomingServices, "defaultTime", "defaultLocation");
        this.groomingServices = groomingServices;
    }

    public List<String> getGroomingServices() {
        return groomingServices;
    }

    @Override
    public void displayConfirmation() {
        System.out.println("\n=== Appointment Confirmation ===");
        System.out.println("Service Type: Grooming");
        System.out.println("Grooming Services: " + String.join(", ", groomingServices));
        System.out.println("Scheduled Date: " + getDate());
        System.out.println("Scheduled Time: " + getTime());
    }
}