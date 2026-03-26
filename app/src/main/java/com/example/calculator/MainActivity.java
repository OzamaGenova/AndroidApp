package com.example.calculator;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView display;
    private final StringBuilder currentInput = new StringBuilder();
    private Double operand1 = null;
    private Character pendingOperator = null;
    private boolean freshStartAfterEquals = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
        boolean stop = true;
        if ((displayMetrics.heightPixels >= 1920 & displayMetrics.widthPixels >= 1080)
                || (displayMetrics.heightPixels >= 1080 & displayMetrics.widthPixels >= 1920)) {
            stop = false;
        }
        if (stop) {
            android.os.Process.killProcess(android.os.Process.myPid());
            System.exit(1);
        }

        display = findViewById(R.id.display);
        bindButtons();
    }

    private void bindButtons() {
        int[] digitIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        };
        for (int id : digitIds) {
            Button b = findViewById(id);
            char digit = b.getText().charAt(0);
            b.setOnClickListener(v -> onDigit(digit));
        }
        findViewById(R.id.btnDecimal).setOnClickListener(v -> onDecimal());
        findViewById(R.id.btnAdd).setOnClickListener(v -> onOperator('+'));
        findViewById(R.id.btnSub).setOnClickListener(v -> onOperator('-'));
        findViewById(R.id.btnMul).setOnClickListener(v -> onOperator('*'));
        findViewById(R.id.btnDiv).setOnClickListener(v -> onOperator('/'));
        findViewById(R.id.btnEquals).setOnClickListener(v -> onEquals());
        findViewById(R.id.btnClear).setOnClickListener(v -> onClear());
    }

    private void onDigit(char digit) {
        if (freshStartAfterEquals) {
            resetAll();
            freshStartAfterEquals = false;
        }
        if (currentInput.length() == 1 && currentInput.charAt(0) == '0' && digit != '0') {
            currentInput.setLength(0);
        }
        if (currentInput.length() == 1 && currentInput.charAt(0) == '0' && digit == '0') {
            return;
        }
        currentInput.append(digit);
        updateDisplay();
    }

    private void onDecimal() {
        if (freshStartAfterEquals) {
            resetAll();
            freshStartAfterEquals = false;
        }
        if (currentInput.indexOf(".") >= 0) {
            showError("Ошибка!", "Дробная точка уже введена.");
            return;
        }
        if (currentInput.length() == 0) {
            currentInput.append('0');
        }
        currentInput.append('.');
        updateDisplay();
    }

    private void onOperator(char op) {
        freshStartAfterEquals = false;
        try {
            if (operand1 == null) {
                if (currentInput.length() == 0) {
                    showError("Ошибка!", "Сначала введите первое число.");
                    return;
                }
                operand1 = parseCurrent();
                currentInput.setLength(0);
                pendingOperator = op;
                updateDisplay();
                return;
            }
            if (currentInput.length() > 0) {
                double second = parseCurrent();
                double res = applyBinary(operand1, pendingOperator, second);
                operand1 = res;
                currentInput.setLength(0);
            }
            pendingOperator = op;
            updateDisplay();
        } catch (ArithmeticException e) {
            showError("Ошибка!", e.getMessage() != null ? e.getMessage() : "Ошибка вычисления");
            resetAll();
            updateDisplay();
        } catch (NumberFormatException e) {
            showError("Ошибка!", "Некорректное число.");
            resetAll();
            updateDisplay();
        }
    }

    private void onEquals() {
        freshStartAfterEquals = false;
        if (operand1 == null || pendingOperator == null) {
            showError("Ошибка!", "Введите выражение: число, операция, второе число.");
            return;
        }
        if (currentInput.length() == 0) {
            showError("Ошибка!", "Введите второй операнд.");
            return;
        }
        try {
            double second = parseCurrent();
            double res = applyBinary(operand1, pendingOperator, second);
            String out = formatResult(res);
            display.setText(out);
            operand1 = null;
            pendingOperator = null;
            currentInput.setLength(0);
            currentInput.append(out);
            freshStartAfterEquals = true;
        } catch (ArithmeticException e) {
            showError("Ошибка!", e.getMessage() != null ? e.getMessage() : "Деление на ноль");
            resetAll();
            display.setText("0");
        } catch (NumberFormatException e) {
            showError("Ошибка!", "Некорректное число.");
            resetAll();
            display.setText("0");
        }
    }

    private void onClear() {
        resetAll();
        display.setText("0");
    }

    private void resetAll() {
        currentInput.setLength(0);
        operand1 = null;
        pendingOperator = null;
        freshStartAfterEquals = false;
    }

    private double parseCurrent() {
        if (currentInput.length() == 0) {
            throw new NumberFormatException();
        }
        String s = currentInput.toString();
        if (s.endsWith(".")) {
            s = s.substring(0, s.length() - 1);
            if (s.isEmpty()) {
                s = "0";
            }
        }
        return Double.parseDouble(s);
    }

    private double applyBinary(double a, char op, double b) {
        switch (op) {
            case '+':
                return a + b;
            case '-':
                return a - b;
            case '*':
                return a * b;
            case '/':
                if (b == 0.0) {
                    throw new ArithmeticException("Деление на ноль!");
                }
                return a / b;
            default:
                throw new IllegalArgumentException("Неизвестная операция");
        }
    }

    private String formatResult(double v) {
        if (Double.isNaN(v) || Double.isInfinite(v)) {
            throw new ArithmeticException("Результат не определён");
        }
        if (v == (long) v) {
            return String.valueOf((long) v);
        }
        return String.valueOf(v);
    }

    private void updateDisplay() {
        StringBuilder sb = new StringBuilder();
        if (operand1 != null) {
            sb.append(formatResult(operand1));
            if (pendingOperator != null) {
                sb.append(' ').append(pendingOperator).append(' ');
            }
        }
        sb.append(currentInput);
        if (sb.length() == 0) {
            display.setText("0");
        } else {
            display.setText(sb.toString());
        }
    }

    private void showError(String title, String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setTitle(title)
                .setMessage(message)
                .setCancelable(true)
                .setNegativeButton("OK", (dialog, id) -> dialog.dismiss());
        builder.create().show();
    }
}
