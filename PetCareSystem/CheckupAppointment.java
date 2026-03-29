import java.util.List;

public class CheckupAppointment extends Appointment {
    private String petBreed;
    private List<String> checkupServices;

    public CheckupAppointment(User user, String date, String time, String petBreed, List<String> checkupServices) {
        super(user, date, checkupServices, time, "defaultLocation"); // Adjust if your Appointment constructor differs
        this.petBreed = petBreed;
        this.checkupServices = checkupServices;
    }

    public List<String> getCheckupServices() {
        return checkupServices;
    }

    public String getPetBreed() {
        return petBreed;
    }

    @Override
    public String getServiceType() {
        return "Checkup";
    }

    @Override
    public void displayConfirmation() {
        System.out.println("\n=== Checkup Appointment Confirmation ===");
        System.out.println("Name: " + getUser().getName());
        System.out.println("Pet Breed: " + petBreed);
        System.out.println("Date: " + getDate());
        System.out.println("Time: " + getTime());
        System.out.println("CheckUp Services: " + String.join(", ", checkupServices));
    }
}
