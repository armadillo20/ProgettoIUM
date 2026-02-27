import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R

class UserViewHolder(view: View) : RecyclerView.ViewHolder(view) {
    var userImage: ImageView = view.findViewById(R.id.userImage)
    var username: TextView = view.findViewById(R.id.username)
    var addIcon: ImageView = view.findViewById(R.id.addIcon)
}