package com.example.datavalidator

import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.AdapterView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.datavalidator.databinding.ActivityMainBinding
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonSyntaxException
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    // Tworzymy Retrofit tylko gdy jest potrzebny
    private val apiService: PostalCodeApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://kodpocztowy.intami.pl/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PostalCodeApiService::class.java)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.spinnerOptions.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                binding.etValue.text?.clear()
                binding.tvResult.text = ""
                updateInputType(parent.getItemAtPosition(position).toString())
                Toast.makeText(
                    this@MainActivity,
                    "${parent.getItemAtPosition(position)} selected",
                    Toast.LENGTH_SHORT
                ).show()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        binding.btnValidate.setOnClickListener {
            val selectedOption = binding.spinnerOptions.selectedItem.toString()
            val valueToValidate = binding.etValue.text.toString()
            validate(selectedOption, valueToValidate)
        }
    }

    private fun updateInputType(option: String) {
        binding.etValue.inputType = when (option) {
            "zip-code" -> InputType.TYPE_CLASS_PHONE
            "address" -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_POSTAL_ADDRESS
            "phone" -> InputType.TYPE_CLASS_PHONE
            "email" -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            "pesel" -> InputType.TYPE_CLASS_NUMBER
            "idcard" -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
            "forename&surname" -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            "password" -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            "censorship" -> InputType.TYPE_CLASS_TEXT
            else -> InputType.TYPE_CLASS_TEXT
        }
    }

    private fun validate(option: String, value: String) {
        if (option == "zip-code") {
            validateAndCheckZipCode(value)
        } else {
            val isValid = when (option) {
                "address" -> value.matches(Regex("^([A-Z][a-z]+), ?\\d+"))
                "phone" -> value.matches(Regex("^(\\+\\d{1,3})? ?\\d{3} ?\\d{3} ?\\d{3}$"))
                "email" -> value.matches(Regex("^[\\w._]+@[\\w.-]+\\.[a-z]{2,}$"))
                "pesel" -> value.matches(Regex("^\\d{11}$"))
                "idcard" -> value.matches(Regex("^[A-Z]{2}\\d{6}$"))
                "forename&surname" -> value.matches(Regex("^[A-Z][a-z]+ ([A-Z][a-z]+ )?[A-Z][a-z]+(-[A-Z][a-z]+)?$"))
                "password" -> value.matches(Regex("^([\\w!@#\$%^&*+=]+){8,}$"))
                "censorship" -> !Regex("nie|tak", RegexOption.IGNORE_CASE).containsMatchIn(value)
                else -> false
            }
            updateResultView(isValid)
        }
    }

    private fun validateAndCheckZipCode(code: String) {
        if (!code.matches(Regex("^\\d{2}-\\d{3}$"))) {
            updateResultView(false, "Niepoprawny format kodu pocztowego (00-000)")
            return
        }

        // Pobieranie danych z API
        lifecycleScope.launch {
            try {
                val response = apiService.getLocationsForCode(code)
                if (response.isSuccessful && response.body() != null) {
                    val locations = parseLocations(response.body()!!)
                    if (locations.isNotEmpty()) {
                        // Prezentacja wyników
                        val resultText = locations.joinToString(separator = "\n\n") { loc ->
                            "Ulica: ${loc.ulica}\nMiejscowość: ${loc.miejscowosc}\nWojewództwo: ${loc.wojewodztwo ?: "brak"}\nPowiat: ${loc.powiat ?: "brak"}"
                        }
                        updateResultView(true, resultText)
                    } else {
                        // Pusta odpowiedź -> brak kodu pocztowego
                        updateResultView(false, "Kod pocztowy nie został znaleziony")
                    }
                } else {
                    // Obsługa błędów API
                    updateResultView(false, "Kod pocztowy nie został znaleziony (błąd: ${response.code()})")
                }
            } catch (e: Exception) {
                // Obsługa błędów sieci
                updateResultView(false, "Błąd sieci: ${e.message}")
            }
        }
    }

    private fun parseLocations(jsonElement: JsonElement): List<LocationInfo> {
        val gson = Gson()
        return try {
            if (jsonElement.isJsonArray) {
                // 1. API zwróciło listę
                val listType = object : TypeToken<List<LocationInfo>>() {}.type
                gson.fromJson(jsonElement, listType)
            } else if (jsonElement.isJsonObject) {
                // 2. API zwróciło pojedynczy obiekt
                val location = gson.fromJson(jsonElement, LocationInfo::class.java)
                listOf(location)
            } else {
                emptyList()
            }
        } catch (e: JsonSyntaxException) {
            emptyList()
        }
    }

    private fun updateResultView(isValid: Boolean, message: String? = null) {
        if (isValid) {
            binding.tvResult.text = message ?: "VALID"
            binding.tvResult.setTextColor(ContextCompat.getColor(this, R.color.green_dark))
            binding.tvResult.background = ContextCompat.getDrawable(this, R.drawable.bg_result_valid)
        } else {
            binding.tvResult.text = message ?: "INVALID"
            binding.tvResult.setTextColor(ContextCompat.getColor(this, R.color.red_dark))
            binding.tvResult.background = ContextCompat.getDrawable(this, R.drawable.bg_result_invalid)
        }
    }
}
