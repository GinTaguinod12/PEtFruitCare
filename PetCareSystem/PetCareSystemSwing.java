import java.awt.*;
import java.io.*;
import java.util.*;
import java.util.List;
import javax.sound.sampled.*;
import javax.swing.*;

public class PetCareSystemSwing extends JFrame {

    private User currentUser;

    public PetCareSystemSwing() {
        setTitle("Project: Tres Marias");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);

        // Background Panel with Image and Blue Color
        class BackgroundPanel extends JPanel {
            private Image backgroundImage;

            public BackgroundPanel(String imagePath) {
                try {
                    ImageIcon icon = new ImageIcon("Bulldog.gif");
                    backgroundImage = icon.getImage();
                } catch (Exception e) {
                    System.out.println("❌ Background image not found.");
                }

                setLayout(null);
                setOpaque(true);
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                // Darker NU blue
                g.setColor(new Color(0, 31, 63)); // #001f3f
                g.fillRect(0, 0, getWidth(), getHeight());

                if (backgroundImage != null) {
                    Graphics2D g2d = (Graphics2D) g.create();

                    // Set transparency (lower alpha = more transparent, here: 0.25f)
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.25f));

                    // Draw scaled image to fill the panel (zoom)
                    g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);

                    g2d.dispose();
                }
            }

        }

        BackgroundPanel mainPanel = new BackgroundPanel("backgroundImmages.png");
        mainPanel.setBackground(new Color(30, 58, 138));
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

        // Top Panel (Logo + University Name)
        JPanel topPanel = new JPanel();
        topPanel.setOpaque(false);
        topPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        topPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 15));

        JLabel logoLabel = new JLabel();
        try {
            ImageIcon logoIcon = new ImageIcon("backgroundImmage.png");
            Image logoImage = logoIcon.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
            logoLabel.setIcon(new ImageIcon(logoImage));
        } catch (Exception e) {
            logoLabel.setText("Logo");
            logoLabel.setForeground(Color.WHITE);
        }

        JLabel universityLabel = new JLabel("PetFruit Care");
        universityLabel.setFont(new Font("Georgia", Font.ITALIC | Font.BOLD, 40));
        universityLabel.setForeground(Color.WHITE);

        topPanel.add(logoLabel);
        topPanel.add(universityLabel);

        // Welcome Message
        JLabel welcomeLabel = new JLabel("WELCOME");
        welcomeLabel.setForeground(new Color(255, 215, 0));
        welcomeLabel.setFont(new Font("Georgia", Font.ITALIC | Font.BOLD, 34));
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 5, 0));

        JLabel subTitleLabel = new JLabel("Pet Care System");
        subTitleLabel.setForeground(Color.WHITE);
        subTitleLabel.setFont(new Font("Courier New", Font.BOLD, 20));
        subTitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        subTitleLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 20, 0));

        // Buttons
        JButton registerBtn = createStyledButton("Register", "register.png");
        JButton bookBtn = createStyledButton("Book Service", "book.png");
        JButton rescheduleBtn = createStyledButton("Reschedule Appointment", "reschedule.png");
        JButton helpBtn = createStyledButton("Help", "help.png");
        JButton generateAppointmentButton = createStyledButton("Generate Appointment", "generate.png");
        JButton exitBtn = createStyledButton("Exit", "exit.png");

        registerBtn.addActionListener(e -> registerUser());
        bookBtn.addActionListener(e -> bookService());
        rescheduleBtn.addActionListener(e -> rescheduleAppointment());
        helpBtn.addActionListener(e -> showHelpDialog());
        generateAppointmentButton.addActionListener(e -> {
            // Create a modal dialog with a progress bar and GIF
            JDialog loadingDialog = new JDialog(this, "Generating Appointments...", true);
            loadingDialog.setSize(400, 150);
            loadingDialog.setLocationRelativeTo(this);
            loadingDialog.setLayout(new BorderLayout());

            // Loading text
            JLabel loadingLabel = new JLabel("Please wait, generating appointments...", JLabel.CENTER);
            loadingLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            loadingDialog.add(loadingLabel, BorderLayout.NORTH);

            // Load GIF
            JLabel gifLabel = new JLabel();
            try {
                ImageIcon gifIcon = new ImageIcon("loading.gif");
                gifLabel.setIcon(gifIcon);
            } catch (Exception ex) {
                gifLabel.setText("Loading...");
                gifLabel.setHorizontalAlignment(JLabel.CENTER);
            }

            loadingDialog.add(gifLabel, BorderLayout.WEST);

            // Progress bar
            JProgressBar progressBar = new JProgressBar(0, 100);
            progressBar.setValue(0);
            progressBar.setStringPainted(true);
            loadingDialog.add(progressBar, BorderLayout.CENTER);

            // Background task
            SwingWorker<Void, Integer> worker = new SwingWorker<>() {
                @Override
                protected Void doInBackground() throws Exception {
                    for (int i = 0; i <= 100; i += 5) {
                        Thread.sleep(100);
                        publish(i);
                    }
                    return null;
                }

                @Override
                protected void process(java.util.List<Integer> chunks) {
                    int latestProgress = chunks.get(chunks.size() - 1);
                    progressBar.setValue(latestProgress);
                }

                @Override
                protected void done() {
                    loadingDialog.dispose(); // Close loading

                    // 🔊 Play sound effect
                    try {
                        File soundFile = new File("ding.wav");
                        AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundFile);
                        Clip clip = AudioSystem.getClip();
                        clip.open(audioStream);
                        clip.start();
                    } catch (Exception soundEx) {
                        System.out.println("⚠️ Failed to play sound: " + soundEx.getMessage());
                    }

                    // ✅ Show appointments
                    showAppointments();

                    // ✅ Confirmation popup
                    JOptionPane.showMessageDialog(null, "✅ Appointments successfully generated!",
                            "Done", JOptionPane.INFORMATION_MESSAGE);
                }
            };

            worker.execute();
            loadingDialog.setVisible(true);
        });

        exitBtn.addActionListener(e -> System.exit(0));

        // Button Panel
        JPanel buttonPanel = new JPanel(new GridLayout(3, 3, 15, 15));
        buttonPanel.setOpaque(false);
        buttonPanel.setMaximumSize(new Dimension(500, 230));
        buttonPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        buttonPanel.add(registerBtn);
        buttonPanel.add(bookBtn);
        buttonPanel.add(rescheduleBtn);
        buttonPanel.add(generateAppointmentButton);
        buttonPanel.add(helpBtn);
        buttonPanel.add(exitBtn);

        // Add all components to main panel
        mainPanel.add(Box.createVerticalStrut(30));
        mainPanel.add(topPanel);
        mainPanel.add(welcomeLabel);
        mainPanel.add(subTitleLabel);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(buttonPanel);
        mainPanel.add(Box.createVerticalGlue());

        add(mainPanel);
        setVisible(true);
    }

    private void showHelpDialog() {
        String helpMessage = """
                🐾 Welcome to the Pet Care System! Here's how to use it:

                1️⃣ Register – Start by entering your name, email, and your pet's details.
                   This step is required before any appointment.

                2️⃣ Book Service – After registration, choose between Grooming or Checkup.
                   You'll pick a date, time, and specific services.

                3️⃣ Reschedule – If you need to change the time or date of an appointment,
                   use this option and follow the prompts.

                4️⃣ Generate – View and display all your upcoming scheduled appointments.

                5️⃣ Help – Opens this guide so you can understand how to use the system.

                6️⃣ Exit – Closes the application.

                ℹ️ Tip: Only one appointment can be booked per time slot.Make sure to book early to reserve your preferred time!
                """;

        JTextArea textArea = new JTextArea(helpMessage);
        textArea.setWrapStyleWord(true);
        textArea.setLineWrap(true);
        textArea.setEditable(false);
        textArea.setBackground(null);
        textArea.setFont(new Font("Verdana", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(450, 300));

        JOptionPane.showMessageDialog(this, scrollPane, "How to Use", JOptionPane.INFORMATION_MESSAGE);
    }

    private JButton createStyledButton(String text, String iconPath) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setFont(new Font("Courier New", Font.BOLD, 16));
        button.setForeground(new Color(12, 26, 64)); // dark blue text
        button.setBackground(new Color(255, 215, 0)); // gold
        button.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(220, 45));
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setIconTextGap(15); // spacing between icon and text

        // Load PNG icon
        try {
            ImageIcon icon = new ImageIcon(iconPath);
            Image scaledImage = icon.getImage().getScaledInstance(25, 25, Image.SCALE_SMOOTH);
            button.setIcon(new ImageIcon(scaledImage));
        } catch (Exception e) {
            System.out.println("Icon not found: " + iconPath);
        }

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(255, 245, 130)); // glowing gold
                button.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 3));
                button.setForeground(new Color(0, 0, 64));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(255, 215, 0));
                button.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
                button.setForeground(new Color(12, 26, 64));
            }
        });

        return button;
    }

    private void registerUser() {
        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField petNameField = new JTextField();

        String[] petTypes = { "Dog", "Cat", "Bird", "Rabbit", "Hamster", "Others" };
        JComboBox<String> petTypeCombo = new JComboBox<>(petTypes);
        JTextField specificPetField = new JTextField();

        // Panel na maglalaman ng label at field for 'Others'
        JPanel othersPanel = new JPanel(new GridLayout(0, 1));
        JLabel othersLabel = new JLabel("Specify here:");
        othersPanel.add(othersLabel);
        othersPanel.add(specificPetField);
        othersPanel.setVisible(false); // default na nakatago

        // Show/hide based on selection
        petTypeCombo.addActionListener(e -> {
            String selected = (String) petTypeCombo.getSelectedItem();
            othersPanel.setVisible("Others".equals(selected));
        });

        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.add(new JLabel("Your Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Pet's Name:"));
        panel.add(petNameField);
        panel.add(new JLabel("Pet's Type:"));
        panel.add(petTypeCombo);
        panel.add(othersPanel); // add the entire panel here

        int result = JOptionPane.showConfirmDialog(this, panel, "Register User",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String selectedType = (String) petTypeCombo.getSelectedItem();
            String finalPetType = selectedType.equals("Others") ? specificPetField.getText() : selectedType;

            currentUser = new User(
                    nameField.getText(),
                    emailField.getText(),
                    petNameField.getText(),
                    finalPetType);

            JOptionPane.showMessageDialog(this, "✅ Registered successfully!");

            int proceed = JOptionPane.showConfirmDialog(this,
                    "🎉 Welcome, " + currentUser.getName() + "!\nWould you like to book an appointment now?",
                    "Greetings",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);

            if (proceed == JOptionPane.YES_OPTION) {
                bookService();
            } else {
                JOptionPane.showMessageDialog(this, "You can book anytime from the main menu.");
            }
        }
    }

    private void bookService() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, "❗ Please register first before booking.");
            return;
        }

        String[] options = { "Grooming", "Checkup" };
        String serviceChoice = (String) JOptionPane.showInputDialog(this, "Choose service:",
                "Service Type", JOptionPane.PLAIN_MESSAGE, null, options, "Grooming");

        if (serviceChoice == null)
            return;

        Appointment appointment = null;
        String date = JOptionPane.showInputDialog(this, "Enter date (YYYY-MM-DD):");
        String time;

        while (true) {
            time = JOptionPane.showInputDialog(this, "Enter time (HH:MM, 24-hour):");
            if (!isSlotTaken(date, time))
                break;
            JOptionPane.showMessageDialog(this, "❌ Time slot already booked! Try again.");
        }

        if (serviceChoice.equals("Grooming")) {
            List<String> groomingServices = new ArrayList<>();
            JCheckBox[] optionsGrooming = {
                    new JCheckBox("Bath"),
                    new JCheckBox("Haircut"),
                    new JCheckBox("Nail Trim"),
                    new JCheckBox("Ear Cleaning")
            };

            JPanel groomingPanel = new JPanel(new GridLayout(0, 1));
            groomingPanel.add(new JLabel("Select Grooming Services:"));
            for (JCheckBox cb : optionsGrooming)
                groomingPanel.add(cb);

            int result = JOptionPane.showConfirmDialog(this, groomingPanel, "Grooming Services",
                    JOptionPane.OK_CANCEL_OPTION);

            if (result == JOptionPane.OK_OPTION) {
                for (JCheckBox cb : optionsGrooming) {
                    if (cb.isSelected())
                        groomingServices.add(cb.getText());
                }
            }

            appointment = new GroomingAppointment(currentUser, groomingServices, date);
        } else {
            String breed = JOptionPane.showInputDialog(this, "Enter your pet's breed:");
            currentUser.setPetBreed(breed);

            // 🔧 Move declaration here
            List<String> checkupServices = new ArrayList<>();

            JCheckBox[] optionsCheckup = {
                    new JCheckBox("Vaccination"),
                    new JCheckBox("Deworming"),
                    new JCheckBox("General Examination"),
                    new JCheckBox("Dental Check")
            };

            JPanel checkupPanel = new JPanel(new GridLayout(0, 1));
            checkupPanel.add(new JLabel("Select Checkup Services:"));
            for (JCheckBox cb : optionsCheckup)
                checkupPanel.add(cb);

            int checkupResult = JOptionPane.showConfirmDialog(this, checkupPanel, "Checkup Services",
                    JOptionPane.OK_CANCEL_OPTION);
            if (checkupResult == JOptionPane.OK_OPTION) {
                for (JCheckBox cb : optionsCheckup) {
                    if (cb.isSelected()) {
                        checkupServices.add(cb.getText());
                    }
                }

                if (checkupServices.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "❗ No checkup services selected. Appointment canceled.");
                    return;
                }

                appointment = new CheckupAppointment(currentUser, date, time, breed, checkupServices);
            } else {
                JOptionPane.showMessageDialog(this, "❗ Appointment canceled.");
                return;
            }

        }

        appointment.setDate(date);
        appointment.setTime(time);
        appointment.displayConfirmation();
        saveAppointmentToFile(appointment);
        JOptionPane.showMessageDialog(this, "✅ Appointment booked successfully!");
    }

    private boolean isSlotTaken(String date, String time) {
        try (BufferedReader reader = new BufferedReader(new FileReader("appointments.txt"))) {
            String line;
            boolean dateMatch = false;

            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Scheduled Date: ")) {
                    String bookedDate = line.substring(16).trim();
                    dateMatch = bookedDate.equals(date);
                }

                if (line.startsWith("Scheduled Time: ") && dateMatch) {
                    String bookedTime = line.substring(16).trim();
                    if (bookedTime.equals(time))
                        return true;
                    dateMatch = false;
                }
            }
        } catch (IOException ignored) {
        }
        return false;
    }

    private void cancelAppointmentByUser() {
        String dateToCancel = JOptionPane.showInputDialog(this, "Enter the appointment date to cancel (YYYY-MM-DD):");
        if (dateToCancel == null || dateToCancel.trim().isEmpty())
            return;

        String timeToCancel = JOptionPane.showInputDialog(this, "Enter the appointment time to cancel (HH:MM):");
        if (timeToCancel == null || timeToCancel.trim().isEmpty())
            return;

        File file = new File("appointments.txt");
        File tempFile = new File("appointments_temp.txt");

        boolean found = false;

        try (
                BufferedReader reader = new BufferedReader(new FileReader(file));
                BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))) {
            String line;
            boolean isMatch = false;
            List<String> buffer = new ArrayList<>();

            while ((line = reader.readLine()) != null) {
                buffer.add(line);

                if (line.startsWith("Email: ") && line.substring(7).trim().equals(currentUser.getEmail())) {
                    isMatch = true;
                }

                if (line.startsWith("Scheduled Date: ") && isMatch && line.substring(16).trim().equals(dateToCancel)) {
                    String timeLine = reader.readLine(); // Read the next line for Scheduled Time
                    if (timeLine != null && timeLine.startsWith("Scheduled Time: ")
                            && timeLine.substring(16).trim().equals(timeToCancel)) {
                        found = true;
                        buffer.clear(); // Clear this block
                        // Skip writing the timeLine and the rest of the block
                        while ((line = reader.readLine()) != null && !line.equals("-------------------------")) {
                            // Skip lines
                        }
                        continue;
                    } else if (timeLine != null) {
                        buffer.add(timeLine); // Re-add if not a match
                    }
                }

                if (line.equals("-------------------------")) {
                    if (!buffer.isEmpty()) {
                        for (String bLine : buffer) {
                            writer.write(bLine + "\n");
                        }
                        buffer.clear();
                    }
                    isMatch = false;
                }
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "❌ Error canceling appointment.");
            return;
        }

        if (found) {
            if (file.delete() && tempFile.renameTo(file)) {
                JOptionPane.showMessageDialog(this, "✅ Appointment canceled successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "❌ Failed to update appointment file.");
            }
        } else {
            tempFile.delete();
            JOptionPane.showMessageDialog(this, "❗ Appointment not found with that date and time.");
        }
    }

    private void showAppointments() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, "❗ Please register or login first.");
            return;
        }

        JTextArea textArea = new JTextArea(20, 40);
        textArea.setEditable(false);
        textArea.setFont(new Font("Courier", Font.ITALIC, 12));

        StringBuilder userAppointments = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader("appointments.txt"))) {
            String line;
            boolean isMatch = false;

            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Email: ") && line.substring(7).trim().equals(currentUser.getEmail())) {
                    isMatch = true;
                }

                if (isMatch) {
                    userAppointments.append(line).append("\n");
                    if (line.equals("-------------------------")) {
                        isMatch = false;
                    }
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "❌ Error reading appointments file.");
            return;
        }

        if (userAppointments.length() == 0) {
            JOptionPane.showMessageDialog(this, "⚠ No appointments found.");
            return;
        }

        textArea.setText(userAppointments.toString());
        JScrollPane scrollPane = new JScrollPane(textArea);

        // Buttons
        JButton okButton = new JButton("✅ OK");
        JButton cancelButton = new JButton("❌ Cancel Appointment");
        JButton rescheduleButton = new JButton("🕒 Reschedule");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        buttonPanel.add(rescheduleButton);

        JPanel dialogPanel = new JPanel(new BorderLayout());
        dialogPanel.add(scrollPane, BorderLayout.CENTER);
        dialogPanel.add(buttonPanel, BorderLayout.SOUTH);

        JDialog dialog = new JDialog(this, "🗓 Your Appointments", true);
        dialog.setContentPane(dialogPanel);
        dialog.pack();
        dialog.setLocationRelativeTo(this);

        // Button Actions
        okButton.addActionListener(e -> dialog.dispose());

        cancelButton.addActionListener(e -> {
            dialog.dispose();
            cancelAppointmentByUser(); // Must be implemented elsewhere
        });

        rescheduleButton.addActionListener(e -> {
            dialog.dispose();
            rescheduleAppointment(); // Connect to your working reschedule logic
        });

        dialog.setVisible(true);
    }

    private void saveAppointmentToFile(Appointment appointment) {
        try (FileWriter writer = new FileWriter("appointments.txt", true)) {
            writer.write("=== New Appointment ===\n");
            writer.write("Name: " + appointment.getUser().getName() + "\n");
            writer.write("Email: " + appointment.getUser().getEmail() + "\n");
            writer.write("Pet Name: " + appointment.getUser().getPetName() + "\n");
            writer.write("Pet Type: " + appointment.getUser().getPetType() + "\n");
            writer.write("Pet Breed: " + appointment.getUser().getPetBreed() + "\n");

            if (appointment instanceof CheckupAppointment checkup) {
                writer.write("Service Type: Checkup\n");
                List<String> services = checkup.getCheckupServices();
                writer.write("Checkup Services:\n");
                if (services != null && !services.isEmpty()) {
                    for (String service : services) {
                        writer.write("- " + service + "\n");
                    }
                } else {
                    writer.write("- No checkup services selected\n");
                }

            } else if (appointment instanceof GroomingAppointment grooming) {
                writer.write("Service Type: Grooming\n");
                List<String> services = grooming.getGroomingServices();
                writer.write("Grooming Services:\n");
                if (services != null && !services.isEmpty()) {
                    for (String service : services) {
                        writer.write("- " + service + "\n");
                    }
                } else {
                    writer.write("- No grooming services selected\n");
                }
            }

            writer.write("Scheduled Date: " + appointment.getDate() + "\n");
            writer.write("Scheduled Time: " + appointment.getTime() + "\n");
            writer.write("-------------------------\n");

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "❌ Error saving appointment.");
        }
    }

    private void rescheduleAppointment() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, "❗ Please register first before rescheduling.");
            return;
        }

        String email = currentUser.getEmail();
        String dateToFind = JOptionPane.showInputDialog(this, "Enter current appointment date (YYYY-MM-DD):");
        if (dateToFind == null || dateToFind.trim().isEmpty())
            return;

        String timeToFind = JOptionPane.showInputDialog(this, "Enter current appointment time (HH:MM, 24-hour):");
        if (timeToFind == null || timeToFind.trim().isEmpty())
            return;

        File file = new File("appointments.txt");
        File tempFile = new File("appointments_temp.txt");

        boolean found = false;

        try (BufferedReader reader = new BufferedReader(new FileReader(file));
                BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))) {

            String line;
            boolean isMatch = false;
            List<String> buffer = new ArrayList<>();

            while ((line = reader.readLine()) != null) {
                buffer.add(line);

                if (line.startsWith("Email: ") && line.substring(7).trim().equals(email)) {
                    isMatch = true;
                }

                if (line.equals("-------------------------")) {
                    boolean matchDateTime = false;
                    for (String bLine : buffer) {
                        if (bLine.startsWith("Scheduled Date: ") && isMatch &&
                                bLine.substring(16).trim().equals(dateToFind)) {
                            for (String tLine : buffer) {
                                if (tLine.startsWith("Scheduled Time: ") &&
                                        tLine.substring(16).trim().equals(timeToFind)) {
                                    matchDateTime = true;
                                    break;
                                }
                            }
                        }
                    }

                    if (matchDateTime) {
                        found = true;

                        // Prompt for new date
                        String newDate;
                        while (true) {
                            newDate = JOptionPane.showInputDialog(this, "Enter new date (YYYY-MM-DD):");
                            if (newDate == null || newDate.trim().isEmpty())
                                return;
                            if (!isValidDate(newDate)) {
                                JOptionPane.showMessageDialog(this, "❌ Invalid date format! Try again.");
                                continue;
                            }
                            break;
                        }

                        // Prompt for new time
                        String newTime;
                        while (true) {
                            newTime = JOptionPane.showInputDialog(this, "Enter new time (HH:MM, 24-hour):");
                            if (newTime == null || newTime.trim().isEmpty())
                                return;
                            if (!isValidTime(newTime)) {
                                JOptionPane.showMessageDialog(this, "❌ Invalid time format! Use HH:MM (e.g., 14:30)");
                                continue;
                            }
                            if (isSlotTaken(newDate, newTime)) {
                                JOptionPane.showMessageDialog(this, "❌ Time slot already booked! Try another time.");
                                continue;
                            }
                            break;
                        }

                        // Update the block
                        for (int i = 0; i < buffer.size(); i++) {
                            if (buffer.get(i).startsWith("Scheduled Date: ")) {
                                buffer.set(i, "Scheduled Date: " + newDate);
                            } else if (buffer.get(i).startsWith("Scheduled Time: ")) {
                                buffer.set(i, "Scheduled Time: " + newTime);
                            }
                        }
                    }

                    // Write the whole block
                    for (String bLine : buffer) {
                        writer.write(bLine + "\n");
                    }
                    buffer.clear();
                    isMatch = false;
                }
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "❌ Error while rescheduling appointment.");
            return;
        }

        if (found) {
            if (file.delete() && tempFile.renameTo(file)) {
                JOptionPane.showMessageDialog(this, "✅ Appointment rescheduled successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "❌ Failed to update appointment file.");
            }
        } else {
            tempFile.delete();
            JOptionPane.showMessageDialog(this, "❗ Appointment not found with given details.");
        }
    }

    private boolean isValidDate(String newDate) {
        java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd");
        try {
            java.time.LocalDate.parse(newDate, dtf);
            return true;
        } catch (java.time.format.DateTimeParseException e) {
            return false;
        }
    }

    private boolean isValidTime(String time) {
        return time.matches("([01]\\d|2[0-3]):[0-5]\\d");
    }

    // User class
    static class User {
        private String name, email, petName, petType, petBreed;

        public User(String name, String email, String petName, String petType) {
            this.name = name;
            this.email = email;
            this.petName = petName;
            this.petType = petType;
            this.petBreed = "";
        }

        public String getName() {
            return name;
        }

        public String getEmail() {
            return email;
        }

        public String getPetName() {
            return petName;
        }

        public String getPetType() {
            return petType;
        }

        public String getPetBreed() {
            return petBreed;
        }

        public void setPetBreed(String breed) {
            this.petBreed = breed;
        }
    }

    // Abstract Appointment class
    static abstract class Appointment {
        private User user;
        private String date;
        private String time;

        public Appointment(User user) {
            this.user = user;
        }

        public User getUser() {
            return user;
        }

        public String getDate() {
            return date;
        }

        public String getTime() {
            return time;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public void setTime(String time) {
            this.time = time;
        }

        public abstract void displayConfirmation();
    }

    // GroomingAppointment subclass
    static class GroomingAppointment extends Appointment {
        private List<String> groomingServices;

        public GroomingAppointment(User user, List<String> groomingServices, String date) {
            super(user);
            this.groomingServices = groomingServices;
            setDate(date);
        }

        public List<String> getGroomingServices() {
            return groomingServices;
        }

        @Override
        public void displayConfirmation() {
            JOptionPane.showMessageDialog(null,
                    "Appointment confirmed for grooming services on " + getDate() + ".");
        }
    }

    // CheckupAppointment subclass
    static class CheckupAppointment extends Appointment {
        private String petBreed;
        private List<String> checkupServices;

        public CheckupAppointment(User user, String date, String time, String petBreed, List<String> checkupServices) {
            super(user);
            this.petBreed = petBreed;
            this.checkupServices = checkupServices;
            setDate(date);
            setTime(time);
        }

        public List<String> getCheckupServices() {
            return checkupServices;
        }

        public String getPetBreed() {
            return petBreed;
        }

        @Override
        public void displayConfirmation() {
            JOptionPane.showMessageDialog(null,
                    "Appointment confirmed for checkup services on " + getDate() + " at " + getTime() + ".");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(PetCareSystemSwing::new);
    }
}