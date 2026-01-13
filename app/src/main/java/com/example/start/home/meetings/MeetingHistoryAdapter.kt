import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.start.R
import com.example.start.shared.data_classes.dtos.meetings.MeetingListItemDto

class MeetingHistoryAdapter(
    private val meetings: List<MeetingListItemDto>,
    private val onItemClick: (MeetingListItemDto) -> Unit
) : RecyclerView.Adapter<MeetingHistoryAdapter.MeetingViewHolder>() {

    class MeetingViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.title)
        val tvTime: TextView = view.findViewById(R.id.time)
        val tvLocation: TextView = view.findViewById(R.id.location)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MeetingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_meeting, parent, false)
        return MeetingViewHolder(view)
    }

    override fun onBindViewHolder(holder: MeetingViewHolder, position: Int) {
        val meeting = meetings[position]

        holder.tvTitle.text = meeting.title
        holder.tvLocation.text = meeting.location
        holder.tvTime.text = meeting.startsAt

        holder.itemView.setOnClickListener { onItemClick(meeting) }
    }

    override fun getItemCount() = meetings.size
}