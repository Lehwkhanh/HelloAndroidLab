package com.example.helloandroidlab;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private static final String KEY_CURRENT_NUMBER = "KEY_CURRENT_NUMBER";
    private static final String KEY_OPERAND1 = "KEY_OPERAND1";
    private static final String KEY_PENDING_OPERATOR = "KEY_PENDING_OPERATOR";
    private static final String KEY_OPERATOR_CLICKED = "KEY_OPERATOR_CLICKED";

    TextView displayTextView;
    Button button0, button1, button2, button3, button4, button5, button6, button7, button8, button9;
    Button buttonCong, buttonTru, buttonNhan, buttonChia;
    Button buttonEqua, buttonDel;

    StringBuilder currentNumber;
    double operand1 = Double.NaN;
    String pendingOperator = "";
    boolean operatorClicked = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        displayTextView = findViewById(R.id.textView2);
        currentNumber = new StringBuilder();

        // Number buttons
        button0 = findViewById(R.id.button0);
        button1 = findViewById(R.id.button1);
        button2 = findViewById(R.id.button2);
        button3 = findViewById(R.id.button3);
        button4 = findViewById(R.id.button4);
        button5 = findViewById(R.id.button5);
        button6 = findViewById(R.id.button6);
        button7 = findViewById(R.id.button7);
        button8 = findViewById(R.id.button8);
        button9 = findViewById(R.id.button9);

        // Operator buttons
        buttonCong = findViewById(R.id.buttoncong);
        buttonTru = findViewById(R.id.buttontru);
        buttonNhan = findViewById(R.id.buttonnhan);
        buttonChia = findViewById(R.id.buttonchia);

        // Action buttons
        buttonEqua = findViewById(R.id.buttonequa);
        buttonDel = findViewById(R.id.buttondel);

        // Set click listeners
        button0.setOnClickListener(this);
        button1.setOnClickListener(this);
        button2.setOnClickListener(this);
        button3.setOnClickListener(this);
        button4.setOnClickListener(this);
        button5.setOnClickListener(this);
        button6.setOnClickListener(this);
        button7.setOnClickListener(this);
        button8.setOnClickListener(this);
        button9.setOnClickListener(this);

        buttonCong.setOnClickListener(this);
        buttonTru.setOnClickListener(this);
        buttonNhan.setOnClickListener(this);
        buttonChia.setOnClickListener(this);

        buttonEqua.setOnClickListener(this);
        buttonDel.setOnClickListener(this);

        if (savedInstanceState != null) {
            currentNumber.append(savedInstanceState.getString(KEY_CURRENT_NUMBER, "0"));
            operand1 = savedInstanceState.getDouble(KEY_OPERAND1, Double.NaN);
            pendingOperator = savedInstanceState.getString(KEY_PENDING_OPERATOR, "");
            operatorClicked = savedInstanceState.getBoolean(KEY_OPERATOR_CLICKED, false);
            updateDisplay();
        } else {
            clearCalculator();
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_CURRENT_NUMBER, currentNumber.toString());
        outState.putDouble(KEY_OPERAND1, operand1);
        outState.putString(KEY_PENDING_OPERATOR, pendingOperator);
        outState.putBoolean(KEY_OPERATOR_CLICKED, operatorClicked);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.button0 || id == R.id.button1 || id == R.id.button2 || id == R.id.button3 ||
                id == R.id.button4 || id == R.id.button5 || id == R.id.button6 || id == R.id.button7 ||
                id == R.id.button8 || id == R.id.button9) {
            handleNumberClick(((Button) v).getText().toString());
        } else if (id == R.id.buttoncong || id == R.id.buttontru || id == R.id.buttonnhan || id == R.id.buttonchia) {
            handleOperatorClick(((Button) v).getText().toString());
        } else if (id == R.id.buttonequa) {
            handleEqualsClick();
        } else if (id == R.id.buttondel) {
            handleDeleteClick();
        }
        updateDisplay();
    }

    private void handleNumberClick(String number) {
        if (currentNumber.toString().equals("Error")) {
            currentNumber.setLength(0); // Clear error before appending new number
        }
        if (operatorClicked) { // Start new number after operator
            currentNumber.setLength(0);
            operatorClicked = false;
        }
        if (currentNumber.toString().equals("0") && number.equals("0")) {
            return; // Avoid multiple leading zeros
        }
        if (currentNumber.toString().equals("0") && !number.equals(".")) { // Assuming you might add a decimal point button later
            currentNumber.setLength(0); // Replace leading zero
        }
        if (currentNumber.length() < 16) { // Limit number length
            currentNumber.append(number);
        }
    }

    private void handleOperatorClick(String op) {
        if (currentNumber.toString().equals("Error")) return; // Don't process if error is shown

        if (currentNumber.length() > 0) {
            if (!Double.isNaN(operand1) && !pendingOperator.isEmpty()) {
                calculate();
                if (currentNumber.toString().equals("Error")) {
                    operand1 = Double.NaN;
                    pendingOperator = "";
                    return;
                }
            }
            try {
                operand1 = Double.parseDouble(currentNumber.toString());
            } catch (NumberFormatException e) {
                currentNumber.setLength(0);
                currentNumber.append("Error");
                operand1 = Double.NaN;
                pendingOperator = "";
                return;
            }
            currentNumber.setLength(0);
        } else if (Double.isNaN(operand1)) {
            return; // No first operand and no current number (e.g. pressed operator at start)
        }
        pendingOperator = op;
        operatorClicked = true;
    }

    private void handleEqualsClick() {
        if (currentNumber.toString().equals("Error")) return;

        if (Double.isNaN(operand1) || pendingOperator.isEmpty()) {
            return; // Not enough info, or already calculated
        }
        calculate();
        if (currentNumber.toString().equals("Error")) {
             operand1 = Double.NaN; // Ensure operand1 is also reset on error after equals
        }
        pendingOperator = ""; // Clear operator after equals
        operatorClicked = false;
    }

    private void calculate() {
        double op2;
        if (currentNumber.length() == 0) { // Second operand not explicitly entered (e.g. 5 + =)
            if (!Double.isNaN(operand1) && !pendingOperator.isEmpty()) {
                op2 = operand1; // Use operand1 as operand2
            } else {
                return; // Not enough info
            }
        } else {
            try {
                op2 = Double.parseDouble(currentNumber.toString());
            } catch (NumberFormatException e) {
                currentNumber.setLength(0);
                currentNumber.append("Error");
                operand1 = Double.NaN;
                pendingOperator = "";
                return;
            }
        }

        if (Double.isNaN(operand1)) { // Should ideally not happen if logic is correct before this
            currentNumber.setLength(0);
            currentNumber.append("Error");
            pendingOperator = "";
            return;
        }

        try {
            double result = performOperation(operand1, op2, pendingOperator);
            currentNumber.setLength(0);
            currentNumber.append(formatResult(result));
            operand1 = result; // Store for chained operations. If result was Error, operand1 will be NaN via formatResult handling.
            if (currentNumber.toString().equals("Error")) {
                operand1 = Double.NaN; // Explicitly set operand1 to NaN if formatResult returned "Error"
            }
        } catch (ArithmeticException | IllegalArgumentException e) {
            currentNumber.setLength(0);
            currentNumber.append("Error");
            operand1 = Double.NaN;
            pendingOperator = "";
        }
    }

    private String formatResult(double result) {
        if (Double.isNaN(result) || Double.isInfinite(result)) {
            return "Error";
        }
        if (result == (long) result) {
            return String.format(Locale.US, "%d", (long) result);
        } else {
            DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
            DecimalFormat df = new DecimalFormat("#.########", symbols);
            df.setMinimumFractionDigits(0);
            df.setMaximumFractionDigits(8); 
            return df.format(result);
        }
    }

    private double performOperation(double op1, double op2, String operator) {
        switch (operator) {
            case "+":
                return op1 + op2;
            case "-":
                return op1 - op2;
            case "x":
                return op1 * op2;
            case "/":
                if (op2 == 0) {
                    throw new ArithmeticException("Division by zero");
                }
                return op1 / op2;
            default:
                throw new IllegalArgumentException("Invalid operator: " + operator);
        }
    }

    private void handleDeleteClick() {
        if (currentNumber.length() > 0 && !currentNumber.toString().equals("0") && !currentNumber.toString().equals("Error")) {
            currentNumber.setLength(0);
            currentNumber.append("0");
        } else {
            clearCalculator(); // AC functionality
        }
        operatorClicked = false;
    }

    private void clearCalculator() {
        currentNumber.setLength(0);
        currentNumber.append("0");
        operand1 = Double.NaN;
        pendingOperator = "";
        operatorClicked = false;
        updateDisplay(); // Ensure display is initialized
    }

    private void updateDisplay() {
        if (currentNumber.length() == 0) {
            if (!Double.isNaN(operand1) && !operatorClicked) {
                displayTextView.setText(formatResult(operand1));
            } else {
                displayTextView.setText("0");
            }
        } else {
            displayTextView.setText(currentNumber.toString());
        }
    }
}
