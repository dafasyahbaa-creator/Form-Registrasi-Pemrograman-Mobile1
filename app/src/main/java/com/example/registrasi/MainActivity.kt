package com.example.registrasi

import android.graphics.Color
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class MainActivity : AppCompatActivity() {

    private lateinit var tilNama: TextInputLayout
    private lateinit var tilEmail: TextInputLayout
    private lateinit var tilPassword: TextInputLayout
    private lateinit var tilConfirm: TextInputLayout

    private lateinit var etNama: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var etConfirm: TextInputEditText

    private lateinit var rgGender: RadioGroup

    private lateinit var cbMusic: CheckBox
    private lateinit var cbSport: CheckBox
    private lateinit var cbGame: CheckBox
    private lateinit var cbReading: CheckBox
    private lateinit var cbTravel: CheckBox // Hobi ke-5

    private lateinit var spinnerCity: Spinner
    private lateinit var btnSubmit: Button

    private val cities = arrayOf("Pilih Kota", "Jakarta", "Bandung", "Surabaya", "Yogyakarta")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initView()
        setupSpinner()
        setupValidation()
        setupSubmit()
        setupLongPress()
    }

    private fun initView() {
        tilNama = findViewById(R.id.tilNama)
        tilEmail = findViewById(R.id.tilEmail)
        tilPassword = findViewById(R.id.tilPassword)
        tilConfirm = findViewById(R.id.tilConfirm)

        etNama = findViewById(R.id.etNama)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etConfirm = findViewById(R.id.etConfirm)

        rgGender = findViewById(R.id.rgGender)

        cbMusic = findViewById(R.id.cbMusic)
        cbSport = findViewById(R.id.cbSport)
        cbGame = findViewById(R.id.cbGame)
        cbReading = findViewById(R.id.cbReading)
        cbTravel = findViewById(R.id.cbTravel)

        spinnerCity = findViewById(R.id.spinnerCity)
        btnSubmit = findViewById(R.id.btnSubmit)
    }

    private fun setupSpinner() {

        val adapter = object : ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, cities) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getView(position, convertView, parent)
                (v as TextView).setTextColor(Color.parseColor("#212121")) // Warna hitam pekat
                return v
            }
            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getDropDownView(position, convertView, parent)
                (v as TextView).setTextColor(Color.parseColor("#212121"))
                return v
            }
        }
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCity.adapter = adapter
    }

    private fun validateForm(): Boolean {
        val nama = etNama.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val pass = etPassword.text.toString()
        val confirm = etConfirm.text.toString()

        tilNama.error = null
        tilEmail.error = null
        tilPassword.error = null
        tilConfirm.error = null

        if (nama.isEmpty()) { tilNama.error = "Nama wajib diisi"; return false }
        if (email.isEmpty()) { tilEmail.error = "Email wajib diisi"; return false }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { tilEmail.error = "Format email tidak valid"; return false }
        if (pass.isEmpty()) { tilPassword.error = "Password wajib diisi"; return false }
        if (pass.length < 6) { tilPassword.error = "Password minimal 6 karakter"; return false }
        if (pass != confirm) { tilConfirm.error = "Password tidak sama"; return false }

        if (rgGender.checkedRadioButtonId == -1) {
            Toast.makeText(this, "Pilih jenis kelamin", Toast.LENGTH_SHORT).show()
            return false
        }

        // VALIDASI HOBI (Minimal 3 dari 5)
        val hobbyCount = listOf(cbMusic, cbSport, cbGame, cbReading, cbTravel).count { it.isChecked }
        if (hobbyCount < 3) {
            Toast.makeText(this, "Pilih minimal 3 hobi", Toast.LENGTH_SHORT).show()
            return false
        }

        if (spinnerCity.selectedItemPosition == 0) {
            Toast.makeText(this, "Pilih kota", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun setupSubmit() {
        btnSubmit.setOnClickListener {
            if (validateForm()) {
                val hobbies = mutableListOf<String>()
                if (cbMusic.isChecked) hobbies.add("Music")
                if (cbSport.isChecked) hobbies.add("Sport")
                if (cbGame.isChecked) hobbies.add("Game")
                if (cbReading.isChecked) hobbies.add("Reading")
                if (cbTravel.isChecked) hobbies.add("Traveling")

                val result = "Nama: ${etNama.text}\nEmail: ${etEmail.text}\nKota: ${spinnerCity.selectedItem}\nHobi: ${hobbies.joinToString(", ")}"

                AlertDialog.Builder(this)
                    .setTitle("Konfirmasi Data")
                    .setMessage(result)
                    .setPositiveButton("OK") { _, _ -> Toast.makeText(this, "Berhasil!", Toast.LENGTH_SHORT).show() }
                    .setNegativeButton("Edit", null)
                    .show()
            }
        }
    }

    private fun setupLongPress() {
        btnSubmit.setOnLongClickListener {
            etNama.text?.clear(); etEmail.text?.clear(); etPassword.text?.clear(); etConfirm.text?.clear()
            rgGender.clearCheck()
            listOf(cbMusic, cbSport, cbGame, cbReading, cbTravel).forEach { it.isChecked = false }
            spinnerCity.setSelection(0)
            Toast.makeText(this, "Form di-reset", Toast.LENGTH_SHORT).show()
            true
        }
    }

    private fun setupValidation() {
        etEmail.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus && !Patterns.EMAIL_ADDRESS.matcher(etEmail.text.toString()).matches()) tilEmail.error = "Format email salah"
            else tilEmail.error = null
        }
        etConfirm.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus && etPassword.text.toString() != etConfirm.text.toString()) tilConfirm.error = "Password tidak sama"
            else tilConfirm.error = null
        }
    }
}