package com.example.bilgiarenasi.ui.leaderboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.bilgiarenasi.data.model.QuizResultModel
import com.example.bilgiarenasi.databinding.ItemLeaderboardBinding

class LeaderboardAdapter(private var resultList: List<QuizResultModel>) :
    RecyclerView.Adapter<LeaderboardAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemLeaderboardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemLeaderboardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val result = resultList[position]
        holder.binding.tvRank.text = (position + 1).toString()
        holder.binding.tvUserName.text = result.userName
        holder.binding.tvTotalScore.text = "${result.score} Puan"
    }

    override fun getItemCount(): Int = resultList.size

    fun updateList(newList: List<QuizResultModel>) {
        resultList = newList
        notifyDataSetChanged()
    }
}