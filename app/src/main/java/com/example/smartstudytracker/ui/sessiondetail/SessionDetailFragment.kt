package com.example.smartstudytracker.ui.sessiondetail

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import coil.load
import com.example.smartstudytracker.R
import com.example.smartstudytracker.data.local.StudyDatabase
import com.example.smartstudytracker.data.repository.StudyRepository
import com.example.smartstudytracker.databinding.FragmentSessionDetailBinding
import com.example.smartstudytracker.utils.DateFormatter
import com.example.smartstudytracker.utils.ViewModelFactory
import com.google.android.material.color.MaterialColors
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class SessionDetailFragment : Fragment() {

    private var _binding: FragmentSessionDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SessionDetailViewModel by viewModels {
        val dao = StudyDatabase.getDatabase(requireContext()).studySessionDao()
        ViewModelFactory(StudyRepository(dao))
    }

    private var sessionId: Long = -1

    private val startCalendar = Calendar.getInstance()
    private val endCalendar = Calendar.getInstance().apply {
        add(Calendar.HOUR_OF_DAY, 1)
    }

    private var photoUriString: String? = null
    private var tempCameraUri: Uri? = null

    private val requestCameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            launchCameraIntentInternal()
        } else {
            Toast.makeText(requireContext(), "Camera permission is required to take photos", Toast.LENGTH_SHORT).show()
        }
    }

    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && tempCameraUri != null) {
            photoUriString = tempCameraUri.toString()
            binding.ivPhotoPreview.load(tempCameraUri)
        }
    }

    private val pickGalleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            try {
                requireContext().contentResolver.takePersistableUriPermission(
                    it, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: Exception) {
                // Ignore if permission not persistable
            }
            photoUriString = it.toString()
            binding.ivPhotoPreview.load(it)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSessionDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionId = arguments?.getLong("sessionId", -1) ?: -1

        updateDateTimeDisplays()
        calculateAndDisplayDuration()

        if (sessionId > 0) {
            viewModel.loadSession(sessionId)
        }

        viewModel.session.observe(viewLifecycleOwner) { session ->
            session?.let {
                binding.etSubject.setText(it.subject)
                binding.etNotes.setText(it.notes)

                startCalendar.timeInMillis = it.dateTimestamp
                endCalendar.timeInMillis = it.dateTimestamp + (it.durationMinutes * 60 * 1000L)

                if (!it.photoUri.isNullOrBlank()) {
                    photoUriString = it.photoUri
                    binding.ivPhotoPreview.load(it.photoUri)
                }

                updateDateTimeDisplays()
                calculateAndDisplayDuration()
            }
        }

        viewModel.saveSuccess.observe(viewLifecycleOwner) { success ->
            if (success) {
                Toast.makeText(requireContext(), "Session saved", Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
        }

        binding.etStartDateTime.keyListener = null
        binding.etEndDateTime.keyListener = null

        val openStartPicker = View.OnClickListener { showStartDateTimePicker() }
        binding.etStartDateTime.setOnClickListener(openStartPicker)
        binding.tilStartDateTime.setOnClickListener(openStartPicker)

        val openEndPicker = View.OnClickListener { showEndDateTimePicker() }
        binding.etEndDateTime.setOnClickListener(openEndPicker)
        binding.tilEndDateTime.setOnClickListener(openEndPicker)

        binding.btnTakePhoto.setOnClickListener { launchCameraIntent() }
        binding.btnPickGallery.setOnClickListener { launchGalleryPicker() }

        binding.btnSave.setOnClickListener {
            val subject = binding.etSubject.text.toString().trim()
            val durationStr = binding.etDuration.text.toString().trim()
            val notes = binding.etNotes.text.toString().trim()

            if (subject.isEmpty()) {
                binding.etSubject.error = getString(R.string.error_subject_required)
                return@setOnClickListener
            }

            val minutes = durationStr.toIntOrNull()
            if (minutes == null || minutes <= 0 || endCalendar.timeInMillis <= startCalendar.timeInMillis) {
                binding.tilEndDateTime.error = getString(R.string.error_end_time_before_start)
                Toast.makeText(requireContext(), R.string.error_end_time_before_start, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.saveSessionWithPhoto(sessionId, subject, minutes, startCalendar.timeInMillis, notes, photoUriString)
        }
    }

    private fun launchCameraIntent() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            launchCameraIntentInternal()
        } else {
            requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun launchCameraIntentInternal() {
        try {
            val imagesDir = File(requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES), "study_photos")
            if (!imagesDir.exists()) imagesDir.mkdirs()
            val file = File(imagesDir, "session_${System.currentTimeMillis()}.jpg")
            val authority = "${requireContext().applicationContext.packageName}.fileprovider"
            val uri = FileProvider.getUriForFile(requireContext(), authority, file)
            tempCameraUri = uri
            takePictureLauncher.launch(uri)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Could not launch camera: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun launchGalleryPicker() {
        pickGalleryLauncher.launch("image/*")
    }

    private fun showStartDateTimePicker() {
        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(getString(R.string.select_start_date))
            .setSelection(startCalendar.timeInMillis)
            .build()

        datePicker.addOnPositiveButtonClickListener { selectedUtcMillis ->
            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                timeInMillis = selectedUtcMillis
            }
            startCalendar.set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
            startCalendar.set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
            startCalendar.set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))

            val timePicker = MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_12H)
                .setHour(startCalendar.get(Calendar.HOUR_OF_DAY))
                .setMinute(startCalendar.get(Calendar.MINUTE))
                .setTitleText(getString(R.string.select_start_time))
                .build()

            timePicker.addOnPositiveButtonClickListener {
                startCalendar.set(Calendar.HOUR_OF_DAY, timePicker.hour)
                startCalendar.set(Calendar.MINUTE, timePicker.minute)
                startCalendar.set(Calendar.SECOND, 0)
                startCalendar.set(Calendar.MILLISECOND, 0)

                updateDateTimeDisplays()
                calculateAndDisplayDuration()
            }
            timePicker.show(parentFragmentManager, "START_TIME_PICKER")
        }
        datePicker.show(parentFragmentManager, "START_DATE_PICKER")
    }

    private fun showEndDateTimePicker() {
        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(getString(R.string.select_end_date))
            .setSelection(endCalendar.timeInMillis)
            .build()

        datePicker.addOnPositiveButtonClickListener { selectedUtcMillis ->
            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                timeInMillis = selectedUtcMillis
            }
            endCalendar.set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
            endCalendar.set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
            endCalendar.set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))

            val timePicker = MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_12H)
                .setHour(endCalendar.get(Calendar.HOUR_OF_DAY))
                .setMinute(endCalendar.get(Calendar.MINUTE))
                .setTitleText(getString(R.string.select_end_time))
                .build()

            timePicker.addOnPositiveButtonClickListener {
                endCalendar.set(Calendar.HOUR_OF_DAY, timePicker.hour)
                endCalendar.set(Calendar.MINUTE, timePicker.minute)
                endCalendar.set(Calendar.SECOND, 0)
                endCalendar.set(Calendar.MILLISECOND, 0)

                updateDateTimeDisplays()
                calculateAndDisplayDuration()
            }
            timePicker.show(parentFragmentManager, "END_TIME_PICKER")
        }
        datePicker.show(parentFragmentManager, "END_DATE_PICKER")
    }

    private fun updateDateTimeDisplays() {
        binding.etStartDateTime.setText(formatDateTime(startCalendar))
        binding.etEndDateTime.setText(formatDateTime(endCalendar))
    }

    private fun calculateAndDisplayDuration() {
        val durationMillis = endCalendar.timeInMillis - startCalendar.timeInMillis
        val durationMinutes = (durationMillis / (1000 * 60)).toInt()

        if (durationMinutes <= 0) {
            binding.etDuration.setText("0")
            binding.tilEndDateTime.error = getString(R.string.error_end_time_before_start)
            binding.tvCalculatedDuration.text = getString(R.string.error_end_time_before_start)

            val errorColor = MaterialColors.getColor(requireView(), com.google.android.material.R.attr.colorError)
            binding.tvCalculatedDuration.setTextColor(errorColor)
            binding.cardDuration.strokeColor = errorColor
        } else {
            binding.tilEndDateTime.error = null
            binding.etDuration.setText(durationMinutes.toString())
            binding.tvCalculatedDuration.text = getString(
                R.string.calculated_duration,
                DateFormatter.formatDuration(durationMinutes),
                durationMinutes
            )

            val primaryColor = MaterialColors.getColor(requireView(), com.google.android.material.R.attr.colorPrimary)
            binding.tvCalculatedDuration.setTextColor(primaryColor)
            binding.cardDuration.strokeColor = primaryColor
        }
    }

    private fun formatDateTime(calendar: Calendar): String {
        val sdf = SimpleDateFormat("MMM dd, yyyy  hh:mm a", Locale.getDefault())
        return sdf.format(calendar.time)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
