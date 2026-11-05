package com.example.smartstudytracker.ui.sessions

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.smartstudytracker.data.local.StudySessionEntity
import com.example.smartstudytracker.databinding.ItemStudySessionBinding
import com.example.smartstudytracker.utils.DateFormatter

class SessionAdapter(
    private val onItemClick: (StudySessionEntity) -> Unit,
    private val onDeleteClick: ((StudySessionEntity) -> Unit)? = null
) : ListAdapter<StudySessionEntity, SessionAdapter.SessionViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SessionViewHolder {
        val binding = ItemStudySessionBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return SessionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SessionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class SessionViewHolder(private val binding: ItemStudySessionBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(session: StudySessionEntity) {
            binding.tvSubject.text = session.subject
            binding.tvDuration.text = DateFormatter.formatDuration(session.durationMinutes)
            binding.tvDate.text = DateFormatter.formatDate(session.dateTimestamp)

            if (!session.notes.isNullOrBlank()) {
                binding.tvNotes.text = session.notes
                binding.tvNotes.visibility = View.VISIBLE
            } else {
                binding.tvNotes.visibility = View.GONE
            }

            binding.root.setOnClickListener { onItemClick(session) }

            if (onDeleteClick != null) {
                binding.btnDelete.visibility = View.VISIBLE
                binding.btnDelete.setOnClickListener { onDeleteClick.invoke(session) }
            } else {
                binding.btnDelete.visibility = View.GONE
            }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<StudySessionEntity>() {
        override fun areItemsTheSame(oldItem: StudySessionEntity, newItem: StudySessionEntity) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: StudySessionEntity, newItem: StudySessionEntity) =
            oldItem == newItem
    }
}
