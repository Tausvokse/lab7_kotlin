package com.example.lab7

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.GridView
import android.widget.ListView
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import kotlin.math.pow

class MainActivity : AppCompatActivity() {

    private val BUTTON_BACK_ID = 123456 // ID для динамічної кнопки "Назад"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadMainLayout()
    }

    // -------------------------------------------------------------------------
    // НАВІГАЦІЯ (Як у ЛР 6)
    // -------------------------------------------------------------------------

    private fun loadMainLayout() {
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btn_task1).setOnClickListener {
            loadTask1()
            addBackButton()
        }
        findViewById<Button>(R.id.btn_task2).setOnClickListener {
            loadTask2()
            addBackButton()
        }
    }

    private fun addBackButton() {
        if (findViewById<View>(BUTTON_BACK_ID) != null) return
        val rootView = findViewById<ViewGroup>(android.R.id.content).getChildAt(0) as ViewGroup

        val backButton = Button(this).apply {
            text = "НАЗАД"
            id = BUTTON_BACK_ID
        }

        val params: ViewGroup.LayoutParams

        if (rootView is ConstraintLayout) {
            rootView.addView(backButton)
            params = backButton.layoutParams as ConstraintLayout.LayoutParams
            params.width = ViewGroup.LayoutParams.WRAP_CONTENT
            params.height = ViewGroup.LayoutParams.WRAP_CONTENT
            params.topToTop = ConstraintSet.PARENT_ID
            params.endToEnd = ConstraintSet.PARENT_ID
            params.topMargin = 16
            params.rightMargin = 16
        } else if (rootView is RelativeLayout) {
            rootView.addView(backButton)
            params = backButton.layoutParams as RelativeLayout.LayoutParams
            params.addRule(RelativeLayout.ALIGN_PARENT_TOP)
            params.addRule(RelativeLayout.ALIGN_PARENT_END)
            params.setMargins(0, 16, 16, 0)
        } else {
            rootView.addView(backButton)
            params = backButton.layoutParams
        }

        backButton.layoutParams = params
        backButton.setOnClickListener {
            loadMainLayout()
        }
    }

    // -------------------------------------------------------------------------
    // ЗАВДАННЯ 1: ЛОГІКА ListView
    // -------------------------------------------------------------------------
    private fun loadTask1() {
        setContentView(R.layout.layout_task1)

        val tvSelectedItem = findViewById<TextView>(R.id.tv_selected_item)
        val listView = findViewById<ListView>(R.id.list_view_names)

        // 1. Створюємо список з 5 назв
        val names = arrayOf("Андрій", "Богдан", "Вікторія", "Ганна", "Дмитро")

        // 2. Створюємо ArrayAdapter [cite: 29]
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1, // Стандартний вигляд елемента
            names
        )

        // 3. Встановлюємо адаптер для ListView
        listView.adapter = adapter

        // 4. Обробка натискання на елемент списку
        listView.setOnItemClickListener { parent, view, position, id ->
            val selectedName = names[position]

            // Вивести назву у TextView
            tvSelectedItem.text = "Вибрано: $selectedName"

            // Вивести назву у Toast
            Toast.makeText(this, selectedName, Toast.LENGTH_SHORT).show()
        }
    }

    // -------------------------------------------------------------------------
    // ЗАВДАННЯ 2: ЛОГІКА GridView (Табуляція)
    // -------------------------------------------------------------------------
    private fun loadTask2() {
        setContentView(R.layout.layout_task2)

        // Знаходимо елементи керування [cite: 37]
        val etStart = findViewById<EditText>(R.id.et_start)
        val etEnd = findViewById<EditText>(R.id.et_end)
        val etStep = findViewById<EditText>(R.id.et_step)
        val btnCalc = findViewById<Button>(R.id.btn_calculate)
        val btnExit = findViewById<Button>(R.id.btn_exit)
        val gridView = findViewById<GridView>(R.id.grid_view_results)

        // Обробка кнопки "Вихід" [cite: 37]
        btnExit.setOnClickListener {
            finish()
        }

        // Обробка кнопки "Обчислити" [cite: 37]
        btnCalc.setOnClickListener {
            tabulateFunction(etStart, etEnd, etStep, gridView)
        }
    }

    // Функція для табуляції [cite: 36]
    private fun tabulateFunction(etStart: EditText, etEnd: EditText, etStep: EditText, gridView: GridView) {

        // 1. Отримання та перевірка введених даних
        val start = etStart.text.toString().toDoubleOrNull()
        val end = etEnd.text.toString().toDoubleOrNull()
        val step = etStep.text.toString().toDoubleOrNull()

        if (start == null || end == null || step == null) {
            Toast.makeText(this, "Будь ласка, введіть коректні числа", Toast.LENGTH_SHORT).show()
            return
        }

        if (step <= 0) {
            Toast.makeText(this, "Крок має бути > 0", Toast.LENGTH_SHORT).show()
            return
        }

        if (start > end) {
            Toast.makeText(this, "X min має бути < X max", Toast.LENGTH_SHORT).show()
            return
        }

        // 2. Обчислення масивів X та Y [cite: 36]
        val resultsList = mutableListOf<String>()
        // Додаємо заголовки для таблиці
        resultsList.add("X")
        resultsList.add("Y (X^2)")

        var currentX = start
        while (currentX <= end) {
            val currentY = currentX.pow(2) // Наша функція: Y = X^2

            resultsList.add(String.format("%.2f", currentX)) // X
            resultsList.add(String.format("%.2f", currentY)) // Y

            currentX += step
        }

        // 3. Виведення у GridView [cite: 36]
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1, // Використовуємо стандартний елемент
            resultsList
        )

        gridView.adapter = adapter
    }
}