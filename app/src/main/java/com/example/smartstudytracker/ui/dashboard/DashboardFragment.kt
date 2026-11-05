package com.example.smartstudytracker.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smartstudytracker.R
import com.example.smartstudytracker.data.local.StudyDatabase
import com.example.smartstudytracker.data.repository.StudyRepository
import com.example.smartstudytracker.databinding.FragmentDashboardBinding
import com.example.smartstudytracker.ui.sessions.SessionAdapter
import com.example.smartstudytracker.utils.DateFormatter
import com.example.smartstudytracker.utils.ViewModelFactory

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DashboardViewModel by viewModels {
        val dao = StudyDatabase.getDatabase(requireContext()).studySessionDao()
        ViewModelFactory(StudyRepository(dao))
    }

    private lateinit var adapter: SessionAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = SessionAdapter(
            onItemClick = { session ->
                val args = Bundle().apply { putLong("sessionId", session.id) }
                findNavController().navigate(R.id.action_dashboard_to_sessionDetail, args)
            },
            onDeleteClick = null
        )

        binding.rvRecentSessions.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRecentSessions.adapter = adapter

        viewModel.recentSessions.observe(viewLifecycleOwner) { sessions ->
            adapter.submitList(sessions)
            binding.tvEmptyState.visibility = if (sessions.isNullOrEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.totalMinutes.observe(viewLifecycleOwner) { total ->
            val minutes = total ?: 0
            binding.tvTotalTime.text = DateFormatter.formatDuration(minutes)
        }

        binding.btnQuickStart.setOnClickListener {
            findNavController().navigate(R.id.action_dashboard_to_sessionDetail)
        }

        binding.btnViewAll.setOnClickListener {
            findNavController().navigate(R.id.action_dashboard_to_sessionsList)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
