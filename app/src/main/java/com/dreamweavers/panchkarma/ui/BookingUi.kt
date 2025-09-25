package com.dreamweavers.panchkarma.ui

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import com.bumptech.glide.Glide
import com.dreamweavers.panchkarma.R
import com.dreamweavers.panchkarma.model.TherapyCenter
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText

object BookingUi {
    data class Result(val date: String, val slotText: String, val isVideo: Boolean, val meetLink: String?)

    fun show(context: Context, center: TherapyCenter, onBooked: (Result) -> Unit) {
        val dialog = BottomSheetDialog(context)
        val view = LayoutInflater.from(context).inflate(R.layout.bottom_sheet_booking, null)
        dialog.setContentView(view)

        val etDate = view.findViewById<TextInputEditText>(R.id.etDate)
        val chipGroupSlots = view.findViewById<ChipGroup>(R.id.chipGroupSlots)
        val rgMode = view.findViewById<RadioGroup>(R.id.rgMode)
        val rbCenter = view.findViewById<RadioButton>(R.id.rbCenter)
        val rbVideo = view.findViewById<RadioButton>(R.id.rbVideo)
        val tvResultLabel = view.findViewById<TextView>(R.id.tvResultLabel)
        val ivQr = view.findViewById<ImageView>(R.id.ivQr)
        val tvLink = view.findViewById<TextView>(R.id.tvLink)
        val btnConfirm = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnConfirm)

        val slots = listOf("9:00 AM", "10:30 AM", "12:00 PM", "2:00 PM", "4:30 PM")
        slots.forEachIndexed { index, label ->
            val chip = Chip(context).apply {
                text = label
                isCheckable = true
                id = index + 1
            }
            chipGroupSlots.addView(chip)
        }

        etDate.setOnClickListener {
            val cal = java.util.Calendar.getInstance()
            val picker = DatePickerDialog(
                context,
                { _, y, m, d -> etDate.setText(String.format("%02d/%02d/%04d", d, m + 1, y)) },
                cal.get(java.util.Calendar.YEAR),
                cal.get(java.util.Calendar.MONTH),
                cal.get(java.util.Calendar.DAY_OF_MONTH)
            )
            picker.datePicker.minDate = System.currentTimeMillis()
            picker.show()
        }

        fun updateResultPreview() {
            ivQr.visibility = android.view.View.GONE
            tvLink.visibility = android.view.View.GONE
            tvResultLabel.text = "Details will appear here"
        }

        rgMode.setOnCheckedChangeListener { _, _ -> updateResultPreview() }
        chipGroupSlots.setOnCheckedStateChangeListener { _, _ -> updateResultPreview() }

        btnConfirm.setOnClickListener {
            val date = etDate.text?.toString()?.trim().orEmpty()
            val slotId = chipGroupSlots.checkedChipId
            val slotText = chipGroupSlots.findViewById<Chip>(slotId)?.text?.toString().orEmpty()
            val isVideo = rgMode.checkedRadioButtonId == rbVideo.id

            if (date.isEmpty() || slotText.isEmpty()) {
                Toast.makeText(context, "Please choose date and slot", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            var meetLink: String? = null
            if (isVideo) {
                meetLink = "https://meet.google.com/demo-${center.id.takeLast(3)}-${slotId}"
                tvResultLabel.text = "Your video consultation link:"
                tvLink.text = meetLink
                tvLink.visibility = android.view.View.VISIBLE
                ivQr.visibility = android.view.View.GONE
            } else {
                tvResultLabel.text = "Show this QR at centre reception:"
                val token = (100000..999999).random()
                val data = "CENTER-${center.id}-${date}-${slotId}-${token}"
                val qrUrl = "https://api.qrserver.com/v1/create-qr-code/?size=160x160&data=" +
                        java.net.URLEncoder.encode(data, "UTF-8")
                Glide.with(ivQr).load(qrUrl).into(ivQr)
                ivQr.visibility = android.view.View.VISIBLE
                tvLink.visibility = android.view.View.GONE
            }

            Toast.makeText(context, "Booked at ${center.name} on $date, $slotText", Toast.LENGTH_SHORT).show()
            onBooked(Result(date, slotText, isVideo, meetLink))
        }

        dialog.show()
    }
}


