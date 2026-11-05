package com.example.smartstudytracker.ui.sessions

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
import com.example.smartstudytracker.databinding.FragmentSessionsListBinding
import com.example.smartstudytracker.utils.ViewModelFactory

class SessionsListFragment : Fragment() {

    private var _binding: FragmentSessionsListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SessionsViewModel by viewModels {
        val dao = StudyDatabase.getDatabase(requireContext()).studySessionDao()
        ViewModelFactory(StudyRepository(dao))
    }

    private lateinit var adapter: SessionAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSessionsListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = SessionAdapter(
            onItemClick = { session ->
                val args = Bundle().apply { putLong("sessionId", session.id) }
                findNavController().navigate(R.id.action_sessionsList_to_sessionDetail, args)
            },
            onDeleteClick = { session ->
                viewModel.deleteSession(session)
            }
        )

        binding.rvSessions.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSessions.adapter = adapter

        viewModel.allSessions.observe(viewLifecycleOwner) { sessions ->
            adapter.submitList(sessions)
            binding.tvEmptyState.visibility = if (sessions.isNullOrEmpty()) View.VISIBLE else View.GONE
        }

        binding.fabAddSession.setOnClickListener {
            findNavController().navigate(R.id.action_sessionsList_to_sessionDetail)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
