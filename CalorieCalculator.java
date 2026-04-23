import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;

public class CalorieCalculator extends JFrame implements ActionListener {
    private JTextField ageField, weightField, heightField, activityField, goalField;
    private JTextArea logArea;
    private JButton calculateButton, logMealButton, logExerciseButton, trackWeightButton;
    private double totalCalories = 0;
    private HashMap<String, Double> foodLog = new HashMap<>();
    private HashMap<String, Double> exerciseLog = new HashMap<>();

    public CalorieCalculator() {
        setTitle("Health Tracker");
        setSize(400, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        inputPanel.add(new JLabel("Age:"));
        ageField = new JTextField();
        inputPanel.add(ageField);

        inputPanel.add(new JLabel("Weight (kg):"));
        weightField = new JTextField();
        inputPanel.add(weightField);

        inputPanel.add(new JLabel("Height (cm):"));
        heightField = new JTextField();
        inputPanel.add(heightField);

        inputPanel.add(new JLabel("Activity Level (1-5):"));
        activityField = new JTextField();
        inputPanel.add(activityField);

        inputPanel.add(new JLabel("Goal (Maintain/Loss/Gain):"));
        goalField = new JTextField();
        inputPanel.add(goalField);
        
        JPanel buttonPanel = new JPanel(new GridLayout(1, 4, 5, 5));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        
        calculateButton = new JButton("Calculate");
        calculateButton.addActionListener(this);
        buttonPanel.add(calculateButton);

        logMealButton = new JButton("Meal");
        logMealButton.addActionListener(this);
        buttonPanel.add(logMealButton);

        logExerciseButton = new JButton("Exercise");
        logExerciseButton.addActionListener(this);
        buttonPanel.add(logExerciseButton);

        trackWeightButton = new JButton("Track Weight");
        trackWeightButton.addActionListener(this);
        buttonPanel.add(trackWeightButton);

        logArea = new JTextArea(10, 30);
        logArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        
        add(inputPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);
        add(scrollPane, BorderLayout.SOUTH);
        
        pack(); 
        setLocationRelativeTo(null);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == calculateButton) {
            calculateCalories();
        } else if (e.getSource() == logMealButton) {
            logMeal();
        } else if (e.getSource() == logExerciseButton) {
            logExercise();
        } else if (e.getSource() == trackWeightButton) {
            trackWeight();
        }
    }

    private void calculateCalories() {
        try {
            int age = Integer.parseInt(ageField.getText());
            double weight = Double.parseDouble(weightField.getText());
            double height = Double.parseDouble(heightField.getText());
            int activityLevel = Integer.parseInt(activityField.getText());
            String goal = goalField.getText().toLowerCase();

            if (age <= 0 || weight <= 0 || height <= 0 || activityLevel < 1 || activityLevel > 5) {
                JOptionPane.showMessageDialog(this, 
                    "Please enter valid values:\n" +
                    "- Age, weight, and height must be positive\n" +
                    "- Activity level must be between 1 and 5",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            double bmr = 10 * weight + 6.25 * height - 5 * age + 5;
            
            double[] activityMultipliers = {1.2, 1.375, 1.55, 1.725, 1.9};
            double maintenanceCalories = bmr * activityMultipliers[activityLevel - 1];

            if (goal.equals("loss")) {
                maintenanceCalories -= 500;
            } else if (goal.equals("gain")) {
                maintenanceCalories += 500;
            } else if (!goal.equals("maintain")) {
                JOptionPane.showMessageDialog(this, 
                    "Goal must be 'maintain', 'loss', or 'gain'",
                    "Invalid Goal", JOptionPane.ERROR_MESSAGE);
                return;
            }

            totalCalories = maintenanceCalories;
            logArea.setText("Daily Calorie Needs: " + String.format("%.2f", totalCalories) + " kcal\n");
            
            foodLog.clear();
            exerciseLog.clear();
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, 
                "Please enter valid numeric values", 
                "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void logMeal() {
        try {
            String meal = JOptionPane.showInputDialog(this, "Enter Meal Name:");
            if (meal == null || meal.trim().isEmpty()) return;
            
            String caloriesStr = JOptionPane.showInputDialog(this, "Enter Calories:");
            if (caloriesStr == null || caloriesStr.trim().isEmpty()) return;
            
            double calories = Double.parseDouble(caloriesStr);
            if (calories < 0) {
                JOptionPane.showMessageDialog(this, 
                    "Calories cannot be negative", 
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            foodLog.put(meal, calories);
            logArea.append("Logged Meal: " + meal + " - " + calories + " kcal\n");
            
            calculateRemainingCalories();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, 
                "Please enter a valid calorie value", 
                "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void logExercise() {
        try {
            String exercise = JOptionPane.showInputDialog(this, "Enter Exercise Name:");
            if (exercise == null || exercise.trim().isEmpty()) return;
            
            String caloriesStr = JOptionPane.showInputDialog(this, "Enter Calories Burned:");
            if (caloriesStr == null || caloriesStr.trim().isEmpty()) return;
            
            double caloriesBurned = Double.parseDouble(caloriesStr);
            if (caloriesBurned < 0) {
                JOptionPane.showMessageDialog(this, 
                    "Calories burned cannot be negative", 
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            exerciseLog.put(exercise, caloriesBurned);
            logArea.append("Logged Exercise: " + exercise + " - " + caloriesBurned + " kcal burned\n");
            
            calculateRemainingCalories();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, 
                "Please enter a valid calorie value", 
                "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void trackWeight() {
        try {
            String weightStr = JOptionPane.showInputDialog(this, "Enter New Weight (kg):");
            if (weightStr == null || weightStr.trim().isEmpty()) return;
            
            double newWeight = Double.parseDouble(weightStr);
            if (newWeight <= 0) {
                JOptionPane.showMessageDialog(this, 
                    "Weight must be positive", 
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            logArea.append("Weight Tracked: " + newWeight + " kg\n");
            
            weightField.setText(String.valueOf(newWeight));
            
            int recalculate = JOptionPane.showConfirmDialog(this, 
                "Would you like to recalculate calorie needs with your new weight?", 
                "Recalculate Calories", JOptionPane.YES_NO_OPTION);
                
            if (recalculate == JOptionPane.YES_OPTION) {
                calculateCalories();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, 
                "Please enter a valid weight value", 
                "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void calculateRemainingCalories() {
        double consumedCalories = foodLog.values().stream().mapToDouble(Double::doubleValue).sum();
        double burnedCalories = exerciseLog.values().stream().mapToDouble(Double::doubleValue).sum();
        double remainingCalories = totalCalories - consumedCalories + burnedCalories;
        
        logArea.append("Total Calories: " + String.format("%.2f", totalCalories) + " kcal\n");
        logArea.append("Consumed: " + String.format("%.2f", consumedCalories) + " kcal\n");
        logArea.append("Burned: " + String.format("%.2f", burnedCalories) + " kcal\n");
        logArea.append("Remaining: " + String.format("%.2f", remainingCalories) + " kcal\n");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CalorieCalculator());
    }
}