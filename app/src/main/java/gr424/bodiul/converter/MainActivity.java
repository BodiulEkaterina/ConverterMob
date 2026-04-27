package gr424.bodiul.converter;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    // Компоненты интерфейса
    private Spinner categorySpinner, fromUnitSpinner, toUnitSpinner;
    private EditText inputValue;
    private TextView resultText;
    private Button convertButton;

    // Данные для категорий и единиц
    private String[] categories;
    private String[] distanceUnits;
    private String[] dataUnits;

    // Текущие выбранные единицы
    private String currentCategory;
    private String currentFromUnit;
    private String currentToUnit;

    // Формат для вывода результата
    private DecimalFormat decimalFormat = new DecimalFormat("#.#######");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Инициализация компонентов
        initViews();

        // Загрузка данных из ресурсов
        categories = getResources().getStringArray(R.array.categories);
        distanceUnits = getResources().getStringArray(R.array.distance_units);
        dataUnits = getResources().getStringArray(R.array.data_units);

        // Настройка адаптеров для спиннеров
        setupCategorySpinner();
        setupUnitSpinners();

        // Обработчик кнопки конвертации
        convertButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performConversion();
            }
        });
    }

    private void initViews() {
        categorySpinner = findViewById(R.id.categorySpinner);
        fromUnitSpinner = findViewById(R.id.fromUnitSpinner);
        toUnitSpinner = findViewById(R.id.toUnitSpinner);
        inputValue = findViewById(R.id.inputValue);
        resultText = findViewById(R.id.resultText);
        convertButton = findViewById(R.id.convertButton);
    }

    private void setupCategorySpinner() {
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(categoryAdapter);

        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentCategory = categories[position];
                updateUnitSpinners();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                currentCategory = categories[0];
                updateUnitSpinners();
            }
        });
    }

    private void updateUnitSpinners() {
        ArrayAdapter<String> adapter;
        if (currentCategory.equals("Расстояние")) {
            adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, distanceUnits);
        } else {
            adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, dataUnits);
        }
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        fromUnitSpinner.setAdapter(adapter);
        toUnitSpinner.setAdapter(adapter);
    }

    private void setupUnitSpinners() {
        fromUnitSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentFromUnit = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                currentFromUnit = distanceUnits[0];
            }
        });

        toUnitSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentToUnit = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                currentToUnit = distanceUnits[0];
            }
        });
    }

    private void performConversion() {
        // Проверка на пустую строку
        String inputStr = inputValue.getText().toString().trim();
        if (TextUtils.isEmpty(inputStr)) {
            resultText.setText(getString(R.string.error_empty));
            return;
        }

        // Проверка на корректность числа
        double value;
        try {
            value = Double.parseDouble(inputStr);
        } catch (NumberFormatException e) {
            resultText.setText(getString(R.string.error_not_number));
            return;
        }

        // Проверка на отрицательное значение
        if (value < 0) {
            resultText.setText(getString(R.string.error_negative));
            return;
        }

        // Выполнение конвертации
        double result;
        if (currentCategory.equals("Расстояние")) {
            result = convertDistance(value, currentFromUnit, currentToUnit);
        } else {
            result = convertData(value, currentFromUnit, currentToUnit);
        }

        // Вывод результата
        resultText.setText(decimalFormat.format(result) + " " + extractUnitSymbol(currentToUnit));
    }

    private double convertDistance(double value, String fromUnit, String toUnit) {
        // Приводим всё к метрам
        double meters = value;

        // Из исходной единицы в метры
        if (fromUnit.contains("Миллиметры")) {
            meters = value / 1000.0;
        } else if (fromUnit.contains("Сантиметры")) {
            meters = value / 100.0;
        } else if (fromUnit.contains("Метры")) {
            meters = value;
        } else if (fromUnit.contains("Километры")) {
            meters = value * 1000.0;
        }

        // Из метров в целевую единицу
        if (toUnit.contains("Миллиметры")) {
            return meters * 1000.0;
        } else if (toUnit.contains("Сантиметры")) {
            return meters * 100.0;
        } else if (toUnit.contains("Метры")) {
            return meters;
        } else if (toUnit.contains("Километры")) {
            return meters / 1000.0;
        }

        return value;
    }

    private double convertData(double value, String fromUnit, String toUnit) {
        // Приводим всё к байтам
        double bytes = value;

        // Из исходной единицы в байты
        if (fromUnit.contains("Биты")) {
            bytes = value / 8.0;
        } else if (fromUnit.contains("Байты")) {
            bytes = value;
        } else if (fromUnit.contains("Килобайты")) {
            bytes = value * 1024.0;
        } else if (fromUnit.contains("Мегабайты")) {
            bytes = value * 1024.0 * 1024.0;
        } else if (fromUnit.contains("Гигабайты")) {
            bytes = value * 1024.0 * 1024.0 * 1024.0;
        }

        // Из байтов в целевую единицу
        if (toUnit.contains("Биты")) {
            return bytes * 8.0;
        } else if (toUnit.contains("Байты")) {
            return bytes;
        } else if (toUnit.contains("Килобайты")) {
            return bytes / 1024.0;
        } else if (toUnit.contains("Мегабайты")) {
            return bytes / (1024.0 * 1024.0);
        } else if (toUnit.contains("Гигабайты")) {
            return bytes / (1024.0 * 1024.0 * 1024.0);
        }

        return value;
    }

    private String extractUnitSymbol(String fullUnitName) {
        // Извлекаем единицу из строки вида "Метры (m)"
        int start = fullUnitName.indexOf("(");
        int end = fullUnitName.indexOf(")");
        if (start != -1 && end != -1) {
            return fullUnitName.substring(start + 1, end);
        }
        return fullUnitName;
    }
}