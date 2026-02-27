package com.example.iffitness.social

import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R
class ImagePagerAdapter(private val imageUris: List<Uri>) : RecyclerView.Adapter<ImagePagerAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imageView: ImageView = view.findViewById(R.id.imageView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.social_item_image, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val uri = imageUris[position]
        try {
            holder.imageView.setImageURI(uri)
            holder.imageView.scaleType = ImageView.ScaleType.CENTER_CROP

            // Fallback se l'URI non si carica
            holder.imageView.post {
                if (holder.imageView.drawable == null) {
                    try {
                        val context = holder.itemView.context
                        val inputStream = context.contentResolver.openInputStream(uri)
                        val bitmap = BitmapFactory.decodeStream(inputStream)
                        inputStream?.close()

                        if (bitmap != null) {
                            holder.imageView.setImageBitmap(bitmap)
                        }
                    } catch (e: Exception) {
                        Log.e("ImagePagerAdapter", "Error loading image", e)
                        // Immagine placeholder se tutto fallisce
                        holder.imageView.setImageResource(R.drawable.img_nunu_pic)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("ImagePagerAdapter", "Error setting image URI", e)
            holder.imageView.setImageResource(R.drawable.img_nunu_pic)
        }
    }

    override fun getItemCount() = imageUris.size
}
